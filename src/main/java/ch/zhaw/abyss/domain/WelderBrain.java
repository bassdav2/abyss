package ch.zhaw.abyss.domain;

/**
 * Schweissroboter mit kurzem Flammenstrahl, der entzündet.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class WelderBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 150);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 180 && Math.abs(Steering.dy(enemy, run)) < 70;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .6;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR, enemy.x, enemy.y, enemy.x + enemy.facing * 215, enemy.y);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return 1.0;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.emit(GameEvent.at(GameEvent.Type.FLAME, enemy.x + enemy.facing * 60, enemy.y - 50));
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        double left = enemy.facing > 0 ? enemy.x + 20 : enemy.x - 215;
        var flame = new Bounds(left, enemy.y - 80, 195, 60);
        if (flame.intersects(run.player.bounds())) {
            if (run.combat.hurtPlayer(6 * run.enemyDamage(), enemy.x, enemy, false))
                run.player.statuses.ignite(2.5, 4 * run.enemyDamage());
        }
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .9;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.3;
    }
}
