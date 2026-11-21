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
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double bob = Math.sin(run.elapsed() * 1.7 + enemy.id) * 20;
        Steering.flyTo(enemy, run.player.x, run.player.y - 40 + bob, Steering.speed(enemy));
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY()) < 175;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .8;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), 165, 0);
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.SHOCK, enemy.x, enemy.centerY(), 165, ""));
        if (Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY()) < 165
                && run.combat.hurtPlayer(12 * run.enemyDamage(), enemy.x, enemy, false))
            run.player.statuses.apply(Status.SHOCK, 1.0);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .25;
    }

    @Override
    double recoverTime(Enemy enemy) {
        return 1.0;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.4;
    }
}
