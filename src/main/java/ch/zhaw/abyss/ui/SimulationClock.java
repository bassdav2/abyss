package ch.zhaw.abyss.ui;

/**
 * Takt des Fensters: misst die Bildzeit und teilt sie in feste Simulationsschritte samt
 * Trefferpause.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class SimulationClock {
    /**
     * Längste Bildzeit in Sekunden, die in die Simulation eingeht; längere Pausen werden gekappt.
     */
    private static final double MAX_FRAME_SECONDS = .1;

    /** Nanosekunden je Sekunde. */
    private static final double NANOS_PER_SECOND = 1e9;

    static final double STEP = 1.0 / 120;
    private long previous;
    private double accumulator, hitStop, lastDt;
    private int frames;

    double frameSeconds(long now) {
        if (previous == 0) previous = now;
        double dt = Math.min(MAX_FRAME_SECONDS, (now - previous) / NANOS_PER_SECOND);
        previous = now;
        lastDt = dt;
        frames++;
        return dt;
    }

    void accumulate(double dt, double timeScale) {
        double sim = dt * timeScale;
        if (hitStop > 0) {
            hitStop -= dt;
            sim = 0;
        }
        accumulator += sim;
    }

    boolean stepDue() {
        return accumulator >= STEP;
    }

    void consumeStep() {
        accumulator -= STEP;
    }

    void holdHitStop(double requested) {
        hitStop = Math.max(hitStop, requested);
    }

    void clearHitStop() {
        hitStop = 0;
    }

    void resetAccumulator() {
        accumulator = 0;
    }

    int frames() {
        return frames;
    }

    double lastDt() {
        return lastDt;
    }
}
