package ch.zhaw.abyss.domain;

/**
 * Wirkung einer Anlagenart der Raumtechnik auf Figur und Gegner.
 *
 * <p>Muster: Strategie (Strategie), Kontext {@link Machinery}, konkrete Strategien {@link
 * Conveyor}, {@link Fan}, {@link Vent}, {@link Press} und {@link LaserMechanism}; der Notschalter
 * bekommt das Null-Objekt {@link #NONE}. Zustandslos.
 */
interface FixtureMechanism {
    /** Null-Objekt für Anlagen ohne Schub und ohne Wirkung je Schritt (Notschalter). */
    FixtureMechanism NONE = new FixtureMechanism() {};

    /** Dauer, die ein Treffer der Raumtechnik den Kern eines Wächters freilegt, in Sekunden. */
    double CORE_EXPOSED_SECONDS = 1.6;

    /** Zahlwert des Ereignisses {@code "EXPOSED"}: keiner. */
    int EXPOSED_EVENT_AMOUNT = 0;

    default double push(Fixture m, Actor a, double push) {
        return push;
    }

    default boolean restsAfterClear() {
        return false;
    }

    default void update(Fixture m, GameRun run) {}

    /** Ein Treffer der Raumtechnik legt den Kern eines Wächters kurz frei. */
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
