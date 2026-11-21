package ch.zhaw.abyss.ui;

/**
 * Uhr einer Zwischenszene (Auftakt oder Siegesszene): zählt die Sekunden, solange die Szene läuft.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class SceneTimer {
    /** Sekundenwert, solange die Szene nicht läuft. */
    private static final int NOT_PLAYING_SECONDS = -1;

    // Sekunden in der Szene; negativ, solange sie nicht läuft.
    private double seconds = NOT_PLAYING_SECONDS;

    boolean playing() {
        return seconds >= 0;
    }

    boolean stopped() {
        return seconds < 0;
    }

    void start() {
        seconds = 0;
    }

    void stop() {
        seconds = NOT_PLAYING_SECONDS;
    }

    void advance(double dt) {
        seconds += dt;
    }

    double seconds() {
        return seconds;
    }
}
