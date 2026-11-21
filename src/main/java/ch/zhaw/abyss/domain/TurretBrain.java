package ch.zhaw.abyss.domain;

/**
 * Deckenmontierter Geschützturm, feuert Dreiersalven.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class TurretBrain extends Brain {
    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = 0;
        enemy.vy = 0;
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
        Steering.face(enemy, run);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 720;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .8;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * .55,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .5;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
        if (enemy.burst < 3 && enemy.stateTime <= .5 - enemy.burst * .15) {
            Steering.face(enemy, run);
            Strikes.shootAt(enemy, run, 0, 600, 8, run.player.x, run.player.centerY());
            enemy.burst++;
        }
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .3;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.9;
    }
}
