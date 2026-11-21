package ch.zhaw.abyss.domain;

/**
 * Fächerfeuer des Reaktorkerns: ein Fächer aus Bolzen auf die Figur, ab der mittleren Phase mit
 * einem zweiten, versetzten und langsameren Fächer in den Lücken des ersten.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorFan implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.enraged ? .8 : 1.0;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * .55,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        int spread = enemy.phase == 0 ? 2 : 3;
        for (int i = -spread; i <= spread; i++)
            Strikes.shootAt(enemy, run, i * .16, 380, 10, enemy.targetX, enemy.targetY);
        if (enemy.phase >= 1)
            for (int i = -spread; i < spread; i++)
                Strikes.shootAt(enemy, run, (i + .5) * .16, 300, 10, enemy.targetX, enemy.targetY);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.3;
    }
}
