package ch.zhaw.abyss.domain;

/**
 * Sternenbruch der Prismenkaiserin: drei Ringe aus Prismageschossen nacheinander, jeder mit einer
 * Lücke in Richtung der Figur.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressStarburst implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .9;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), 180, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 1.6;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        for (int k = 0; k < 3; k++)
            if (clockBefore <= k * .5 && enemy.clock > k * .5)
                EmpressBrain.ring(
                        enemy,
                        run,
                        22,
                        230 + k * 30,
                        Math.atan2(run.player.centerY() - enemy.centerY(), run.player.x - enemy.x));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .9;
    }
}
