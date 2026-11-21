package ch.zhaw.abyss.ui.render;

/**
 * Seitlich folgende Kamera in Pixelkoordinaten mit Vorausblick und Wackeln nach dem Trauma-Modell.
 * Rein darstellend; die Kamera beeinflusst keine Spielregeln.
 *
 * <p>Muster: Information Expert (kennt Lage, Ziel und Trauma und leitet daraus den Bildausschnitt
 * ab).
 */
public final class Camera {
    /** Vorausblick in Blickrichtung in Pixeln. */
    private static final int LOOK_AHEAD_PX = 34;

    /** Folgerate der Kamera zum Ziel je Sekunde (exponentielle Annäherung). */
    private static final double FOLLOW_RATE_PER_SECOND = 5.5;

    /** Abbau des Traumas je Sekunde. */
    private static final double TRAUMA_DECAY_PER_SECOND = 1.6;

    /** Grösster Wackelausschlag bei vollem Trauma in Pixeln, vor dem Faktor der Einstellungen. */
    private static final int MAX_SHAKE_PX = 7;

    /** Schnelle Wackelfrequenz waagrecht in Bogenmass je Sekunde. */
    private static final int SHAKE_X_FAST_RADIANS_PER_SECOND = 91;

    /** Langsame Wackelfrequenz waagrecht in Bogenmass je Sekunde. */
    private static final int SHAKE_X_SLOW_RADIANS_PER_SECOND = 37;

    /** Schnelle Wackelfrequenz senkrecht in Bogenmass je Sekunde. */
    private static final int SHAKE_Y_FAST_RADIANS_PER_SECOND = 83;

    /** Langsame Wackelfrequenz senkrecht in Bogenmass je Sekunde. */
    private static final int SHAKE_Y_SLOW_RADIANS_PER_SECOND = 29;

    /** Anteil der schnellen Schwingung am Wackeln. */
    private static final double SHAKE_FAST_SHARE = .6;

    /** Anteil der langsamen Schwingung am Wackeln. */
    private static final double SHAKE_SLOW_SHARE = .4;

    /** Senkrechtes Wackeln als Faktor des waagrechten Ausschlags. */
    private static final double SHAKE_VERTICAL_FACTOR = .7;

    private double x, target, trauma, time;
    private double shakeX, shakeY;

    /** Baut eine Kamera an der linken Raumkante, ohne Trauma und ohne Wackeln. */
    public Camera() {}

    /**
     * Folgt einer Zielposition weich.
     *
     * @param focusX Fokus in Pixeln (etwa die Spielfigur)
     * @param facing Blickrichtung für den Vorausblick
     * @param roomWidth Raumbreite in Pixeln
     * @param viewWidth Bildbreite in Pixeln
     * @param dt Sekunden
     * @param shakeScale Faktor aus den Einstellungen, 0 schaltet Wackeln ab
     */
    public void follow(
            double focusX, int facing, int roomWidth, int viewWidth, double dt, double shakeScale) {
        time += dt;
        target =
                clamp(
                        focusX - viewWidth / 2.0 + facing * LOOK_AHEAD_PX,
                        0,
                        Math.max(0, roomWidth - viewWidth));
        x += (target - x) * (1 - Math.exp(-FOLLOW_RATE_PER_SECOND * dt));
        x = clamp(x, 0, Math.max(0, roomWidth - viewWidth));
        trauma = Math.max(0, trauma - dt * TRAUMA_DECAY_PER_SECOND);
        double amount = trauma * trauma * MAX_SHAKE_PX * shakeScale;
        shakeX =
                amount
                        * (Math.sin(time * SHAKE_X_FAST_RADIANS_PER_SECOND) * SHAKE_FAST_SHARE
                                + Math.sin(time * SHAKE_X_SLOW_RADIANS_PER_SECOND)
                                        * SHAKE_SLOW_SHARE);
        shakeY =
                amount
                        * (Math.cos(time * SHAKE_Y_FAST_RADIANS_PER_SECOND) * SHAKE_FAST_SHARE
                                + Math.sin(time * SHAKE_Y_SLOW_RADIANS_PER_SECOND)
                                        * SHAKE_SLOW_SHARE)
                        * SHAKE_VERTICAL_FACTOR;
    }

    /**
     * Springt ohne Übergang auf eine Position, etwa beim Raumwechsel.
     *
     * @param focusX Fokus in Pixeln
     * @param roomWidth Raumbreite
     * @param viewWidth Bildbreite
     */
    public void snap(double focusX, int roomWidth, int viewWidth) {
        x = clamp(focusX - viewWidth / 2.0, 0, Math.max(0, roomWidth - viewWidth));
        target = x;
        trauma = 0;
    }

    /**
     * Erhöht das Trauma, gedeckelt bei 1; das Wackeln wächst mit dem Quadrat des Traumas.
     *
     * @param amount zusätzliches Trauma 0 bis 1
     */
    public void shake(double amount) {
        trauma = Math.min(1, trauma + amount);
    }

    /**
     * Linke Kante des Bildausschnitts für das Zeichnen.
     *
     * @return linke Kante inklusive Wackeln in Pixeln, gerundet
     */
    public int left() {
        return (int) Math.round(x + shakeX);
    }

    /**
     * Senkrechter Versatz des Bildes durch das Wackeln.
     *
     * @return vertikaler Wackelversatz in Pixeln, gerundet
     */
    public int offsetY() {
        return (int) Math.round(shakeY);
    }

    /**
     * Linke Kante des Bildausschnitts ohne Wackeln.
     *
     * <p>Ohne Aufrufer; bleibt wegen der öffentlichen Signatur.
     *
     * @return ungerundete linke Kante ohne Wackeln in Pixeln
     */
    public double exact() {
        return x;
    }

    /**
     * Begrenzt einen Wert auf einen Bereich; zuerst nach oben, dann nach unten.
     *
     * @param v Wert
     * @param min untere Grenze
     * @param max obere Grenze
     * @return begrenzter Wert
     */
    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
