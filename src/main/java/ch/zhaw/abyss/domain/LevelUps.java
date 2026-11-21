package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Verbucht Überladung, führt die Auswahl des nächsten offenen Levelaufstiegs und löst sie ein.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link LevelOfferRoller}.
 */
final class LevelUps {
    private final GameRun run;
    private final LevelOfferRoller offerRoller;
    private List<Offer> levelOffers = List.of();

    LevelUps(GameRun run) {
        this.run = run;
        offerRoller = new LevelOfferRoller(run);
    }

    /**
     * @param level aktuelle Überladungsstufe
     * @return benötigte Überladung bis zur nächsten Stufe
     */
    static double xpToNext(int level) {
        return 5 + 3 * level + .9 * Math.pow(level, 1.5);
    }

    /**
     * Verbucht Überladung aus Energiesplittern und löst Levelaufstiege aus.
     *
     * @param amount Rohwert der Splitter
     */
    void gainXp(double amount) {
        var p = run.player;
        p.xp += amount * p.stats.xpGain();
        boolean leveled = false;
        while (p.xp >= xpToNext(p.level) && p.level < 999) {
            p.xp -= xpToNext(p.level);
            p.level++;
            p.pendingLevelUps++;
            leveled = true;
            run.emit(new GameEvent(GameEvent.Type.LEVEL_UP, p.x, p.y - 80, p.level, ""));
        }
        if (leveled && levelOffers.isEmpty()) levelOffers = offerRoller.roll();
    }

    void rollOffers() {
        levelOffers = offerRoller.roll();
    }

    void restoreOffers() {
        var p = run.player;
        levelOffers = p.pendingLevelUps > 0 ? offerRoller.roll() : List.of();
    }

    /**
     * @return Auswahl des nächsten offenen Levelaufstiegs, leer ohne offene Aufstiege
     */
    List<Offer> offers() {
        return levelOffers;
    }

    /**
     * Wählt die Belohnung eines Levelaufstiegs. Die Figur ist danach kurz unverwundbar, weil die
     * Auswahl mitten im Kampf erscheinen kann.
     *
     * @param offer eine der {@link #offers()}
     * @return {@code true}, wenn die Belohnung verbucht wurde
     */
    boolean choose(Offer offer) {
        var p = run.player;
        if (p.pendingLevelUps <= 0 || !levelOffers.contains(offer)) return false;
        if (!run.rewards.grant(offer) && offer.type() != Offer.Type.HEAL) return false;
        p.pendingLevelUps--;
        p.invulnerableTime = Math.max(p.invulnerableTime, 1);
        levelOffers = p.pendingLevelUps > 0 ? offerRoller.roll() : List.of();
        run.announceResonances();
        return true;
    }
}
