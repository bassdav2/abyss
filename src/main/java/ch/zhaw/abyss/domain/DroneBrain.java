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
    void approach(Enemy e, GameRun run, double dt) {
        Steering.face(e, run);
        double base = run.player.y < GameRun.FLOOR - 60 ? run.player.y - 110 : GameRun.FLOOR - 112;
        double y = base + Math.sin(run.elapsed() * 2.4 + e.id) * 14;
        double d = Math.abs(Steering.dx(e, run));
        double targetX =
                d > 470 ? run.player.x - e.facing * 400 : d < 250 ? e.x - e.facing * 200 : e.x;
        Steering.flyTo(e, targetX, y, Steering.speed(e));
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 600;
    }

    @Override
    double windupTime(Enemy e) {
        return .7;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.AIM, e.x, e.y - e.height * .55, e.targetX, e.targetY);
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        Strikes.shootAt(e, run, 0, 560, 9, e.targetX, e.targetY);
    }

    @Override
    double recoverTime(Enemy e) {
        return .45;
    }

    @Override
    double cooldown(Enemy e) {
        return 1.6;
    }
}
