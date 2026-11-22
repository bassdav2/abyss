package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Ring, der sich vom Start- zum Endradius ausdehnt und dabei verblasst.
 *
 * <p>Muster: Information Expert (zeichnet sich aus Lage, Radien und Farbe), Mitspieler {@link
 * TimedEffect}.
 */
final class Ring extends TimedEffect {
    /** Höchstzahl gleichzeitig lebender Ringe; der älteste weicht dem neuen. */
    static final int MAX_COUNT = 80;

    /** Fortschritt (0 bis 1), bis zu dem innen ein zweiter, schwächerer Kreis mitläuft. */
    private static final double INNER_RING_UNTIL_SHARE = .6;

    /** Deckkraft des inneren Kreises zu Beginn; sie nimmt mit dem Fortschritt linear ab. */
    private static final double INNER_RING_START_ALPHA = .5;

    /** Mindestzahl der Leuchtpunkte auf dem Saum. */
    private static final int MIN_GLOW_POINT_COUNT = 12;

    /** Leuchtpunkte je Pixel Radius. */
    private static final int GLOW_POINTS_PER_PX = 4;

    /** Stärke des Leuchtsaums im Verhältnis zur Deckkraft des Rings. */
    private static final double GLOW_INTENSITY_FACTOR = .7;

    /** Mitte waagrecht in Pixeln der Pixelwelt. */
    final double x;

    /** Mitte senkrecht in Pixeln der Pixelwelt. */
    final double y;

    /** Radius zu Beginn in Pixeln. */
    final double r0;

    /** Radius am Ende der Lebensdauer in Pixeln. */
    final double r1;

    /** Farbe ARGB von Kreis und Leuchtsaum. */
    final int color;

    /**
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param r0 Startradius in Pixeln
     * @param r1 Endradius in Pixeln
     * @param duration Lebensdauer in Sekunden
     * @param color Farbe ARGB
     */
    Ring(double x, double y, double r0, double r1, double duration, int color) {
        super(duration);
        this.x = x;
        this.y = y;
        this.r0 = r0;
        this.r1 = r1;
        this.color = color;
    }

    /**
     * Zeichnet den Kreis mit abbremsend wachsendem Radius und linear abnehmender Deckkraft, anfangs
     * mit einem schwächeren zweiten Kreis ein Pixel weiter innen, und legt danach den Leuchtsaum in
     * die Leuchtebene. Zieht keinen Zufall.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln; wird abgezogen
     * @param camY vertikaler Versatz in Pixeln; wird addiert
     */
    void draw(Frame frame, Frame emissive, int camX, int camY) {
        double t = progress();
        double radius = r0 + (r1 - r0) * (1 - (1 - t) * (1 - t));
        int cx = (int) Math.round(x) - camX, cy = (int) Math.round(y) + camY;
        int color = this.color;
        frame.circle(cx, cy, (int) radius, Argb.alpha(color, 1 - t));
        if (t < INNER_RING_UNTIL_SHARE)
            frame.circle(
                    cx, cy, (int) radius - 1, Argb.alpha(color, INNER_RING_START_ALPHA * (1 - t)));
        ringGlow(emissive, cx, cy, (int) radius, 1 - t);
    }

    /**
     * Setzt Leuchtpunkte in gleichen Winkelabständen auf den Kreis, mehr bei grösserem Radius; die
     * Farbe kommt aus {@link #color}.
     *
     * @param emissive Leuchtebene
     * @param cx Mitte waagrecht in Pixeln der Zielebene
     * @param cy Mitte senkrecht in Pixeln der Zielebene
     * @param r Radius in Pixeln
     * @param intensity Deckkraft des Rings 0 bis 1; die Leuchtstärke ist ein fester Anteil davon
     */
    private void ringGlow(Frame emissive, int cx, int cy, int r, double intensity) {
        int steps = Math.max(MIN_GLOW_POINT_COUNT, r * GLOW_POINTS_PER_PX);
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps;
            emissive.add(
                    (int) Math.round(cx + Math.cos(a) * r),
                    (int) Math.round(cy + Math.sin(a) * r),
                    color,
                    intensity * GLOW_INTENSITY_FACTOR);
        }
    }
}
