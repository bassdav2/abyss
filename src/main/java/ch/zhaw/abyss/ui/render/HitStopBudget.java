package ch.zhaw.abyss.ui.render;

/**
 * Begrenzt die Trefferpausen auf einen kleinen Anteil der Spielzeit: ein Budget, das sich mit der
 * Uhr des Renderers auffüllt, und ein Mindestabstand zwischen zwei Pausen. Überlebt {@link
 * WorldRenderer#clearEffects()}.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class HitStopBudget {
    /** Höchster Anteil der Spielzeit, den Trefferpausen anhalten dürfen. */
    static final double HIT_STOP_SHARE = .03;

    /** Grösstes Budget an Trefferpausen in Sekunden; zugleich der Startwert. */
    private static final double MAX_BUDGET_SECONDS = .12;

    /** Mindestabstand zweier gewährter Trefferpausen in Sekunden der Uhr des Renderers. */
    private static final double MIN_GAP_SECONDS = .25;

    /** Zeitpunkt der Uhr des Renderers in Sekunden, ab dem die nächste Trefferpause erlaubt ist. */
    private double hitStopReady;

    /** Verfügbares Budget an Trefferpausen in Sekunden; füllt sich mit der Spielzeit auf. */
    private double hitStopBudget = MAX_BUDGET_SECONDS;

    void update(double dt) {
        hitStopBudget = Math.min(MAX_BUDGET_SECONDS, hitStopBudget + HIT_STOP_SHARE * dt);
    }

    double take(double value, double time) {
        // Trefferpausen geben Wucht, im Schwarm stünde aber fast jedes Bild still. Ein Budget
        // erlaubt im Dauerfeuer höchstens 3 % Stillstand; der erste Treffer eines Kampfes sitzt.
        if (value <= 0 || time < hitStopReady || hitStopBudget < value) return 0;
        hitStopBudget -= value;
        hitStopReady = time + MIN_GAP_SECONDS;
        return value;
    }
}
