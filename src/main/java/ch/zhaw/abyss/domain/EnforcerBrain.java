package ch.zhaw.abyss.domain;

/**
 * Sicherheitsautomat des Kommandodecks: hält mittleren Abstand und stösst dann mit dem Schockstab
 * weit nach vorn. Ein Treffer verlangsamt durch Schock.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class EnforcerBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 300);
        if (e.grounded
                && Steering.dy(e, run) < -90
                && Math.abs(Steering.dx(e, run)) < 320
                && run.rng.nextDouble() < dt * 1.2) e.vy = -860;
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 400
                && Math.abs(Steering.dy(e, run)) < 90
                && e.grounded;
    }

    @Override
    double windupTime(Enemy e) {
        return .65;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 420, e.y);
    }

    @Override
    double strikeTime(Enemy e) {
        return .34;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        e.vx = e.facing * 1100 * (e.affix == Affix.SWIFT ? 1.15 : 1);
        if (Strikes.melee(e, run, 95, 115, 14)) run.player.statuses.apply(Status.SHOCK, .8);
    }

    @Override
    double recoverTime(Enemy e) {
        return .9;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.5;
    }
}
