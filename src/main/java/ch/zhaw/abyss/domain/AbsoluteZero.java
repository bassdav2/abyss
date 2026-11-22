package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Nullpunkt: löst im Takt eine einfrierende Explosion um die Figur aus.
 *
 * <p>Muster: Information Expert (Takt der Frostexplosion; aus {@link Arsenal} gelöst), Mitspieler
 * {@link Combat}.
 */
final class AbsoluteZero {
    /** Abstand der Frostexplosionen in Sekunden ({@value}). */
    private static final int INTERVAL_SECONDS = 3;

    /** Radius der Frostexplosion vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int FROST_RADIUS = 420;

    /** Schaden der Frostexplosion ({@value}). */
    private static final int FROST_DAMAGE = 40;

    private final GameRun run;

    /** Sekunden bis zur nächsten Frostexplosion; beginnt bei 0, die erste fällt also sofort. */
    private double frostTime;

    /**
     * Merkt sich den Tauchgang; die Figur wird bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    AbsoluteZero(GameRun run) {
        this.run = run;
    }

    /**
     * Zählt den Takt herunter und löst bei Ablauf die Explosion aus; läuft nur mit dem Upgrade.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var p = run.player;
        if (p.build.stacks(Item.ABSOLUTE_ZERO) > 0) {
            frostTime -= dt;
            if (frostTime <= 0) {
                frostTime = INTERVAL_SECONDS;
                double radius = FROST_RADIUS * p.build.stats.area();
                run.combat.explode(
                        p.x,
                        p.centerY(),
                        radius,
                        FROST_DAMAGE,
                        false,
                        true,
                        Status.FREEZE,
                        Combat.Source.ABILITY);
            }
        }
    }
}
