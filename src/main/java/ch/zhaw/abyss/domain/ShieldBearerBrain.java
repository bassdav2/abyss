package ch.zhaw.abyss.domain;

/**
 * Schildträger: blockt frontal und rammt; nur von hinten oder nach dem Stoss verwundbar.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class ShieldBearerBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 140);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 180 && Math.abs(Steering.dy(enemy, run)) < 70;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .9;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR, enemy.x, enemy.y, enemy.x + enemy.facing * 240, enemy.y);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .3;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * 520;
        if (Strikes.melee(enemy, run, 95, 115, 13)) run.player.vx += enemy.facing * 300;
    }

    @Override
    double recoverTime(Enemy enemy) {
        return 1.1;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.0;
    }
}
