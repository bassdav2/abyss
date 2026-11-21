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

    /** Rhythmus des Taktfeuers: t = tief (springen), h = hoch (unten bleiben). */
    private static final String[] BEATS_BY_PHASE = {"thththt", "tthththt", "thhttththt"};

    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return FIRST_BEAT_WARNING_SECONDS
                + BEATS_BY_PHASE[Math.min(enemy.phase, BossBrain.FINAL_PHASE)].length()
                        * beatSpacing(enemy);
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        fire(enemy, run);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /** Taktfeuer: Lanzen von wechselnden Wänden im Takt, tief zum Springen, hoch zum Bleiben. */
    static void fire(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        String beats = BEATS_BY_PHASE[Math.min(enemy.phase, BEATS_BY_PHASE.length - 1)];
        double spacing = beatSpacing(enemy);
        for (int i = 0; i < beats.length(); i++) {
            boolean left = i % 2 == 0;
            double y = beats.charAt(i) == LOW_BEAT ? CaptainBrain.LOW : CaptainBrain.HIGH;
            run.lance(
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

    private static double beatSpacing(Enemy enemy) {
        return BEAT_SPACING_SECONDS - BEAT_SPACING_CUT_SECONDS_PER_PHASE * enemy.phase;
    }
}
