package ch.zhaw.abyss.ui.art;

/**
 * Kleine Bitmap mit Zeichenlegende und Drehpunkt, die gedreht oder ungedreht auf eine Leinwand
 * gestempelt wird.
 *
 * <p>Muster: Pure Fabrication (aus {@link Painter} gelöst), Mitspieler {@link StampLegend}.
 *
 * @param rows Zeilen der Bitmap, ein Zeichen je Pixel; {@code .} und Leerzeichen bleiben leer
 * @param legend Zuordnung der Zeichen zu Farben
 * @param pivotX Drehpunkt in der Bitmap, Spalte in Pixeln
 * @param pivotY Drehpunkt in der Bitmap, Zeile in Pixeln
 */
record Stamp(String[] rows, StampLegend legend, double pivotX, double pivotY) {
    /** Abtastpunkt in der Mitte eines Zielpixels, Anteil einer Pixelkante. */
    private static final double PIXEL_CENTER = .5;

    void paint(Painter painter, double x, double y, double angle, boolean flip) {
        int h = rows.length, w = 0;
        for (String row : rows) w = Math.max(w, row.length());
        double reach = Math.hypot(Math.max(pivotX, w - pivotX), Math.max(pivotY, h - pivotY)) + 1;
        double cos = Math.cos(-angle), sin = Math.sin(-angle);
        for (int ty = (int) (y - reach); ty <= (int) (y + reach); ty++)
            for (int tx = (int) (x - reach); tx <= (int) (x + reach); tx++) {
                double dx = tx + PIXEL_CENTER - x, dy = ty + PIXEL_CENTER - y;
                double lx = dx * cos - dy * sin, ly = dx * sin + dy * cos;
                if (flip) lx = -lx;
                int sx = (int) Math.floor(lx + pivotX), sy = (int) Math.floor(ly + pivotY);
                if (sy < 0 || sy >= h || sx < 0 || sx >= rows[sy].length()) continue;
                char ch = rows[sy].charAt(sx);
                if (ch == '.' || ch == ' ') continue;
                legend.paint(painter, ch, tx, ty);
            }
    }

    void paintUpright(Painter painter, int x, int y) {
        for (int yy = 0; yy < rows.length; yy++)
            for (int xx = 0; xx < rows[yy].length(); xx++) {
                char ch = rows[yy].charAt(xx);
                if (ch == '.' || ch == ' ') continue;
                legend.paint(painter, ch, x + xx, y + yy);
            }
    }
}
