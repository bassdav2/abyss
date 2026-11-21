package ch.zhaw.abyss.ui.art;

/**
 * Helmformen der Taucherfigur: Rundhelm, Glaskuppel, Panzerhelm und Laternenhelm samt Helmlampe.
 *
 * <p>Zeichnungsdaten: Koordinaten relativ zur Helmmitte in Pixeln.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (je Helmform ein geteiltes Exemplar), Mitspieler {@link DiverArt}.
 */
final class HelmetStyle {
    /** Klassischer Rundhelm, gespeicherter Index 0 und Rückfall für jeden unbekannten Index. */
    private static final HelmetStyle ROUND = new HelmetStyle(HelmetStyle::roundHelmet);

    /** Glaskuppel, gespeicherter Index 1. */
    private static final HelmetStyle GLASS_DOME = new HelmetStyle(HelmetStyle::glassDome);

    /** Panzerhelm, gespeicherter Index 2. */
    private static final HelmetStyle ARMORED = new HelmetStyle(HelmetStyle::armoredHelmet);

    /** Laternenhelm, gespeicherter Index 3. */
    private static final HelmetStyle LANTERN = new HelmetStyle(HelmetStyle::lanternHelmet);

    /** Zeichnung dieser Helmform. */
    private final Shape shape;

    private HelmetStyle(Shape shape) {
        this.shape = shape;
    }

    static HelmetStyle of(int index) {
        return switch (index) {
            case 1 -> GLASS_DOME;
            case 2 -> ARMORED;
            case 3 -> LANTERN;
            default -> ROUND;
        };
    }

    void paint(Painter p, double cx, double cy, int[] trim, int visor) {
        shape.paint(p, cx, cy, trim, visor);
    }

    private static void roundHelmet(Painter p, double cx, double cy, int[] trim, int visor) {
        // Klassischer Rundhelm mit Frontbullauge, Nieten und Halsring.
        int visorDark = Pal.mix(visor, Pal.INK, .45);
        p.rect((int) cx - 6, (int) cy + 4, 13, 3, trim[0]);
        p.rect((int) cx - 5, (int) cy + 4, 11, 1, trim[1]);
        p.sphere(cx, cy - .5, 7.5, 7.5, trim);
        p.ellipse(cx + 3.5, cy, 3.4, 3.4, trim[0]);
        p.ellipse(cx + 3.5, cy, 2.4, 2.4, visorDark);
        p.light((int) cx + 3, (int) cy - 1, visor);
        p.light((int) cx + 4, (int) cy - 1, visor);
        p.light((int) cx + 4, (int) cy, Pal.mix(visor, Pal.WHITE, .5));
        p.light((int) cx + 3, (int) cy, visor);
        p.px((int) cx - 4, (int) cy + 1, trim[0]);
        p.ellipse(cx - 4, cy - 1, 1.5, 1.8, trim[0]);
        p.px((int) cx - 4, (int) cy - 2, Pal.mix(visor, Pal.INK, .3));
        p.px((int) cx, (int) cy - 6, trim[3]);
        p.px((int) cx - 3, (int) cy - 5, trim[3]);
        lamp(p, cx + 2, cy - 8);
    }

    private static void glassDome(Painter p, double cx, double cy, int[] trim, int visor) {
        // Glaskuppel: dunkles Glas mit Glanzlicht, darin das leuchtende Gesichtsfeld.
        int visorDark = Pal.mix(visor, Pal.INK, .45);
        p.rect((int) cx - 6, (int) cy + 4, 13, 3, trim[1]);
        p.rect((int) cx - 6, (int) cy + 6, 13, 1, trim[0]);
        p.sphere(cx, cy - 1, 7.5, 7, new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_5});
        p.ellipse(cx + 1.5, cy, 3.5, 3, visorDark);
        p.light((int) cx + 2, (int) cy - 1, visor);
        p.light((int) cx + 3, (int) cy - 1, visor);
        p.light((int) cx + 2, (int) cy, Pal.mix(visor, Pal.WHITE, .4));
        p.px((int) cx - 3, (int) cy - 5, Pal.TEAL_6);
        p.px((int) cx - 4, (int) cy - 4, Pal.TEAL_5);
        p.px((int) cx - 2, (int) cy - 6, Pal.TEAL_5);
        lamp(p, cx + 1, cy - 8);
    }

    private static void armoredHelmet(Painter p, double cx, double cy, int[] trim, int visor) {
        // Panzerhelm: kantig mit durchgehendem Sehschlitz.
        double[] xs = {cx - 7, cx + 5, cx + 8, cx + 8, cx - 7};
        double[] ys = {cy - 6, cy - 7, cy - 3, cy + 6, cy + 6};
        p.poly(xs, ys, trim[1]);
        p.rect((int) cx - 7, (int) cy - 6, 12, 1, trim[2]);
        p.rect((int) cx - 7, (int) cy + 4, 15, 2, trim[0]);
        p.rect((int) cx - 1, (int) cy - 2, 9, 3, Pal.INK);
        for (int x = 0; x < 8; x++)
            p.light((int) cx + x, (int) cy - 1, x > 5 ? Pal.mix(visor, Pal.WHITE, .4) : visor);
        p.px((int) cx - 5, (int) cy - 3, trim[3]);
        p.px((int) cx - 5, (int) cy + 1, trim[3]);
        lamp(p, cx - 2, cy - 8);
    }

    private static void lanternHelmet(Painter p, double cx, double cy, int[] trim, int visor) {
        // Laternenhelm: kleiner Rundhelm mit Köderlampe an einer Antenne.
        int visorDark = Pal.mix(visor, Pal.INK, .45);
        p.rect((int) cx - 5, (int) cy + 4, 11, 2, trim[0]);
        p.sphere(cx, cy, 6.5, 6.5, trim);
        p.ellipse(cx + 3, cy, 2.6, 2.6, trim[0]);
        p.ellipse(cx + 3, cy, 1.7, 1.7, visorDark);
        p.light((int) cx + 3, (int) cy - 1, visor);
        p.light((int) cx + 4, (int) cy, visor);
        p.line((int) cx - 1, (int) cy - 6, (int) cx + 2, (int) cy - 11, trim[0]);
        p.line((int) cx + 2, (int) cy - 11, (int) cx + 7, (int) cy - 10, trim[0]);
        p.light((int) cx + 8, (int) cy - 9, Pal.RUST_7);
        p.light((int) cx + 8, (int) cy - 8, Pal.RUST_6);
        p.light((int) cx + 9, (int) cy - 9, Pal.RUST_6);
        p.light((int) cx + 7, (int) cy - 9, Pal.RUST_6);
    }

    private static void lamp(Painter p, double x, double y) {
        int lx = (int) Math.round(x), ly = (int) Math.round(y);
        p.rect(lx - 1, ly, 3, 2, Pal.STEEL_3);
        p.light(lx + 1, ly, Pal.RUST_7);
        p.light(lx + 2, ly, Pal.BONE);
        p.light(lx + 2, ly + 1, Pal.RUST_7);
    }

    @FunctionalInterface
    private interface Shape {
        void paint(Painter p, double cx, double cy, int[] trim, int visor);
    }
}
