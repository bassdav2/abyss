package ch.zhaw.abyss.domain;

/**
 * Rostmilbe: rennt geradewegs auf die Figur zu, hüpft Stegen nach und beisst mit einem kurzen Satz.
 * Die Augen leuchten beim Ansetzen rot auf.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class MiteBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 26);
        if (enemy.grounded
                && Steering.dy(enemy, run) < -80
                && Math.abs(Steering.dx(enemy, run)) < 240
                && run.rng.nextDouble() < seconds * 2.2) enemy.vy = -760;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 75
                && Math.abs(Steering.dy(enemy, run)) < 70
                && enemy.grounded;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .34;
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .22;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        if (enemy.grounded) enemy.vy = -240;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * Steering.speed(enemy) * 2.1;
        Strikes.contact(enemy, run, 7);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .45;
    }

    @Override
    double cooldown(Enemy enemy) {
        return .55 + (enemy.id % 4) * .08;
    }
}
