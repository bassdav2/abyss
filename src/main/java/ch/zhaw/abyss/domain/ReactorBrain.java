package ch.zhaw.abyss.domain;

/**
 * Verhalten des Reaktorkerns, des Bosses des Maschinendecks: pendelt um die Raummitte, wählt das
 * nächste Angriffsmuster aus der Rotation und zieht vor jedem Angriff die Drehrichtung der
 * Kernspirale.
 *
 * <p>Die sieben Muster stehen je in einer eigenen Klasse: Fächerfeuer ({@link ReactorFan}),
 * Bodenwelle ({@link ReactorWave}) und Kernspirale ({@link ReactorSpiral}); ab der mittleren Phase
 * Gitterstrahl ({@link ReactorGrid}) und Strahl ({@link ReactorBeam}); in der letzten Phase
 * Strahlungsimpuls ({@link ReactorPulse}) und Kernschmelze ({@link ReactorMeltdown}), die der
 * Notschalter kühlt. Ab dem zweiten Durchlauf wird die Spirale zum Prismensturm.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link BossBrain},
 * {@link BossAttack}, {@link AttackRotation}.
 */
final class ReactorBrain extends BossBrain {
    /**
     * Mustercode des Fächerfeuers ({@value}). Die Zahlenwerte der Codes lesen auch Tests und QA.
     */
    static final int FAN = 0;

    /** Mustercode der Bodenwelle ({@value}). */
    static final int WAVE = 1;

    /** Mustercode des Strahls ({@value}). */
    static final int BEAM = 2;

    /** Mustercode des Strahlungsimpulses ({@value}). */
    static final int PULSE = 3;

    /** Mustercode der Kernspirale ({@value}). */
    static final int SPIRAL = 4;

    /** Mustercode des Gitterstrahls ({@value}). */
    static final int GRID = 5;

    /** Mustercode der Kernschmelze ({@value}). */
    static final int MELTDOWN = 6;

    /** Radius des Strahlungsimpulses in Welteinheiten ({@value}). */
    static final double PULSE_RADIUS = 430;

    /** Dauer der Vorwarnung einer Kernschmelze in Sekunden ({@value}). */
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

    /**
     * Pendelt um die Raummitte: Das Pendelziel wandert mit der Zeit des Tauchgangs, der Kern rückt
     * ihm nach, solange es weiter als die Toleranz entfernt ist.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double target =
                run.layout().width() / 2
                        + Math.sin(run.elapsed() * SWAY_RADIANS_PER_SECOND) * SWAY_AMPLITUDE;
        if (Math.abs(target - enemy.x) > SWAY_TOLERANCE)
            enemy.vx = Math.signum(target - enemy.x) * Steering.speed(enemy);
    }

    /** Holt aus, sobald die Abklingzeit abgelaufen ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return true;
    }

    /** Liefert die sieben Muster des Reaktorkerns, Index = Mustercode. */
    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    /** Wählt das Muster, das in der Rotation der laufenden Phase an der Reihe ist. */
    @Override
    void selectPattern(Enemy enemy, GameRun run) {
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.cycle());
    }

    /**
     * Setzt vor jedem Angriff die Uhr zurück und zieht die Drehrichtung der Kernspirale: genau ein
     * Zufallswert je Angriff, auch für Muster, die sich nicht drehen.
     */
    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
        enemy.aux = run.rng.nextBoolean() ? CLOCKWISE : COUNTERCLOCKWISE;
    }

    /**
     * Lässt die Uhr stehen: Nur die Kernspirale schreibt sie fort, und zwar selbst.
     *
     * @return aktueller Uhrstand in Sekunden
     */
    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        return enemy.clock;
    }

    /** Abklingzeit in Sekunden, für alle Muster gleich. */
    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }

    /**
     * Kühlt eine laufende Kernschmelze über den Notschalter. Leitet weiter an {@link
     * ReactorMeltdown#cool(GameRun)}; bleibt hier, weil Anlagen und Tests diese Methode rufen.
     *
     * @param run laufender Tauchgang
     * @return {@code true}, wenn eine Kernschmelze gestoppt wurde
     */
    static boolean vent(GameRun run) {
        return ReactorMeltdown.cool(run);
    }
}
