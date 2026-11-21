package ch.zhaw.abyss.domain;

/**
 * Stampfer des Schottmeisters: ein Schlag auf den Boden, der die Figur in der Nähe trifft und
 * Druckwellen nach beiden Seiten schickt. Nach einem Ankertreffer holt er dafür viel kürzer aus.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenSlam implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.aux > 0 ? .35 : .8;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return WardenBrain.slamTelegraph(run);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .3;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        WardenBrain.slam(enemy, run, 17);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.5;
    }
}
