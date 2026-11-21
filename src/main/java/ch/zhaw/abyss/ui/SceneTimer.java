package ch.zhaw.abyss.ui;

/**
 * Uhr einer Zwischenszene (Auftakt oder Siegesszene): zählt die Sekunden, solange die Szene läuft.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class SceneTimer {
    // Sekunden in der Szene; negativ, solange sie nicht läuft.
    private double seconds = -1;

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
        seconds = -1;
    }

    void advance(double dt) {
        seconds += dt;
    }

    double seconds() {
        return seconds;
    }
}
