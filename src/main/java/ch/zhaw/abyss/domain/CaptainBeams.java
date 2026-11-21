package ch.zhaw.abyss.domain;

/**
 * Zielstrahlen des Lotsen: Stahllanzen von der Decke, die alle auf die Stelle zielen, an der die
 * Figur beim Angriffsbeginn steht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBeams implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .5;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return enemy.phase >= 2 ? 2.1 : 1.6;
    }

    /** Zielstrahlen: Harpunen von der Decke auf die Stelle, an der die Figur gerade steht. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        int count = enemy.phase >= 2 ? 5 : 3;
        double tx = run.player.x, ty = run.player.centerY();
        for (int i = 0; i < count; i++) {
            double ox = GameRun.clamp(tx + (i - (count - 1) / 2.0) * 330, 60, width - 60);
            double oy = 90 + (i % 2) * 40;
            double angle = Math.atan2(ty - oy, tx - ox);
            run.lance(CaptainBrain.steelLance(run, ox, oy, angle, 1800, 13, 1.0 + i * .22));
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.8;
    }
}
