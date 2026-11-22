package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Führt die Auslage eines gesicherten Raums: öffnet sie nach Raumart, rechnet jede Wahl genau
 * einmal ab und schliesst oder füllt sie danach.
 *
 * <p>Nicht zuständig für das Erzeugen der Angebote ({@link OfferGenerator}), die Ziehung der
 * Upgrades ({@link UpgradeRoller}) und die Wirkung einer Belohnung ({@link Reward}).
 *
 * <p>Muster: Fassade (einziger Einstieg von {@link GameRun} und seinen Mitarbeitern in die
 * Belohnungen) und Information Expert (hält den Zustand der Auslage und rechnet deshalb jede Wahl
 * selbst ab), Mitspieler {@link OfferGenerator}, {@link UpgradeRoller}, {@link Reward}, {@link
 * Sacrifice}.
 */
final class Rewards {
    /** Anteil des maximalen Lebens, den die Beute eines Bosses sofort heilt. */
    private static final double BOSS_HEAL_SHARE = .3;

    /** Preis der Vorräte in einem Versorgungsraum: kostenlos. */
    private static final int CACHE_PRICE = 0;

    /** Leben, das die kostenlose Werkstattreparatur heilt. */
    private static final int WORKSHOP_REPAIR_HEALTH = 40;

    private final GameRun run;
    private final UpgradeRoller roller;
    private final OfferGenerator generator;

    /**
     * Die Auslage ist offen: Beute noch nicht genommen, Laden geöffnet oder Schrein noch ohne
     * Handel. Gelesen von {@link GameRun}, in Tests auch gesetzt.
     */
    boolean available;

    /** Die kostenlose Werkstattreparatur dieses Raums ist verbraucht. */
    boolean repaired;

    /** Im Schrein dieses Raums wurde schon ein Handel geschlossen. */
    boolean dealTaken;

    /** Ausliegende Angebote, unveränderlich; leer nach genommener Beute. In Tests auch gesetzt. */
    List<Offer> offers = List.of();

    /** Angebotene Schreinhandel, unveränderlich; bleiben nach einem Handel gesperrt sichtbar. */
    List<ShrineDeal> deals = List.of();

    /**
     * Hält nur den Tauchgang; Figur, Raum und Zufallsstrom werden bei jedem Aufruf neu gelesen.
     *
     * @param run laufender Tauchgang, beim Bau noch ohne Figur und Raum
     */
    Rewards(GameRun run) {
        this.run = run;
        this.roller = new UpgradeRoller(run);
        this.generator = new OfferGenerator(run, roller);
    }

    /** Setzt die Auslage für einen neuen Raum zurück. */
    void reset() {
        available = false;
        repaired = false;
        dealTaken = false;
        offers = List.of();
        deals = List.of();
    }

    /**
     * Öffnet die Auslage passend zur Raumart; die Beute eines Bosses heilt zusätzlich.
     *
     * @param room gesicherter Raum; ein Raum ohne Belohnung (Brücke) erreicht diese Methode nie
     */
    void open(RoomPlan room) {
        available = true;
        switch (room.kind()) {
            case COMBAT ->
                    offers =
                            generator.rewardOffers(
                                    room.condition() == RoomCondition.ALARM
                                                    || room.condition() == RoomCondition.BREACH
                                                    || room.threat() != Threat.NONE
                                            ? Rarity.RARE
                                            : Rarity.COMMON);
            case ELITE -> offers = generator.rewardOffers(Rarity.RARE);
            case BOSS -> {
                offers = generator.rewardOffers(Rarity.LEGENDARY);
                run.player.heal(run.player.maxHealth * BOSS_HEAL_SHARE);
            }
            case CACHE -> offers = List.of(Offer.service(Offer.Type.SUPPLIES, CACHE_PRICE));
            case MERCHANT -> offers = generator.merchantOffers(room);
            case WORKSHOP -> offers = generator.workshopOffers();
            case SHRINE -> deals = generator.shrineDeals();
            default -> {}
        }
    }

    /**
     * Wählt eine Evolution, die die Figur jetzt erfüllt. Siehe {@link OfferGenerator#evolution()}.
     *
     * @return eine jetzt mögliche Evolution oder {@code null}; zieht einen Zufallswert, wenn eine
     *     möglich ist
     */
    Item evolution() {
        return generator.evolution();
    }

    /**
     * Entscheidet, ob ein Grenzbrecher angeboten wird. Siehe {@link
     * OfferGenerator#limitBreakDue()}.
     *
     * @return {@code true}, wenn ein Grenzbrecher angeboten werden soll: mehrere Upgrades stehen an
     *     ihrer Grenze; zieht dann einen Zufallswert
     */
    boolean limitBreakDue() {
        return generator.limitBreakDue();
    }

    /**
     * Zieht verschiedene, noch nicht ausgereizte Upgrades nach Seltenheitsgewicht. Siehe {@link
     * UpgradeRoller#rollItems(int, Rarity)}.
     *
     * @param count gewünschte Anzahl
     * @param minimum Mindestseltenheit; bei {@link Rarity#LEGENDARY} ist nur das erste legendär
     * @return höchstens {@code count} verschiedene Upgrades
     */
    List<Item> rollItems(int count, Rarity minimum) {
        return roller.rollItems(count, minimum);
    }

    /**
     * Nimmt ein Angebot an: prüft Auslage und Preis, wendet die Belohnung an, bucht ab und meldet
     * den Kauf. Im Laden bleiben Medkit und Heilung liegen, eine Waffenstufe rückt nach; sonst
     * schliesst die Auslage.
     *
     * @param offer Angebot aus {@link #offers}
     * @return {@code true}, wenn angenommen und abgerechnet
     */
    boolean take(Offer offer) {
        if (run.view().phase() != GameRun.Phase.ROOM_CLEARED
                || !available && !shop()
                || !offers.contains(offer)) return false;
        var player = run.player;
        if (!offer.affordableFor(player) || !offer.reward().grant(run, player)) return false;
        player.supplies.salvage -= offer.price();
        if (offer.price() > 0)
            run.emit(
                    new GameEvent(
                            GameEvent.Type.PURCHASE,
                            player.x,
                            player.y,
                            offer.price(),
                            offer.title()));
        if (shop()) {
            var remaining = new ArrayList<>(offers);
            if (offer.type() != Offer.Type.REPAIR_KIT && offer.type() != Offer.Type.HEAL)
                remaining.remove(offer);
            if (offer.type() == Offer.Type.WEAPON_UPGRADE)
                generator.upgradeOffer().ifPresent(remaining::add);
            offers = List.copyOf(remaining);
        } else {
            available = false;
            offers = List.of();
        }
        return true;
    }

    /**
     * Verbucht ein Angebot ohne Preis und ohne Raumbedingung, etwa beim Level-Up; die Vorbedingung
     * der Belohnung gilt weiterhin.
     *
     * @param offer Angebot
     * @return {@code true}, wenn es angewendet wurde
     */
    boolean grant(Offer offer) {
        return offer.reward().grant(run, run.player);
    }

    /** Ob der Raum Schwarzmarkt oder Werkstatt ist, deren Auslage nach einem Kauf offen bleibt. */
    private boolean shop() {
        return run.view().room().kind().shop();
    }

    /**
     * Nimmt einen Schreinhandel an: prüft nur das Opfer, zieht es ab, gewährt den Gewinn und meldet
     * genau einmal Fluch oder Upgrade.
     *
     * @param deal Handel aus {@link #deals}
     * @return {@code true}, wenn verbucht
     */
    boolean accept(ShrineDeal deal) {
        if (run.view().phase() != GameRun.Phase.ROOM_CLEARED
                || run.view().room().kind() != RoomPlan.Kind.SHRINE
                || dealTaken
                || !deals.contains(deal)) return false;
        var player = run.player;
        var sacrifice = deal.sacrifice();
        if (sacrifice.refusedBy(player)) return false;
        sacrifice.payBy(player);
        deal.gain().applyAsPart(run, player);
        dealTaken = true;
        available = false;
        boolean curse = deal.cursedUpgrade() != null;
        run.emit(
                new GameEvent(
                        curse ? GameEvent.Type.CURSE : GameEvent.Type.UPGRADE,
                        player.x,
                        player.y,
                        0,
                        deal.title()));
        return true;
    }

    /**
     * Kostenlose Werkstattreparatur, einmal pro Werkstatt: heilt und füllt die Energie.
     *
     * @return {@code true}, wenn repariert
     */
    boolean repair() {
        if (run.view().room().kind() != RoomPlan.Kind.WORKSHOP
                || run.view().phase() != GameRun.Phase.ROOM_CLEARED
                || repaired) return false;
        run.player.heal(WORKSHOP_REPAIR_HEALTH);
        run.player.supplies.energy = run.player.supplies.maxEnergy();
        repaired = true;
        run.emit(GameEvent.at(GameEvent.Type.HEAL, run.player.x, run.player.y));
        return true;
    }
}
