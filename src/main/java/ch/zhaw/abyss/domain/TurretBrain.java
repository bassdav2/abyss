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
    void idle(Enemy e, GameRun run, double dt) {
        e.vx = 0;
        e.vy = 0;
    }

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        idle(e, run, dt);
        Steering.face(e, run);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 720;
    }

    @Override
    double windupTime(Enemy e) {
        return .8;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.AIM, e.x, e.y - e.height * .55, e.targetX, e.targetY);
    }

    @Override
    double strikeTime(Enemy e) {
        return .5;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        idle(e, run, dt);
        if (e.burst < 3 && e.stateTime <= .5 - e.burst * .15) {
            Steering.face(e, run);
            Strikes.shootAt(e, run, 0, 600, 8, run.player.x, run.player.centerY());
            e.burst++;
        }
    }

    @Override
    double recoverTime(Enemy e) {
        return .3;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.9;
    }
}
