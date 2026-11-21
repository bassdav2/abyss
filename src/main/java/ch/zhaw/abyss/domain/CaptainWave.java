package ch.zhaw.abyss.domain;

/**
 * Bodenwelle des Lotsen: Zwei Druckwellen laufen von ihm aus nach beiden Seiten über den Boden.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainWave implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .8;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        return new Telegraph(Telegraph.Shape.FLOOR, 60, GameRun.FLOOR, width - 60, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.shockwaves(enemy.x, 17 * run.enemyDamage(), 500);
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 140, ""));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.4;
    }
}
