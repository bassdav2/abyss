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
    void idle(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = 0;
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        if (minions(enemy, run) < run.hiveBrood()) return true;
        enemy.actionCooldown = .6;
        return false;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .9;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        var kind = run.escalation() > 0 && enemy.attacks % 3 == 2 ? EnemyKind.FUSE : EnemyKind.MITE;
        double side = enemy.attacks % 2 == 0 ? -1 : 1;
        run.summon(kind, enemy.x + side * 40, GameRun.FLOOR, enemy);
        run.emit(
                new GameEvent(GameEvent.Type.SPAWN, enemy.x, enemy.y - 20, kind.ordinal(), "vent"));
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .4;
    }

    @Override
    double cooldown(Enemy enemy) {
        // aux hält die Eskalation beim Erscheinen: tiefe Nester brüten schneller.
        return enemy.aux > 10 ? 1.5 : 2.2;
    }

    @Override
    void spawned(Enemy enemy, GameRun run) {
        enemy.aux = run.escalation();
    }
}
