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
    void approach(Enemy e, GameRun run, double dt) {
        double angle = e.id * 1.713 + e.animationTime * 1.4;
        double tx = run.player.x + Math.cos(angle) * 170;
        double ty = run.player.centerY() - 90 + Math.sin(angle) * 70;
        Steering.flyTo(e, tx, ty, Steering.speed(e));
        Steering.face(e, run);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.hypot(Steering.dx(e, run), run.player.centerY() - e.centerY()) < 260;
    }

    @Override
    double windupTime(Enemy e) {
        return .38;
    }

    @Override
    double strikeTime(Enemy e) {
        return .34;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
        e.vx = Math.cos(angle) * Steering.speed(e) * 2.7;
        e.vy = Math.sin(angle) * Steering.speed(e) * 2.7;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        Strikes.contact(e, run, 8);
    }

    @Override
    double recoverTime(Enemy e) {
        return .6;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.1 + (e.id % 5) * .22;
    }
}
