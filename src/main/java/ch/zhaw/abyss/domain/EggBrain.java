package ch.zhaw.abyss.domain;

/**
 * Brutei: liegt am Boden und schlüpft nach kurzer Zeit zu drei Rostmilben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class EggBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {}

    @Override
    boolean ready(Enemy e, GameRun run) {
        return false;
    }

    @Override
    double windupTime(Enemy e) {
        return 1;
    }

    @Override
    void spawned(Enemy e, GameRun run) {
        Enemy mother = null;
        for (var other : run.enemies) if (other.id == e.parentId && other.alive()) mother = other;
        var parent = mother != null ? mother : e;
        for (int i = -1; i <= 1; i++)
            run.summon(EnemyKind.MITE, e.x + i * 26, GameRun.FLOOR, parent);
        run.emit(new GameEvent(GameEvent.Type.SPAWN, e.x, e.y, EnemyKind.EGG.ordinal(), "hatch"));
        e.escaped = true;
    }
}
