package ch.zhaw.abyss.domain;

/**
 * Klingenwelle: Druckklingen, die ein Schlag oder der Aufschlag eines Stampfers losschickt.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link MeleeStrike}, {@link
 * SlamStrike}.
 */
final class BladeWaves {
    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; die Figur wird bei jedem Wurf neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    BladeWaves(GameRun run) {
        this.run = run;
    }

    /**
     * Druckklingen der Klingenwelle: mit dem Mehrfachlader fächern mehrere Klingen auf.
     *
     * @param swing aktueller Schlag
     * @param direction Flugrichtung
     */
    void fire(Swing swing, int direction) {
        var p = run.player;
        int stacks = p.stacks(Item.BLADE_WAVE);
        boolean tempest = p.stacks(Item.TEMPEST) > 0;
        // Klingenorkan: ein breiter Fächer aus durchschlagenden Klingen.
        int count = 1 + p.stats.extraProjectiles() + (tempest ? 4 : 0);
        double area = p.stats.area();
        for (int i = 0; i < count; i++) {
            double spread = (i - (count - 1) / 2.0) * (tempest ? .2 : .14);
            var blade =
                    run.shoot(
                            Projectile.Kind.BLADE,
                            true,
                            p.x + direction * 50,
                            p.y - 62,
                            direction * Math.cos(spread) * 980,
                            Math.sin(spread) * 980,
                            swing.damage() * (.4 + .1 * (stacks - 1)),
                            26 * area,
                            .5 + .06 * stacks);
            blade.pierce = tempest ? Integer.MAX_VALUE : 2 + stacks;
            blade.knockback = swing.knockback() * .4;
        }
    }
}
