package ch.zhaw.abyss.domain;

/**
 * Überlastung: setzt die Dauer des Tempozuschlags.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class OverdriveEffect implements AbilityEffect {
    /** Dauer der Überlastung in Sekunden ({@value}). */
    private static final int OVERDRIVE_SECONDS = 6;

    @Override
    public void apply(GameRun run, Player p) {
        p.overdriveTime = OVERDRIVE_SECONDS;
        run.emit(GameEvent.at(GameEvent.Type.OVERDRIVE, p.x, p.centerY()));
    }
}
