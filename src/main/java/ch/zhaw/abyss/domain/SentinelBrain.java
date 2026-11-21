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
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 125);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 155 && Math.abs(Steering.dy(e, run)) < 70;
    }

    @Override
    double windupTime(Enemy e) {
        return .8;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 190, e.y);
    }

    @Override
    double strikeTime(Enemy e) {
        return .18;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        Strikes.melee(e, run, 185, 130, 14);
    }

    @Override
    double recoverTime(Enemy e) {
        return .9;
    }
}
