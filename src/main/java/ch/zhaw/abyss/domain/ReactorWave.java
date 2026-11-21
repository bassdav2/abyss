package ch.zhaw.abyss.domain;

/**
 * Bodenwelle des Reaktorkerns: Druckwellen laufen vom Kern aus nach beiden Seiten über den Boden.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorWave implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .9;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR, 60, GameRun.FLOOR, run.layout().width() - 60, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.shockwaves(enemy.x, 16 * run.enemyDamage(), 440);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.3;
    }
}
