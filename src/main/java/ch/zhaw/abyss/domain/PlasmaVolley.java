package ch.zhaw.abyss.domain;

/**
 * Salve der Plasmawaffe: Plasmakugeln, die beim Aufprall explodieren.
 *
 * <p>Nicht zuständig für Abschusspunkt und Zielhilfe ({@link HarpoonVolley}).
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link HarpoonVolley}.
 */
final class PlasmaVolley {
    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; die Figur wird bei jedem Schuss neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    PlasmaVolley(GameRun run) {
        this.run = run;
    }

    /** Plasmakugeln: explodieren beim Aufprall, die dritte Ladung besonders gross. */
    void fire(Swing swing, double originX, double originY, double aim, int count) {
        var p = run.player;
        boolean heavy = p.swingIndex == 2;
        for (int i = 0; i < count; i++) {
            double angle = aim + (i - (count - 1) / 2.0) * .12;
            var plasma =
                    run.shoot(
                            Projectile.Kind.PLASMA,
                            true,
                            originX,
                            originY,
                            p.facing * Math.cos(angle) * 880,
                            Math.sin(angle) * 880,
                            swing.damage(),
                            heavy ? 18 : 12,
                            1.2);
            plasma.explosionRadius = (heavy ? 150 : 85) * p.stats.area();
            plasma.homing = p.stacks(Item.HOMING) > 0;
        }
        p.lungeVelocity = p.facing * swing.lunge() * 11;
        run.emit(GameEvent.at(GameEvent.Type.SHOT, originX, originY));
    }
}
