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
    void approach(Enemy enemy, GameRun run, double seconds) {
        double wobble = Math.sin(enemy.animationTime * 5 + enemy.id) * 55;
        Steering.flyTo(
                enemy,
                run.player.x - Math.signum(Steering.dx(enemy, run)) * 40,
                run.player.centerY() + wobble,
                Steering.speed(enemy));
        enemy.facing = enemy.vx >= 0 ? 1 : -1;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY()) < 110;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .3;
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .3;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        enemy.vx = Math.cos(angle) * Steering.speed(enemy) * 2.5;
        enemy.vy = Math.sin(angle) * Steering.speed(enemy) * 2.5;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.contact(enemy, run, 6);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .5;
    }

    @Override
    double cooldown(Enemy enemy) {
        return .5 + (enemy.id % 3) * .1;
    }
}
