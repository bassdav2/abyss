package ch.zhaw.abyss.ui.pixel;

import java.util.Arrays;

/**
 * Hält ein Pixelbild als gepackte ARGB-Werte und zeichnet Formen und Sprites hinein. Alle
 * Zeichenoperationen arbeiten auf ganzzahligen Pixelkoordinaten, beachten ein Clipping-Rechteck und
 * mischen Alpha selbst. Die Klasse kennt JavaFX nicht und ist damit ohne Fenster testbar.
 *
 * <p>Nicht zuständig für Licht ({@link LightMap}) und Nachbearbeitung ({@link PostProcess}); beide
 * lesen und schreiben {@code pixels} direkt. Die statischen Methoden {@link #blend}, {@link
 * #addColor}, {@link #mix} und {@link #alpha} sind die gemeinsame Farbarithmetik des Pakets, die
 * Konstanten der Kanalrechnung stehen deshalb hier.
 */
public final class Frame {
    /** Bitversatz des Alphakanals in einer gepackten ARGB-Farbe. */
    static final int ALPHA_SHIFT = 24;

    /** Bitversatz des Rotkanals in einer gepackten ARGB-Farbe. */
    static final int RED_SHIFT = 16;

    /** Bitversatz des Grünkanals in einer gepackten ARGB-Farbe. */
    static final int GREEN_SHIFT = 8;

    /** Maske für einen Farbkanal, nachdem er an die niedrigsten Bits geschoben wurde. */
    static final int CHANNEL_MASK = 0xFF;

    /** Höchstwert eines Farbkanals; als Alpha bedeutet er voll deckend. */
    static final int CHANNEL_MAX = 255;

    /** {@link #CHANNEL_MAX} als Gleitkommazahl für Teilungen in {@code double}. */
    static final double CHANNEL_MAX_D = CHANNEL_MAX;

    /** Alphabits einer voll deckenden Farbe; mit {@code |} gesetzt wird jede Farbe deckend. */
    static final int OPAQUE_ALPHA = 0xFF000000;

    /** Maske der drei Farbkanäle ohne Alpha. */
    static final int RGB_MASK = 0xFFFFFF;

    /** Höchstzahl gesetzter Pixel einer Linie; schützt vor endlosen Schleifen bei Ausreissern. */
    private static final int MAX_LINE_PIXELS = 4096;

    /** Zuschlag zum Radius unter der Wurzel, der die Kreisscheibe an den Rändern rundet. */
    private static final double DISC_EDGE_BIAS = .8;

    /** Zahl der Zeilen, die Ober- und Unterkante eines Rahmens belegen. */
    private static final int TOP_AND_BOTTOM_ROWS = 2;

    /** Farbe der Spalten ausserhalb der Quelle in {@link #copyStrip}: deckendes Schwarz. */
    private static final int OUTSIDE_SOURCE_COLOR = 0xFF000000;

    /** Breite in Pixeln; paketintern gelesen von {@link LightMap} und {@link PostProcess}. */
    final int width;

    /** Höhe in Pixeln; paketintern gelesen von {@link LightMap}. */
    final int height;

    /**
     * Pixel zeilenweise als ARGB, Index {@code y * width + x}. Die Referenz ist fest, der Inhalt
     * wird von allen Zeichenoperationen und paketintern von {@link LightMap} und {@link
     * PostProcess} beschrieben.
     */
    final int[] pixels;

    /**
     * Clipping-Rechteck in Pixeln: linke und obere Kante einschliesslich, rechte und untere Kante
     * ausschliesslich; liegt immer innerhalb des Bildes.
     */
    private int clipX0, clipY0, clipX1, clipY1;

    /**
     * Legt ein Bild an, dessen Pixel alle 0 (transparentes Schwarz) sind, ohne Clipping.
     *
     * @param width Breite in Pixeln
     * @param height Höhe in Pixeln
     */
    public Frame(int width, int height) {
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
        resetClip();
    }

    /**
     * Liefert die Breite.
     *
     * @return Breite in Pixeln
     */
    public int width() {
        return width;
    }

    /**
     * Liefert die Höhe.
     *
     * @return Höhe in Pixeln
     */
    public int height() {
        return height;
    }

    /**
     * Gibt den Pixelspeicher ohne Kopie heraus, etwa zum Hochladen in das Fenster oder für
     * Prüfsummen. Schreiben ändert das Bild.
     *
     * @return Pixel zeilenweise als ARGB, Index {@code y * width() + x}
     */
    public int[] pixels() {
        return pixels;
    }

    /**
     * Begrenzt alle weiteren Zeichenoperationen auf ein Rechteck, das auf das Bild beschnitten
     * wird. {@link #upscale}, {@link #copyStrip} und {@link #clear} beachten es nicht.
     *
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     */
    public void clip(int x, int y, int w, int h) {
        clipX0 = Math.max(0, x);
        clipY0 = Math.max(0, y);
        clipX1 = Math.min(width, x + w);
        clipY1 = Math.min(height, y + h);
    }

    /** Hebt das Clipping auf; danach ist wieder das ganze Bild beschreibbar. */
    public void resetClip() {
        clipX0 = 0;
        clipY0 = 0;
        clipX1 = width;
        clipY1 = height;
    }

    /**
     * Füllt das ganze Bild deckend mit einer Farbe; ihr Alpha wird ignoriert.
     *
     * @param argb Farbe für die gesamte Fläche
     */
    public void clear(int argb) {
        Arrays.fill(pixels, argb | OPAQUE_ALPHA);
    }

    /**
     * Mischt ein Pixel mit Alpha; deckende Farben ersetzen, transparente lassen es unverändert.
     *
     * @param x Spalte in Pixeln
     * @param y Zeile in Pixeln
     * @param argb Farbe mit Alpha
     */
    public void pixel(int x, int y, int argb) {
        if (x < clipX0 || y < clipY0 || x >= clipX1 || y >= clipY1) return;
        int a = argb >>> ALPHA_SHIFT;
        if (a == 0) return;
        int i = y * width + x;
        pixels[i] = a == CHANNEL_MAX ? argb : blend(pixels[i], argb, a);
    }

    /**
     * Addiert Licht auf ein Pixel; jeder Kanal sättigt bei 255. Ohne Wirkung für Intensität bis 0.
     *
     * @param x Spalte in Pixeln
     * @param y Zeile in Pixeln
     * @param rgb addierte Farbe, Alpha wird ignoriert
     * @param intensity Faktor auf die Farbe, üblich 0 bis 1
     */
    public void add(int x, int y, int rgb, double intensity) {
        if (x < clipX0 || y < clipY0 || x >= clipX1 || y >= clipY1 || intensity <= 0) return;
        int i = y * width + x;
        pixels[i] = addColor(pixels[i], rgb, intensity);
    }

    /**
     * Füllt ein Rechteck; halbtransparente Farben werden je Pixel gemischt.
     *
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     * @param argb Farbe mit Alpha
     */
    public void fill(int x, int y, int w, int h, int argb) {
        int x0 = Math.max(clipX0, x), y0 = Math.max(clipY0, y);
        int x1 = Math.min(clipX1, x + w), y1 = Math.min(clipY1, y + h);
        int a = argb >>> ALPHA_SHIFT;
        if (a == 0 || x0 >= x1 || y0 >= y1) return;
        for (int yy = y0; yy < y1; yy++) {
            int row = yy * width;
            if (a == CHANNEL_MAX) Arrays.fill(pixels, row + x0, row + x1, argb);
            else
                for (int xx = x0; xx < x1; xx++)
                    pixels[row + xx] = blend(pixels[row + xx], argb, a);
        }
    }

    /**
     * Addiert Licht auf ein Rechteck. Anders als {@link #add} ohne Frühausstieg: eine negative
     * Intensität wird gerechnet.
     *
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     * @param rgb addierte Farbe, Alpha wird ignoriert
     * @param intensity Faktor auf die Farbe, üblich 0 bis 1
     */
    public void addRect(int x, int y, int w, int h, int rgb, double intensity) {
        int x0 = Math.max(clipX0, x), y0 = Math.max(clipY0, y);
        int x1 = Math.min(clipX1, x + w), y1 = Math.min(clipY1, y + h);
        for (int yy = y0; yy < y1; yy++)
            for (int xx = x0; xx < x1; xx++) {
                int i = yy * width + xx;
                pixels[i] = addColor(pixels[i], rgb, intensity);
            }
    }

    /**
     * Zeichnet einen ein Pixel breiten Rahmen entlang der Kanten eines Rechtecks.
     *
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     * @param argb Farbe mit Alpha
     */
    public void rect(int x, int y, int w, int h, int argb) {
        fill(x, y, w, 1, argb);
        fill(x, y + h - 1, w, 1, argb);
        fill(x, y + 1, 1, h - TOP_AND_BOTTOM_ROWS, argb);
        fill(x + w - 1, y + 1, 1, h - TOP_AND_BOTTOM_ROWS, argb);
    }

    /**
     * Zeichnet eine Linie nach Bresenham, beide Endpunkte eingeschlossen; bricht nach einer festen
     * Höchstzahl von Pixeln ab.
     *
     * @param x0 Startspalte in Pixeln
     * @param y0 Startzeile in Pixeln
     * @param x1 Endspalte in Pixeln
     * @param y1 Endzeile in Pixeln
     * @param argb Farbe mit Alpha
     */
    public void line(int x0, int y0, int x1, int y1, int argb) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        for (int guard = 0; guard < MAX_LINE_PIXELS; guard++) {
            pixel(x0, y0, argb);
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
     * Zeichnet eine additive Linie nach Bresenham, etwa für Blitze; bricht nach einer festen
     * Höchstzahl von Pixeln ab.
     *
     * @param x0 Startspalte in Pixeln
     * @param y0 Startzeile in Pixeln
     * @param x1 Endspalte in Pixeln
     * @param y1 Endzeile in Pixeln
     * @param rgb addierte Farbe, Alpha wird ignoriert
     * @param intensity Faktor auf die Farbe, üblich 0 bis 1
     */
    public void lineAdd(int x0, int y0, int x1, int y1, int rgb, double intensity) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        for (int guard = 0; guard < MAX_LINE_PIXELS; guard++) {
            add(x0, y0, rgb, intensity);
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
     * Füllt eine Kreisscheibe zeilenweise; der Rand ist mit einem Zuschlag zum Radius leicht nach
     * aussen gerundet.
     *
     * @param cx Mittelpunkt, Spalte in Pixeln
     * @param cy Mittelpunkt, Zeile in Pixeln
     * @param r Radius in Pixeln
     * @param argb Farbe mit Alpha
     */
    public void disc(int cx, int cy, int r, int argb) {
        for (int y = -r; y <= r; y++) {
            int span = (int) Math.sqrt(r * r - y * y + r * DISC_EDGE_BIAS);
            fill(cx - span, cy + y, span * 2 + 1, 1, argb);
        }
    }

    /**
     * Addiert einen weich auslaufenden Lichtkreis; die Intensität fällt quadratisch zum Rand ab.
     *
     * @param cx Mittelpunkt, Spalte in Pixeln
     * @param cy Mittelpunkt, Zeile in Pixeln
     * @param r Radius in Pixeln
     * @param rgb addierte Farbe, Alpha wird ignoriert
     * @param intensity Faktor in der Mitte, üblich 0 bis 1
     */
    public void glow(int cx, int cy, int r, int rgb, double intensity) {
        if (r <= 0 || intensity <= 0) return;
        int r2 = r * r;
        for (int y = -r; y <= r; y++)
            for (int x = -r; x <= r; x++) {
                int d = x * x + y * y;
                if (d >= r2) continue;
                double f = 1 - (double) d / r2;
                add(cx + x, cy + y, rgb, intensity * f * f);
            }
    }

    /**
     * Zeichnet eine Kreislinie nach dem Mittelpunktverfahren, acht Pixel je Schritt.
     *
     * @param cx Mittelpunkt, Spalte in Pixeln
     * @param cy Mittelpunkt, Zeile in Pixeln
     * @param r Radius in Pixeln
     * @param argb Farbe mit Alpha
     */
    public void circle(int cx, int cy, int r, int argb) {
        int x = r, y = 0, err = 1 - r;
        while (x >= y) {
            pixel(cx + x, cy + y, argb);
            pixel(cx + y, cy + x, argb);
            pixel(cx - y, cy + x, argb);
            pixel(cx - x, cy + y, argb);
            pixel(cx - x, cy - y, argb);
            pixel(cx - y, cy - x, argb);
            pixel(cx + y, cy - x, argb);
            pixel(cx + x, cy - y, argb);
            y++;
            if (err < 0) err += 2 * y + 1;
            else {
                x--;
                err += 2 * (y - x) + 1;
            }
        }
    }

    /**
     * Zeichnet ein Sprite deckend an seinem Ankerpunkt, ohne Einfärbung.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x Zielspalte des Ankers in Pixeln
     * @param y Zielzeile des Ankers in Pixeln
     * @param flip {@code true} spiegelt waagrecht um den Anker
     */
    public void draw(Sprite s, int x, int y, boolean flip) {
        draw(s, x, y, flip, 0, 0, 1);
    }

    /**
     * Zeichnet ein Sprite an seinem Ankerpunkt mit Einfärbung und Transparenz. Voll deckende Pixel
     * werden direkt geschrieben, die übrigen gemischt.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x Zielspalte des Ankers in Pixeln
     * @param y Zielzeile des Ankers in Pixeln
     * @param flip {@code true} spiegelt waagrecht um den Anker
     * @param tint Mischfarbe, etwa Weiss für Trefferblitze
     * @param tintAmount Anteil der Mischfarbe 0 bis 1
     * @param alpha Deckkraft 0 bis 1; bis 0 zeichnet nichts
     */
    public void draw(
            Sprite s, int x, int y, boolean flip, int tint, double tintAmount, double alpha) {
        if (s == null || alpha <= 0) return;
        int left = flip ? x - (s.width - 1 - s.anchorX) : x - s.anchorX;
        int top = y - s.anchorY;
        int x0 = Math.max(clipX0, left), y0 = Math.max(clipY0, top);
        int x1 = Math.min(clipX1, left + s.width), y1 = Math.min(clipY1, top + s.height);
        int ta = (int) Math.round(Math.max(0, Math.min(1, tintAmount)) * CHANNEL_MAX);
        int globalAlpha = (int) Math.round(Math.min(1, alpha) * CHANNEL_MAX);
        for (int yy = y0; yy < y1; yy++) {
            int srcRow = (yy - top) * s.width, dstRow = yy * width;
            for (int xx = x0; xx < x1; xx++) {
                int sx = xx - left;
                int c = s.pixels[srcRow + (flip ? s.width - 1 - sx : sx)];
                int a = c >>> ALPHA_SHIFT;
                if (a == 0) continue;
                if (ta > 0) c = blend(c, tint, ta);
                a = a * globalAlpha / CHANNEL_MAX;
                int i = dstRow + xx;
                pixels[i] = a >= CHANNEL_MAX ? c | OPAQUE_ALPHA : blend(pixels[i], c, a);
            }
        }
    }

    /**
     * Zeichnet ein Sprite ganzzahlig vergrössert mit der linken oberen Ecke an (x, y), etwa für
     * Symbole und Vorschaubilder in Menüs.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param scale ganzzahliger Faktor ab 1
     * @param alpha Deckkraft 0 bis 1
     */
    public void drawScaled(Sprite s, int x, int y, int scale, double alpha) {
        if (s == null || alpha <= 0 || scale < 1) return;
        int globalAlpha = (int) Math.round(Math.min(1, alpha) * CHANNEL_MAX);
        for (int sy = 0; sy < s.height; sy++)
            for (int sx = 0; sx < s.width; sx++) {
                int c = s.pixels[sy * s.width + sx];
                int a = (c >>> ALPHA_SHIFT) * globalAlpha / CHANNEL_MAX;
                if (a == 0) continue;
                fill(
                        x + sx * scale,
                        y + sy * scale,
                        scale,
                        scale,
                        (a << ALPHA_SHIFT) | (c & RGB_MASK));
            }
    }

    /**
     * Überträgt ein kleineres Bild pixelgenau vergrössert, etwa die Pixelwelt auf die feinere
     * Oberflächenebene. Überschreibt den Inhalt deckend und beachtet das Clipping nicht.
     *
     * @param source Quellbild
     * @param factor ganzzahlige Vergrösserung ab 1
     */
    public void upscale(Frame source, int factor) {
        int w = Math.min(width, source.width * factor),
                h = Math.min(height, source.height * factor);
        for (int y = 0; y < h; y++) {
            int row = (y / factor) * source.width;
            int out = y * width;
            if (y % factor != 0) {
                System.arraycopy(pixels, (y - 1) * width, pixels, out, w);
                continue;
            }
            for (int x = 0; x < w; x++)
                pixels[out + x] = source.pixels[row + x / factor] | OPAQUE_ALPHA;
        }
    }

    /**
     * Zeichnet ein Sprite additiv an seinem Ankerpunkt, etwa Leuchtebenen oder Effekte; das Alpha
     * jedes Pixels skaliert seine Intensität.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x Zielspalte des Ankers in Pixeln
     * @param y Zielzeile des Ankers in Pixeln
     * @param flip {@code true} spiegelt waagrecht um den Anker
     * @param intensity Faktor auf die Farbe, üblich 0 bis 1; bis 0 zeichnet nichts
     */
    public void drawAdd(Sprite s, int x, int y, boolean flip, double intensity) {
        if (s == null || intensity <= 0) return;
        int left = flip ? x - (s.width - 1 - s.anchorX) : x - s.anchorX;
        int top = y - s.anchorY;
        int x0 = Math.max(clipX0, left), y0 = Math.max(clipY0, top);
        int x1 = Math.min(clipX1, left + s.width), y1 = Math.min(clipY1, top + s.height);
        for (int yy = y0; yy < y1; yy++) {
            int srcRow = (yy - top) * s.width, dstRow = yy * width;
            for (int xx = x0; xx < x1; xx++) {
                int sx = xx - left;
                int c = s.pixels[srcRow + (flip ? s.width - 1 - sx : sx)];
                int a = c >>> ALPHA_SHIFT;
                if (a == 0) continue;
                pixels[dstRow + xx] =
                        addColor(pixels[dstRow + xx], c, intensity * a / CHANNEL_MAX_D);
            }
        }
    }

    /**
     * Zeichnet ein Sprite einfarbig, etwa als Silhouette oder Umriss: jedes nicht transparente
     * Pixel wird über {@link #pixel} mit der Farbe gemischt.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x Zielspalte des Ankers in Pixeln
     * @param y Zielzeile des Ankers in Pixeln
     * @param flip {@code true} spiegelt waagrecht um den Anker
     * @param argb Farbe mit Alpha
     */
    public void silhouette(Sprite s, int x, int y, boolean flip, int argb) {
        if (s == null) return;
        int left = flip ? x - (s.width - 1 - s.anchorX) : x - s.anchorX;
        int top = y - s.anchorY;
        for (int yy = 0; yy < s.height; yy++)
            for (int xx = 0; xx < s.width; xx++) {
                int c = s.pixels[yy * s.width + (flip ? s.width - 1 - xx : xx)];
                if (c >>> ALPHA_SHIFT != 0) pixel(left + xx, top + yy, argb);
            }
    }

    /**
     * Kopiert einen Streifen in voller Bildbreite aus einem anderen Puffer, etwa das Raumbild.
     * Halbtransparente Quellpixel werden gemischt, Spalten ausserhalb der Quelle deckend schwarz;
     * das Clipping gilt nicht.
     *
     * @param source Quellpixel zeilenweise als ARGB
     * @param sourceWidth Breite der Quelle in Pixeln
     * @param sourceX Spalte der Quelle, die auf Spalte 0 dieses Bildes fällt
     * @param destY Zielzeile der ersten Quellzeile
     * @param rows Zahl der kopierten Zeilen
     */
    public void copyStrip(int[] source, int sourceWidth, int sourceX, int destY, int rows) {
        int sourceHeight = source.length / sourceWidth;
        for (int y = 0; y < rows && y + destY < height && y < sourceHeight; y++) {
            int dy = y + destY;
            if (dy < 0) continue;
            for (int x = 0; x < width; x++) {
                int sx = sourceX + x;
                int c =
                        sx < 0 || sx >= sourceWidth
                                ? OUTSIDE_SOURCE_COLOR
                                : source[y * sourceWidth + sx];
                int a = c >>> ALPHA_SHIFT;
                if (a == CHANNEL_MAX) pixels[dy * width + x] = c;
                else if (a > 0) pixels[dy * width + x] = blend(pixels[dy * width + x], c, a);
            }
        }
    }

    /**
     * Mischt eine Vordergrundfarbe über eine Hintergrundfarbe; jeder Kanal wird ganzzahlig durch
     * 255 geteilt und damit abgerundet.
     *
     * @param dst Hintergrund als ARGB
     * @param src Vordergrund als ARGB, sein Alpha wird ignoriert
     * @param a Deckkraft des Vordergrunds 0 bis 255
     * @return deckende Mischfarbe
     */
    public static int blend(int dst, int src, int a) {
        int ia = CHANNEL_MAX - a;
        int r =
                (((src >> RED_SHIFT) & CHANNEL_MASK) * a + ((dst >> RED_SHIFT) & CHANNEL_MASK) * ia)
                        / CHANNEL_MAX;
        int g =
                (((src >> GREEN_SHIFT) & CHANNEL_MASK) * a
                                + ((dst >> GREEN_SHIFT) & CHANNEL_MASK) * ia)
                        / CHANNEL_MAX;
        int b = ((src & CHANNEL_MASK) * a + (dst & CHANNEL_MASK) * ia) / CHANNEL_MAX;
        return OPAQUE_ALPHA | r << RED_SHIFT | g << GREEN_SHIFT | b;
    }

    /**
     * Addiert eine Farbe kanalweise mit Sättigung bei 255; der Beitrag je Kanal wird abgeschnitten.
     *
     * @param dst Ausgangsfarbe als ARGB
     * @param rgb addierte Farbe, Alpha wird ignoriert
     * @param intensity Faktor auf die addierte Farbe
     * @return deckende Summe
     */
    public static int addColor(int dst, int rgb, double intensity) {
        int r =
                Math.min(
                        CHANNEL_MAX,
                        ((dst >> RED_SHIFT) & CHANNEL_MASK)
                                + (int) (((rgb >> RED_SHIFT) & CHANNEL_MASK) * intensity));
        int g =
                Math.min(
                        CHANNEL_MAX,
                        ((dst >> GREEN_SHIFT) & CHANNEL_MASK)
                                + (int) (((rgb >> GREEN_SHIFT) & CHANNEL_MASK) * intensity));
        int b =
                Math.min(
                        CHANNEL_MAX,
                        (dst & CHANNEL_MASK) + (int) ((rgb & CHANNEL_MASK) * intensity));
        return OPAQUE_ALPHA | r << RED_SHIFT | g << GREEN_SHIFT | b;
    }

    /**
     * Interpoliert linear zwischen zwei Farben.
     *
     * @param a erste Farbe als ARGB
     * @param b zweite Farbe als ARGB
     * @param t Anteil der zweiten Farbe, wird auf 0 bis 1 begrenzt
     * @return Mischfarbe mit voller Deckkraft
     */
    public static int mix(int a, int b, double t) {
        return blend(a, b, (int) Math.round(Math.max(0, Math.min(1, t)) * CHANNEL_MAX));
    }

    /**
     * Ersetzt das Alpha einer Farbe.
     *
     * @param argb Farbe, ihr bisheriges Alpha wird verworfen
     * @param alpha neue Deckkraft, wird auf 0 bis 1 begrenzt und auf 0 bis 255 gerundet
     * @return Farbe mit gesetztem Alpha
     */
    public static int alpha(int argb, double alpha) {
        return ((int) Math.round(Math.max(0, Math.min(1, alpha)) * CHANNEL_MAX) << ALPHA_SHIFT)
                | (argb & RGB_MASK);
    }
}
