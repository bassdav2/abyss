package ch.zhaw.abyss.domain;

/**
 * Harpune des Lotsen: ein Fächer aus Harpunen auf die Stelle, an der die Figur beim Ausholen stand.
 * Mit jeder Phase wird der Fächer um zwei Harpunen breiter.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainHarpoon implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.enraged ? .6 : .75;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * .6,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        double y = enemy.y - enemy.height * .6;
        double angle = Math.atan2(enemy.targetY - y, enemy.targetX - enemy.x);
        int shots = 1 + 2 * enemy.phase;
        for (int i = 0; i < shots; i++)
            run.shoot(
                    Projectile.Kind.ENEMY_HARPOON,
                    false,
                    enemy.x + enemy.facing * 40,
                    y,
                    Math.cos(angle + (i - (shots - 1) / 2.0) * .18) * 1150,
                    Math.sin(angle + (i - (shots - 1) / 2.0) * .18) * 1150,
                    16 * run.enemyDamage(),
                    12,
                    3);
        run.emit(GameEvent.at(GameEvent.Type.HARPOON, enemy.x, y));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .9;
    }
}
