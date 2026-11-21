package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.Arrays;

/**
 * Kleine Zeichenfläche zum prozeduralen Malen von Pixelgrafiken: Formen, schattierte Körper,
 * gedrehte Stempel und eine automatische Kontur. Eine zweite Ebene nimmt leuchtende Pixel auf.
 *
 * <p>Die Leuchtebene ist klebrig: {@link #px}, {@link #rect}, {@link #sphere}, {@link #outline} und
 * das Löschen mit {@link Pal#TRANSPARENT} lassen sie unberührt, nur {@link #light}, {@link
 * #lightRect}, {@link #glowOnly} und {@link #clear} schreiben sie.
 *
 * <p>Nicht zuständig für das Stempeln von Bitmaps ({@link Stamp}).
 *
 * <p>Muster: Pure Fabrication (Malgrundlage aller Grafiken), Mitspieler {@link Stamp}, {@link
 * SpriteSpec}.
 */
public final class Painter {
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

    /** Schiebeweite des Alphakanals in einer ARGB-Farbe in Bit. */
    private static final int ALPHA_SHIFT = 24;

    /** Breite der Leinwand in Pixeln. */
    final int width;

    /** Höhe der Leinwand in Pixeln. */
    final int height;

    /** Farbebene als ARGB, zeilenweise; {@link RoomArt} liest sie direkt. */
    final int[] color;

    /** Leuchtebene als ARGB, zeilenweise; {@link Pal#TRANSPARENT} heisst «leuchtet nicht». */
    final int[] glow;

    /**
     * Legt eine leere, transparente Leinwand an.
     *
     * @param width Breite in Pixeln
     * @param height Höhe in Pixeln
     */
    public Painter(int width, int height) {
        this.width = width;
        this.height = height;
        color = new int[width * height];
        glow = new int[width * height];
    }

    /**
     * Liefert die Breite der Leinwand.
     *
     * @return Breite in Pixeln
     */
    public int width() {
        return width;
    }

    /**
     * Liefert die Höhe der Leinwand.
     *
     * @return Höhe in Pixeln
     */
    public int height() {
        return height;
    }

    /**
     * Setzt ein Pixel der Farbebene; ausserhalb der Leinwand geschieht nichts.
     *
     * @param x Spalte in Pixeln
     * @param y Zeile in Pixeln
     * @param c Farbe als ARGB; {@link Pal#TRANSPARENT} löscht, die Leuchtebene bleibt
     */
    public void px(int x, int y, int c) {
        if (x < 0 || y < 0 || x >= width || y >= height) return;
        color[y * width + x] = c;
    }

    /**
     * Liest ein Pixel der Farbebene.
     *
     * @param x Spalte in Pixeln
     * @param y Zeile in Pixeln
     * @return Farbe als ARGB, ausserhalb der Leinwand {@link Pal#TRANSPARENT}
     */
    public int get(int x, int y) {
        return x < 0 || y < 0 || x >= width || y >= height ? Pal.TRANSPARENT : color[y * width + x];
    }

    /**
     * Setzt ein leuchtendes Pixel; es erscheint auch in der Farbebene.
     *
     * @param x Spalte
     * @param y Zeile
     * @param c Farbe
     */
    public void light(int x, int y, int c) {
        if (x < 0 || y < 0 || x >= width || y >= height) return;
        color[y * width + x] = c;
        glow[y * width + x] = c;
    }

    /**
     * Setzt nur die Leuchtebene, etwa für einen weichen Schein.
     *
     * @param x Spalte
     * @param y Zeile
     * @param c Farbe
     */
    public void glowOnly(int x, int y, int c) {
        if (x < 0 || y < 0 || x >= width || y >= height) return;
        glow[y * width + x] = c;
    }

    /**
     * Füllt ein Rechteck in der Farbebene.
     *
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     * @param c Farbe als ARGB
     */
    public void rect(int x, int y, int w, int h, int c) {
        for (int yy = y; yy < y + h; yy++) for (int xx = x; xx < x + w; xx++) px(xx, yy, c);
    }

    /**
     * Leuchtendes Rechteck.
     *
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     * @param c Farbe
     */
    public void lightRect(int x, int y, int w, int h, int c) {
        for (int yy = y; yy < y + h; yy++) for (int xx = x; xx < x + w; xx++) light(xx, yy, c);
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
    public void box(int x, int y, int w, int h, int[] ramp) {
        rect(x, y, w, h, ramp[RAMP_MID]);
        rect(x, y, w, 1, ramp[RAMP_LIGHT]);
        rect(x, y, 1, h, ramp[RAMP_LIGHT]);
        rect(x, y + h - 1, w, 1, ramp[RAMP_DARK]);
        rect(x + w - 1, y, 1, h, ramp[RAMP_DARK]);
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
    public void ellipse(double cx, double cy, double rx, double ry, int c) {
        for (int y = (int) Math.floor(cy - ry); y <= (int) Math.ceil(cy + ry); y++)
            for (int x = (int) Math.floor(cx - rx); x <= (int) Math.ceil(cx + rx); x++) {
                double dx = (x + PIXEL_CENTER - cx) / rx, dy = (y + PIXEL_CENTER - cy) / ry;
                if (dx * dx + dy * dy <= UNIT_RADIUS_SQUARED) px(x, y, c);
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
    public void sphere(double cx, double cy, double rx, double ry, int[] ramp) {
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
                px(x, y, c);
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
    public void thick(double x0, double y0, double x1, double y1, double thickness, int c) {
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
                if (qx * qx + qy * qy <= r * r + STROKE_TOLERANCE) px(x, y, c);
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
    public void line(int x0, int y0, int x1, int y1, int c) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        for (int guard = 0; guard < MAX_LINE_PIXELS; guard++) {
            px(x0, y0, c);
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
    public void poly(double[] xs, double[] ys, int c) {
        double minY = Arrays.stream(ys).min().orElse(0), maxY = Arrays.stream(ys).max().orElse(0);
        for (int y = (int) Math.floor(minY); y <= (int) Math.ceil(maxY); y++) {
            double py = y + PIXEL_CENTER;
            for (int x = 0; x < width; x++) {
                double px = x + PIXEL_CENTER;
                boolean inside = false;
                for (int i = 0, j = xs.length - 1; i < xs.length; j = i++) {
                    if ((ys[i] > py) != (ys[j] > py)
                            && px < (xs[j] - xs[i]) * (py - ys[i]) / (ys[j] - ys[i]) + xs[i])
                        inside = !inside;
                }
                if (inside) px(x, y, c);
            }
        }
    }

    /**
     * Stempelt eine kleine Bitmap gedreht um einen Drehpunkt (inverse Abbildung, lückenlos). Leitet
     * weiter an {@link Stamp#paint}.
     *
     * @param rows Zeilen; Zeichen werden über {@code colors} aufgelöst, {@code .} ist leer
     * @param colors Zuordnung Zeichen zu Farbe als Paare {@code "a", 0xFF...}
     * @param pivotX Drehpunkt in der Bitmap
     * @param pivotY Drehpunkt in der Bitmap
     * @param x Zielposition des Drehpunkts
     * @param y Zielposition des Drehpunkts
     * @param angle Drehung in Radiant
     * @param flip horizontal gespiegelt
     */
    public void stamp(
            String[] rows,
            Object[] colors,
            double pivotX,
            double pivotY,
            double x,
            double y,
            double angle,
            boolean flip) {
        new Stamp(rows, new StampLegend(colors), pivotX, pivotY).paint(this, x, y, angle, flip);
    }

    /**
     * Zeichnet eine Bitmap ungedreht. Leitet weiter an {@link Stamp#paintUpright}.
     *
     * @param rows Zeilen
     * @param colors Zuordnung Zeichen zu Farbe; Grossbuchstaben leuchten
     * @param x linke Kante
     * @param y obere Kante
     */
    public void bitmap(String[] rows, Object[] colors, int x, int y) {
        new Stamp(rows, new StampLegend(colors), 0, 0).paintUpright(this, x, y);
    }

    /**
     * Legt eine einpixelige Kontur um alle deckenden Pixel.
     *
     * @param c Konturfarbe
     */
    public void outline(int c) {
        var copy = color.clone();
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                if (copy[y * width + x] >>> ALPHA_SHIFT != 0) continue;
                boolean edge =
                        opaque(copy, x - 1, y)
                                || opaque(copy, x + 1, y)
                                || opaque(copy, x, y - 1)
                                || opaque(copy, x, y + 1);
                if (edge) color[y * width + x] = c;
            }
    }

    /**
     * Setzt eine innere Kante in der Farbe {@code c} auf Pixel, die an Transparenz grenzen und eine
     * der angegebenen Richtungen haben. Nützlich für Randlicht.
     *
     * @param c Farbe
     * @param dx Richtung x (-1 links, 1 rechts)
     * @param dy Richtung y (-1 oben, 1 unten)
     */
    public void rim(int c, int dx, int dy) {
        var copy = color.clone();
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                int v = copy[y * width + x];
                if (v >>> ALPHA_SHIFT == 0
                        || v == Pal.OUTLINE
                        || glow[y * width + x] != Pal.TRANSPARENT) continue;
                if (!opaque(copy, x + dx, y + dy)) color[y * width + x] = c;
            }
    }

    private boolean opaque(int[] data, int x, int y) {
        return x >= 0
                && y >= 0
                && x < width
                && y < height
                && data[y * width + x] >>> ALPHA_SHIFT != 0;
    }

    /**
     * Ersetzt eine Farbe.
     *
     * @param from alte Farbe
     * @param to neue Farbe
     */
    public void replace(int from, int to) {
        for (int i = 0; i < color.length; i++) if (color[i] == from) color[i] = to;
    }

    /**
     * Erzeugt das Sprite samt Leuchtebene.
     *
     * @param anchorX Ankerpunkt
     * @param anchorY Ankerpunkt
     * @return Sprite
     */
    public Sprite sprite(int anchorX, int anchorY) {
        var sprite = new Sprite(color.clone(), width, height, anchorX, anchorY);
        boolean any = false;
        for (int value : glow)
            if (value != Pal.TRANSPARENT) {
                any = true;
                break;
            }
        if (any) sprite.withGlow(new Sprite(glow.clone(), width, height, anchorX, anchorY));
        return sprite;
    }

    /** Löscht beide Ebenen. */
    public void clear() {
        Arrays.fill(color, Pal.TRANSPARENT);
        Arrays.fill(glow, Pal.TRANSPARENT);
    }
}
