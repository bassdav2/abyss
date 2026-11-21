package ch.zhaw.abyss.domain;

/**
 * Prismaqualle: schwebt über dem Kampf und entlässt Ringe aus Prismageschossen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class PrismBrain extends Brain {
    static final int RING = 8;

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.face(e, run);
        double side = e.x < run.player.x ? -1 : 1;
        double tx = run.player.x + side * (260 + (e.id % 4) * 45);
        double ty =
                GameRun.FLOOR - 250 - (e.id % 3) * 55 + Math.sin(run.elapsed() * 1.4 + e.id) * 20;
        Steering.flyTo(e, tx, ty, Steering.speed(e));
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.hypot(Steering.dx(e, run), run.player.centerY() - e.centerY()) < 680;
    }

    @Override
    double windupTime(Enemy e) {
        return .9;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        double offset = e.id * .37 + e.attacks * .39;
        for (int k = 0; k < RING; k++) {
            double angle = offset + k * Math.PI * 2 / RING;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            e.x,
                            e.centerY(),
                            Math.cos(angle) * 165,
                            Math.sin(angle) * 165,
                            7 * run.enemyDamage(),
                            8,
                            5.5);
            bolt.hue = (k / (double) RING + run.elapsed() * .1) % 1;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, e.x, e.centerY()));
    }

    @Override
    double recoverTime(Enemy e) {
        return .6;
    }

    @Override
    double cooldown(Enemy e) {
        return 3.2 + (e.id % 4) * .35;
    }
}
