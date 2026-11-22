package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Erzeugt und bepreist die Angebote, die ein gesicherter Raum auslegt: Beute, Schwarzmarkt,
 * Werkstatt und Schreinhandel, dazu Evolution und Grenzbrecher als Sonderkarten.
 *
 * <p>Nicht zuständig für Auslage und Abrechnung ({@link Rewards}). Hält keinen eigenen Zustand;
 * Figur, Raum und Zufallsstrom werden bei jedem Aufruf aus {@link GameRun} gelesen.
 *
 * <p>Muster: Simple Factory (Fabrik der Angebote, aus {@link Rewards} gelöst), Mitspieler {@link
 * UpgradeRoller}, {@link Offer}. Zustandslos.
 */
final class OfferGenerator {
    /** Spannweite eines Prozentwurfs: {@code nextInt} liefert 0 bis {@value} - 1. */
    private static final int PERCENT = 100;

    /** Mindestzahl ausgereizter Upgrades, ab der ein Grenzbrecher angeboten werden kann. */
    private static final int LIMIT_BREAK_MIN_CAPPED_COUNT = 3;

    /** Chance in Prozent, dass ein fälliger Grenzbrecher angeboten wird. */
    private static final int LIMIT_BREAK_CHANCE_PERCENT = 30;

    /** Grundzahl der Karten einer Beute; jeder Kompass legt eine dazu. */
    private static final int BASE_REWARD_CHOICES_COUNT = 3;

    /** Preis jeder Karte einer Beute: kostenlos. */
    private static final int REWARD_PRICE = 0;

    /** Chance in Prozent, dass die letzte Karte einer Standardbeute eine Waffe wird. */
    private static final int WEAPON_OFFER_CHANCE_PERCENT = 22;

    /** Aufschlag des Schwarzmarkts je Sektion als Anteil des Grundpreises. */
    private static final double MARKUP_PER_SECTOR_SHARE = .1;

    /** Aufschlag des Schwarzmarkts je Schwierigkeitsstufe als Anteil des Grundpreises. */
    private static final double MARKUP_PER_PRESSURE_SHARE = .1;

    /** Zahl der Upgrades im Sortiment des Schwarzmarkts. */
    private static final int MERCHANT_UPGRADE_COUNT = 4;

    /** Preis eines Medkits am Schwarzmarkt in Schrott. */
    private static final int MERCHANT_MEDKIT_PRICE = 22;

    /** Preis einer Heilung am Schwarzmarkt in Schrott. */
    private static final int MERCHANT_HEAL_PRICE = 18;

    /** Preisfaktor der Mechanikerin in der Werkstatt. */
    private static final double MECHANIC_PRICE_FACTOR = .75;

    /** Zahl der Upgrades im Sortiment der Werkstatt. */
    private static final int WORKSHOP_UPGRADE_COUNT = 2;

    /** Pauschalpreis der Werkstatt für Upgrade und Medkit in Schrott, vor dem Preisfaktor. */
    private static final int WORKSHOP_FLAT_PRICE = 20;

    /** Höchstzahl der Handel, die ein Schrein anbietet. */
    private static final int SHRINE_DEAL_COUNT = 3;

    private final GameRun run;
    private final UpgradeRoller roller;

    /**
     * @param run laufender Tauchgang, beim Bau noch ohne Figur und Raum
     * @param roller gewichtete Ziehung der Upgrades
     */
    OfferGenerator(GameRun run, UpgradeRoller roller) {
        this.run = run;
        this.roller = roller;
    }

    /**
     * Prüft das Rezept einer Evolution gegen die Kataloggrenze der Grundlage, nicht gegen die vom
     * Grenzbrecher angehobene Grenze der Figur.
     *
     * @param player Figur
     * @param evolution Evolution
     * @return {@code true}, wenn die Evolution fehlt, die Grundlage ausgereizt und der Partner
     *     installiert ist
     */
    static boolean evolvable(Player player, Item evolution) {
        return evolution.evolution()
                && player.build.stacks(evolution) == 0
                && player.build.stacks(evolution.base()) >= evolution.base().maxStacks()
                && player.build.stacks(evolution.partner()) > 0;
    }

    /**
     * Wählt eine jetzt mögliche Evolution; zieht genau einen Zufallswert, wenn mindestens eine
     * möglich ist, sonst keinen.
     *
     * @return eine jetzt mögliche Evolution oder {@code null}
     */
    Item evolution() {
        var player = run.player;
        var ready = new ArrayList<Item>();
        for (var item : Item.evolutions()) if (evolvable(player, item)) ready.add(item);
        return ready.isEmpty() ? null : ready.get(run.rng.nextInt(ready.size()));
    }

    /**
     * Entscheidet über einen Grenzbrecher; zieht nur dann einen Zufallswert, wenn er nicht
     * ausgereizt ist und genug Upgrades an ihrer Grenze stehen.
     *
     * @return {@code true}, wenn ein Grenzbrecher angeboten werden soll: mehrere Upgrades stehen an
     *     ihrer Grenze
     */
    boolean limitBreakDue() {
        var player = run.player;
        if (player.build.stacks(Item.LIMIT_BREAK) >= Item.LIMIT_BREAK.maxStacks()) return false;
        int capped = 0;
        for (var entry : player.build.items.entrySet())
            if (!entry.getKey().evolution()
                    && entry.getKey().rarity() != Rarity.LEGENDARY
                    && entry.getKey().rarity() != Rarity.CURSED
                    && entry.getValue() >= player.build.maxStacks(entry.getKey())) capped++;
        return capped >= LIMIT_BREAK_MIN_CAPPED_COUNT
                && run.rng.nextInt(PERCENT) < LIMIT_BREAK_CHANCE_PERCENT;
    }

    /**
     * Würfelt die kostenlose Beute eines Kampfraums. Zugfolge: Evolution (nur ab selten), Upgrades,
     * dann nur bei Standardbeute der Wurf für die Waffenkarte und die Wahl der Waffe.
     *
     * @param minimum Mindestseltenheit der Beute
     * @return unveränderliche Liste der Karten
     */
    List<Offer> rewardOffers(Rarity minimum) {
        var player = run.player;
        int count = BASE_REWARD_CHOICES_COUNT + player.build.stacks(Item.COMPASS);
        var result = new ArrayList<Offer>();
        var evolution = minimum != Rarity.COMMON ? evolution() : null;
        if (evolution != null) result.add(Offer.item(evolution, REWARD_PRICE));
        for (var item : roller.rollItems(count - result.size(), minimum))
            result.add(Offer.item(item, REWARD_PRICE));
        if (minimum == Rarity.COMMON
                && !result.isEmpty()
                && run.rng.nextInt(PERCENT) < WEAPON_OFFER_CHANCE_PERCENT) {
            var weapons =
                    run.setup.weaponPool().stream()
                            .filter(w -> w != player.build.weapon)
                            .sorted()
                            .toList();
            if (!weapons.isEmpty())
                result.set(
                        result.size() - 1,
                        Offer.weapon(weapons.get(run.rng.nextInt(weapons.size())), REWARD_PRICE));
        }
        return List.copyOf(result);
    }

    /**
     * Würfelt das Sortiment des Schwarzmarkts; Upgrades werden mit Sektion und Schwierigkeit
     * teurer, Medkit und Heilung haben feste Preise.
     *
     * @param room Schwarzmarkt
     * @return unveränderliche Liste der Angebote mit Schrottpreisen
     */
    List<Offer> merchantOffers(RoomPlan room) {
        var result = new ArrayList<Offer>();
        double scale =
                1
                        + MARKUP_PER_SECTOR_SHARE * room.sector()
                        + MARKUP_PER_PRESSURE_SHARE * run.setup.pressure();
        for (var item : roller.rollItems(MERCHANT_UPGRADE_COUNT, Rarity.COMMON))
            result.add(Offer.item(item, (int) Math.round(item.rarity().price() * scale)));
        result.add(Offer.service(Offer.Type.REPAIR_KIT, MERCHANT_MEDKIT_PRICE));
        result.add(Offer.service(Offer.Type.HEAL, MERCHANT_HEAL_PRICE));
        return List.copyOf(result);
    }

    /**
     * @return Preisfaktor der Werkstatt für die Figur; 1 bedeutet unverändert
     */
    private double discount() {
        return run.player.build.diver == DiverClass.MECHANIC ? MECHANIC_PRICE_FACTOR : 1;
    }

    /**
     * Würfelt das Sortiment der Werkstatt: Upgrades und Medkit zum Pauschalpreis, dazu die nächste
     * Waffenstufe.
     *
     * @return unveränderliche Liste der Angebote mit Schrottpreisen
     */
    List<Offer> workshopOffers() {
        var result = new ArrayList<Offer>();
        for (var item : roller.rollItems(WORKSHOP_UPGRADE_COUNT, Rarity.COMMON))
            result.add(Offer.item(item, (int) Math.round(WORKSHOP_FLAT_PRICE * discount())));
        result.add(
                Offer.service(
                        Offer.Type.REPAIR_KIT, (int) Math.round(WORKSHOP_FLAT_PRICE * discount())));
        upgradeOffer().ifPresent(result::add);
        return List.copyOf(result);
    }

    /**
     * @return Angebot der nächsten Waffenstufe, leer bei ausgereizter Waffe
     */
    java.util.Optional<Offer> upgradeOffer() {
        int level = run.player.build.weaponLevel;
        if (level >= Weapon.MAX_LEVEL) return java.util.Optional.empty();
        return java.util.Optional.of(
                Offer.service(
                        Offer.Type.WEAPON_UPGRADE,
                        (int) Math.round(Weapon.upgradePrice(level) * discount())));
    }

    /**
     * Mischt die Schreinhandel ohne bereits getragene Flüche mit dem Zufallsstrom und nimmt die
     * ersten.
     *
     * @return unveränderliche Liste von höchstens {@value #SHRINE_DEAL_COUNT} Handeln
     */
    List<ShrineDeal> shrineDeals() {
        var player = run.player;
        var pool = new ArrayList<ShrineDeal>();
        for (var deal : ShrineDeal.values()) {
            Item cursed = deal.cursedUpgrade();
            boolean owned = cursed != null && player.build.stacks(cursed) > 0;
            if (!owned) pool.add(deal);
        }
        Collections.shuffle(pool, run.rng);
        return List.copyOf(pool.subList(0, Math.min(SHRINE_DEAL_COUNT, pool.size())));
    }
}
