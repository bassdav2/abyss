package ch.zhaw.abyss.domain;

/**
 * Säurespucker: hält Abstand und wirft Säureklumpen im hohen Bogen auf die Figur.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class SpitterBrain extends Brain {
    static final double FLIGHT = .85, GRAVITY = 1500;

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.keepDistance(e, run, 250, 460 + (e.id % 5) * 30);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 640 && Math.abs(Steering.dy(e, run)) < 280;
    }

    @Override
    double windupTime(Enemy e) {
        return .55;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        double x0 = e.x + e.facing * 14, y0 = e.y - e.height * .7;
        double vx = (run.player.x - x0) / FLIGHT;
        double vy = (run.player.centerY() - y0 - GRAVITY * FLIGHT * FLIGHT / 2) / FLIGHT;
        var glob =
                run.shoot(Projectile.Kind.GLOB, false, x0, y0, vx, vy, 6 * run.enemyDamage(), 9, 3);
        glob.gravity = GRAVITY;
    }

    @Override
    double recoverTime(Enemy e) {
        return .5;
    }

    @Override
    double cooldown(Enemy e) {
        return 2.2 + (e.id % 5) * .2;
    }
}
