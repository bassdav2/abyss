package ch.zhaw.abyss.domain;

/**
 * Wartungsdrohne: ruft die Begleitdrohne für eine feste Dauer herbei.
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

    @Override
    public void apply(GameRun run, Player p) {
        p.droneTime = DRONE_SECONDS;
        p.droneCooldown = FIRST_SHOT_DELAY_SECONDS;
        run.emit(GameEvent.at(GameEvent.Type.DRONE, p.x, p.y - EVENT_HEIGHT));
    }
}
