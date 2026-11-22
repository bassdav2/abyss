package ch.zhaw.abyss.domain;

/**
 * Klingenwelle: Druckklingen, die ein Schlag oder der Aufschlag eines Stampfers losschickt.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link MeleeStrike}, {@link
 * SlamStrike}.
 */
final class BladeWaves {
    /** Zusätzliche Klingen mit dem Klingenorkan ({@value}). */
    private static final int TEMPEST_EXTRA_BLADE_COUNT = 4;

    /** Winkel zwischen benachbarten Klingen mit dem Klingenorkan in Radiant ({@value}). */
    private static final double TEMPEST_FAN_STEP_RADIANS = .2;

    /** Winkel zwischen benachbarten Klingen in Radiant ({@value}). */
    private static final double FAN_STEP_RADIANS = .14;

    /** Abstand des Abwurfpunkts vor der Figur in Welteinheiten ({@value}). */
    private static final int LAUNCH_OFFSET_X = 50;

    /** Höhe des Abwurfpunkts über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int LAUNCH_HEIGHT = 62;

    /** Tempo einer Klinge in Einheiten pro Sekunde ({@value}). */
    private static final int BLADE_SPEED = 980;

    /** Anteil am Schlagschaden auf der ersten Upgrade-Stufe ({@value}). */
    private static final double DAMAGE_BASE_SHARE = .4;

    /** Zusätzlicher Anteil am Schlagschaden je weitere Upgrade-Stufe ({@value}). */
    private static final double DAMAGE_PER_STACK_SHARE = .1;

    /** Trefferradius einer Klinge vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int BLADE_RADIUS = 26;

    /** Grundlebensdauer einer Klinge in Sekunden ({@value}). */
    private static final double LIFE_BASE_SECONDS = .5;

    /** Zusätzliche Lebensdauer je Upgrade-Stufe in Sekunden ({@value}). */
    private static final double LIFE_PER_STACK_SECONDS = .06;

    /** Durchschlag einer Klinge ohne Upgrade-Stufen ({@value}). */
    private static final int PIERCE_BASE_COUNT = 2;

    /** Anteil am Rückstoss des Schlags ({@value}). */
    private static final double KNOCKBACK_SHARE = .4;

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
        int stacks = p.build.stacks(Item.BLADE_WAVE);
        boolean tempest = p.build.stacks(Item.TEMPEST) > 0;
        // Klingenorkan: ein breiter Fächer aus durchschlagenden Klingen.
        int count =
                1 + p.build.stats.extraProjectiles() + (tempest ? TEMPEST_EXTRA_BLADE_COUNT : 0);
        double area = p.build.stats.area();
        for (int i = 0; i < count; i++) {
            double spread =
                    (i - (count - 1) / 2.0)
                            * (tempest ? TEMPEST_FAN_STEP_RADIANS : FAN_STEP_RADIANS);
            var blade =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.BLADE,
                            true,
                            p.x + direction * LAUNCH_OFFSET_X,
                            p.y - LAUNCH_HEIGHT,
                            direction * Math.cos(spread) * BLADE_SPEED,
                            Math.sin(spread) * BLADE_SPEED,
                            swing.damage()
                                    * (DAMAGE_BASE_SHARE + DAMAGE_PER_STACK_SHARE * (stacks - 1)),
                            BLADE_RADIUS * area,
                            LIFE_BASE_SECONDS + LIFE_PER_STACK_SECONDS * stacks);
            blade.pierce = tempest ? Integer.MAX_VALUE : PIERCE_BASE_COUNT + stacks;
            blade.knockback = swing.knockback() * KNOCKBACK_SHARE;
        }
    }
}
