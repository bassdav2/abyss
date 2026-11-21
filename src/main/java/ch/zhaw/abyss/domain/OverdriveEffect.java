package ch.zhaw.abyss.domain;

/**
 * Überlastung: setzt die Dauer des Tempozuschlags.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class OverdriveEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        p.overdriveTime = 6;
        run.emit(GameEvent.at(GameEvent.Type.OVERDRIVE, p.x, p.centerY()));
    }
}
