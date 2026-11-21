package ch.zhaw.abyss.domain;

/**
 * Führt die raumweiten Wirkungen der Wächter auf die Figur: Tintenwolke und Sog, die beide mit dem
 * Raum enden.
 *
 * <p>Muster: Information Expert (aus {@link GameRun} gelöst), Mitspieler {@link Player}.
 */
final class RoomEffects {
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
        if (pullTime <= 0 || Math.abs(pullX - p.x) < 30) return 0;
        return Math.signum(pullX - p.x) * pullSpeed;
    }

    /**
     * @return Stärke der Tintenwolke 0 bis 1
     */
    double inkStrength() {
        return Math.min(1, run.ink / .6);
    }
}
