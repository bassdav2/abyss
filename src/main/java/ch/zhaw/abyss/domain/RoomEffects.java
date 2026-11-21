package ch.zhaw.abyss.domain;

/**
 * Führt die raumweiten Wirkungen der Wächter auf die Figur: Tintenwolke und Sog, die beide mit dem
 * Raum enden.
 *
 * <p>Muster: Information Expert (aus {@link GameRun} gelöst), Mitspieler {@link Player}.
 */
final class RoomEffects {
    /** Abstand zum Zielpunkt in Welteinheiten, unter dem der Sog die Figur nicht mehr zieht. */
    private static final int PULL_DEAD_ZONE = 30;

    /** Letzte Sekunden der Tintenwolke, in denen ihre Stärke von 1 auf 0 fällt. */
    private static final double INK_FADE_SECONDS = .6;

    private final GameRun run;

    /** Sog: Zielpunkt, Stärke und verbleibende Dauer eines Zugs auf die Figur. */
    private double pullX, pullSpeed, pullTime;

    RoomEffects(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        run.ink = 0;
        pullTime = 0;
    }

    void update(double seconds) {
        run.ink = Math.max(0, run.ink - seconds);
        pullTime = Math.max(0, pullTime - seconds);
    }

    /**
     * Zieht die Figur zu einem Punkt, etwa der Sog der Brutmutter.
     *
     * @param x Zielpunkt
     * @param speed Zuggeschwindigkeit
     * @param seconds Dauer
     */
    void pull(double x, double speed, double seconds) {
        pullX = x;
        pullSpeed = speed;
        pullTime = seconds;
    }

    /**
     * @param p Figur
     * @return zusätzliche horizontale Geschwindigkeit durch einen Sog
     */
    double pullOn(Player p) {
        if (pullTime <= 0 || Math.abs(pullX - p.x) < PULL_DEAD_ZONE) return 0;
        return Math.signum(pullX - p.x) * pullSpeed;
    }

    /**
     * @return Stärke der Tintenwolke 0 bis 1
     */
    double inkStrength() {
        return Math.min(1, run.ink / INK_FADE_SECONDS);
    }
}
