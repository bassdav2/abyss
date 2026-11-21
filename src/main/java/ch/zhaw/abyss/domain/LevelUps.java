package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Verbucht Überladung, führt die Auswahl des nächsten offenen Levelaufstiegs und löst sie ein.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link LevelOfferRoller}.
 */
final class LevelUps {
    /** Überladung, die schon die erste Stufe kostet. */
    private static final int XP_BASE = 5;

    /** Überladung, um die jede Stufe linear teurer wird. */
    private static final int XP_PER_LEVEL = 3;

    /** Beiwert des überlinearen Anteils der Stufenkosten. */
    private static final double XP_CURVE_FACTOR = .9;

    /** Exponent des überlinearen Anteils der Stufenkosten. */
    private static final double XP_CURVE_EXPONENT = 1.5;

    /** Höchste Überladungsstufe; darüber wird Überladung nur noch angesammelt. */
    private static final int MAX_LEVEL = 999;

    /** Höhe über den Füssen der Figur in Welteinheiten, auf der der Levelaufstieg gemeldet wird. */
    private static final int LEVEL_UP_EVENT_HEIGHT = 80;

    /** Sekunden Unverwundbarkeit, die der Figur nach einer Auswahl mindestens bleiben. */
    private static final int CHOICE_INVULNERABLE_SECONDS = 1;

    private final GameRun run;
    private final LevelOfferRoller offerRoller;
    private List<Offer> offers = List.of();

    LevelUps(GameRun run) {
        this.run = run;
        offerRoller = new LevelOfferRoller(run);
    }

    /**
     * @param level aktuelle Überladungsstufe
     * @return benötigte Überladung bis zur nächsten Stufe
     */
    static double xpToNext(int level) {
        return XP_BASE
                + XP_PER_LEVEL * level
                + XP_CURVE_FACTOR * Math.pow(level, XP_CURVE_EXPONENT);
    }

    /**
     * Verbucht Überladung aus Energiesplittern und löst Levelaufstiege aus.
     *
     * @param amount Rohwert der Splitter
     */
    void gainXp(double amount) {
        var player = run.player;
        player.xp += amount * player.stats.xpGain();
        boolean leveled = false;
        while (player.xp >= xpToNext(player.level) && player.level < MAX_LEVEL) {
            player.xp -= xpToNext(player.level);
            player.level++;
            player.pendingLevelUps++;
            leveled = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.LEVEL_UP,
                            player.x,
                            player.y - LEVEL_UP_EVENT_HEIGHT,
                            player.level,
                            ""));
        }
        if (leveled && offers.isEmpty()) offers = offerRoller.roll();
    }

    void rollOffers() {
        offers = offerRoller.roll();
    }

    void restoreOffers() {
        var player = run.player;
        offers = player.pendingLevelUps > 0 ? offerRoller.roll() : List.of();
    }

    /**
     * @return Auswahl des nächsten offenen Levelaufstiegs, leer ohne offene Aufstiege
     */
    List<Offer> offers() {
        return offers;
    }

    /**
     * Wählt die Belohnung eines Levelaufstiegs. Die Figur ist danach kurz unverwundbar, weil die
     * Auswahl mitten im Kampf erscheinen kann.
     *
     * @param offer eine der {@link #offers()}
     * @return {@code true}, wenn die Belohnung verbucht wurde
     */
    boolean choose(Offer offer) {
        var player = run.player;
        if (player.pendingLevelUps <= 0 || !offers.contains(offer)) return false;
        if (!run.rewards.grant(offer) && offer.type() != Offer.Type.HEAL) return false;
        player.pendingLevelUps--;
        player.invulnerableTime = Math.max(player.invulnerableTime, CHOICE_INVULNERABLE_SECONDS);
        offers = player.pendingLevelUps > 0 ? offerRoller.roll() : List.of();
        run.announceResonances();
        return true;
    }
}
