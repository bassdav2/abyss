package ch.zhaw.abyss.domain;

/**
 * Glimmfisch: schwimmt in Wellenlinien heran und schiesst dann blitzartig auf die Figur.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class GlowfishBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {
        double wobble = Math.sin(e.animationTime * 5 + e.id) * 55;
        Steering.flyTo(
                e,
                run.player.x - Math.signum(Steering.dx(e, run)) * 40,
                run.player.centerY() + wobble,
                Steering.speed(e));
        e.facing = e.vx >= 0 ? 1 : -1;
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.hypot(Steering.dx(e, run), run.player.centerY() - e.centerY()) < 110;
    }

    @Override
    double windupTime(Enemy e) {
        return .3;
    }

    @Override
    double strikeTime(Enemy e) {
        return .3;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
        e.vx = Math.cos(angle) * Steering.speed(e) * 2.5;
        e.vy = Math.sin(angle) * Steering.speed(e) * 2.5;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        Strikes.contact(e, run, 6);
    }

    @Override
    double recoverTime(Enemy e) {
        return .5;
    }

    @Override
    double cooldown(Enemy e) {
        return .5 + (e.id % 3) * .1;
    }
}
