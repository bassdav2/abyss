package ch.zhaw.abyss.ui.art;

/**
 * Symbole der Waffen.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine Zeichnung), Mitspieler {@link IconArt}.
 */
final class WeaponIcons {
    private WeaponIcons() {}

    static void wrench(Painter p) {
        p.thick(3, 13, 10, 6, 2, Pal.STEEL_4);
        p.thick(2, 14, 4, 12, 2.5, Pal.RED_2);
        p.rect(9, 2, 5, 3, Pal.STEEL_6);
        p.rect(12, 5, 2, 3, Pal.STEEL_6);
    }

    static void knives(Painter p) {
        p.thick(3, 13, 12, 4, 2, Pal.STEEL_7);
        p.thick(2, 14, 5, 11, 2.5, Pal.RED_2);
        p.thick(6, 13, 13, 7, 1.5, Pal.STEEL_6);
    }

    static void torchLance(Painter p) {
        p.thick(2, 14, 12, 4, 2, Pal.STEEL_4);
        p.light(13, 3, Pal.WHITE);
        p.light(14, 2, 0xFFFFE9A8);
        p.light(12, 3, Pal.RUST_6);
    }

    static void anchor(Painter p) {
        p.thick(3, 13, 9, 7, 2, Pal.RUST_2);
        p.poly(new double[] {7, 14, 14, 11}, new double[] {3, 3, 10, 7}, Pal.STEEL_5);
        p.rect(10, 2, 4, 2, Pal.STEEL_7);
    }

    static void harpoon(Painter p) {
        p.rect(1, 8, 11, 3, Pal.STEEL_3);
        p.rect(3, 11, 3, 3, Pal.RUST_2);
        p.thick(4, 7, 15, 7, 1, Pal.STEEL_6);
        p.px(15, 6, Pal.STEEL_7);
        p.px(15, 8, Pal.STEEL_7);
    }

    static void tesla(Painter p) {
        p.sphere(8, 9, 5, 5, IconMotifs.r(Pal.STEEL_3));
        p.rect(4, 4, 8, 2, Pal.RUST_4);
        IconMotifs.bolt(p, 12, 2, Pal.TEAL_6);
    }

    static void grapple(Painter p) {
        p.thick(2, 14, 11, 5, 1.5, Pal.STEEL_4);
        p.thick(2, 14, 4, 12, 2.5, Pal.RED_2);
        p.thick(11, 5, 14, 2, 1.5, Pal.STEEL_6);
        p.thick(11, 5, 14, 7, 1.5, Pal.STEEL_6);
        p.px(14, 1, Pal.STEEL_7);
    }

    static void drill(Painter p) {
        p.thick(2, 14, 7, 9, 2.5, Pal.RED_2);
        p.box(6, 6, 4, 4, IconMotifs.r(Pal.RUST_4));
        p.poly(new double[] {9, 15, 11}, new double[] {5, 1, 11}, Pal.STEEL_6);
        p.line(10, 6, 13, 3, Pal.STEEL_7);
        p.line(10, 8, 14, 4, Pal.STEEL_4);
    }

    static void plasma(Painter p) {
        p.box(2, 7, 9, 4, IconMotifs.r(Pal.STEEL_4));
        p.rect(4, 11, 2, 3, Pal.RUST_2);
        p.ellipse(12.5, 8.5, 2.5, 2.5, Pal.TEAL_3);
        p.light(12, 8, Pal.TEAL_6);
        p.light(14, 7, Pal.WHITE);
    }

    static void scythe(Painter p) {
        p.thick(3, 15, 10, 2, 1.5, Pal.STEEL_3);
        p.thick(10, 2, 15, 5, 2, Pal.STEEL_6);
        p.thick(15, 5, 13, 9, 1.5, Pal.STEEL_7);
        p.px(12, 9, Pal.TEAL_5);
    }
}
