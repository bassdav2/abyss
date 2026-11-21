package ch.zhaw.abyss.domain;

/**
 * Schweissroboter mit kurzem Flammenstrahl, der entzündet.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class WelderBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 150);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 180 && Math.abs(Steering.dy(e, run)) < 70;
    }

    @Override
    double windupTime(Enemy e) {
        return .6;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 215, e.y);
    }

    @Override
    double strikeTime(Enemy e) {
        return 1.0;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        run.emit(GameEvent.at(GameEvent.Type.FLAME, e.x + e.facing * 60, e.y - 50));
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        double left = e.facing > 0 ? e.x + 20 : e.x - 215;
        var flame = new Bounds(left, e.y - 80, 195, 60);
        if (flame.intersects(run.player.bounds())) {
            if (run.combat.hurtPlayer(6 * run.enemyDamage(), e.x, e, false))
                run.player.statuses.ignite(2.5, 4 * run.enemyDamage());
        }
    }

    @Override
    double recoverTime(Enemy e) {
        return .9;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.3;
    }
}
