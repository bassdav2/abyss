package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Fleck auf dem Boden, etwa Brandspur oder Schleim, der langsam verblasst und erst nach, nicht
 * schon bei Ablauf seiner Lebensdauer endet.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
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

    final double x, y, width;
    final int color;

    Decal(double x, double y, double width, int color) {
        super(LIFETIME_SECONDS);
        this.x = x;
        this.y = y;
        this.width = width;
        this.color = color;
    }

    @Override
    boolean expired() {
        return age > duration;
    }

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
                    Frame.alpha(color, CORE_OPACITY * fade * edge + BASE_OPACITY * fade));
            if (edge > LOWER_ROW_EDGE_SHARE)
                frame.pixel(
                        (int) x + i - camX,
                        (int) y + 1 + camY,
                        Frame.alpha(color, LOWER_ROW_OPACITY * fade));
        }
    }
}
