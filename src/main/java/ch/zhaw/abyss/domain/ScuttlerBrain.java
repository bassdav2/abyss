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
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 190);
        if (e.grounded
                && Steering.dy(e, run) < -90
                && Math.abs(Steering.dx(e, run)) < 280
                && run.rng.nextDouble() < dt * 1.6) e.vy = -830;
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 240
                && Math.abs(Steering.dy(e, run)) < 80
                && e.grounded;
    }

    @Override
    double windupTime(Enemy e) {
        return .6;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 270, e.y);
    }

    @Override
    double strikeTime(Enemy e) {
        return .32;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        e.vx = e.facing * 680 * (e.affix == Affix.SWIFT ? 1.2 : 1);
        Strikes.melee(e, run, 72, 60, 10);
    }
}
