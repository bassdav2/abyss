package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Random;

/**
 * Elektrischer Blitz zwischen zwei Punkten, dessen Zickzack bei jedem Zeichnen neu gewürfelt wird.
 *
 * <p>Muster: Information Expert (zeichnet sich aus Endpunkten und Farbe), Mitspieler {@link
 * TimedEffect}.
 */
final class Bolt extends TimedEffect {
    /** Höchstzahl gleichzeitig lebender Blitze; der älteste weicht dem neuen. */
    static final int MAX_COUNT = 90;

    /** Mindestzahl der Abschnitte eines Blitzes. */
    private static final int MIN_SEGMENT_COUNT = 3;

    /** Ungefähre Länge eines Abschnitts in Pixeln. */
    private static final int SEGMENT_LENGTH_PX = 7;

    /** Grösste Auslenkung eines Zwischenpunkts von Spitze zu Spitze in Pixeln, je Achse. */
    private static final int JITTER_PX = 8;

    /** Stärke der um ein Pixel versetzten zweiten Leuchtlinie im Verhältnis zur ersten. */
    private static final double SIDE_GLOW_FACTOR = .4;

    /** Start waagrecht in Pixeln der Pixelwelt. */
    final double x1;

    /** Start senkrecht in Pixeln der Pixelwelt. */
    final double y1;

    /** Ende waagrecht in Pixeln der Pixelwelt. */
    final double x2;

    /** Ende senkrecht in Pixeln der Pixelwelt. */
    final double y2;

    /** Farbe ARGB des Leuchtens; der Kern ist immer weiss. */
    final int color;

    /**
     * @param x1 Start in Pixeln der Pixelwelt
     * @param y1 Start in Pixeln der Pixelwelt
     * @param x2 Ende in Pixeln der Pixelwelt
     * @param y2 Ende in Pixeln der Pixelwelt
     * @param duration Lebensdauer in Sekunden
     * @param color Farbe ARGB des Leuchtens
     */
    Bolt(double x1, double y1, double x2, double y2, double duration, int color) {
        super(duration);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.color = color;
    }

    /**
     * Zeichnet den Blitz als Zickzacklinie aus mindestens {@value #MIN_SEGMENT_COUNT} Abschnitten:
     * weisser Kern in der Farbebene, dazu in der Leuchtebene eine Leuchtlinie und eine um ein Pixel
     * versetzte schwächere, beide linear abklingend.
     *
     * <p>Zieht je Zwischenpunkt ausser dem letzten (dem Endpunkt) zwei Zahlen aus dem gereichten
     * gemeinsamen Zufallsstrom, erst für x, dann für y. Der Endpunkt zieht nicht. Das Zickzack ist
     * darum bei jedem Zeichnen neu, und jedes Zeichnen verschiebt den Strom.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln; wird abgezogen
     * @param camY vertikaler Versatz in Pixeln; wird addiert
     * @param random gemeinsamer Zufallsstrom der Darstellung ({@link Effects#random()})
     */
    void draw(Frame frame, Frame emissive, int camX, int camY, Random random) {
        double t = progress();
        double x = this.x1, y = this.y1;
        int segments =
                Math.max(
                        MIN_SEGMENT_COUNT,
                        (int)
                                (Math.hypot(this.x2 - this.x1, this.y2 - this.y1)
                                        / SEGMENT_LENGTH_PX));
        for (int i = 1; i <= segments; i++) {
            double f = i / (double) segments;
            // Bitgenau (V1): Der Zug steht hinter i == segments; der Endpunkt zieht nicht, x vor y.
            double nx =
                    this.x1
                            + (this.x2 - this.x1) * f
                            + (i == segments ? 0 : (random.nextDouble() - .5) * JITTER_PX);
            double ny =
                    this.y1
                            + (this.y2 - this.y1) * f
                            + (i == segments ? 0 : (random.nextDouble() - .5) * JITTER_PX);
            int x0 = (int) x - camX,
                    y0 = (int) y + camY,
                    x1 = (int) nx - camX,
                    y1 = (int) ny + camY;
            frame.line(x0, y0, x1, y1, Pal.WHITE);
            emissive.lineAdd(x0, y0, x1, y1, color, 1 - t);
            emissive.lineAdd(x0 + 1, y0, x1 + 1, y1, color, SIDE_GLOW_FACTOR * (1 - t));
            x = nx;
            y = ny;
        }
    }
}
