package ch.zhaw.abyss.domain;

/**
 * Schwer gepanzerter Schottwächter mit weitem Überkopfschlag.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class SentinelBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 125);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 155 && Math.abs(Steering.dy(enemy, run)) < 70;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .8;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR, enemy.x, enemy.y, enemy.x + enemy.facing * 190, enemy.y);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .18;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.melee(enemy, run, 185, 130, 14);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .9;
    }
}
