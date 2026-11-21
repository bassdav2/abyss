package ch.zhaw.abyss.domain;

/**
 * Drohnen des Lotsen: Er ruft zwei Drohnen an seine Seite, solange weniger als drei seiner
 * Begleiter leben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainDrones implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < 3) {
            run.summon(EnemyKind.DRONE, enemy.x - 200, GameRun.FLOOR - 220, enemy);
            run.summon(EnemyKind.DRONE, enemy.x + 200, GameRun.FLOOR - 220, enemy);
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.0;
    }
}
