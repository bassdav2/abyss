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
    /** Rhythmus des Taktfeuers: t = tief (springen), h = hoch (unten bleiben). */
    private static final String[] BEATS_BY_PHASE = {"thththt", "tthththt", "thhttththt"};

    @Override
    public double windupSeconds(Enemy enemy) {
        return .6;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .9 + BEATS_BY_PHASE[Math.min(enemy.phase, 2)].length() * beatSpacing(enemy);
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        fire(enemy, run);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 2.4;
    }

    /** Taktfeuer: Lanzen von wechselnden Wänden im Takt, tief zum Springen, hoch zum Bleiben. */
    static void fire(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        String beats = BEATS_BY_PHASE[Math.min(enemy.phase, BEATS_BY_PHASE.length - 1)];
        double spacing = beatSpacing(enemy);
        for (int i = 0; i < beats.length(); i++) {
            boolean left = i % 2 == 0;
            double y = beats.charAt(i) == 't' ? CaptainBrain.LOW : CaptainBrain.HIGH;
            run.lance(
                    CaptainBrain.steelLance(
                            run,
                            left ? 30 : width - 30,
                            y,
                            left ? 0 : Math.PI,
                            1350,
                            11,
                            .9 + i * spacing));
        }
    }

    private static double beatSpacing(Enemy enemy) {
        return .62 - .06 * enemy.phase;
    }
}
