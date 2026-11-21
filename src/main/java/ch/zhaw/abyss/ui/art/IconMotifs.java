package ch.zhaw.abyss.ui.art;

/**
 * Wiederkehrende Motive der Symbole: Zahnrad, Schild, Kreuz, Herz, Blitz, Schneeflocke und Flamme,
 * dazu die Farbrampe aus einer Grundfarbe.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link IconArt} gelöst), Mitspieler sind die Symboltabellen.
 */
final class IconMotifs {
    /** Index der hellen Stufe einer Farbrampe aus {@link Pal#ramp}. */
    private static final int RAMP_LIGHT = 2;

    /** Zahl der Zähne des Zahnrads. */
    private static final int GEAR_TOOTH_COUNT = 8;

    /** Weissanteil der hellen Kante des Blitzes. */
    private static final double BOLT_HIGHLIGHT_SHARE = .4;

    /** Armlänge der Schneeflocke in Pixeln, gerade Arme. */
    private static final int SNOWFLAKE_ARM_PX = 3;

    /** Armlänge der Schneeflocke in Pixeln, schräge Arme. */
    private static final int SNOWFLAKE_DIAGONAL_PX = 2;

    /** Höhe des leuchtenden Flammenkerns in Pixeln bei Massstab 1. */
    private static final int FLAME_CORE_HEIGHT_PX = 8;

    /** Höhe des heissesten Kernabschnitts in Pixeln, von unten gezählt. */
    private static final int FLAME_HOT_CORE_PX = 4;

    private IconMotifs() {}

    /**
     * Vierstufige Farbrampe aus einer Grundfarbe. Leitet weiter an {@link Pal#ramp}.
     *
     * @param base Grundfarbe als ARGB
     * @return Stufen dunkel, mittel, hell, Glanz
     */
    static int[] ramp(int base) {
        return Pal.ramp(base);
    }

    /**
     * Zahnrad: Zähne als Pinselstriche, darüber eine schattierte Scheibe.
     *
     * @param p Leinwand
     * @param cx Mitte, Spalte in Pixeln
     * @param cy Mitte, Zeile in Pixeln
     * @param radius Radius der Scheibe in Pixeln
     * @param ramp Farbrampe; die Zähne nehmen die mittlere Stufe
     */
    static void gear(Painter p, double cx, double cy, double radius, int[] ramp) {
        for (int k = 0; k < GEAR_TOOTH_COUNT; k++) {
            double a = k * Math.PI / 4;
            p.thick(
                    cx,
                    cy,
                    cx + Math.cos(a) * (radius + 1.5),
                    cy + Math.sin(a) * (radius + 1.5),
                    2.2,
                    ramp[1]);
        }
        p.sphere(cx, cy, radius, radius, ramp);
    }

    /**
     * Wappenschild über die ganze Symbolfläche mit heller linker Hälfte und Mittelgrat.
     *
     * @param p Leinwand
     * @param ramp Farbrampe; mittlere Stufe für den Schild, helle für die linke Hälfte
     * @param light Farbe des Mittelgrats
     */
    static void shield(Painter p, int[] ramp, int light) {
        p.poly(new double[] {2, 14, 14, 8, 2}, new double[] {2, 2, 8, 15, 8}, ramp[1]);
        p.poly(new double[] {3, 8, 8, 3}, new double[] {3, 3, 13, 8}, ramp[RAMP_LIGHT]);
        p.line(8, 3, 8, 13, light);
    }

    /**
     * Breites Kreuz in der Symbolmitte mit Lichtkante oben und links.
     *
     * @param p Leinwand
     * @param base Grundfarbe
     * @param light Farbe der Lichtkante
     */
    static void cross(Painter p, int base, int light) {
        p.rect(6, 2, 4, 12, base);
        p.rect(2, 6, 12, 4, base);
        p.rect(6, 2, 1, 12, light);
        p.rect(2, 6, 12, 1, light);
    }

    /**
     * Herz aus zwei Kreisen und einer Spitze, mit zwei Glanzpixeln oben links.
     *
     * @param p Leinwand
     * @param base Grundfarbe
     * @param light Farbe der Glanzpixel
     */
    static void heart(Painter p, int base, int light) {
        p.ellipse(5, 6, 3.2, 3.2, base);
        p.ellipse(11, 6, 3.2, 3.2, base);
        p.poly(new double[] {2, 14, 8}, new double[] {7, 7, 14}, base);
        p.px(4, 4, light);
        p.px(5, 4, light);
    }

    /**
     * Leuchtender Blitz im Zickzack nach links unten, mit aufgehellter rechter Kante.
     *
     * @param p Leinwand
     * @param x Spalte der Blitzspitze in Pixeln
     * @param y Zeile der Blitzspitze in Pixeln
     * @param color Farbe des Blitzes
     */
    static void bolt(Painter p, int x, int y, int color) {
        int[][] pts = {
            {0, 0}, {-1, 1}, {-2, 2}, {-3, 3}, {-1, 3}, {0, 3}, {-1, 4}, {-2, 5}, {-3, 6}, {-4, 7}
        };
        for (int[] pt : pts) {
            p.light(x + pt[0], y + pt[1], color);
            p.light(x + pt[0] + 1, y + pt[1], Pal.mix(color, Pal.WHITE, BOLT_HIGHLIGHT_SHARE));
        }
    }

    /**
     * Schneeflocke aus vier geraden und vier kürzeren schrägen Armen.
     *
     * @param p Leinwand
     * @param cx Mitte, Spalte in Pixeln
     * @param cy Mitte, Zeile in Pixeln
     * @param color Farbe der Flocke
     */
    static void snowflake(Painter p, int cx, int cy, int color) {
        for (int k = -SNOWFLAKE_ARM_PX; k <= SNOWFLAKE_ARM_PX; k++) {
            p.px(cx + k, cy, color);
            p.px(cx, cy + k, color);
            if (Math.abs(k) <= SNOWFLAKE_DIAGONAL_PX) {
                p.px(cx + k, cy + k, color);
                p.px(cx + k, cy - k, color);
            }
        }
    }

    /**
     * Flamme aus einem Rostdreieck mit leuchtendem Kern, unten heisser.
     *
     * @param p Leinwand
     * @param cx Mittelachse, Spalte in Pixeln
     * @param bottom Unterkante, Zeile in Pixeln
     * @param scale Massstab; 1 ergibt eine 12 Pixel hohe Flamme
     */
    static void flame(Painter p, int cx, int bottom, double scale) {
        p.poly(
                new double[] {cx - 5 * scale, cx, cx + 5 * scale},
                new double[] {bottom, bottom - 12 * scale, bottom},
                Pal.RUST_4);
        for (int y = 0; y < FLAME_CORE_HEIGHT_PX * scale; y++)
            p.light(cx, bottom - 2 - y, y < FLAME_HOT_CORE_PX ? Pal.RUST_7 : Pal.RUST_6);
        p.light(cx - 1, bottom - 3, Pal.RUST_6);
        p.light(cx + 1, bottom - 3, Pal.RUST_6);
    }
}
