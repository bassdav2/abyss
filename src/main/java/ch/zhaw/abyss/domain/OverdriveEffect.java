package ch.zhaw.abyss.domain;

/**
 * Überlastung: setzt die Dauer des Tempozuschlags.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class OverdriveEffect implements AbilityEffect {
    /** Dauer der Überlastung in Sekunden ({@value}). */
    private static final int OVERDRIVE_SECONDS = 6;

    /**
     * Setzt die Dauer der Überlastung neu (verlängert nicht) und meldet sie.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        p.abilities.overdriveTime = OVERDRIVE_SECONDS;
        run.emit(GameEvent.at(GameEvent.Type.OVERDRIVE, p.x, p.centerY()));
    }
}
