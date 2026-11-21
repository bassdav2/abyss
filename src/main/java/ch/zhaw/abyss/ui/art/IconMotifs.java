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
    private IconMotifs() {}

    static int[] ramp(int base) {
        return Pal.ramp(base);
    }

    static void gear(Painter p, double cx, double cy, double radius, int[] ramp) {
        for (int k = 0; k < 8; k++) {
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

    static void shield(Painter p, int[] ramp, int light) {
        p.poly(new double[] {2, 14, 14, 8, 2}, new double[] {2, 2, 8, 15, 8}, ramp[1]);
        p.poly(new double[] {3, 8, 8, 3}, new double[] {3, 3, 13, 8}, ramp[2]);
        p.line(8, 3, 8, 13, light);
    }

    static void cross(Painter p, int base, int light) {
        p.rect(6, 2, 4, 12, base);
        p.rect(2, 6, 12, 4, base);
        p.rect(6, 2, 1, 12, light);
        p.rect(2, 6, 12, 1, light);
    }

    static void heart(Painter p, int base, int light) {
        p.ellipse(5, 6, 3.2, 3.2, base);
        p.ellipse(11, 6, 3.2, 3.2, base);
        p.poly(new double[] {2, 14, 8}, new double[] {7, 7, 14}, base);
        p.px(4, 4, light);
        p.px(5, 4, light);
    }

    static void bolt(Painter p, int x, int y, int color) {
        int[][] pts = {
            {0, 0}, {-1, 1}, {-2, 2}, {-3, 3}, {-1, 3}, {0, 3}, {-1, 4}, {-2, 5}, {-3, 6}, {-4, 7}
        };
        for (int[] pt : pts) {
            p.light(x + pt[0], y + pt[1], color);
            p.light(x + pt[0] + 1, y + pt[1], Pal.mix(color, Pal.WHITE, .4));
        }
    }

    static void snowflake(Painter p, int cx, int cy, int color) {
        for (int k = -3; k <= 3; k++) {
            p.px(cx + k, cy, color);
            p.px(cx, cy + k, color);
            if (Math.abs(k) <= 2) {
                p.px(cx + k, cy + k, color);
                p.px(cx + k, cy - k, color);
            }
        }
    }

    static void flame(Painter p, int cx, int bottom, double scale) {
        p.poly(
                new double[] {cx - 5 * scale, cx, cx + 5 * scale},
                new double[] {bottom, bottom - 12 * scale, bottom},
                Pal.RUST_4);
        for (int y = 0; y < 8 * scale; y++)
            p.light(cx, bottom - 2 - y, y < 4 ? Pal.RUST_7 : Pal.RUST_6);
        p.light(cx - 1, bottom - 3, Pal.RUST_6);
        p.light(cx + 1, bottom - 3, Pal.RUST_6);
    }
}
