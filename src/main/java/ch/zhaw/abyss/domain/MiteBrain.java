package ch.zhaw.abyss.domain;

/**
 * Rostmilbe: rennt geradewegs auf die Figur zu, hüpft Stegen nach und beisst mit einem kurzen Satz.
 * Die Augen leuchten beim Ansetzen rot auf.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class MiteBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 26);
        if (e.grounded
                && Steering.dy(e, run) < -80
                && Math.abs(Steering.dx(e, run)) < 240
                && run.rng.nextDouble() < dt * 2.2) e.vy = -760;
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 75
                && Math.abs(Steering.dy(e, run)) < 70
                && e.grounded;
    }

    @Override
    double windupTime(Enemy e) {
        return .34;
    }

    @Override
    double strikeTime(Enemy e) {
        return .22;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        if (e.grounded) e.vy = -240;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        e.vx = e.facing * Steering.speed(e) * 2.1;
        Strikes.contact(e, run, 7);
    }

    @Override
    double recoverTime(Enemy e) {
        return .45;
    }

    @Override
    double cooldown(Enemy e) {
        return .55 + (e.id % 4) * .08;
    }
}
