package ch.zhaw.abyss.domain;

/**
 * Führt die raumweiten Wirkungen der Wächter auf die Figur: Tintenwolke und Sog, die beide
 * abklingen und spätestens mit dem Raum enden.
 *
 * <p>Die Restdauer der Tintenwolke steht im Feld {@link #ink}; die Brutmutter setzt sie dort, diese
 * Klasse lässt sie abklingen und leitet ihre Stärke ab.
 *
 * <p>Muster: Information Expert (Restdauer von Tintenwolke und Sog), Mitspieler {@link Player}.
 */
final class RoomEffects {
    /** Abstand zum Zielpunkt in Welteinheiten, unter dem der Sog die Figur nicht mehr zieht. */
    private static final int PULL_DEAD_ZONE = 30;

    /** Letzte Sekunden der Tintenwolke, in denen ihre Stärke von 1 auf 0 fällt. */
    private static final double INK_FADE_SECONDS = .6;

    /** Tauchgang, der diese Wirkungen besitzt. Ohne Leser; bleibt wegen des Konstruktors. */
    private final GameRun run;

    /**
     * Tintenwolke der Brutmutter: verbleibende Sekunden Dunkelheit, mindestens 0. Die Brutmutter
     * setzt den Wert ({@link BroodInk}), {@link #update} lässt ihn abklingen.
     */
    double ink;

    /** Zielpunkt des Sogs: horizontale Position in Welteinheiten. */
    private double pullTargetX;

    /** Zuggeschwindigkeit des Sogs in Welteinheiten je Sekunde, ohne Vorzeichen. */
    private double pullSpeed;

    /** Verbleibende Dauer des Sogs in Sekunden; 0 ohne Sog. */
    private double pullRemainingSeconds;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    RoomEffects(GameRun run) {
        this.run = run;
    }

    /** Beendet Tintenwolke und Sog für den neu betretenen Raum. */
    void enterRoom() {
        ink = 0;
        pullRemainingSeconds = 0;
    }

    /**
     * Lässt Tintenwolke und Sog abklingen; beide Restdauern enden bei 0. Läuft in jedem Schritt,
     * auch im gesicherten Raum.
     *
     * @param seconds Schrittweite in Sekunden
     */
    void update(double seconds) {
        ink = Math.max(0, ink - seconds);
        pullRemainingSeconds = Math.max(0, pullRemainingSeconds - seconds);
    }

    /**
     * Zieht die Figur zu einem Punkt, etwa der Sog der Brutmutter. Ein laufender Sog wird ersetzt,
     * nicht verlängert.
     *
     * @param x Zielpunkt: horizontale Position in Welteinheiten
     * @param speed Zuggeschwindigkeit in Welteinheiten je Sekunde
     * @param seconds Dauer in Sekunden
     */
    void pull(double x, double speed, double seconds) {
        pullTargetX = x;
        pullSpeed = speed;
        pullRemainingSeconds = seconds;
    }

    /**
     * Liefert den Beitrag des Sogs zur Geschwindigkeit der Figur.
     *
     * @param player Figur
     * @return zusätzliche horizontale Geschwindigkeit in Welteinheiten je Sekunde, zum Zielpunkt
     *     gerichtet; 0 ohne Sog und näher als {@value #PULL_DEAD_ZONE} Welteinheiten am Zielpunkt
     */
    double pullOn(Player player) {
        if (pullRemainingSeconds <= 0 || Math.abs(pullTargetX - player.x) < PULL_DEAD_ZONE)
            return 0;
        return Math.signum(pullTargetX - player.x) * pullSpeed;
    }

    /**
     * Liefert die Stärke der Tintenwolke: voll, solange mehr als {@value #INK_FADE_SECONDS}
     * Sekunden bleiben, danach linear fallend.
     *
     * @return Stärke der Tintenwolke 0 bis 1
     */
    double inkStrength() {
        return Math.min(1, ink / INK_FADE_SECONDS);
    }
}
