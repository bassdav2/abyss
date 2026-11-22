package ch.zhaw.abyss.domain;

/**
 * Wartungsdrohne: ruft die Begleitdrohne für eine feste Dauer herbei.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class DroneEffect implements AbilityEffect {
    /** Einsatzdauer der Drohne in Sekunden ({@value}). */
    private static final int DRONE_SECONDS = 12;

    /** Wartezeit bis zum ersten Schuss in Sekunden ({@value}). */
    private static final double FIRST_SHOT_DELAY_SECONDS = .3;

    /** Höhe des Ereignisankers über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_HEIGHT = 150;

    /**
     * Setzt Einsatzdauer und Wartezeit bis zum ersten Schuss der Begleitdrohne neu und meldet sie.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        p.abilities.droneTime = DRONE_SECONDS;
        p.abilities.droneCooldown = FIRST_SHOT_DELAY_SECONDS;
        run.emit(GameEvent.at(GameEvent.Type.DRONE, p.x, p.y - EVENT_HEIGHT));
    }
}
