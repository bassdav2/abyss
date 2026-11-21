package ch.zhaw.abyss.domain;

/**
 * Speerfisch: zielt mit einer sichtbaren Linie und schiesst geradlinig durch den Raum.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class LancerBrain extends Brain {
    static final double DASH_SPEED = 950;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        double side = enemy.x < run.player.x ? -1 : 1;
        double stationX = run.player.x + side * (540 + (enemy.id % 4) * 50);
        double stationY = run.player.centerY() + ((enemy.id % 3) - 1) * 90;
        Steering.flyTo(
                enemy, stationX, Math.min(GameRun.FLOOR - 30, stationY), Steering.speed(enemy));
        Steering.face(enemy, run);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY()) < 820;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .75;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.centerY(),
                enemy.x + Math.cos(angle) * 700,
                enemy.centerY() + Math.sin(angle) * 700);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .75;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        enemy.vx = Math.cos(angle) * DASH_SPEED;
        enemy.vy = Math.sin(angle) * DASH_SPEED;
        enemy.facing = enemy.vx >= 0 ? 1 : -1;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.contact(enemy, run, 9);
    }

    @Override
    void strikeEnd(Enemy enemy, GameRun run) {
        enemy.vx *= .2;
        enemy.vy *= .2;
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .9;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.8 + (enemy.id % 4) * .3;
    }
}
