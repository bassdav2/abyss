package ch.zhaw.abyss.domain;

/**
 * Kreuzfeuer des Lotsen: Stahllanzen von beiden Wänden, die schon beim Ansagen gesetzt werden. Die
 * erste Salve fliegt auf der Höhe der Figur, die zweite kurz danach in Sprunghöhe.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainCrossfire implements BossAttack {
    /**
     * Kreuzfeuer: Harpunengeschütze an beiden Wänden zielen zuerst auf Kopfhöhe der Figur, dann in
     * Sprunghöhe. Erst ducken bleiben, dann springen.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double low = Math.min(GameRun.FLOOR - 60, run.player.centerY());
        double high = GameRun.FLOOR - 210;
        for (int side : new int[] {-1, 1}) {
            double x = side < 0 ? 30 : width - 30;
            double angle = side < 0 ? 0 : Math.PI;
            run.lance(CaptainBrain.steelLance(run, x, low, angle, 1500, 14, 1.0));
            run.lance(CaptainBrain.steelLance(run, x, high, angle, 1500, 14, 1.9));
        }
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.6;
    }
}
