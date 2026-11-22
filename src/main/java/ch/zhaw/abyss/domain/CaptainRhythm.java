package ch.zhaw.abyss.domain;

/**
 * Taktfeuer des Lotsen: Stahllanzen von wechselnden Wänden in einem festen Takt, tief (springen)
 * oder hoch (unten bleiben). Jede Phase hat ihre eigene, längere Taktfolge.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainRhythm implements BossAttack {
    /**
     * Zeichen eines tiefen Schlags in den Taktfolgen; jedes andere Zeichen ist ein hoher
     * ({@value}).
     */
    private static final char LOW_BEAT = 't';

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /** Vorwarnzeit der ersten Lanze in Sekunden ({@value}). */
    private static final double FIRST_BEAT_WARNING_SECONDS = .9;

    /** Abstand der Lanzen zur Wand, von der sie starten, in Welteinheiten ({@value}). */
    private static final int WALL_MARGIN = 30;

    /** Tempo der Lanzen in Welteinheiten je Sekunde ({@value}). */
    private static final int LANCE_SPEED = 1350;

    /** Schaden einer Lanze vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int LANCE_DAMAGE = 11;

    /** Abstand zwischen zwei Schlägen in der ersten Phase in Sekunden ({@value}). */
    private static final double BEAT_SPACING_SECONDS = .62;

    /** Sekunden, um die der Abstand der Schläge mit jeder Phase schrumpft ({@value}). */
    private static final double BEAT_SPACING_CUT_SECONDS_PER_PHASE = .06;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 2.4;

    /**
     * Taktfolgen des Taktfeuers, Index = Phase: je Schlag ein Zeichen, {@code t} für eine tiefe
     * Lanze (springen), {@code h} für eine hohe (unten bleiben).
     */
    private static final String[] BEATS_BY_PHASE = {"thththt", "tthththt", "thhttththt"};

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /**
     * Angriffsdauer in Sekunden: die Vorwarnzeit der ersten Lanze und je Schlag der Taktfolge ein
     * Schlagabstand.
     */
    @Override
    public double strikeSeconds(Enemy enemy) {
        // Bitgenau (V32): kappt mit der letzten Phase, fire mit der Länge der Tabelle;
        // nicht vereinen.
        return FIRST_BEAT_WARNING_SECONDS
                + BEATS_BY_PHASE[Math.min(enemy.phase, BossBrain.FINAL_PHASE)].length()
                        * beatSpacing(enemy);
    }

    /** Setzt alle Lanzen der Taktfolge ({@link #fire}). */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        fire(enemy, run);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Setzt die Lanzen der Taktfolge der laufenden Phase: abwechselnd von der linken und der
     * rechten Wand, tief oder hoch nach dem Zeichen der Folge, jede um einen Schlagabstand später
     * als die vorige.
     *
     * @param enemy Lotse, dessen Phase die Taktfolge bestimmt
     * @param run laufender Tauchgang
     */
    static void fire(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        String beats = BEATS_BY_PHASE[Math.min(enemy.phase, BEATS_BY_PHASE.length - 1)];
        double spacing = beatSpacing(enemy);
        for (int i = 0; i < beats.length(); i++) {
            boolean left = i % 2 == 0;
            double y = beats.charAt(i) == LOW_BEAT ? CaptainBrain.LOW : CaptainBrain.HIGH;
            run.lanceLauncher.queue(
                    CaptainBrain.steelLance(
                            run,
                            left ? WALL_MARGIN : width - WALL_MARGIN,
                            y,
                            left ? CaptainBrain.LANCE_RIGHTWARD_RADIANS : Math.PI,
                            LANCE_SPEED,
                            LANCE_DAMAGE,
                            FIRST_BEAT_WARNING_SECONDS + i * spacing));
        }
    }

    /** Abstand zwischen zwei Schlägen in Sekunden; er schrumpft mit jeder Phase. */
    private static double beatSpacing(Enemy enemy) {
        return BEAT_SPACING_SECONDS - BEAT_SPACING_CUT_SECONDS_PER_PHASE * enemy.phase;
    }
}
