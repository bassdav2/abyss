package ch.zhaw.abyss.domain;

/**
 * Sonarpuls: markiert alle lebenden Gegner des Raums.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class SonarEffect implements AbilityEffect {
    /** Dauer der Markierung in Sekunden ({@value}). */
    private static final int MARK_SECONDS = 6;

    /** Gemeldeter Radius des Sonarpulses in Welteinheiten ({@value}). */
    private static final int EVENT_RADIUS = 1200;

    /**
     * Markiert jeden lebenden Gegner des Raums und meldet den Puls.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        for (var e : run.enemies) if (e.alive()) e.statuses.apply(Status.MARK, MARK_SECONDS);
        run.emit(new GameEvent(GameEvent.Type.SONAR, p.x, p.centerY(), EVENT_RADIUS, ""));
    }
}
