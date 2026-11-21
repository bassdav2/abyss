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
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.keepDistance(enemy, run, 260, 440);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 640 && enemy.grounded;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .9;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        double surface = run.layout().surfaceBelow(enemy.targetX, run.player.y - 5);
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.targetX, surface - 12, 80, 0);
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double flightSeconds = .9;
        var mine =
                run.shoot(
                        Projectile.Kind.MINE,
                        false,
                        enemy.x,
                        enemy.y - enemy.height,
                        (enemy.targetX - enemy.x) / flightSeconds,
                        -680,
                        16 * run.enemyDamage(),
                        14,
                        8);
        mine.gravity = 1500;
        mine.armTime = .7;
        mine.explosionRadius = 110;
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.y - enemy.height));
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .7;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 2.2;
    }
}
