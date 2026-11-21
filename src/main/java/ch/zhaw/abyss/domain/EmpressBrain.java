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

    private static final int[][] CYCLES = {
        {BOLTS, LANCES, DASH, RAINBOW, LANCES, SUN_DANCE},
        {SUN_DANCE, BOLTS, RAIN, DASH, BROOD, RAINBOW, LANCES},
        {STARBURST, DASH, SUN_DANCE, RAIN, BOLTS, DASH, RAINBOW, LANCES}
    };

    /** Übergang: steht für jedes Muster, das noch keine eigene Klasse hat. */
    private static final BossAttack LEGACY = new EmpressLegacyAttack();

    /** Angriffsmuster der Prismenkaiserin, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new EmpressBolts(),
        new EmpressLanceRows(),
        new EmpressSunDance(),
        LEGACY, // DASH
        LEGACY, // RAINBOW
        LEGACY, // RAIN
        LEGACY, // BROOD
        LEGACY, // STARBURST
        LEGACY // ASCEND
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
        var cycle = CYCLES[e.phase];
        e.pattern = cycle[e.attacks % cycle.length];
        e.aux = (e.attacks / cycle.length) % 2 == 0 ? 1 : -1;
    }

    /** Übergang: Wirkung der Wahl für Muster ohne eigene Klasse. */
    static void legacyChosen(Enemy e, GameRun run) {
        switch (e.pattern) {
            case RAIN -> lanceRain(e, run);
            case DASH -> {
                double width = run.layout().width();
                e.homeX = run.player.x < width / 2 ? width - 110 : 110;
                e.targetY =
                        GameRun.clamp(
                                run.player.centerY(), GameRun.FLOOR - 430, GameRun.FLOOR - 60);
            }
            default -> {}
        }
    }

    static double power(Enemy e, GameRun run) {
        return run.enemyDamage() * (e.furious ? 1.5 : 1);
    }

    /**
     * Lanzenregen: drei Salven senkrechter Lanzen um die Figur, jede um eine halbe Lücke versetzt.
     * Wer nach jeder Salve einen halben Schritt zur Seite macht, steht in der nächsten Lücke.
     */
    private static void lanceRain(Enemy e, GameRun run) {
        double width = run.layout().width();
        double center = run.player.x;
        for (int volley = 0; volley < 3; volley++)
            for (int k = -4; k <= 4; k++) {
                double x = center + k * 150 + (volley % 2) * 75;
                if (x < 40 || x > width - 40) continue;
                run.lance(
                        new Lance(
                                x,
                                -30,
                                Math.PI / 2,
                                1750,
                                13 * power(e, run),
                                .85 + volley * .6,
                                Lance.Style.PRISM,
                                (x / width + volley * .3) % 1));
            }
    }

    /** Übergang: Ausholzeit für Muster ohne eigene Klasse. */
    static double legacyWindupTime(Enemy e) {
        return switch (e.pattern) {
            case DASH -> .9;
            case RAINBOW -> .7;
            case RAIN -> .4;
            case BROOD -> .8;
            case STARBURST -> .9;
            default -> 2.2;
        };
    }

    /** Übergang: Vorwarnung für Muster ohne eigene Klasse. */
    static Telegraph legacyTelegraph(Enemy e, GameRun run) {
        return switch (e.pattern) {
            case DASH ->
                    new Telegraph(
                            Telegraph.Shape.AIM,
                            e.homeX,
                            e.targetY,
                            run.layout().width() - e.homeX,
                            e.targetY);
            case STARBURST, ASCEND ->
                    new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), 180, 0);
            default -> null;
        };
    }

    /** Übergang: Ausholen für Muster ohne eigene Klasse. */
    static void legacyWindup(BossBrain brain, Enemy e, GameRun run, double dt) {
        double center = run.layout().width() / 2;
        switch (e.pattern) {
            case DASH -> Steering.flyTo(e, e.homeX, e.targetY + e.height / 2, 1500);
            case ASCEND -> Steering.flyTo(e, center, GameRun.FLOOR - 420 + e.height / 2, 700);
            default -> brain.idle(e, run, dt);
        }
    }

    /** Übergang: Angriffsdauer für Muster ohne eigene Klasse. */
    static double legacyStrikeTime(Enemy e) {
        return switch (e.pattern) {
            case DASH -> 1.4;
            case RAINBOW -> e.phase >= 1 ? 3.4 : 2.8;
            case STARBURST -> 1.6;
            case ASCEND -> 1.2;
            default -> .3;
        };
    }

    @Override
    void beforeBegin(Enemy e, GameRun run) {
        e.clock = 0;
    }

    /** Übergang: Angriffsbeginn für Muster ohne eigene Klasse. */
    static void legacyStrikeStart(Enemy e, GameRun run) {
        switch (e.pattern) {
            case DASH -> {
                e.facing = e.homeX < run.layout().width() / 2 ? 1 : -1;
                e.vy = 0;
            }
            case BROOD -> {
                if (minions(e, run) < 4)
                    for (int i = 0; i < 3; i++)
                        run.summon(
                                EnemyKind.PRISM,
                                e.x + (i - 1) * 220,
                                GameRun.FLOOR - 260 - (i % 2) * 80,
                                e);
            }
            case ASCEND -> {
                e.veiled = false;
                ring(e, run, 32, 300, Double.NaN);
                run.emit(new GameEvent(GameEvent.Type.PULSE, e.x, e.centerY(), -500, ""));
            }
            default -> {}
        }
    }

    @Override
    double beforeStrike(Enemy e, GameRun run, double dt) {
        double before = e.clock;
        e.clock += dt;
        return before;
    }

    /** Übergang: Angriffsschritt für Muster ohne eigene Klasse. */
    static void legacyStrike(BossBrain brain, Enemy e, GameRun run, double dt, double before) {
        switch (e.pattern) {
            case DASH -> {
                e.vx = e.facing * 1700;
                e.vy = (e.targetY + e.height / 2 - e.y) * 4;
                Strikes.contact(e, run, 22 * (e.furious ? 2 : 1));
                if (Math.floor(before / .06) != Math.floor(e.clock / .06)) trail(e, run);
                if (Steering.atWall(e, run) && e.clock > .2) e.stateTime = 0;
            }
            case RAINBOW -> rainbow(e, run, before);
            case STARBURST -> {
                for (int k = 0; k < 3; k++)
                    if (before <= k * .5 && e.clock > k * .5)
                        ring(
                                e,
                                run,
                                22,
                                230 + k * 30,
                                Math.atan2(run.player.centerY() - e.centerY(), run.player.x - e.x));
            }
            default -> brain.idle(e, run, dt);
        }
    }

    /** Lichtsturz: hinter der Kaiserin bleibt eine Spur langsam fallender Funken. */
    private static void trail(Enemy e, GameRun run) {
        var spark =
                run.shoot(
                        Projectile.Kind.PRISM,
                        false,
                        e.x,
                        e.centerY(),
                        0,
                        60,
                        8 * power(e, run),
                        8,
                        3.2);
        spark.gravity = 160;
        spark.hue = (e.clock * 2) % 1;
    }

    /** Ewiger Regenbogen: drei bis vier Spiralarme aus Prismageschossen. */
    private static void rainbow(Enemy e, GameRun run, double before) {
        double interval = .075;
        if (Math.floor(before / interval) == Math.floor(e.clock / interval)) return;
        int arms = e.phase >= 2 ? 4 : 3;
        double turn = e.clock * 1.9 * e.aux;
        for (int k = 0; k < arms; k++) {
            double angle = turn + k * Math.PI * 2 / arms;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            e.x + Math.cos(angle) * 50,
                            e.centerY() + Math.sin(angle) * 40,
                            Math.cos(angle) * 250,
                            Math.sin(angle) * 250,
                            8 * power(e, run),
                            8,
                            5);
            bolt.hue = (angle / (Math.PI * 2) + 10) % 1;
        }
    }

    /**
     * Sternenbruch: ein Ring aus Prismageschossen mit einer Lücke in Richtung {@code gapAngle}. Mit
     * {@link Double#NaN} schliesst sich der Ring vollständig.
     */
    private static void ring(Enemy e, GameRun run, int count, double speed, double gapAngle) {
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

    /** Übergang: Angriffsende für Muster ohne eigene Klasse. */
    static void legacyStrikeEnd(Enemy e, GameRun run) {
        if (e.pattern == DASH) {
            e.vx = 0;
            e.vy = 0;
        }
    }

    /** Übergang: Erholungszeit für Muster ohne eigene Klasse. */
    static double legacyRecoverTime(Enemy e) {
        return switch (e.pattern) {
            case DASH -> 1.2;
            case RAINBOW -> 1.1;
            case RAIN -> 1.6;
            case ASCEND -> 1;
            default -> .9;
        };
    }

    @Override
    double cooldownSeconds(Enemy e) {
        return e.furious ? .1 : .3;
    }
}
