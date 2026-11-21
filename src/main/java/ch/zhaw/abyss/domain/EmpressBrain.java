package ch.zhaw.abyss.domain;

/**
 * Die Prismenkaiserin, Endgegnerin am Grund des Abgrunds ab dem zweiten Zyklus. Ein Kampf wie ein
 * Lichtgewitter: schwebende Prismenbolzen, die auf die Figur zuschnellen, Reihen von Lichtlanzen
 * mit Lücken, ein Lanzenregen, der Ewige Regenbogen, Lichtstürze quer durch den Saal und der
 * Sonnentanz, bei dem sich Strahlen um sie drehen. Jedes Muster hat eine erlernbare Lösung; bei
 * jedem Phasenwechsel entrückt sie kurz und lässt einen Sternenbruch los. Nach jedem Muster sinkt
 * sie erschöpft herab und ist verwundbar. Wer zu lange braucht, erlebt sie rasend.
 */
final class EmpressBrain extends BossBrain {
    static final int BOLTS = 0, LANCES = 1, SUN_DANCE = 2, DASH = 3, RAINBOW = 4, RAIN = 5;
    static final int BROOD = 6, STARBURST = 7, ASCEND = 8;

    /** Sekunden bis zur Raserei. */
    static final double FURY = 240;

    /** Schwebehöhe: mit einem Sprung oder von den Stegen aus erreichbar. */
    static final double HOVER = GameRun.FLOOR - 250;

    /** Erschöpft sinkt sie nach jedem Muster tief herab: das Fenster zum Zuschlagen. */
    static final double LOW = GameRun.FLOOR - 120;

    /** Rotation der Muster je Phase; sie ist in jedem Durchlauf dieselbe. */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {BOLTS, LANCES, DASH, RAINBOW, LANCES, SUN_DANCE},
                        {SUN_DANCE, BOLTS, RAIN, DASH, BROOD, RAINBOW, LANCES},
                        {STARBURST, DASH, SUN_DANCE, RAIN, BOLTS, DASH, RAINBOW, LANCES}
                    });

    /** Angriffsmuster der Prismenkaiserin, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new EmpressBolts(),
        new EmpressLanceRows(),
        new EmpressSunDance(),
        new EmpressDash(),
        new EmpressRainbow(),
        new EmpressLanceRain(),
        new EmpressBrood(),
        new EmpressStarburst(),
        new EmpressAscend()
    };

    @Override
    void idle(Enemy e, GameRun run, double dt) {
        Steering.flyTo(e, e.x, HOVER + Math.sin(run.elapsed() * 1.1) * 26, 160);
    }

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.face(e, run);
        double center = run.layout().width() / 2;
        double tx = center + Math.sin(run.elapsed() * .45) * 430;
        Steering.flyTo(e, tx, HOVER + Math.sin(run.elapsed() * 1.1) * 26, Steering.speed(e));
        if (!e.furious && e.animationTime > FURY) {
            e.furious = true;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.centerY(), 0, "FURY"));
        }
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return true;
    }

    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    @Override
    void selectPattern(Enemy e, GameRun run) {
        if (e.step < e.phase) {
            // Phasenwechsel: sie entrückt und bereitet den Sternenbruch vor.
            e.step = e.phase;
            e.pattern = ASCEND;
            e.veiled = true;
            return;
        }
        e.pattern = ROTATION.patternAt(e.phase, e.attacks, run.cycle());
        e.aux = (e.attacks / ROTATION.lengthAt(e.phase, run.cycle())) % 2 == 0 ? 1 : -1;
    }

    static double power(Enemy e, GameRun run) {
        return run.enemyDamage() * (e.furious ? 1.5 : 1);
    }

    @Override
    void beforeBegin(Enemy e, GameRun run) {
        e.clock = 0;
    }

    @Override
    double beforeStrike(Enemy e, GameRun run, double dt) {
        double before = e.clock;
        e.clock += dt;
        return before;
    }

    /**
     * Sternenbruch: ein Ring aus Prismageschossen mit einer Lücke in Richtung {@code gapAngle}. Mit
     * {@link Double#NaN} schliesst sich der Ring vollständig.
     */
    static void ring(Enemy e, GameRun run, int count, double speed, double gapAngle) {
        for (int k = 0; k < count; k++) {
            double angle = k * Math.PI * 2 / count + e.clock;
            if (!Double.isNaN(gapAngle)
                    && Math.abs(Math.atan2(Math.sin(angle - gapAngle), Math.cos(angle - gapAngle)))
                            < .32) continue;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            e.x,
                            e.centerY(),
                            Math.cos(angle) * speed,
                            Math.sin(angle) * speed,
                            9 * power(e, run),
                            9,
                            5);
            bolt.hue = k / (double) count;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, e.x, e.centerY()));
    }

    @Override
    void rest(Enemy e, GameRun run, double dt) {
        Steering.flyTo(e, e.x, LOW, 260);
    }

    @Override
    void beforeEnd(Enemy e, GameRun run) {
        e.veiled = false;
    }

    @Override
    double cooldownSeconds(Enemy e) {
        return e.furious ? .1 : .3;
    }
}
