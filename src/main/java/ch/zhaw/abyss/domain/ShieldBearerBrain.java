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
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 140);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 180 && Math.abs(Steering.dy(e, run)) < 70;
    }

    @Override
    double windupTime(Enemy e) {
        return .9;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 240, e.y);
    }

    @Override
    double strikeTime(Enemy e) {
        return .3;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        e.vx = e.facing * 520;
        if (Strikes.melee(e, run, 95, 115, 13)) run.player.vx += e.facing * 300;
    }

    @Override
    double recoverTime(Enemy e) {
        return 1.1;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.0;
    }
}
