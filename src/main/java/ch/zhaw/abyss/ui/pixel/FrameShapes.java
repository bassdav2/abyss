package ch.zhaw.abyss.ui.pixel;

/**
 * Zeichnet Linien, Rahmen und Kreise und addiert Licht auf Rechtecke und Kreise, jeweils in ein
 * {@link Frame} und innerhalb seines Clipping-Rechtecks.
 *
 * <p>Muster: Pure Fabrication (aus {@link Frame} gelöst).
 */
final class FrameShapes {
    /** Höchstzahl gesetzter Pixel einer Linie; schützt vor endlosen Schleifen bei Ausreissern. */
    private static final int MAX_LINE_PIXELS = 4096;

    /** Zuschlag zum Radius unter der Wurzel, der die Kreisscheibe an den Rändern rundet. */
    private static final double DISC_EDGE_BIAS = .8;

    /** Zahl der Zeilen, die Ober- und Unterkante eines Rahmens belegen. */
    private static final int TOP_AND_BOTTOM_ROWS = 2;

    /** Bild, in das dieses Exemplar zeichnet; es gehört zu genau einem Frame. */
    private final Frame frame;

    /**
     * Bindet den Mitarbeiter an sein Bild.
     *
     * @param frame Bild, in das gezeichnet wird
     */
    FrameShapes(Frame frame) {
        this.frame = frame;
    }

    /**
     * Addiert Licht auf ein Rechteck. Anders als {@link Frame#add} ohne Frühausstieg: eine negative
     * Intensität wird gerechnet.
     *
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     * @param rgb addierte Farbe, Alpha wird ignoriert
     * @param intensity Faktor auf die Farbe, üblich 0 bis 1
     */
    void addRect(int x, int y, int w, int h, int rgb, double intensity) {
        int x0 = Math.max(frame.clipX0, x), y0 = Math.max(frame.clipY0, y);
        int x1 = Math.min(frame.clipX1, x + w), y1 = Math.min(frame.clipY1, y + h);
        for (int yy = y0; yy < y1; yy++)
            for (int xx = x0; xx < x1; xx++) {
                int i = yy * frame.width + xx;
                frame.pixels[i] = Argb.addColor(frame.pixels[i], rgb, intensity);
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
    void rect(int x, int y, int w, int h, int argb) {
        frame.fill(x, y, w, 1, argb);
        frame.fill(x, y + h - 1, w, 1, argb);
        frame.fill(x, y + 1, 1, h - TOP_AND_BOTTOM_ROWS, argb);
        frame.fill(x + w - 1, y + 1, 1, h - TOP_AND_BOTTOM_ROWS, argb);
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
    void line(int x0, int y0, int x1, int y1, int argb) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        for (int guard = 0; guard < MAX_LINE_PIXELS; guard++) {
            frame.pixel(x0, y0, argb);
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
    void lineAdd(int x0, int y0, int x1, int y1, int rgb, double intensity) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        for (int guard = 0; guard < MAX_LINE_PIXELS; guard++) {
            frame.add(x0, y0, rgb, intensity);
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
    void disc(int cx, int cy, int r, int argb) {
        for (int y = -r; y <= r; y++) {
            int span = (int) Math.sqrt(r * r - y * y + r * DISC_EDGE_BIAS);
            frame.fill(cx - span, cy + y, span * 2 + 1, 1, argb);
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
    void glow(int cx, int cy, int r, int rgb, double intensity) {
        if (r <= 0 || intensity <= 0) return;
        int r2 = r * r;
        for (int y = -r; y <= r; y++)
            for (int x = -r; x <= r; x++) {
                int d = x * x + y * y;
                if (d >= r2) continue;
                double f = 1 - (double) d / r2;
                frame.add(cx + x, cy + y, rgb, intensity * f * f);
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
    void circle(int cx, int cy, int r, int argb) {
        int x = r, y = 0, err = 1 - r;
        while (x >= y) {
            frame.pixel(cx + x, cy + y, argb);
            frame.pixel(cx + y, cy + x, argb);
            frame.pixel(cx - y, cy + x, argb);
            frame.pixel(cx - x, cy + y, argb);
            frame.pixel(cx - x, cy - y, argb);
            frame.pixel(cx - y, cy - x, argb);
            frame.pixel(cx + y, cy - x, argb);
            frame.pixel(cx + x, cy - y, argb);
            y++;
            if (err < 0) err += 2 * y + 1;
            else {
                x--;
                err += 2 * (y - x) + 1;
            }
        }
    }
}
