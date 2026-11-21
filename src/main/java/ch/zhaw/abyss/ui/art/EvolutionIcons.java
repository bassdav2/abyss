package ch.zhaw.abyss.ui.art;

/**
 * Symbole der Evolutionen: ein schillernder Ring um ein eigenes Emblem.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine Zeichnung), Mitspieler {@link IconArt}.
 */
final class EvolutionIcons {
    private EvolutionIcons() {}

    static void ring(Painter p) {
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI * 2 / 28;
            int x = (int) Math.round(8 + Math.cos(a) * 7),
                    y = (int) Math.round(8 + Math.sin(a) * 7);
            p.light(x, y, Pal.prism(i / 28.0, .5));
        }
    }

    static void stormBlades(Painter p) {
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3;
            double bx = 8 + Math.cos(a) * 4.5, by = 8 + Math.sin(a) * 4.5;
            p.thick(
                    bx,
                    by,
                    bx + Math.cos(a + 1.6) * 2.5,
                    by + Math.sin(a + 1.6) * 2.5,
                    1.5,
                    Pal.STEEL_7);
        }
        p.ellipse(8, 8, 1.5, 1.5, Pal.RUST_5);
    }

    static void thunderhead(Painter p) {
        p.ellipse(8, 6, 4.5, 2.5, Pal.STEEL_4);
        p.ellipse(6, 5, 2.5, 2, Pal.STEEL_5);
        IconMotifs.bolt(p, 6, 7, Pal.TEAL_6);
        p.light(9, 12, Pal.WHITE);
    }

    static void supernova(Painter p) {
        p.sphere(8, 8, 4, 4, IconMotifs.r(Pal.RUST_5));
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            p.light(
                    (int) Math.round(8 + Math.cos(a) * 5),
                    (int) Math.round(8 + Math.sin(a) * 5),
                    Pal.RUST_7);
        }
        p.light(8, 8, Pal.WHITE);
    }

    static void tempest(Painter p) {
        for (int k = -2; k <= 2; k++)
            p.thick(4, 8, 12, 8 + k * 2.2, 1, k == 0 ? Pal.TEAL_6 : Pal.TEAL_4);
        p.light(12, 8, Pal.WHITE);
    }

    static void missileSwarm(Painter p) {
        for (int k = 0; k < 3; k++) {
            int x = 4 + k * 3, y = 11 - k * 3;
            p.thick(x, y + 2, x + 2, y, 1.5, Pal.STEEL_6);
            p.light(x, y + 3, Pal.RUST_6);
        }
    }

    static void deathEye(Painter p) {
        p.ellipse(8, 8, 5, 3, Pal.BONE);
        p.ellipse(8, 8, 2.2, 2.2, Pal.RED_3);
        p.light(8, 8, Pal.WHITE);
        p.light(9, 7, Pal.RED_5);
    }

    static void bastion(Painter p) {
        IconMotifs.shield(p, IconMotifs.r(Pal.TEAL_3), Pal.TEAL_6);
        p.light(8, 7, Pal.WHITE);
    }

    static void inferno(Painter p) {
        IconMotifs.flame(p, 8, 13, 1.1);
        p.light(8, 8, Pal.WHITE);
    }

    static void absoluteZero(Painter p) {
        for (int k = 0; k < 3; k++) {
            double a = k * Math.PI / 3;
            p.thick(
                    8 - Math.cos(a) * 5,
                    8 - Math.sin(a) * 5,
                    8 + Math.cos(a) * 5,
                    8 + Math.sin(a) * 5,
                    1,
                    Pal.TEAL_6);
        }
        p.light(8, 8, Pal.WHITE);
    }

    static void bloodPact(Painter p) {
        IconMotifs.cross(p, Pal.RED_2, Pal.RED_5);
        p.light(8, 8, Pal.RED_5);
    }

    static void phaseStorm(Painter p) {
        for (int k = 0; k < 3; k++) {
            int x = 4 + k * 3;
            p.rect(x, 5, 2, 7, Pal.prism(k / 3.0 + .6, .45));
        }
        p.light(13, 8, Pal.WHITE);
    }
}
