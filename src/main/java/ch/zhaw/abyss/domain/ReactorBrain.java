package ch.zhaw.abyss.domain;

/**
 * Der Reaktorkern, Wächter des Maschinendecks. Fächerfeuer, Bodenwellen und eine rotierende
 * Kernspirale; später Gitterstrahlen von der Decke, hohe und tiefe Strahlen und ein
 * Strahlungsimpuls. In der letzten Phase droht die Kernschmelze: Wer rechtzeitig den Notschalter
 * bedient, kühlt den Kern und legt ihn lange frei, wer ihn vorher verschwendet hat, muss im
 * richtigen Moment ausweichen. Ab dem zweiten Zyklus wird die Spirale zum Prismensturm.
 */
final class ReactorBrain extends BossBrain {
    static final int FAN = 0, WAVE = 1, BEAM = 2, PULSE = 3, SPIRAL = 4, GRID = 5, MELTDOWN = 6;
    static final double PULSE_RADIUS = 430;

    /** Dauer der Vorwarnung einer Kernschmelze. */
    static final double MELTDOWN_TIME = 4.2;

    private static final int[][] CYCLES = {
        {FAN, WAVE, SPIRAL, FAN, WAVE},
        {GRID, FAN, BEAM, SPIRAL, WAVE, BEAM},
        {MELTDOWN, SPIRAL, BEAM, GRID, PULSE, FAN, BEAM}
    };

    /** Übergang: steht für jedes Muster, das noch keine eigene Klasse hat. */
    private static final BossAttack LEGACY = new ReactorLegacyAttack();

    /** Angriffsmuster des Reaktorkerns, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new ReactorFan(),
        new ReactorWave(),
        new ReactorBeam(),
        new ReactorPulse(),
        new ReactorSpiral(),
        new ReactorGrid(),
        LEGACY // MELTDOWN
    };

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.face(e, run);
        double target = run.layout().width() / 2 + Math.sin(run.elapsed() * .3) * 260;
        if (Math.abs(target - e.x) > 30) e.vx = Math.signum(target - e.x) * Steering.speed(e);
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
        var cycle = CYCLES[e.phase];
        e.pattern = cycle[e.attacks % cycle.length];
    }

    /** Übergang: Ausholzeit für Muster ohne eigene Klasse. */
    static double legacyWindupTime(Enemy e) {
        return switch (e.pattern) {
            case MELTDOWN -> MELTDOWN_TIME;
            default -> 1.2;
        };
    }

    /** Übergang: Vorwarnung für Muster ohne eigene Klasse. */
    static Telegraph legacyTelegraph(Enemy e, GameRun run) {
        return switch (e.pattern) {
            case MELTDOWN ->
                    new Telegraph(
                            Telegraph.Shape.CIRCLE, e.x, e.centerY(), run.layout().width(), 0);
            default -> new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), PULSE_RADIUS, 0);
        };
    }

    /** Übergang: Ausholen für Muster ohne eigene Klasse. */
    static void legacyWindup(BossBrain brain, Enemy e, GameRun run, double dt) {
        brain.idle(e, run, dt);
        if (e.pattern == MELTDOWN && e.stateTime > MELTDOWN_TIME - dt * 1.5)
            run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.centerY(), 0, "MELTDOWN"));
    }

    /** Übergang: Angriffsdauer für Muster ohne eigene Klasse. */
    static double legacyStrikeTime(Enemy e) {
        return switch (e.pattern) {
            default -> .2;
        };
    }

    @Override
    void beforeBegin(Enemy e, GameRun run) {
        e.clock = 0;
        e.aux = run.rng.nextBoolean() ? 1 : -1;
    }

    /** Übergang: Angriffsbeginn für Muster ohne eigene Klasse. */
    static void legacyStrikeStart(Enemy e, GameRun run) {
        switch (e.pattern) {
            case MELTDOWN -> {
                run.emit(
                        new GameEvent(
                                GameEvent.Type.PULSE, e.x, e.centerY(), -run.layout().width(), ""));
                run.combat.hurtPlayer(42 * run.enemyDamage(), e.x, e, false);
                run.shockwaves(e.x, 16 * run.enemyDamage(), 520);
            }
            default -> {}
        }
    }

    @Override
    double beforeStrike(Enemy e, GameRun run, double dt) {
        return e.clock;
    }

    /**
     * Kühlt eine laufende Kernschmelze über den Notschalter: der Kern bricht ein und bleibt lange
     * ungepanzert.
     *
     * @param run Tauchgang
     * @return {@code true}, wenn eine Kernschmelze gestoppt wurde
     */
    static boolean vent(GameRun run) {
        for (var e : run.enemies)
            if (e.alive()
                    && e.kind == EnemyKind.REACTOR
                    && e.state == Enemy.State.WINDUP
                    && e.pattern == MELTDOWN) {
                e.state = Enemy.State.STUNNED;
                e.stateTime = 4.5;
                e.telegraph = null;
                e.attacks++;
                run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.centerY(), 0, "VENTED"));
                return true;
            }
        return false;
    }

    /** Übergang: Erholungszeit für Muster ohne eigene Klasse. */
    static double legacyRecoverTime(Enemy e) {
        return switch (e.pattern) {
            case MELTDOWN -> 2.4;
            default -> 1.3;
        };
    }

    @Override
    double cooldownSeconds(Enemy e) {
        return .35;
    }
}
