package ch.zhaw.abyss.domain;

/**
 * Schwebende Wachdrohne: hält Abstand und feuert gezielte Energiegeschosse.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class DroneBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double base = run.player.y < GameRun.FLOOR - 60 ? run.player.y - 110 : GameRun.FLOOR - 112;
        double y = base + Math.sin(run.elapsed() * 2.4 + enemy.id) * 14;
        double distance = Math.abs(Steering.dx(enemy, run));
        double targetX =
                distance > 470
                        ? run.player.x - enemy.facing * 400
                        : distance < 250 ? enemy.x - enemy.facing * 200 : enemy.x;
        Steering.flyTo(enemy, targetX, y, Steering.speed(enemy));
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 600;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .7;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * .55,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        Strikes.shootAt(enemy, run, 0, 560, 9, enemy.targetX, enemy.targetY);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .45;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.6;
    }
}
