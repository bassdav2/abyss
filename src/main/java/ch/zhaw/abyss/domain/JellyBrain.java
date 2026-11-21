package ch.zhaw.abyss.domain;

/**
 * Leuchtqualle: treibt heran und entlädt einen Stromstoss.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class JellyBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.face(e, run);
        double bob = Math.sin(run.elapsed() * 1.7 + e.id) * 20;
        Steering.flyTo(e, run.player.x, run.player.y - 40 + bob, Steering.speed(e));
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.hypot(Steering.dx(e, run), run.player.centerY() - e.centerY()) < 175;
    }

    @Override
    double windupTime(Enemy e) {
        return .8;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), 165, 0);
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.SHOCK, e.x, e.centerY(), 165, ""));
        if (Math.hypot(Steering.dx(e, run), run.player.centerY() - e.centerY()) < 165
                && run.combat.hurtPlayer(12 * run.enemyDamage(), e.x, e, false))
            run.player.statuses.apply(Status.SHOCK, 1.0);
    }

    @Override
    double strikeTime(Enemy e) {
        return .25;
    }

    @Override
    double recoverTime(Enemy e) {
        return 1.0;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.4;
    }
}
