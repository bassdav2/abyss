package ch.zhaw.abyss.domain;

/**
 * Ein Zustand des Kampfzyklus: führt für einen Gegner, der sich gerade in diesem Zustand befindet,
 * einen Simulationsschritt aus.
 *
 * <p>Der Zustand entscheidet, wann ein Haken von {@link Brain} läuft; die Art des Gegners
 * entscheidet, was der Haken tut. Zustandslos: je Zustand gibt es ein geteiltes Exemplar, alles
 * Veränderliche liegt am {@link Enemy}. Nicht zuständig für Ein- und Austrittsaktionen: {@code
 * Enemy.state} wird auch von aussen gesetzt.
 *
 * <p>Muster: State (Zustand), Mitspieler {@link Brain} (Kontext).
 */
interface BrainState {
    /**
     * Führt einen Simulationsschritt in diesem Zustand aus.
     *
     * @param brain Verhalten der Gegnerart, dessen Haken der Zustand aufruft
     * @param enemy gesteuerter Gegner
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    void update(Brain brain, Enemy enemy, GameRun run, double seconds);
}
