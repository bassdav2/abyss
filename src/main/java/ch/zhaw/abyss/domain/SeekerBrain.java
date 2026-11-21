package ch.zhaw.abyss.domain;

/**
 * Suchlichtsonde: schwebt hoch unter der Decke, erfasst die Figur mit ihrem Scheinwerfer und feuert
 * eine schnelle Dreiersalve entlang der Ziellinie.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class SeekerBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double y = GameRun.FLOOR - 215 + Math.sin(run.elapsed() * 1.7 + enemy.id) * 18;
        double distance = Math.abs(Steering.dx(enemy, run));
        double targetX =
                distance > 520
                        ? run.player.x - enemy.facing * 420
                        : distance < 260 ? enemy.x - enemy.facing * 220 : enemy.x;
        Steering.flyTo(enemy, targetX, y, Steering.speed(enemy));
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 650;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .9;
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
    double strikeTime(Enemy enemy) {
        return .42;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        int shotsDue = enemy.stateTime > .3 ? 1 : enemy.stateTime > .16 ? 2 : 3;
        while (enemy.burst < shotsDue) {
            Strikes.shootAt(
                    enemy, run, (enemy.burst - 1) * .05, 900, 7, enemy.targetX, enemy.targetY);
            enemy.burst++;
        }
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .6;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 2.0;
    }
}
