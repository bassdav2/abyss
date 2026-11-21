package ch.zhaw.abyss.domain;

/**
 * Brut der Prismenkaiserin: ruft drei Prismaquallen an ihre Seite, solange weniger als vier ihrer
 * Begleiter leben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressBrood implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .8;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .3;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < 4)
            for (int i = 0; i < 3; i++)
                run.summon(
                        EnemyKind.PRISM,
                        enemy.x + (i - 1) * 220,
                        GameRun.FLOOR - 260 - (i % 2) * 80,
                        enemy);
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        brain.idle(enemy, run, seconds);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .9;
    }
}
