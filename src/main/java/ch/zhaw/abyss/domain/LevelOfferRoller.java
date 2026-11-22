package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Würfelt die Angebote eines Level-Ups: Upgrades, dazu Grenzbrecher, Werkstattstufe und
 * Ersatzangebote für einen ausgereizten Build.
 *
 * <p>Nicht zuständig für das Führen und Einlösen der Angebote ({@link LevelUps}) und für die Beute
 * eines Raums ({@link Rewards}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Rewards}, {@link
 * Offer}.
 */
final class LevelOfferRoller {
    /** Angebote je Level-Up ohne Zuschläge aus Talenten und Upgrades ({@value}). */
    private static final int BASE_OFFER_COUNT = 3;

    /** Abstand der Level, deren Angebote mindestens selten sind ({@value}). */
    private static final int RARE_LEVEL_INTERVAL = 5;

    /** Preis der Angebote eines Level-Ups: keiner. */
    private static final int NO_PRICE = 0;

    /** Angebote, die mindestens gezogen sein müssen, damit der Grenzbrecher das letzte ersetzt. */
    private static final int LIMIT_BREAK_MIN_OFFER_COUNT = 2;

    /** Obergrenze des Zufallszugs für die Werkstattstufe; sie erscheint nur beim Wurf 0. */
    private static final int WEAPON_UPGRADE_ROLL_BOUND = 4;

    /**
     * Angebotszahl, unter der ein ausgereizter Build Ersatzangebote bekommt (Grenzbrecher,
     * Überladungskern).
     */
    private static final int FILL_UP_BELOW_COUNT = 3;

    /** Tauchgang, dessen Figur, Belohnungsregeln und Zufallsstrom das Würfeln nutzt. */
    private final GameRun run;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    LevelOfferRoller(GameRun run) {
        this.run = run;
    }

    /**
     * Würfelt die Angebote für das nächste offene Level-Up der Figur.
     *
     * <p>Die Anzahl ist {@value #BASE_OFFER_COUNT} plus die Zuschläge aus Talenten und Kompass; für
     * jedes {@value #RARE_LEVEL_INTERVAL}. Level sind die Upgrades mindestens selten. Zieht Zufall
     * aus dem Strom des Raums in fester Folge: Evolution, Upgrades, Grenzbrecher, Werkstattstufe.
     *
     * @return unveränderliche Liste mit mindestens einem Angebot, alle ohne Preis
     */
    List<Offer> roll() {
        var player = run.player;
        int count =
                BASE_OFFER_COUNT + player.build.meta.choices() + player.build.stacks(Item.COMPASS);
        var minimum =
                (player.level - player.pendingLevelUps + 1) % RARE_LEVEL_INTERVAL == 0
                        ? Rarity.RARE
                        : Rarity.COMMON;
        var offers = new ArrayList<Offer>();
        addItems(offers, count, minimum);
        swapInLimitBreak(offers);
        addWeaponUpgrade(offers, count);
        fillUp(offers, count);
        return List.copyOf(offers);
    }

    /**
     * Legt eine mögliche Evolution obenauf und füllt mit gewürfelten Upgrades bis zur Anzahl auf.
     * Zieht Zufall für die Wahl der Evolution und je Upgrade.
     *
     * @param offers Angebote im Aufbau; noch leer
     * @param count gewünschte Anzahl der Angebote
     * @param minimum Mindestseltenheit der Upgrades
     */
    private void addItems(ArrayList<Offer> offers, int count, Rarity minimum) {
        // Eine mögliche Evolution liegt immer obenauf.
        var evolution = run.rewards.evolution();
        if (evolution != null) offers.add(Offer.item(evolution, NO_PRICE));
        for (var item : run.rewards.rollItems(count - offers.size(), minimum))
            offers.add(Offer.item(item, NO_PRICE));
    }

    /**
     * Ersetzt das letzte Angebot durch den Grenzbrecher, wenn er fällig ist und mindestens {@value
     * #LIMIT_BREAK_MIN_OFFER_COUNT} Angebote gezogen sind. Die Prüfung der Fälligkeit kann einen
     * Zufallszug verbrauchen und läuft auch bei weniger Angeboten.
     *
     * @param offers Angebote im Aufbau
     */
    private void swapInLimitBreak(ArrayList<Offer> offers) {
        if (run.rewards.limitBreakDue() && offers.size() >= LIMIT_BREAK_MIN_OFFER_COUNT) {
            offers.removeLast();
            offers.add(Offer.item(Item.LIMIT_BREAK, NO_PRICE));
        }
    }

    /**
     * Mischt mit der Chance 1 zu {@value #WEAPON_UPGRADE_ROLL_BOUND} die Werkstattstufe bei; ist
     * die Anzahl schon erreicht, ersetzt sie das letzte Angebot.
     *
     * @param offers Angebote im Aufbau
     * @param count gewünschte Anzahl der Angebote
     */
    private void addWeaponUpgrade(ArrayList<Offer> offers, int count) {
        var player = run.player;
        // Bitgenau (V1): Der Zug folgt nur, wenn die Waffe noch nicht auf der höchsten Stufe ist.
        if (player.build.weaponLevel < Weapon.MAX_LEVEL
                && run.rng.nextInt(WEAPON_UPGRADE_ROLL_BOUND) == 0) {
            if (offers.size() >= count) offers.removeLast();
            offers.add(Offer.service(Offer.Type.WEAPON_UPGRADE, NO_PRICE));
        }
    }

    /**
     * Ergänzt Ersatzangebote ohne Zufall, in fester Folge: Grenzbrecher (wenn noch keiner dabei und
     * seine Grenze nicht erreicht ist), dann Überladungskern, je nur unter {@value
     * #FILL_UP_BELOW_COUNT} Angeboten; bleibt die Liste leer, eine Heilung.
     *
     * @param offers Angebote im Aufbau
     * @param count gewünschte Anzahl der Angebote
     */
    private void fillUp(ArrayList<Offer> offers, int count) {
        var player = run.player;
        // Ist der Build ausgereizt, bleiben Grenzbrecher und der unbegrenzte Überladungskern.
        if (offers.size() < Math.min(FILL_UP_BELOW_COUNT, count)
                && offers.stream().noneMatch(offer -> offer.item() == Item.LIMIT_BREAK)
                && player.build.stacks(Item.LIMIT_BREAK) < Item.LIMIT_BREAK.maxStacks())
            offers.add(Offer.item(Item.LIMIT_BREAK, NO_PRICE));
        if (offers.size() < Math.min(FILL_UP_BELOW_COUNT, count))
            offers.add(Offer.item(Item.OVERCHARGE, NO_PRICE));
        if (offers.isEmpty()) offers.add(Offer.service(Offer.Type.HEAL, NO_PRICE));
    }
}
