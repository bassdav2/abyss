package ch.zhaw.abyss.ui;

/**
 * Uhr einer Zwischenszene (Auftakt oder Siegesszene): zählt die Sekunden, solange die Szene läuft.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class SceneTimer {
    /** Sekundenwert, solange die Szene nicht läuft. */
    private static final int NOT_PLAYING_SECONDS = -1;

    /** Sekunden seit Beginn der Szene; {@value #NOT_PLAYING_SECONDS}, solange sie nicht läuft. */
    private double seconds = NOT_PLAYING_SECONDS;

    /**
     * Ob die Szene läuft.
     *
     * @return {@code true} ab {@link #start()} bis {@link #stop()}
     */
    boolean playing() {
        return seconds >= 0;
    }

    /**
     * Ob die Szene nicht läuft; Gegenteil von {@link #playing()}.
     *
     * @return {@code true} vor dem ersten {@link #start()} und nach {@link #stop()}
     */
    boolean stopped() {
        return seconds < 0;
    }

    /** Startet die Szene bei 0 Sekunden, auch wenn sie schon läuft. */
    void start() {
        seconds = 0;
    }

    /** Hält die Szene an; danach gilt sie als nicht laufend. */
    void stop() {
        seconds = NOT_PLAYING_SECONDS;
    }

    /**
     * Zählt die Bildzeit zur Szene hinzu; der Aufrufer ruft dies nur, solange die Szene läuft.
     *
     * @param dt Bildzeit in Sekunden
     */
    void advance(double dt) {
        seconds += dt;
    }

    /**
     * Liefert die Zeit in der Szene.
     *
     * @return Sekunden seit Beginn der Szene; negativ, solange sie nicht läuft
     */
    double seconds() {
        return seconds;
    }
}
