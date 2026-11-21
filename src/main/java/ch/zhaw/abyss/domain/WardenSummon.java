package ch.zhaw.abyss.domain;

/**
 * Verstärkung des Schottmeisters: Er ruft Begleiter an beide Enden der Arena, solange weniger als
 * drei von ihnen leben. Ab dem zweiten Durchlauf kommen gefährlichere Arten.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenSummon implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .3;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < 3) {
            var kind = run.cycle() > 0 ? EnemyKind.FUSE : EnemyKind.SCUTTLER;
            run.summon(kind, 120, GameRun.FLOOR, enemy);
            run.summon(kind, run.layout().width() - 120, GameRun.FLOOR, enemy);
            if (run.cycle() > 0) run.summon(EnemyKind.CRAB, enemy.x, GameRun.FLOOR, enemy);
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .9;
    }
}
