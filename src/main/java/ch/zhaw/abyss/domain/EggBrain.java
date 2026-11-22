package ch.zhaw.abyss.domain;

/**
 * Verhalten des Bruteis, eines ortsfesten Gegners ohne Angriff: liegt während seines Auftritts am
 * Boden und schlüpft an dessen Ende zu drei Rostmilben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class EggBrain extends Brain {
    /**
     * Ausholzeit in Sekunden, die die Schablone verlangt ({@value}); ohne Wirkung, weil das Ei nie
     * ausholt.
     */
    private static final int UNUSED_WINDUP_SECONDS = 1;

    /** Abstand zwischen zwei geschlüpften Rostmilben in Welteinheiten ({@value}). */
    private static final int HATCHLING_SPACING = 26;

    /** Tut nichts: Ein Ei bewegt sich nicht. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {}

    /** Holt nie aus. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return false;
    }

    /** Ausholzeit in Sekunden; nie gebraucht, weil {@link #ready} nie zustimmt. */
    @Override
    double windupTime(Enemy enemy) {
        return UNUSED_WINDUP_SECONDS;
    }

    /**
     * Lässt das Ei am Ende seines Auftritts schlüpfen: drei Rostmilben nebeneinander auf dem Boden,
     * danach das Ereignis {@code SPAWN} mit dem Zusatz {@code "hatch"}. Die Milben zählen zur Brut
     * des Gegners, der das Ei gelegt hat, solange er lebt, sonst zur Brut des Eis. Jede Milbe
     * verbraucht eine Kennung des Tauchgangs und meldet selbst {@code SPAWN}. Zuletzt gilt das Ei
     * als entkommen: Es verschwindet ohne Abschuss.
     */
    @Override
    void spawned(Enemy enemy, GameRun run) {
        Enemy mother = null;
        for (var other : run.enemies)
            if (other.id == enemy.parentId && other.alive()) mother = other;
        var parent = mother != null ? mother : enemy;
        for (int i = -1; i <= 1; i++)
            run.spawner.summon(
                    EnemyKind.MITE, enemy.x + i * HATCHLING_SPACING, WorldGeometry.FLOOR, parent);
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN, enemy.x, enemy.y, EnemyKind.EGG.ordinal(), "hatch"));
        enemy.escaped = true;
    }
}
