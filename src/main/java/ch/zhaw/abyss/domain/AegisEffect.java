package ch.zhaw.abyss.domain;

/**
 * Druckschild: setzt die Schutzdauer der Figur.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class AegisEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        p.shieldTime = 4;
        run.emit(GameEvent.at(GameEvent.Type.SHIELD, p.x, p.centerY()));
    }
}
