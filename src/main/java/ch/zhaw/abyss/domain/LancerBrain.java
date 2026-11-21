package ch.zhaw.abyss.domain;

/**
 * Speerfisch: zielt mit einer sichtbaren Linie und schiesst geradlinig durch den Raum.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class LancerBrain extends Brain {
    static final double SPEED = 950;

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        double side = e.x < run.player.x ? -1 : 1;
        double tx = run.player.x + side * (540 + (e.id % 4) * 50);
        double ty = run.player.centerY() + ((e.id % 3) - 1) * 90;
        Steering.flyTo(e, tx, Math.min(GameRun.FLOOR - 30, ty), Steering.speed(e));
        Steering.face(e, run);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.hypot(Steering.dx(e, run), run.player.centerY() - e.centerY()) < 820;
    }

    @Override
    double windupTime(Enemy e) {
        return .75;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
        return new Telegraph(
                Telegraph.Shape.AIM,
                e.x,
                e.centerY(),
                e.x + Math.cos(angle) * 700,
                e.centerY() + Math.sin(angle) * 700);
    }

    @Override
    double strikeTime(Enemy e) {
        return .75;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
        e.vx = Math.cos(angle) * SPEED;
        e.vy = Math.sin(angle) * SPEED;
        e.facing = e.vx >= 0 ? 1 : -1;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        Strikes.contact(e, run, 9);
    }

    @Override
    void strikeEnd(Enemy e, GameRun run) {
        e.vx *= .2;
        e.vy *= .2;
    }

    @Override
    double recoverTime(Enemy e) {
        return .9;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.8 + (e.id % 4) * .3;
    }
}
