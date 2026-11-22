package ch.zhaw.abyss.ui.art;

import java.util.Arrays;

/**
 * Rastert Formen auf eine Leinwand: schattierte Kästen, Ellipsen, Kugeln, Pinselstriche, Linien und
 * Polygone, je Pixel über {@link Painter#px}.
 *
 * <p>Muster: Pure Fabrication (trennt das Rastern der Formen von den Malbefehlen in {@link
 * Painter}).
 */
final class ShapeRasterizer {
    /** Index der dunklen Stufe einer Farbrampe. */
    private static final int RAMP_DARK = 0;

    /** Index der mittleren Stufe einer Farbrampe, der Grundfarbe. */
    private static final int RAMP_MID = 1;

    /** Index der hellen Stufe einer Farbrampe. */
    private static final int RAMP_LIGHT = 2;

    /** Index der Glanzstufe; nur Rampen mit mehr als {@value} Einträgen haben sie. */
    private static final int RAMP_GLOSS = 3;

    /** Abtastpunkt in der Mitte eines Pixels, Anteil einer Pixelkante. */
    private static final double PIXEL_CENTER = .5;

    /** Quadrat des normierten Radius: Abtastpunkte bis zu diesem Wert liegen in der Ellipse. */
    private static final double UNIT_RADIUS_SQUARED = 1.0;

    /** Lichtmodell der Kugel: Gewicht des Lichts von links, je normierte Einheit nach links. */
    private static final double LIGHT_FROM_LEFT_FACTOR = .55;

    /** Lichtmodell der Kugel: Gewicht des Lichts von oben, je normierte Einheit nach oben. */
    private static final double LIGHT_FROM_TOP_FACTOR = .75;

    /** Lichtmodell der Kugel: Aufhellung zur Mitte hin, am Rand 0. */
    private static final double CENTER_LIGHT_FACTOR = .35;

    /** Lichtwert, ab dem die Kugel die Glanzstufe zeigt (nur bei vierstufiger Rampe). */
    private static final double GLOSS_THRESHOLD = .62;

    /** Lichtwert, ab dem die Kugel die helle Stufe zeigt. */
    private static final double LIGHT_THRESHOLD = .18;

    /** Lichtwert, ab dem die Kugel die mittlere Stufe zeigt; darunter die dunkle. */
    private static final double MID_THRESHOLD = -.35;

    /** Untergrenze der quadrierten Strichlänge in Pixeln², verhindert die Division durch 0. */
    private static final double MIN_LENGTH_SQUARED = 1e-6;

    /** Zugabe zum quadrierten Pinselradius in Pixeln², damit dünne Striche nicht ausfransen. */
    private static final double STROKE_TOLERANCE = .1;

    /** Höchstzahl der Pixel einer Linie; danach bricht die Linie ab. */
    private static final int MAX_LINE_PIXELS = 2048;

    /** Leinwand, auf die gerastert wird. */
    private final Painter painter;

    /**
     * Bindet den Rasterer an eine Leinwand.
     *
     * @param painter Leinwand, deren Pixel gesetzt werden
     */
    ShapeRasterizer(Painter painter) {
        this.painter = painter;
    }

    /**
     * Rechteck mit Lichtkante oben/links und Schattenkante unten/rechts.
     *
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     * @param ramp Farbrampe dunkel, mittel, hell
     */
    void box(int x, int y, int w, int h, int[] ramp) {
        painter.rect(x, y, w, h, ramp[RAMP_MID]);
        painter.rect(x, y, w, 1, ramp[RAMP_LIGHT]);
        painter.rect(x, y, 1, h, ramp[RAMP_LIGHT]);
        painter.rect(x, y + h - 1, w, 1, ramp[RAMP_DARK]);
        painter.rect(x + w - 1, y, 1, h, ramp[RAMP_DARK]);
    }

    /**
     * Gefüllte Ellipse.
     *
     * @param cx Mitte
     * @param cy Mitte
     * @param rx Radius x
     * @param ry Radius y
     * @param c Farbe
     */
    void ellipse(double cx, double cy, double rx, double ry, int c) {
        for (int y = (int) Math.floor(cy - ry); y <= (int) Math.ceil(cy + ry); y++)
            for (int x = (int) Math.floor(cx - rx); x <= (int) Math.ceil(cx + rx); x++) {
                double dx = (x + PIXEL_CENTER - cx) / rx, dy = (y + PIXEL_CENTER - cy) / ry;
                if (dx * dx + dy * dy <= UNIT_RADIUS_SQUARED) painter.px(x, y, c);
            }
    }

    /**
     * Ellipse mit Kugelschattierung: Glanz oben links, Schatten unten rechts.
     *
     * @param cx Mitte
     * @param cy Mitte
     * @param rx Radius x
     * @param ry Radius y
     * @param ramp Farbrampe dunkel, mittel, hell, Glanz
     */
    void sphere(double cx, double cy, double rx, double ry, int[] ramp) {
        for (int y = (int) Math.floor(cy - ry); y <= (int) Math.ceil(cy + ry); y++)
            for (int x = (int) Math.floor(cx - rx); x <= (int) Math.ceil(cx + rx); x++) {
                double dx = (x + PIXEL_CENTER - cx) / rx, dy = (y + PIXEL_CENTER - cy) / ry;
                double d = dx * dx + dy * dy;
                if (d > UNIT_RADIUS_SQUARED) continue;
                double light =
                        -dx * LIGHT_FROM_LEFT_FACTOR
                                - dy * LIGHT_FROM_TOP_FACTOR
                                + (1 - d) * CENTER_LIGHT_FACTOR;
                int c =
                        light > GLOSS_THRESHOLD && ramp.length > RAMP_GLOSS
                                ? ramp[RAMP_GLOSS]
                                : light > LIGHT_THRESHOLD
                                        ? ramp[RAMP_LIGHT]
                                        : light > MID_THRESHOLD ? ramp[RAMP_MID] : ramp[RAMP_DARK];
                painter.px(x, y, c);
            }
    }

    /**
     * Linie mit Pinselbreite (Kapsel).
     *
     * @param x0 Start
     * @param y0 Start
     * @param x1 Ende
     * @param y1 Ende
     * @param thickness Breite in Pixeln
     * @param c Farbe
     */
    void thick(double x0, double y0, double x1, double y1, double thickness, int c) {
        double r = thickness / 2;
        int minX = (int) Math.floor(Math.min(x0, x1) - r - 1);
        int maxX = (int) Math.ceil(Math.max(x0, x1) + r + 1);
        int minY = (int) Math.floor(Math.min(y0, y1) - r - 1);
        int maxY = (int) Math.ceil(Math.max(y0, y1) + r + 1);
        double dx = x1 - x0, dy = y1 - y0, len2 = Math.max(MIN_LENGTH_SQUARED, dx * dx + dy * dy);
        for (int y = minY; y <= maxY; y++)
            for (int x = minX; x <= maxX; x++) {
                double px = x + PIXEL_CENTER, py = y + PIXEL_CENTER;
                double t = Math.max(0, Math.min(1, ((px - x0) * dx + (py - y0) * dy) / len2));
                double qx = x0 + dx * t - px, qy = y0 + dy * t - py;
                if (qx * qx + qy * qy <= r * r + STROKE_TOLERANCE) painter.px(x, y, c);
            }
    }

    /**
     * Einpixelige Linie.
     *
     * @param x0 Start
     * @param y0 Start
     * @param x1 Ende
     * @param y1 Ende
     * @param c Farbe
     */
    void line(int x0, int y0, int x1, int y1, int c) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        for (int guard = 0; guard < MAX_LINE_PIXELS; guard++) {
            painter.px(x0, y0, c);
            if (x0 == x1 && y0 == y1) return;
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x0 += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    /**
     * Gefülltes Polygon.
     *
     * @param xs x-Koordinaten
     * @param ys y-Koordinaten
     * @param c Farbe
     */
    void poly(double[] xs, double[] ys, int c) {
        double minY = Arrays.stream(ys).min().orElse(0), maxY = Arrays.stream(ys).max().orElse(0);
        for (int y = (int) Math.floor(minY); y <= (int) Math.ceil(maxY); y++) {
            double py = y + PIXEL_CENTER;
            for (int x = 0; x < painter.width; x++) {
                double px = x + PIXEL_CENTER;
                boolean inside = false;
                for (int i = 0, j = xs.length - 1; i < xs.length; j = i++) {
                    if ((ys[i] > py) != (ys[j] > py)
                            && px < (xs[j] - xs[i]) * (py - ys[i]) / (ys[j] - ys[i]) + xs[i])
                        inside = !inside;
                }
                if (inside) painter.px(x, y, c);
            }
        }
    }
}
