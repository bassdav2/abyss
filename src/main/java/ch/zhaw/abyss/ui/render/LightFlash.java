package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Kurzes Blitzlicht, das nur in der Lichtkarte erscheint und quadratisch abklingt.
 *
 * <p>Muster: Information Expert (trägt sein Licht aus Lage, Radius, Farbe und Helligkeit ein),
 * Mitspieler {@link TimedEffect}.
 */
final class LightFlash extends TimedEffect {
    /** Höchstzahl gleichzeitig lebender Blitzlichter; das älteste weicht dem neuen. */
    static final int MAX_COUNT = 40;

    /** Mitte waagrecht in Pixeln der Pixelwelt. */
    final double x;

    /** Mitte senkrecht in Pixeln der Pixelwelt. */
    final double y;

    /** Lichtradius in Pixeln. */
    final double radius;

    /** Lichtfarbe ARGB. */
    final int color;

    /** Helligkeit zu Beginn als Faktor der Lichtkarte, ab 0. */
    final double intensity;

    /**
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Lichtradius in Pixeln
     * @param color Lichtfarbe ARGB
     * @param intensity Helligkeit zu Beginn
     * @param duration Lebensdauer in Sekunden
     */
    LightFlash(double x, double y, double radius, int color, double intensity, double duration) {
        super(duration);
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.color = color;
        this.intensity = intensity;
    }

    /**
     * Fügt der Lichtkarte einen Lichtpunkt hinzu, dessen Helligkeit mit dem Quadrat des
     * verbleibenden Anteils abklingt.
     *
     * @param lights Lichtkarte; summiert in {@code float}, die Folge der Aufrufe ist Verhalten
     * @param camX Kameraversatz in Pixeln; wird abgezogen, senkrecht gibt es keinen Versatz
     */
    void light(LightMap lights, int camX) {
        double t = progress();
        lights.point(x - camX, y, radius, color, intensity * (1 - t) * (1 - t));
    }
}
