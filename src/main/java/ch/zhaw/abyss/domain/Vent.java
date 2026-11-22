package ch.zhaw.abyss.domain;

/**
 * Dampfdüse: schleudert die Figur oder sonst den ersten Gegner, der auf ihr steht, nach oben.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Vent implements FixtureMechanism {
    /**
     * Senkrechte Startgeschwindigkeit der Figur in Welteinheiten pro Sekunde (negativ: nach oben).
     */
    private static final int PLAYER_LAUNCH_VELOCITY = -1320;

    /**
     * Senkrechte Startgeschwindigkeit eines Gegners in Welteinheiten pro Sekunde (negativ: nach
     * oben).
     */
    private static final int ENEMY_LAUNCH_VELOCITY = -950;

    /** Ruhezeit der Düse nach einem Start in Sekunden. */
    private static final double COOLDOWN_SECONDS = .9;

    /**
     * Zahlwert des Ereignisses {@code "VENT"}, wenn die Figur startet (die Oberfläche schüttelt).
     */
    private static final int PLAYER_EVENT_AMOUNT = 1;

    /** Zahlwert des Ereignisses {@code "VENT"}, wenn ein Gegner startet. */
    private static final int ENEMY_EVENT_AMOUNT = 0;

    /**
     * Startet, wenn die Düse bereit ist, zuerst die Figur, falls sie am Boden über der Düse steht
     * und nicht steigt; sonst den ersten lebenden, nicht fliegenden Gegner am Boden über der Düse
     * in Listenreihenfolge. Je Schritt startet höchstens eine Figur; danach ruht die Düse und
     * meldet {@code "VENT"}.
     *
     * @param m Dampfdüse
     * @param run laufender Tauchgang
     */
    @Override
    public void update(Fixture m, GameRun run) {
        if (!m.active()) return;
        var p = run.player;
        if (p.grounded && p.platform == null && m.covers(p.x) && p.vy >= 0) {
            p.vy = PLAYER_LAUNCH_VELOCITY;
            p.grounded = false;
            p.moves.slamming = false;
            m.cooldown = COOLDOWN_SECONDS;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            m.x(),
                            WorldGeometry.FLOOR,
                            PLAYER_EVENT_AMOUNT,
                            "VENT"));
            return;
        }
        for (var e : run.enemies)
            if (e.alive() && !e.flying() && e.grounded && e.platform == null && m.covers(e.x)) {
                e.vy = ENEMY_LAUNCH_VELOCITY;
                e.grounded = false;
                m.cooldown = COOLDOWN_SECONDS;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.MACHINE,
                                m.x(),
                                WorldGeometry.FLOOR,
                                ENEMY_EVENT_AMOUNT,
                                "VENT"));
                return;
            }
    }
}
