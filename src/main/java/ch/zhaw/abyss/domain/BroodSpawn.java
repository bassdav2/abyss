package ch.zhaw.abyss.domain;

/**
 * Brut der Brutmutter: ruft zwei Quallen an ihre Seiten, solange weniger als drei ihrer Begleiter
 * leben; ab dem zweiten Durchlauf sind es Prismaquallen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSpawn implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .9;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .25;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < 3) {
            var kind = run.cycle() > 0 ? EnemyKind.PRISM : EnemyKind.JELLY;
            run.summon(kind, enemy.x - 160, GameRun.FLOOR - 160, enemy);
            run.summon(kind, enemy.x + 160, GameRun.FLOOR - 160, enemy);
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .8;
    }
}
