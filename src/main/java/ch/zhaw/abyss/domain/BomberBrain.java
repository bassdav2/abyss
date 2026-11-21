package ch.zhaw.abyss.domain;

/**
 * Rollende Kugelbombe, die sich neben der Figur selbst sprengt.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class BomberBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 40);
        enemy.animationTime += seconds * 2;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 100 && Math.abs(Steering.dy(enemy, run)) < 80;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .6;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), 140, 0);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .05;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.combat.explode(
                enemy.x, enemy.centerY(), 140, 22 * run.enemyDamage(), true, false, null);
        enemy.health = 0;
    }
}
