package ch.zhaw.abyss.ui;

/**
 * Takt des Fensters: misst die Bildzeit und teilt sie in feste Simulationsschritte samt
 * Trefferpause.
 *
 * <p>Muster: Pure Fabrication (trennt den festen Simulationstakt von der Bildwiederholung).
 */
final class SimulationClock {
    /**
     * Längste Bildzeit in Sekunden, die in die Simulation eingeht; längere Pausen werden gekappt.
     */
    private static final double MAX_FRAME_SECONDS = .1;

    /** Nanosekunden je Sekunde. */
    private static final double NANOS_PER_SECOND = 1e9;

    /** Länge eines festen Simulationsschritts in Sekunden (120 Schritte je Sekunde). */
    static final double STEP_SECONDS = 1.0 / 120;

    /** Zeitstempel des vorigen Bildes in Nanosekunden; 0 vor dem ersten Bild. */
    private long previous;

    /**
     * Noch nicht simulierte Spielzeit in Sekunden; nach jedem simulierten Bild unter {@link
     * #STEP_SECONDS}.
     */
    private double accumulator;

    /** Verbleibende Trefferpause in Echtzeit-Sekunden; solange sie über 0 liegt, steht die Welt. */
    private double hitStop;

    /** Gekappte Bildzeit des letzten Bildes in Sekunden (0 bis 0,1). */
    private double lastDt;

    /** Zahl der bisher gemessenen Bilder. */
    private int frames;

    /**
     * Misst die Zeit seit dem vorigen Bild und zählt das Bild; das erste Bild hat die Zeit 0.
     *
     * @param now Zeitstempel des Bildes in Nanosekunden
     * @return Bildzeit in Sekunden, gekappt auf {@value #MAX_FRAME_SECONDS}
     */
    double frameSeconds(long now) {
        if (previous == 0) previous = now;
        double dt = Math.min(MAX_FRAME_SECONDS, (now - previous) / NANOS_PER_SECOND);
        previous = now;
        lastDt = dt;
        frames++;
        return dt;
    }

    /**
     * Schreibt die Spielzeit eines Bildes gut. Läuft eine Trefferpause, zählt sie zuerst um die
     * Bildzeit herunter, und das Bild bringt keine Spielzeit.
     *
     * @param dt Bildzeit in Sekunden
     * @param timeScale Zeitfaktor der Darstellung (1 = Echtzeit)
     */
    void accumulate(double dt, double timeScale) {
        double sim = dt * timeScale;
        if (hitStop > 0) {
            hitStop -= dt;
            sim = 0;
        }
        accumulator += sim;
    }

    /**
     * Ob genug Spielzeit für einen weiteren Simulationsschritt angespart ist.
     *
     * @return {@code true}, solange mindestens {@link #STEP_SECONDS} Sekunden offen sind
     */
    boolean stepDue() {
        return accumulator >= STEP_SECONDS;
    }

    /** Bucht einen ausgeführten Simulationsschritt von der angesparten Spielzeit ab. */
    void consumeStep() {
        accumulator -= STEP_SECONDS;
    }

    /**
     * Verlängert die Trefferpause auf den gewünschten Wert, kürzt sie aber nie.
     *
     * @param requested gewünschte Trefferpause in Sekunden; 0 lässt die laufende Pause unverändert
     */
    void holdHitStop(double requested) {
        hitStop = Math.max(hitStop, requested);
    }

    /**
     * Beendet eine laufende Trefferpause sofort, etwa beim Start oder Fortsetzen eines Tauchgangs.
     */
    void clearHitStop() {
        hitStop = 0;
    }

    /** Verwirft angesparte Spielzeit, solange keine Welt simuliert wird. */
    void resetAccumulator() {
        accumulator = 0;
    }

    /**
     * Liefert die Zahl der bisher gemessenen Bilder für das Startprotokoll.
     *
     * @return Zahl der Bilder seit dem Öffnen des Fensters
     */
    int frames() {
        return frames;
    }

    /**
     * Liefert die Bildzeit des letzten Bildes für das Startprotokoll.
     *
     * @return gekappte Bildzeit in Sekunden
     */
    double lastDt() {
        return lastDt;
    }
}
