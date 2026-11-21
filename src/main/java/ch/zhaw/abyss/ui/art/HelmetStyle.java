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
    /** Stufe der Metallrampe für die helle Fläche. */
    private static final int TRIM_LIGHT = 2;

    /** Stufe der Metallrampe für den Glanz. */
    private static final int TRIM_GLOSS = 3;

    /** Gespeicherter Index der Glaskuppel. */
    private static final int GLASS_DOME_INDEX = 1;

    /** Gespeicherter Index des Panzerhelms. */
    private static final int ARMORED_INDEX = 2;

    /** Gespeicherter Index des Laternenhelms. */
    private static final int LANTERN_INDEX = 3;

    /** Anteil Tinte im dunklen Visierglas. */
    private static final double VISOR_DARK_INK_SHARE = .45;

    /** Anteil Weiss im Glanzlicht des Visiers von Glaskuppel und Panzerhelm. */
    private static final double VISOR_GLINT_WHITE_SHARE = .4;

    /** Anteil Weiss im Glanzlicht des Bullauges am Rundhelm. */
    private static final double ROUND_VISOR_GLINT_WHITE_SHARE = .5;

    /** Anteil Tinte im Glas des seitlichen Bullauges am Rundhelm. */
    private static final double SIDE_PORT_INK_SHARE = .3;

    /** Länge des leuchtenden Sehschlitzes am Panzerhelm in Pixeln. */
    private static final int SLIT_LENGTH_PX = 8;

    /** Spalte im Sehschlitz, nach der das Glanzlicht beginnt, in Pixeln ab dem Schlitzanfang. */
    private static final int SLIT_GLINT_AFTER_PX = 5;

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

    /**
     * Legt eine Helmform mit ihrer Zeichnung an; nur für die vier Konstanten.
     *
     * @param shape Zeichnung der Helmform
     */
    private HelmetStyle(Shape shape) {
        this.shape = shape;
    }

    /**
     * Liefert die Helmform zu einem gespeicherten Index; jeder andere Index fällt wie bisher auf
     * den Rundhelm zurück.
     *
     * @param index gespeicherter Helmindex aus dem Aussehen, 0 bis 3
     * @return geteiltes Exemplar der Helmform
     */
    static HelmetStyle of(int index) {
        return switch (index) {
            case GLASS_DOME_INDEX -> GLASS_DOME;
            case ARMORED_INDEX -> ARMORED;
            case LANTERN_INDEX -> LANTERN;
            default -> ROUND;
        };
    }

    /**
     * Malt den Helm samt Helmlampe um die Helmmitte.
     *
     * @param p Leinwand der Figur
     * @param cx Helmmitte, Spalte in Pixeln
     * @param cy Helmmitte, Zeile in Pixeln
     * @param trim Rampe des Metalltons, vier Stufen von dunkel bis Glanz
     * @param visor Visierfarbe (ARGB), leuchtet
     */
    void paint(Painter p, double cx, double cy, int[] trim, int visor) {
        shape.paint(p, cx, cy, trim, visor);
    }

    /**
     * Malt den klassischen Rundhelm mit Frontbullauge, Nieten und Halsring.
     *
     * @param p Leinwand der Figur
     * @param cx Helmmitte, Spalte in Pixeln
     * @param cy Helmmitte, Zeile in Pixeln
     * @param trim Rampe des Metalltons, vier Stufen von dunkel bis Glanz
     * @param visor Visierfarbe (ARGB), leuchtet
     */
    private static void roundHelmet(Painter p, double cx, double cy, int[] trim, int visor) {
        int visorDark = Pal.mix(visor, Pal.INK, VISOR_DARK_INK_SHARE);
        p.rect((int) cx - 6, (int) cy + 4, 13, 3, trim[0]);
        p.rect((int) cx - 5, (int) cy + 4, 11, 1, trim[1]);
        p.sphere(cx, cy - .5, 7.5, 7.5, trim);
        p.ellipse(cx + 3.5, cy, 3.4, 3.4, trim[0]);
        p.ellipse(cx + 3.5, cy, 2.4, 2.4, visorDark);
        p.light((int) cx + 3, (int) cy - 1, visor);
        p.light((int) cx + 4, (int) cy - 1, visor);
        p.light((int) cx + 4, (int) cy, Pal.mix(visor, Pal.WHITE, ROUND_VISOR_GLINT_WHITE_SHARE));
        p.light((int) cx + 3, (int) cy, visor);
        p.px((int) cx - 4, (int) cy + 1, trim[0]);
        p.ellipse(cx - 4, cy - 1, 1.5, 1.8, trim[0]);
        p.px((int) cx - 4, (int) cy - 2, Pal.mix(visor, Pal.INK, SIDE_PORT_INK_SHARE));
        p.px((int) cx, (int) cy - 6, trim[TRIM_GLOSS]);
        p.px((int) cx - 3, (int) cy - 5, trim[TRIM_GLOSS]);
        lamp(p, cx + 2, cy - 8);
    }

    /**
     * Malt die Glaskuppel: dunkles Glas mit Glanzlicht, darin das leuchtende Gesichtsfeld.
     *
     * @param p Leinwand der Figur
     * @param cx Helmmitte, Spalte in Pixeln
     * @param cy Helmmitte, Zeile in Pixeln
     * @param trim Rampe des Metalltons, vier Stufen von dunkel bis Glanz
     * @param visor Visierfarbe (ARGB), leuchtet
     */
    private static void glassDome(Painter p, double cx, double cy, int[] trim, int visor) {
        int visorDark = Pal.mix(visor, Pal.INK, VISOR_DARK_INK_SHARE);
        p.rect((int) cx - 6, (int) cy + 4, 13, 3, trim[1]);
        p.rect((int) cx - 6, (int) cy + 6, 13, 1, trim[0]);
        p.sphere(cx, cy - 1, 7.5, 7, new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_5});
        p.ellipse(cx + 1.5, cy, 3.5, 3, visorDark);
        p.light((int) cx + 2, (int) cy - 1, visor);
        p.light((int) cx + 3, (int) cy - 1, visor);
        p.light((int) cx + 2, (int) cy, Pal.mix(visor, Pal.WHITE, VISOR_GLINT_WHITE_SHARE));
        p.px((int) cx - 3, (int) cy - 5, Pal.TEAL_6);
        p.px((int) cx - 4, (int) cy - 4, Pal.TEAL_5);
        p.px((int) cx - 2, (int) cy - 6, Pal.TEAL_5);
        lamp(p, cx + 1, cy - 8);
    }

    /**
     * Malt den Panzerhelm: kantig, mit durchgehendem leuchtendem Sehschlitz.
     *
     * @param p Leinwand der Figur
     * @param cx Helmmitte, Spalte in Pixeln
     * @param cy Helmmitte, Zeile in Pixeln
     * @param trim Rampe des Metalltons, vier Stufen von dunkel bis Glanz
     * @param visor Visierfarbe (ARGB), leuchtet
     */
    private static void armoredHelmet(Painter p, double cx, double cy, int[] trim, int visor) {
        double[] xs = {cx - 7, cx + 5, cx + 8, cx + 8, cx - 7};
        double[] ys = {cy - 6, cy - 7, cy - 3, cy + 6, cy + 6};
        p.poly(xs, ys, trim[1]);
        p.rect((int) cx - 7, (int) cy - 6, 12, 1, trim[TRIM_LIGHT]);
        p.rect((int) cx - 7, (int) cy + 4, 15, 2, trim[0]);
        p.rect((int) cx - 1, (int) cy - 2, 9, 3, Pal.INK);
        for (int x = 0; x < SLIT_LENGTH_PX; x++)
            p.light(
                    (int) cx + x,
                    (int) cy - 1,
                    x > SLIT_GLINT_AFTER_PX
                            ? Pal.mix(visor, Pal.WHITE, VISOR_GLINT_WHITE_SHARE)
                            : visor);
        p.px((int) cx - 5, (int) cy - 3, trim[TRIM_GLOSS]);
        p.px((int) cx - 5, (int) cy + 1, trim[TRIM_GLOSS]);
        lamp(p, cx - 2, cy - 8);
    }

    /**
     * Malt den Laternenhelm: kleiner Rundhelm mit Köderlampe an einer Antenne; er trägt keine
     * Helmlampe.
     *
     * @param p Leinwand der Figur
     * @param cx Helmmitte, Spalte in Pixeln
     * @param cy Helmmitte, Zeile in Pixeln
     * @param trim Rampe des Metalltons, vier Stufen von dunkel bis Glanz
     * @param visor Visierfarbe (ARGB), leuchtet
     */
    private static void lanternHelmet(Painter p, double cx, double cy, int[] trim, int visor) {
        int visorDark = Pal.mix(visor, Pal.INK, VISOR_DARK_INK_SHARE);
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

    /**
     * Malt die Helmlampe mit leuchtendem Strahler.
     *
     * @param p Leinwand der Figur
     * @param x Lampe, Spalte in Pixeln (wird gerundet)
     * @param y Lampe, Zeile in Pixeln (wird gerundet)
     */
    private static void lamp(Painter p, double x, double y) {
        int lx = (int) Math.round(x), ly = (int) Math.round(y);
        p.rect(lx - 1, ly, 3, 2, Pal.STEEL_3);
        p.light(lx + 1, ly, Pal.RUST_7);
        p.light(lx + 2, ly, Pal.BONE);
        p.light(lx + 2, ly + 1, Pal.RUST_7);
    }

    /** Zeichnung einer Helmform. */
    @FunctionalInterface
    private interface Shape {
        /**
         * Malt die Helmform um die Helmmitte.
         *
         * @param p Leinwand der Figur
         * @param cx Helmmitte, Spalte in Pixeln
         * @param cy Helmmitte, Zeile in Pixeln
         * @param trim Rampe des Metalltons, vier Stufen von dunkel bis Glanz
         * @param visor Visierfarbe (ARGB), leuchtet
         */
        void paint(Painter p, double cx, double cy, int[] trim, int visor);
    }
}
