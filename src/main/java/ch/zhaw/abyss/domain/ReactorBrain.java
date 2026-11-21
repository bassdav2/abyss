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

    /** Tempo des Pendelns um die Raummitte in Radiant je Sekunde ({@value}). */
    private static final double SWAY_RADIANS_PER_SECOND = .3;

    /** Weite des Pendelns beidseits der Raummitte in Welteinheiten ({@value}). */
    private static final int SWAY_AMPLITUDE = 260;

    /** Abstand zum Pendelziel in Welteinheiten, unter dem der Kern stehen bleibt ({@value}). */
    private static final int SWAY_TOLERANCE = 30;

    /** Drehrichtung der Kernspirale im Uhrzeigersinn, als Wert von {@code aux} ({@value}). */
    private static final int CLOCKWISE = 1;

    /** Drehrichtung der Kernspirale im Gegenuhrzeigersinn, als Wert von {@code aux} ({@value}). */
    private static final int COUNTERCLOCKWISE = -1;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, für alle Muster gleich ({@value}). */
    private static final double COOLDOWN_SECONDS = .35;

    /** Rotation der Muster je Phase; sie ist in jedem Durchlauf dieselbe. */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {FAN, WAVE, SPIRAL, FAN, WAVE},
                        {GRID, FAN, BEAM, SPIRAL, WAVE, BEAM},
                        {MELTDOWN, SPIRAL, BEAM, GRID, PULSE, FAN, BEAM}
                    });

    /** Angriffsmuster des Reaktorkerns, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new ReactorFan(),
        new ReactorWave(),
        new ReactorBeam(),
        new ReactorPulse(),
        new ReactorSpiral(),
        new ReactorGrid(),
        new ReactorMeltdown()
    };

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double target =
                run.layout().width() / 2
                        + Math.sin(run.elapsed() * SWAY_RADIANS_PER_SECOND) * SWAY_AMPLITUDE;
        if (Math.abs(target - enemy.x) > SWAY_TOLERANCE)
            enemy.vx = Math.signum(target - enemy.x) * Steering.speed(enemy);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return true;
    }

    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    @Override
    void selectPattern(Enemy enemy, GameRun run) {
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.cycle());
    }

    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
        enemy.aux = run.rng.nextBoolean() ? CLOCKWISE : COUNTERCLOCKWISE;
    }

    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        return enemy.clock;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }

    /**
     * Leitet weiter an {@link ReactorMeltdown#cool(GameRun)}.
     *
     * @param run Tauchgang
     * @return {@code true}, wenn eine Kernschmelze gestoppt wurde
     */
    static boolean vent(GameRun run) {
        return ReactorMeltdown.cool(run);
    }
}
