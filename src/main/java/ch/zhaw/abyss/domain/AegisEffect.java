package ch.zhaw.abyss.domain;

/**
 * Druckschild: setzt die Schutzdauer der Figur.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class AegisEffect implements AbilityEffect {
    /** Dauer des Druckschilds in Sekunden ({@value}). */
    private static final int SHIELD_SECONDS = 4;

    @Override
    public void apply(GameRun run, Player p) {
        p.shieldTime = SHIELD_SECONDS;
        run.emit(GameEvent.at(GameEvent.Type.SHIELD, p.x, p.centerY()));
    }
}
