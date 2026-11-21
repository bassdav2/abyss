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
    void approach(Enemy e, GameRun run, double dt) {
        Steering.face(e, run);
        double y = GameRun.FLOOR - 215 + Math.sin(run.elapsed() * 1.7 + e.id) * 18;
        double d = Math.abs(Steering.dx(e, run));
        double targetX =
                d > 520 ? run.player.x - e.facing * 420 : d < 260 ? e.x - e.facing * 220 : e.x;
        Steering.flyTo(e, targetX, y, Steering.speed(e));
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 650;
    }

    @Override
    double windupTime(Enemy e) {
        return .9;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.AIM, e.x, e.y - e.height * .55, e.targetX, e.targetY);
    }

    @Override
    double strikeTime(Enemy e) {
        return .42;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        int due = e.stateTime > .3 ? 1 : e.stateTime > .16 ? 2 : 3;
        while (e.burst < due) {
            Strikes.shootAt(e, run, (e.burst - 1) * .05, 900, 7, e.targetX, e.targetY);
            e.burst++;
        }
    }

    @Override
    double recoverTime(Enemy e) {
        return .6;
    }

    @Override
    double cooldown(Enemy e) {
        return 2.0;
    }
}
