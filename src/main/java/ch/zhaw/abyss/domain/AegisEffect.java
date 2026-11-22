package ch.zhaw.abyss.domain;

/**
 * Druckschild: setzt die Schutzdauer der Figur.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class AegisEffect implements AbilityEffect {
    /** Dauer des Druckschilds in Sekunden ({@value}). */
    private static final int SHIELD_SECONDS = 4;

    /**
     * Setzt die Schutzdauer der Figur neu (verlängert nicht) und meldet den Schild.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        p.abilities.shieldTime = SHIELD_SECONDS;
        run.emit(GameEvent.at(GameEvent.Type.SHIELD, p.x, p.centerY()));
    }
}
