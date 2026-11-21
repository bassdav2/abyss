package ch.zhaw.abyss.ui.art;

/**
 * Ressourcen- und Raumsymbole, die über ihren Namen gefunden werden.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 */
final class Symbol {
    private Symbol() {}

    static void scrap(Painter p) {
        IconMotifs.gear(p, 8, 8, 5, IconMotifs.r(Pal.RUST_4));
        p.ellipse(8, 8, 1.5, 1.5, Pal.INK);
    }

    static void core(Painter p) {
        p.poly(new double[] {8, 13, 8, 3}, new double[] {2, 8, 14, 8}, Pal.TEAL_3);
        p.poly(new double[] {8, 11, 8, 5}, new double[] {4, 8, 12, 8}, Pal.TEAL_5);
        p.light(8, 7, Pal.WHITE);
    }

    static void kit(Painter p) {
        p.box(3, 4, 10, 9, IconMotifs.r(Pal.RED_2));
        p.rect(6, 2, 4, 2, Pal.STEEL_4);
        p.rect(7, 6, 2, 5, Pal.BONE);
        p.rect(5, 7, 6, 2, Pal.BONE);
    }

    static void heart(Painter p) {
        IconMotifs.heart(p, Pal.RED_3, Pal.RED_5);
    }

    static void energy(Painter p) {
        IconMotifs.bolt(p, 8, 2, Pal.TEAL_5);
    }

    static void dash(Painter p) {
        for (int i = 0; i < 3; i++)
            p.thick(2 + i * 2, 5 + i * 3, 10 + i, 5 + i * 3, 1.5, Pal.STEEL_6);
        p.poly(new double[] {10, 15, 10}, new double[] {3, 8, 13}, Pal.TEAL_4);
    }

    static void lock(Painter p) {
        p.box(3, 7, 10, 8, IconMotifs.r(Pal.STEEL_4));
        p.thick(5, 7, 5, 3, 2, Pal.STEEL_5);
        p.thick(11, 7, 11, 3, 2, Pal.STEEL_5);
        p.thick(5, 3, 11, 3, 2, Pal.STEEL_5);
        p.rect(7, 10, 2, 3, Pal.INK);
    }

    static void skull(Painter p) {
        p.sphere(8, 7, 5.5, 5, IconMotifs.r(Pal.BONE));
        p.rect(5, 11, 6, 3, Pal.PAPER);
        p.rect(5, 6, 2, 2, Pal.INK);
        p.rect(9, 6, 2, 2, Pal.INK);
    }

    static void chest(Painter p) {
        p.box(2, 6, 12, 8, IconMotifs.r(Pal.RUST_3));
        p.box(2, 3, 12, 4, IconMotifs.r(Pal.RUST_4));
        p.rect(7, 6, 2, 3, Pal.RUST_6);
    }

    static void elite(Painter p) {
        p.poly(
                new double[] {2, 5, 8, 11, 14, 12, 4},
                new double[] {5, 9, 3, 9, 5, 13, 13},
                Pal.RUST_5);
        p.light(8, 5, Pal.RED_4);
    }

    static void boss(Painter p) {
        p.sphere(8, 8, 6, 6, IconMotifs.r(Pal.RED_2));
        p.light(6, 7, Pal.RUST_7);
        p.light(10, 7, Pal.RUST_7);
        p.rect(5, 11, 6, 1, Pal.INK);
    }

    static void shop(Painter p) {
        IconMotifs.gear(p, 8, 8, 5, IconMotifs.r(Pal.RUST_5));
        p.rect(7, 4, 2, 8, Pal.INK);
    }

    static void shrine(Painter p) {
        p.rect(7, 2, 2, 12, Pal.VIOLET_3);
        p.rect(4, 5, 8, 2, Pal.VIOLET_3);
        p.light(8, 5, Pal.VIOLET_5);
    }

    static void workshop(Painter p) {
        p.thick(3, 13, 11, 5, 2, Pal.STEEL_5);
        p.rect(9, 2, 5, 3, Pal.STEEL_6);
        p.thick(3, 4, 12, 13, 2, Pal.RUST_4);
    }

    static void cache(Painter p) {
        p.box(3, 4, 10, 10, IconMotifs.r(Pal.GREEN_2));
        p.rect(7, 6, 2, 6, Pal.BONE);
        p.rect(5, 8, 6, 2, Pal.BONE);
    }
}
