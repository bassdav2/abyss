package ch.zhaw.abyss.domain;

/**
 * Langsamer Minenleger, der scharfe Minen in die Laufwege wirft.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class MineLayerBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.keepDistance(e, run, 260, 440);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 640 && e.grounded;
    }

    @Override
    double windupTime(Enemy e) {
        return .9;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        double surface = run.layout().surfaceBelow(e.targetX, run.player.y - 5);
        return new Telegraph(Telegraph.Shape.CIRCLE, e.targetX, surface - 12, 80, 0);
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        double time = .9;
        var mine =
                run.shoot(
                        Projectile.Kind.MINE,
                        false,
                        e.x,
                        e.y - e.height,
                        (e.targetX - e.x) / time,
                        -680,
                        16 * run.enemyDamage(),
                        14,
                        8);
        mine.gravity = 1500;
        mine.armTime = .7;
        mine.explosionRadius = 110;
        run.emit(GameEvent.at(GameEvent.Type.SHOT, e.x, e.y - e.height));
    }

    @Override
    double recoverTime(Enemy e) {
        return .7;
    }

    @Override
    double cooldown(Enemy e) {
        return 2.2;
    }
}
