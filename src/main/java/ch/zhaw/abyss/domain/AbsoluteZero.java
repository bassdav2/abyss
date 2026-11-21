package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Nullpunkt: löst im Takt eine einfrierende Explosion um die Figur aus.
 *
 * <p>Der Takt ist ein Feld von {@link Player}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link Combat}.
 */
final class AbsoluteZero {
    private final GameRun run;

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
        if (p.stacks(Item.ABSOLUTE_ZERO) > 0) {
            p.frostTime -= dt;
            if (p.frostTime <= 0) {
                p.frostTime = 3;
                double radius = 420 * p.stats.area();
                run.combat.explode(
                        p.x,
                        p.centerY(),
                        radius,
                        40,
                        false,
                        true,
                        Status.FREEZE,
                        Combat.Source.ABILITY);
            }
        }
    }
}
