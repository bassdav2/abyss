package ch.zhaw.abyss.domain;

/**
 * Ankerkette des Lotsen: Stahllanzen fallen als Welle von der Decke, Säule um Säule. Zwischen zwei
 * Säulen bleibt eine Lücke, und das Ausweichen trägt hindurch. In der letzten Phase kommen zwei
 * Wellen von beiden Seiten. Dieselbe Welle begleitet jeden Phasenwechsel des Lotsen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainAnchors implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .6;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        drop(enemy, run, false);
        enemy.stateTime = anchorTime(enemy, run);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 2.2;
    }

    /**
     * Ankerkette: Lanzen fallen als Welle von der Decke. Zwischen zwei Säulen bleibt eine Lücke,
     * alternativ trägt das Ausweichen hindurch. In der letzten Phase kommen zwei Wellen von beiden
     * Seiten.
     */
    static void drop(Enemy enemy, GameRun run, boolean transition) {
        double width = run.layout().width();
        boolean fromLeft = enemy.x < width / 2;
        int columns = (int) ((width - 180) / 120) + 1;
        for (int k = 0; k < columns; k++) {
            double x = fromLeft ? 90 + k * 120 : width - 90 - k * 120;
            run.lance(CaptainBrain.steelLance(run, x, 70, Math.PI / 2, 1400, 13, 1.0 + k * .07));
        }
        if (enemy.phase >= 2 && !transition)
            for (int k = 0; k < columns; k++) {
                double x = fromLeft ? width - 150 - k * 120 : 150 + k * 120;
                run.lance(
                        CaptainBrain.steelLance(run, x, 70, Math.PI / 2, 1400, 13, 1.6 + k * .07));
            }
    }

    private static double anchorTime(Enemy enemy, GameRun run) {
        int columns = (int) ((run.layout().width() - 180) / 120) + 1;
        return 1.2 + columns * .07 + (enemy.phase >= 2 ? .6 : 0);
    }
}
