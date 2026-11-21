package ch.zhaw.abyss.ui.art;

/**
 * Kleine Grafiken für Beute und Geschosse, die über ihren Namen gefunden werden.
 *
 * <p>Zeichnungsdaten: Leinwand 20 x 12 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Grafik eine konkrete {@link Drawing}), Mitspieler {@link PropArt}.
 */
final class SmallSprite {
    private SmallSprite() {}

    static void scrap(Painter p, String name) {
        boolean turn = name.endsWith("1");
        p.ellipse(10, 6, 3, 3, Pal.RUST_4);
        if (turn) {
            p.px(10, 2, Pal.RUST_5);
            p.px(10, 10, Pal.RUST_3);
            p.px(6, 6, Pal.RUST_3);
            p.px(14, 6, Pal.RUST_5);
        } else {
            p.px(7, 3, Pal.RUST_5);
            p.px(13, 3, Pal.RUST_5);
            p.px(7, 9, Pal.RUST_3);
            p.px(13, 9, Pal.RUST_3);
        }
        p.px(10, 6, Pal.INK);
        p.light(9, 5, Pal.RUST_7);
    }

    static void health(Painter p) {
        p.lightRect(9, 3, 2, 6, Pal.GREEN_5);
        p.lightRect(7, 5, 6, 2, Pal.GREEN_5);
        p.px(10, 4, Pal.WHITE);
    }

    static void energy(Painter p) {
        int[][] pts = {{11, 2}, {10, 3}, {9, 4}, {8, 5}, {10, 5}, {11, 5}, {10, 6}, {9, 7}, {8, 8}};
        for (int[] pt : pts) p.light(pt[0], pt[1], Pal.TEAL_5);
    }

    static void core(Painter p) {
        p.poly(new double[] {10, 14, 10, 6}, new double[] {1, 6, 11, 6}, Pal.TEAL_3);
        p.light(10, 4, Pal.TEAL_6);
        p.light(10, 5, Pal.WHITE);
        p.light(9, 6, Pal.TEAL_5);
    }

    static void harpoon(Painter p) {
        p.rect(2, 5, 13, 1, Pal.STEEL_5);
        p.rect(2, 6, 13, 1, Pal.STEEL_3);
        p.poly(new double[] {14, 19, 14}, new double[] {3, 6, 9}, Pal.STEEL_7);
        p.rect(1, 4, 2, 4, Pal.RUST_4);
    }

    static void eharpoon(Painter p) {
        p.rect(1, 5, 14, 2, Pal.RUST_2);
        p.poly(new double[] {14, 19, 14}, new double[] {2, 6, 10}, Pal.RED_3);
        p.light(17, 6, Pal.RED_4);
    }

    static void torpedo(Painter p) {
        p.rect(4, 4, 11, 4, Pal.STEEL_5);
        p.rect(4, 4, 11, 1, Pal.STEEL_7);
        p.ellipse(15, 6, 2.5, 2, Pal.RED_3);
        p.rect(2, 3, 2, 6, Pal.STEEL_3);
        p.light(16, 5, Pal.RED_4);
    }

    static void mine(Painter p) {
        p.sphere(10, 7, 4, 3.5, Ramps.STEEL_1_2_4_5);
        p.px(6, 4, Pal.STEEL_4);
        p.px(14, 4, Pal.STEEL_4);
        p.px(10, 2, Pal.STEEL_4);
    }

    static void cryo(Painter p) {
        p.sphere(10, 6, 3.5, 3.5, new int[] {0xFF2A5A8A, 0xFF4A8ACF, 0xFF8AC0F0, Pal.WHITE});
        p.light(10, 6, Pal.TEAL_6);
    }

    static void drone(Painter p, String name) {
        boolean wide = name.endsWith("0");
        p.rect(wide ? 4 : 7, 1, wide ? 12 : 6, 1, Pal.STEEL_6);
        p.rect(9, 2, 2, 2, Pal.STEEL_3);
        p.sphere(10, 7, 4, 3.5, new int[] {Pal.RUST_2, Pal.RUST_4, Pal.RUST_5, Pal.RUST_7});
        p.light(12, 7, Pal.TEAL_5);
        p.light(13, 7, Pal.TEAL_6);
    }
}
