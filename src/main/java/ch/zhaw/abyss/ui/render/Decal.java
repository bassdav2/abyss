package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Fleck auf dem Boden, etwa Brandspur oder Schleim, der langsam verblasst und erst nach, nicht
 * schon bei Ablauf seiner Lebensdauer endet.
 *
 * <p>Muster: Information Expert (zeichnet sich aus Lage, Breite und Farbe), Mitspieler {@link
 * TimedEffect}.
 */
final class Decal extends TimedEffect {
    /** Höchstzahl gleichzeitig liegender Flecken; der älteste weicht dem neuen. */
    static final int MAX_COUNT = 31;

    /** Lebensdauer eines Flecks in Sekunden. */
    private static final int LIFETIME_SECONDS = 18;

    /** Faktor, der die Lücken am Rand über die Breite verteilt. */
    private static final int GAP_SCATTER_FACTOR = 7;

    /** Jedes wievielte Pixel am Rand eine Lücke sein kann. */
    private static final int GAP_PERIOD = 3;

    /** Randanteil (0 bis 1), unter dem Lücken erlaubt sind. */
    private static final double GAP_EDGE_SHARE = .5;

    /** Deckkraft der Mitte zu Beginn (0 bis 1); zum Rand hin abnehmend. */
    private static final double CORE_OPACITY = .55;

    /** Grunddeckkraft über die ganze Breite (0 bis 1). */
    private static final double BASE_OPACITY = .1;

    /** Randanteil (0 bis 1), ab dem eine zweite Pixelzeile darunter liegt. */
    private static final double LOWER_ROW_EDGE_SHARE = .4;

    /** Deckkraft der zweiten Pixelzeile zu Beginn (0 bis 1). */
    private static final double LOWER_ROW_OPACITY = .4;

    /** Mitte waagrecht in Pixeln der Pixelwelt. */
    final double x;

    /** Bodenhöhe in Pixeln der Pixelwelt; die oberste Pixelzeile des Flecks. */
    final double y;

    /** Breite in Pixeln. */
    final double width;

    /** Farbe ARGB. */
    final int color;

    /**
     * Legt einen Fleck mit der festen Lebensdauer von {@value #LIFETIME_SECONDS} Sekunden an.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Bodenhöhe in Pixeln der Pixelwelt
     * @param width Breite in Pixeln
     * @param color Farbe ARGB
     */
    Decal(double x, double y, double width, int color) {
        super(LIFETIME_SECONDS);
        this.x = x;
        this.y = y;
        this.width = width;
        this.color = color;
    }

    /**
     * Überschreibt den Haken aus {@link TimedEffect}: Ein Fleck endet erst, wenn die verstrichene
     * Zeit die Lebensdauer übersteigt, nicht schon, wenn sie sie erreicht.
     *
     * @return {@code true}, sobald die verstrichene Zeit grösser als die Lebensdauer ist
     */
    @Override
    boolean expired() {
        return age > duration;
    }

    /**
     * Zeichnet den Fleck als Pixelzeile, die zum Rand hin dünner wird und dort einzelne Lücken hat;
     * die Mitte bekommt eine zweite Zeile darunter. Alles verblasst linear. Zieht keinen Zufall,
     * die Lücken folgen aus der Lage.
     *
     * @param frame Farbebene
     * @param camX Kameraversatz in Pixeln; wird abgezogen
     * @param camY vertikaler Versatz in Pixeln; wird addiert
     */
    void draw(Frame frame, int camX, int camY) {
        double fade = Math.max(0, 1 - progress());
        int half = (int) (width / 2);
        for (int i = -half; i <= half; i++) {
            double edge = 1 - Math.abs(i) / (double) Math.max(1, half);
            if ((i * GAP_SCATTER_FACTOR + (int) x) % GAP_PERIOD == 0 && edge < GAP_EDGE_SHARE)
                continue;
            frame.pixel(
                    (int) x + i - camX,
                    (int) y + camY,
                    Argb.alpha(color, CORE_OPACITY * fade * edge + BASE_OPACITY * fade));
            if (edge > LOWER_ROW_EDGE_SHARE)
                frame.pixel(
                        (int) x + i - camX,
                        (int) y + 1 + camY,
                        Argb.alpha(color, LOWER_ROW_OPACITY * fade));
        }
    }
}
