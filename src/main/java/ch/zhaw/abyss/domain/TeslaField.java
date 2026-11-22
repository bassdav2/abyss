package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Teslafeld: schlägt im Takt Blitze in die nächsten Gegner; mit dem Gewitterkern
 * fallen sie von der Decke und springen weiter.
 *
 * <p>Muster: Information Expert (Blitztakt; aus {@link Arsenal} gelöst), Mitspieler {@link Combat}.
 */
final class TeslaField {
    /** Abstand der Blitze mit dem Gewitterkern in Sekunden ({@value}). */
    private static final double THUNDER_INTERVAL_SECONDS = .4;

    /** Abstand der Blitze auf der ersten Upgrade-Stufe in Sekunden ({@value}). */
    private static final double INTERVAL_SECONDS = 1.2;

    /** Faktor auf den Abstand je weitere Upgrade-Stufe ({@value}). */
    private static final double INTERVAL_FACTOR_PER_STACK = .9;

    /** Reichweite vor Flächen- und Gewitterfaktor in Welteinheiten ({@value}). */
    private static final int RANGE = 340;

    /** Faktor auf die Reichweite mit dem Gewitterkern ({@value}). */
    private static final double THUNDER_RANGE_FACTOR = 1.5;

    /** Ziele je Takt mit dem Gewitterkern ({@value}). */
    private static final int THUNDER_TARGET_COUNT = 8;

    /** Grundschaden eines Blitzes ({@value}). */
    private static final int DAMAGE_BASE = 14;

    /** Zusatzschaden je Upgrade-Stufe ({@value}). */
    private static final int DAMAGE_PER_STACK = 3;

    /** Faktor auf den Schaden mit dem Gewitterkern ({@value}). */
    private static final double THUNDER_DAMAGE_FACTOR = 2.5;

    /** Anzahl der Einschlagsplätze über einem Gegner, ausgewählt über seine Kennung ({@value}). */
    private static final int STRIKE_SLOT_COUNT = 7;

    /** Platz direkt über dem Gegner ({@value}). */
    private static final int STRIKE_CENTER_SLOT = 3;

    /** Waagrechter Abstand der Einschlagsplätze in Welteinheiten ({@value}). */
    private static final int STRIKE_SLOT_SPACING = 12;

    /** Höhe der Decke, von der der Gewitterblitz fällt, in Welteinheiten ({@value}). */
    private static final int CEILING_Y = 30;

    /** Ursprung des Blitzes über der Figurmitte in Welteinheiten ({@value}). */
    private static final int BOLT_ORIGIN_HEIGHT = 20;

    /** Rückstoss eines Blitzes in Einheiten pro Sekunde ({@value}). */
    private static final int BOLT_KNOCKBACK = 40;

    /** Anteil des Blitzschadens, der mit dem Gewitterkern weiterspringt ({@value}). */
    private static final double THUNDER_CHAIN_DAMAGE_SHARE = .6;

    /** Sprungweite des weiterspringenden Blitzes in Welteinheiten ({@value}). */
    private static final int THUNDER_CHAIN_RANGE = 300;

    /** Sprünge des weiterspringenden Blitzes ({@value}). */
    private static final int THUNDER_CHAIN_JUMP_COUNT = 3;

    private final GameRun run;

    /** Sekunden bis zum nächsten Blitz; beginnt bei 0, der erste fällt also sofort. */
    private double teslaTime;

    /**
     * Merkt sich den Tauchgang; Figur und Raster werden bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    TeslaField(GameRun run) {
        this.run = run;
    }

    /**
     * Zählt den Takt herunter und schlägt bei Ablauf zu; läuft nur mit dem Upgrade.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var p = run.player;
        int tesla = p.build.stacks(Item.TESLA_FIELD);
        if (tesla > 0) {
            boolean thunder = p.build.stacks(Item.THUNDERHEAD) > 0;
            teslaTime -= dt;
            if (teslaTime <= 0) {
                teslaTime =
                        thunder
                                ? THUNDER_INTERVAL_SECONDS
                                : INTERVAL_SECONDS * Math.pow(INTERVAL_FACTOR_PER_STACK, tesla - 1);
                strike(p, tesla, thunder);
            }
        }
    }

    /**
     * Schlägt Blitze in die nächsten Gegner; mit dem Gewitterkern fallen sie von der Decke und
     * springen an überlebenden Gegnern weiter.
     *
     * @param p Figur
     * @param tesla Upgrade-Stufe des Teslafelds, mindestens 1
     * @param thunder {@code true} mit dem Gewitterkern
     */
    private void strike(Player p, int tesla, boolean thunder) {
        double range = RANGE * p.build.stats.area() * (thunder ? THUNDER_RANGE_FACTOR : 1);
        var targets =
                run.gridCache
                        .current()
                        .nearest(
                                p.x,
                                p.centerY(),
                                range,
                                thunder ? THUNDER_TARGET_COUNT : 1 + tesla);
        double damage =
                (DAMAGE_BASE + DAMAGE_PER_STACK * tesla) * (thunder ? THUNDER_DAMAGE_FACTOR : 1);
        for (var e : targets) {
            // Gewitterkern: der Blitz fällt von der Decke und springt weiter.
            double fromX =
                    thunder
                            ? e.x
                                    + (e.id % STRIKE_SLOT_COUNT - STRIKE_CENTER_SLOT)
                                            * STRIKE_SLOT_SPACING
                            : p.x;
            double fromY = thunder ? CEILING_Y : p.centerY() - BOLT_ORIGIN_HEIGHT;
            run.emit(GameEvent.link(GameEvent.Type.CHAIN, fromX, fromY, e.x, e.centerY()));
            run.combat.hitEnemy(e, damage, Combat.Source.CHAIN, BOLT_KNOCKBACK, p.x);
            if (thunder && e.alive())
                run.combat.chain(
                        e,
                        damage * THUNDER_CHAIN_DAMAGE_SHARE,
                        THUNDER_CHAIN_RANGE,
                        THUNDER_CHAIN_JUMP_COUNT);
        }
    }
}
