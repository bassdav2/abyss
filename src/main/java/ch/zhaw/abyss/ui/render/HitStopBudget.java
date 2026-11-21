package ch.zhaw.abyss.ui.render;

/**
 * Begrenzt die Trefferpausen auf einen kleinen Anteil der Spielzeit: ein Budget, das sich mit der
 * Uhr des Renderers auffüllt, und ein Mindestabstand zwischen zwei Pausen. Überlebt {@link
 * WorldRenderer#clearEffects()}.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class HitStopBudget {
    /** Höchster Anteil der Spielzeit, den Trefferpausen anhalten dürfen (0 bis 1). */
    static final double HIT_STOP_SHARE = .03;

    /** Grösstes Budget an Trefferpausen in Sekunden; zugleich der Startwert. */
    private static final double MAX_BUDGET_SECONDS = .12;

    /** Mindestabstand zweier gewährter Trefferpausen in Sekunden der Uhr des Renderers. */
    private static final double MIN_GAP_SECONDS = .25;

    /** Zeitpunkt der Uhr des Renderers in Sekunden, ab dem die nächste Trefferpause erlaubt ist. */
    private double hitStopReady;

    /** Verfügbares Budget an Trefferpausen in Sekunden; füllt sich mit der Spielzeit auf. */
    private double hitStopBudget = MAX_BUDGET_SECONDS;

    /**
     * Füllt das Budget mit der vergangenen Zeit auf, höchstens bis {@link #MAX_BUDGET_SECONDS}.
     *
     * @param dt reale Sekunden seit dem letzten Aufruf
     */
    void update(double dt) {
        hitStopBudget = Math.min(MAX_BUDGET_SECONDS, hitStopBudget + HIT_STOP_SHARE * dt);
    }

    /**
     * Gewährt eine Trefferpause, wenn sie positiv ist, der Mindestabstand verstrichen ist und das
     * Budget reicht; zieht sie dann vom Budget ab und setzt den nächsten frühesten Zeitpunkt.
     *
     * @param value angeforderte Pause in Sekunden; der Aufrufer hat die Anforderung schon gelöscht
     * @param time Uhr des Renderers in Sekunden
     * @return gewährte Pause in Sekunden, sonst 0
     */
    double take(double value, double time) {
        // Trefferpausen geben Wucht, im Schwarm stünde aber fast jedes Bild still. Ein Budget
        // erlaubt im Dauerfeuer höchstens 3 % Stillstand; der erste Treffer eines Kampfes sitzt.
        if (value <= 0 || time < hitStopReady || hitStopBudget < value) return 0;
        hitStopBudget -= value;
        hitStopReady = time + MIN_GAP_SECONDS;
        return value;
    }
}
