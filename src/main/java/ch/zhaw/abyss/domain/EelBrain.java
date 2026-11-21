package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Tiefseeaal: lauert unter den Bodengittern und schnellt heraus.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class EelBrain extends Brain {
    @Override
    void spawned(Enemy enemy, GameRun run) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = 1.0;
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = 1.2;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return false;
    }

    @Override
    void hidden(Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        enemy.y = GameRun.FLOOR;
        enemy.vx = 0;
        double offsetX = Steering.dx(enemy, run);
        enemy.x += Math.signum(offsetX) * Math.min(Math.abs(offsetX), 260 * seconds);
        if (enemy.stateTime <= 0 && (Math.abs(offsetX) < 90 || enemy.stateTime < -2.5))
            beginWindup(enemy, run);
    }

    @Override
    double windupTime(Enemy enemy) {
        return .7;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.FLOOR, enemy.x - 70, GameRun.FLOOR, enemy.x + 70, 0);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return 2;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        enemy.vy = -990;
        enemy.grounded = false;
        run.emit(GameEvent.at(GameEvent.Type.SPAWN, enemy.x, GameRun.FLOOR));
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * 210;
        Strikes.contact(enemy, run, 12);
        if (enemy.grounded && enemy.stateTime < 1.8) enemy.stateTime = 0;
    }

    @Override
    double recoverTime(Enemy enemy) {
        return 1.3;
    }
}
