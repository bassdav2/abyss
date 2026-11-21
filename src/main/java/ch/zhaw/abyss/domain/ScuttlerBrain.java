package ch.zhaw.abyss.domain;

/**
 * Vierbeiniger Schrottläufer: Ansturm aus kurzer Distanz, springt Stegen hinterher.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class ScuttlerBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 190);
        if (enemy.grounded
                && Steering.dy(enemy, run) < -90
                && Math.abs(Steering.dx(enemy, run)) < 280
                && run.rng.nextDouble() < seconds * 1.6) enemy.vy = -830;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 240
                && Math.abs(Steering.dy(enemy, run)) < 80
                && enemy.grounded;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .6;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR, enemy.x, enemy.y, enemy.x + enemy.facing * 270, enemy.y);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .32;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * 680 * (enemy.affix == Affix.SWIFT ? 1.2 : 1);
        Strikes.melee(enemy, run, 72, 60, 10);
    }
}
