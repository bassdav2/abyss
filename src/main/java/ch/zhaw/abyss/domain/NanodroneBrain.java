package ch.zhaw.abyss.domain;

/**
 * Nanodrohne: kreist im Pulk über der Figur und stürzt sich nacheinander herab. Der Versatz über
 * die Kennung verteilt die Drohnen gleichmässig auf dem Kreis.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class NanodroneBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        double angle = enemy.id * 1.713 + enemy.animationTime * 1.4;
        double orbitX = run.player.x + Math.cos(angle) * 170;
        double orbitY = run.player.centerY() - 90 + Math.sin(angle) * 70;
        Steering.flyTo(enemy, orbitX, orbitY, Steering.speed(enemy));
        Steering.face(enemy, run);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY()) < 260;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .38;
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .34;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        enemy.vx = Math.cos(angle) * Steering.speed(enemy) * 2.7;
        enemy.vy = Math.sin(angle) * Steering.speed(enemy) * 2.7;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.contact(enemy, run, 8);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .6;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.1 + (enemy.id % 5) * .22;
    }
}
