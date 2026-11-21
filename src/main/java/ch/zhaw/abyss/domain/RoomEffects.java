package ch.zhaw.abyss.domain;

/**
 * Führt die raumweiten Wirkungen der Wächter auf die Figur: Tintenwolke und Sog, die beide mit dem
 * Raum enden.
 *
 * <p>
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
    private double pullTargetX, pullSpeed, pullRemainingSeconds;

    RoomEffects(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        run.ink = 0;
        pullRemainingSeconds = 0;
    }

    void update(double seconds) {
        run.ink = Math.max(0, run.ink - seconds);
        pullRemainingSeconds = Math.max(0, pullRemainingSeconds - seconds);
    }

    /**
     * Zieht die Figur zu einem Punkt, etwa der Sog der Brutmutter.
     *
     * @param x Zielpunkt
     * @param speed Zuggeschwindigkeit
     * @param seconds Dauer
     */
    void pull(double x, double speed, double seconds) {
        pullTargetX = x;
        pullSpeed = speed;
        pullRemainingSeconds = seconds;
    }

    /**
     * @param player Figur
     * @return zusätzliche horizontale Geschwindigkeit durch einen Sog
     */
    double pullOn(Player player) {
        if (pullRemainingSeconds <= 0 || Math.abs(pullTargetX - player.x) < PULL_DEAD_ZONE)
            return 0;
        return Math.signum(pullTargetX - player.x) * pullSpeed;
    }

    /**
     * @return Stärke der Tintenwolke 0 bis 1
     */
    double inkStrength() {
        return Math.min(1, run.ink / INK_FADE_SECONDS);
    }
}
