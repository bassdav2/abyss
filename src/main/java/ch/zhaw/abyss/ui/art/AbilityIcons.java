package ch.zhaw.abyss.ui.art;

/**
 * Symbole der aktiven Fähigkeiten.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine Zeichnung), Mitspieler {@link IconArt}.
 */
final class AbilityIcons {
    private AbilityIcons() {}

    static void pulse(Painter p) {
        p.ellipse(8, 8, 6.5, 6.5, Pal.TEAL_2);
        p.ellipse(8, 8, 5, 5, Pal.INK);
        p.ellipse(8, 8, 3, 3, Pal.TEAL_3);
        p.light(8, 8, Pal.TEAL_6);
    }

    static void arc(Painter p) {
        IconMotifs.bolt(p, 8, 1, Pal.TEAL_6);
        IconMotifs.bolt(p, 4, 4, Pal.TEAL_4);
    }

    static void aegis(Painter p) {
        IconMotifs.shield(p, IconMotifs.r(Pal.TEAL_3), Pal.TEAL_5);
        p.light(8, 7, Pal.WHITE);
    }

    static void torpedo(Painter p) {
        p.rect(2, 6, 10, 4, Pal.STEEL_5);
        p.rect(2, 6, 10, 1, Pal.STEEL_7);
        p.ellipse(12, 8, 2.5, 2, Pal.RED_3);
        p.rect(1, 4, 2, 8, Pal.STEEL_3);
    }

    static void sonar(Painter p) {
        for (int rr = 2; rr <= 6; rr += 2)
            for (int k = -4; k <= 4; k++) {
                double a = k * .18;
                p.light(
                        (int) Math.round(3 + Math.cos(a) * rr * 1.8),
                        (int) Math.round(8 + Math.sin(a) * rr * 1.8),
                        rr == 6 ? Pal.TEAL_4 : Pal.TEAL_6);
            }
        p.rect(1, 7, 3, 3, Pal.STEEL_5);
    }

    static void cryo(Painter p) {
        p.sphere(8, 9, 5, 5, IconMotifs.r(0xFF4A8ACF));
        p.rect(7, 2, 2, 3, Pal.STEEL_5);
        IconMotifs.snowflake(p, 8, 9, Pal.WHITE);
    }

    static void drone(Painter p) {
        p.sphere(8, 9, 4.5, 4, IconMotifs.r(Pal.STEEL_5));
        p.rect(2, 3, 12, 1, Pal.STEEL_6);
        p.rect(7, 4, 2, 2, Pal.STEEL_3);
        p.light(10, 9, Pal.TEAL_5);
    }

    static void overdrive(Painter p) {
        p.poly(new double[] {9, 3, 8, 6, 13, 8}, new double[] {1, 9, 9, 15, 7, 7}, Pal.RUST_5);
        p.light(8, 8, Pal.RUST_7);
    }
}
