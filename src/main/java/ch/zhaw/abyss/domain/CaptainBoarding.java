package ch.zhaw.abyss.domain;

/**
 * Enterkommando des Lotsen: Er ruft zwei Sicherheitsautomaten an die beiden Wände, solange weniger
 * als drei seiner Begleiter leben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBoarding implements BossAttack {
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
            run.summon(EnemyKind.ENFORCER, 140, GameRun.FLOOR, enemy);
            run.summon(EnemyKind.ENFORCER, run.layout().width() - 140, GameRun.FLOOR, enemy);
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "BOARDING"));
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.0;
    }
}
