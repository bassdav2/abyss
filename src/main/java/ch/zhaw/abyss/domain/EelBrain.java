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
    void spawned(Enemy e, GameRun run) {
        e.state = State.HIDDEN;
        e.stateTime = 1.0;
    }

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        e.state = State.HIDDEN;
        e.stateTime = 1.2;
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return false;
    }

    @Override
    void hidden(Enemy e, GameRun run, double dt) {
        e.stateTime -= dt;
        e.y = GameRun.FLOOR;
        e.vx = 0;
        double d = Steering.dx(e, run);
        e.x += Math.signum(d) * Math.min(Math.abs(d), 260 * dt);
        if (e.stateTime <= 0 && (Math.abs(d) < 90 || e.stateTime < -2.5)) beginWindup(e, run);
    }

    @Override
    double windupTime(Enemy e) {
        return .7;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.FLOOR, e.x - 70, GameRun.FLOOR, e.x + 70, 0);
    }

    @Override
    double strikeTime(Enemy e) {
        return 2;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        e.vy = -990;
        e.grounded = false;
        run.emit(GameEvent.at(GameEvent.Type.SPAWN, e.x, GameRun.FLOOR));
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        e.vx = e.facing * 210;
        Strikes.contact(e, run, 12);
        if (e.grounded && e.stateTime < 1.8) e.stateTime = 0;
    }

    @Override
    double recoverTime(Enemy e) {
        return 1.3;
    }
}
