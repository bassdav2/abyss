package ch.zhaw.abyss.domain;

/**
 * Prismaqualle: schwebt über dem Kampf und entlässt Ringe aus Prismageschossen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class PrismBrain extends Brain {
    static final int RING_BOLT_COUNT = 8;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double side = enemy.x < run.player.x ? -1 : 1;
        double hoverX = run.player.x + side * (260 + (enemy.id % 4) * 45);
        double hoverY =
                GameRun.FLOOR
                        - 250
                        - (enemy.id % 3) * 55
                        + Math.sin(run.elapsed() * 1.4 + enemy.id) * 20;
        Steering.flyTo(enemy, hoverX, hoverY, Steering.speed(enemy));
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY()) < 680;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .9;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double ringOffset = enemy.id * .37 + enemy.attacks * .39;
        for (int k = 0; k < RING_BOLT_COUNT; k++) {
            double angle = ringOffset + k * Math.PI * 2 / RING_BOLT_COUNT;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x,
                            enemy.centerY(),
                            Math.cos(angle) * 165,
                            Math.sin(angle) * 165,
                            7 * run.enemyDamage(),
                            8,
                            5.5);
            bolt.hue = (k / (double) RING_BOLT_COUNT + run.elapsed() * .1) % 1;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .6;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 3.2 + (enemy.id % 4) * .35;
    }
}
