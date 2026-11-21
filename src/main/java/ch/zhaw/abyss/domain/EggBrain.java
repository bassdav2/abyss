package ch.zhaw.abyss.domain;

/**
 * Brutei: liegt am Boden und schlüpft nach kurzer Zeit zu drei Rostmilben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class EggBrain extends Brain {
    /**
     * Ausholzeit in Sekunden, die die Schablone verlangt ({@value}); ohne Wirkung, weil das Ei nie
     * ausholt.
     */
    private static final int UNUSED_WINDUP_SECONDS = 1;

    /** Abstand zwischen zwei geschlüpften Rostmilben in Welteinheiten ({@value}). */
    private static final int HATCHLING_SPACING = 26;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {}

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return false;
    }

    @Override
    double windupTime(Enemy enemy) {
        return UNUSED_WINDUP_SECONDS;
    }

    @Override
    void spawned(Enemy enemy, GameRun run) {
        Enemy mother = null;
        for (var other : run.enemies)
            if (other.id == enemy.parentId && other.alive()) mother = other;
        var parent = mother != null ? mother : enemy;
        for (int i = -1; i <= 1; i++)
            run.summon(EnemyKind.MITE, enemy.x + i * HATCHLING_SPACING, GameRun.FLOOR, parent);
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN, enemy.x, enemy.y, EnemyKind.EGG.ordinal(), "hatch"));
        enemy.escaped = true;
    }
}
