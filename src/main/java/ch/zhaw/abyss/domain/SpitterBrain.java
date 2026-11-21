package ch.zhaw.abyss.domain;

/**
 * Säurespucker: hält Abstand und wirft Säureklumpen im hohen Bogen auf die Figur.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class SpitterBrain extends Brain {
    static final double GLOB_FLIGHT_SECONDS = .85, GLOB_GRAVITY = 1500;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.keepDistance(enemy, run, 250, 460 + (enemy.id % 5) * 30);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 640 && Math.abs(Steering.dy(enemy, run)) < 280;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .55;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double muzzleX = enemy.x + enemy.facing * 14, muzzleY = enemy.y - enemy.height * .7;
        double velocityX = (run.player.x - muzzleX) / GLOB_FLIGHT_SECONDS;
        double velocityY =
                (run.player.centerY()
                                - muzzleY
                                - GLOB_GRAVITY * GLOB_FLIGHT_SECONDS * GLOB_FLIGHT_SECONDS / 2)
                        / GLOB_FLIGHT_SECONDS;
        var glob =
                run.shoot(
                        Projectile.Kind.GLOB,
                        false,
                        muzzleX,
                        muzzleY,
                        velocityX,
                        velocityY,
                        6 * run.enemyDamage(),
                        9,
                        3);
        glob.gravity = GLOB_GRAVITY;
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .5;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 2.2 + (enemy.id % 5) * .2;
    }
}
