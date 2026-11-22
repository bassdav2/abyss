package ch.zhaw.abyss.domain;

/**
 * Wirkung einer Anlagenart der Raumtechnik auf Figur und Gegner.
 *
 * <p>Nicht zuständig für den Takt der Anlage ({@link Fixture}) und für die Reihenfolge der Anlagen
 * ({@link Machinery}). Die Merker {@code struck}, {@code hitEnemies} und {@code cooldown} liegen in
 * der {@link Fixture}; eine Strategie hält selbst keinen Zustand und wird von allen Anlagen ihrer
 * Art geteilt.
 *
 * <p>Muster: Strategie (Schnittstelle der Strategie), Kontext {@link Machinery}, konkrete
 * Strategien {@link Conveyor}, {@link Fan}, {@link Vent}, {@link Press} und {@link LaserMechanism};
 * der Notschalter bekommt das Null-Objekt {@link #NONE}. Zustandslos.
 */
interface FixtureMechanism {
    /** Null-Objekt für Anlagen ohne Schub und ohne Wirkung je Schritt (Notschalter). */
    FixtureMechanism NONE = new FixtureMechanism() {};

    /** Dauer, die ein Treffer der Raumtechnik den Kern eines Wächters freilegt, in Sekunden. */
    double CORE_EXPOSED_SECONDS = 1.6;

    /** Zahlwert des Ereignisses {@code "EXPOSED"}: keiner. */
    int EXPOSED_EVENT_AMOUNT = 0;

    /**
     * Addiert den Schub dieser Anlage auf eine Figur zur bisherigen Summe. Ohne Schub kommt die
     * Summe unverändert zurück; es wird dann nichts addiert.
     *
     * @param m Anlage
     * @param a Figur oder Gegner
     * @param push bisherige Summe des Schubs in Welteinheiten pro Sekunde
     * @return neue Summe in Welteinheiten pro Sekunde
     */
    default double push(Fixture m, Actor a, double push) {
        return push;
    }

    /**
     * @return {@code true}, wenn die Anlage nach dem Sichern des Raums ruht (Presse, Wind, Laser)
     */
    default boolean restsAfterClear() {
        return false;
    }

    /**
     * Wendet die Wirkung der Anlage für einen Simulationsschritt an; läuft nach dem Takt und der
     * Ruhe nach dem Sichern.
     *
     * @param m Anlage
     * @param run laufender Tauchgang
     */
    default void update(Fixture m, GameRun run) {}

    /**
     * Ein Treffer der Raumtechnik legt den Kern eines Wächters kurz frei und meldet {@code
     * "EXPOSED"}, wenn das gelingt. Gemeinsame Hilfe von {@link Press} und {@link LaserMechanism}.
     *
     * @param run laufender Tauchgang, empfängt das Ereignis
     * @param e getroffener Gegner; tote und erscheinende Gegner bleiben unberührt
     */
    static void expose(GameRun run, Enemy e) {
        if (!e.alive() || e.state == Enemy.State.SPAWNING) return;
        if (e.expose(Enemy.State.RECOVER, CORE_EXPOSED_SECONDS))
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            e.x,
                            e.centerY(),
                            EXPOSED_EVENT_AMOUNT,
                            "EXPOSED"));
    }
}
