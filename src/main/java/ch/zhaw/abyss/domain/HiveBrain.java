package ch.zhaw.abyss.domain;

/**
 * Brutnest: speit im Takt Milben aus, bis es zerstört ist.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class HiveBrain extends Brain {
    @Override
    void idle(Enemy e, GameRun run, double dt) {
        e.vx = 0;
    }

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.face(e, run);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        if (minions(e, run) < run.hiveBrood()) return true;
        e.actionCooldown = .6;
        return false;
    }

    @Override
    double windupTime(Enemy e) {
        return .9;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        var kind = run.escalation() > 0 && e.attacks % 3 == 2 ? EnemyKind.FUSE : EnemyKind.MITE;
        double side = e.attacks % 2 == 0 ? -1 : 1;
        run.summon(kind, e.x + side * 40, GameRun.FLOOR, e);
        run.emit(new GameEvent(GameEvent.Type.SPAWN, e.x, e.y - 20, kind.ordinal(), "vent"));
    }

    @Override
    double recoverTime(Enemy e) {
        return .4;
    }

    @Override
    double cooldown(Enemy e) {
        // aux hält die Eskalation beim Erscheinen: tiefe Nester brüten schneller.
        return e.aux > 10 ? 1.5 : 2.2;
    }

    @Override
    void spawned(Enemy e, GameRun run) {
        e.aux = run.escalation();
    }
}
