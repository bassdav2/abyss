package ch.zhaw.abyss.ui.art;

/**
 * Flügel der Prismenkaiserin: je Seite ein oberes und ein unteres Paar aus Lichtfedern.
 *
 * <p>Zeichnungsdaten: Raster 96 x 100 Pixel wie {@link EmpressArt}, Ursprung oben links.
 *
 * <p>Zustandslos. Alle Felder sind final; je Bild entsteht ein eigenes Exemplar (Methodenobjekt).
 *
 * <p>Muster: Pure Fabrication (aus {@link EmpressArt} gelöst), Mitspieler {@link EmpressArt}.
 */
final class EmpressWings {
    /** Schritt von der linken Seite (-1) zur rechten (+1). */
    private static final int SIDE_STEP = 2;

    /** Zahl der Federn im oberen Flügelpaar. */
    private static final int UPPER_FEATHER_COUNT = 5;

    /** Zahl der Federn im oberen Flügelpaar als Gleitkommazahl für den Farbton. */
    private static final double UPPER_FEATHER_COUNT_D = UPPER_FEATHER_COUNT;

    /** Farbton der ersten oberen Feder, Anteil des Farbkreises. */
    private static final double UPPER_FEATHER_HUE = .55;

    /** Farbtonschritt je oberer Feder, Anteil des Farbkreises. */
    private static final double UPPER_FEATHER_HUE_STEP = .08;

    /** Farbtonversatz der oberen Federn des rechten Flügels, Anteil des Farbkreises. */
    private static final double RIGHT_FEATHER_HUE_SHIFT = .3;

    /** Sättigung der Federn beider Flügelpaare (0 bis 1). */
    private static final double FEATHER_SATURATION = .25;

    /** Helligkeit der oberen Federn (0 bis 1). */
    private static final double UPPER_FEATHER_SHADE = .8;

    /** Farbtonversatz der Federspitzen des rechten Flügels, Anteil des Farbkreises. */
    private static final double RIGHT_TIP_HUE_SHIFT = .5;

    /** Zahl der Federn im unteren Flügelpaar. */
    private static final int LOWER_FEATHER_COUNT = 3;

    /** Farbton der ersten unteren Feder, Anteil des Farbkreises. */
    private static final double LOWER_FEATHER_HUE = .7;

    /** Farbtonschritt je unterer Feder, Anteil des Farbkreises. */
    private static final double LOWER_FEATHER_HUE_STEP = .1;

    /** Helligkeit der unteren Federn (0 bis 1). */
    private static final double LOWER_FEATHER_SHADE = .7;

    /** Leinwand des Bildes. */
    private final Painter p;

    /** Spalte der Körpermitte in Pixeln. */
    private final double cx;

    /** Höhenversatz des Körpers in Pixeln (positiv nach unten). */
    private final double lift;

    /** Heben der Federspitzen in Pixeln (negativ nach oben). */
    private final double raise;

    /** Ob die Kaiserin angreift; die oberen Federn fächern sich dann auf. */
    private final boolean spread;

    /**
     * Hält die Werte eines Bildes für beide Flügel.
     *
     * @param p Leinwand des Bildes
     * @param cx Spalte der Körpermitte in Pixeln
     * @param lift Höhenversatz des Körpers in Pixeln (positiv nach unten)
     * @param raise Heben der Federspitzen in Pixeln (negativ nach oben)
     * @param spread ob die Kaiserin angreift
     */
    EmpressWings(Painter p, double cx, double lift, double raise, boolean spread) {
        this.p = p;
        this.cx = cx;
        this.lift = lift;
        this.raise = raise;
        this.spread = spread;
    }

    /** Malt erst den linken, dann den rechten Flügel, je oberes vor unterem Federpaar. */
    void paint() {
        for (int side = -1; side <= 1; side += SIDE_STEP) {
            upperFeathers(side);
            lowerFeathers(side);
        }
    }

    /**
     * Malt das obere Federpaar einer Seite mit leuchtenden Spitzen.
     *
     * @param side Seite, -1 links und 1 rechts
     */
    private void upperFeathers(int side) {
        for (int k = 0; k < UPPER_FEATHER_COUNT; k++) {
            double sx = cx + side * 7, sy = 42 + lift;
            double ex = cx + side * (24 + k * 5), ey = 14 + k * 5 + raise + k * (spread ? -1 : 0);
            int color =
                    Pal.prism(
                            UPPER_FEATHER_HUE
                                    + k * UPPER_FEATHER_HUE_STEP
                                    + (side > 0 ? RIGHT_FEATHER_HUE_SHIFT : 0),
                            FEATHER_SATURATION);
            p.thick(sx, sy, ex, ey, 2, Pal.shade(color, UPPER_FEATHER_SHADE));
            p.glowOnly(
                    (int) ex,
                    (int) ey,
                    Pal.prism(k / UPPER_FEATHER_COUNT_D + (side > 0 ? RIGHT_TIP_HUE_SHIFT : 0)));
            p.px((int) ex, (int) ey, Pal.WHITE);
        }
    }

    /**
     * Malt das untere Federpaar einer Seite.
     *
     * @param side Seite, -1 links und 1 rechts
     */
    private void lowerFeathers(int side) {
        for (int k = 0; k < LOWER_FEATHER_COUNT; k++) {
            double sx = cx + side * 6, sy = 54 + lift;
            double ex = cx + side * (20 + k * 5), ey = 62 + k * 4 - raise * .5;
            p.thick(
                    sx,
                    sy,
                    ex,
                    ey,
                    2,
                    Pal.shade(
                            Pal.prism(
                                    LOWER_FEATHER_HUE + k * LOWER_FEATHER_HUE_STEP,
                                    FEATHER_SATURATION),
                            LOWER_FEATHER_SHADE));
            p.glowOnly(
                    (int) ex, (int) ey, Pal.prism(LOWER_FEATHER_HUE + k * LOWER_FEATHER_HUE_STEP));
        }
    }
}
