package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Bosses «Die Brutmutter»: Anglerfisch mit Leuchtköder.
 *
 * <p>Zeichnungsdaten: Raster 110 x 84 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class BroodMotherArt {
    /**
     * Tiefes Violett zwischen {@link Pal#VIOLET_0} und {@link Pal#VIOLET_1}: Schwanzflosse,
     * Unterkiefer und Körperrampen.
     */
    private static final int DEEP_VIOLET = 0xFF2A1640;

    /**
     * Periode der Körperwelle beim Schwimmen in Animationsbildern (Bildzahl von {@link Anim#MOVE}).
     */
    private static final double SWIM_PERIOD_FRAMES = 6.0;

    /** Periode der Körperwelle in allen anderen Animationen in Animationsbildern. */
    private static final double HOVER_PERIOD_FRAMES = 4.0;

    /** Spalte der Körpermitte in Pixeln. */
    private static final int CENTER_X = 52;

    /** Zeile der Körpermitte ohne Welle in Pixeln. */
    private static final int BODY_Y = 44;

    /** Absinken des Körpers in der Erholung in Pixeln. */
    private static final int REST_SINK_PX = 6;

    /** Zahl der Rückenstacheln. */
    private static final int SPINE_COUNT = 5;

    /** Zahl der Zahnpaare im Maul. */
    private static final int TOOTH_COUNT = 5;

    /** Zahl der Abschnitte der Angelschnur (Bézierkurve mit {@value} plus eins Stützpunkten). */
    private static final int LURE_LINE_STEPS = 12;

    /** Zahl der Abschnitte der Angelschnur als Gleitkommazahl für den Kurvenparameter. */
    private static final double LURE_LINE_STEPS_D = LURE_LINE_STEPS;

    /** Halbe Kantenlänge des Rasters um das Leuchten des Köders in Pixeln. */
    private static final int LURE_REACH_PX = 2;

    /** Quadrat des Leuchtradius des Köders in Pixeln zum Quadrat. */
    private static final int LURE_RADIUS_SQUARED = 5;

    /** Quadrat des weiss leuchtenden Köderkerns in Pixeln zum Quadrat. */
    private static final int LURE_CORE_RADIUS_SQUARED = 1;

    private final Painter p;
    private final double wave;
    private final boolean open;
    private final boolean resting;
    private final double cx;
    private final double cy;
    private final int[] body;

    private BroodMotherArt(Painter p, Anim anim, int f) {
        this.p = p;
        this.wave =
                Math.sin(
                        f
                                / (anim == Anim.MOVE ? SWIM_PERIOD_FRAMES : HOVER_PERIOD_FRAMES)
                                * Math.PI
                                * 2);
        this.open = anim == Anim.WINDUP || anim == Anim.STRIKE;
        this.resting = anim == Anim.RECOVER;
        this.cx = CENTER_X;
        this.cy = BODY_Y + (resting ? REST_SINK_PX : wave);
        this.body = new int[] {Pal.VIOLET_0, DEEP_VIOLET, Pal.VIOLET_1, Pal.VIOLET_2};
    }

    // --- Die Brutmutter: Anglerfisch mit Leuchtköder ------------------------------------------

    static void draw(Painter p, Anim anim, int f) {
        new BroodMotherArt(p, anim, f).paint();
    }

    private void paint() {
        tail();
        spines();
        body();
        mouth();
        eye();
        pectoralFin();
        glowSpots();
        lure();
    }

    private void tail() {
        // Schwanzflosse
        double tailY = cy + wave * 4;
        p.poly(
                new double[] {cx - 26, cx - 44, cx - 40, cx - 44},
                new double[] {cy, tailY - 14, tailY, tailY + 14},
                DEEP_VIOLET);
        p.poly(
                new double[] {cx - 28, cx - 40, cx - 38},
                new double[] {cy, tailY - 9, tailY},
                Pal.VIOLET_1);
    }

    private void spines() {
        // Rückenstacheln
        for (int i = 0; i < SPINE_COUNT; i++) {
            double x = cx - 16 + i * 7;
            p.thick(x, cy - 17, x - 3, cy - 26 + Math.abs(i - 2), 2, Pal.VIOLET_1);
        }
    }

    private void body() {
        // Körper
        p.sphere(cx, cy, 30, 20, body);
        p.sphere(
                cx - 4,
                cy + 8,
                22,
                9,
                new int[] {DEEP_VIOLET, Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3});
    }

    private void mouth() {
        // Maul
        double jaw = open ? 12 : resting ? 3 : 6;
        p.poly(
                new double[] {cx + 14, cx + 33, cx + 32, cx + 14},
                new double[] {cy - 2, cy - 7, cy + jaw, cy + 6},
                Pal.RED_0);
        p.poly(
                new double[] {cx + 12, cx + 34, cx + 30, cx + 10},
                new double[] {cy + 6 + jaw * .4, cy + jaw + 1, cy + jaw + 6, cy + 14},
                DEEP_VIOLET);
        for (int i = 0; i < TOOTH_COUNT; i++) {
            int tx = (int) (cx + 16 + i * 3.5);
            p.px(tx, (int) (cy - 5 + i * -.3), Pal.BONE);
            p.px(tx, (int) (cy - 4 + i * -.3), Pal.BONE);
            p.px(tx + 1, (int) (cy + jaw - 1), Pal.BONE);
            p.px(tx + 1, (int) (cy + jaw - 2), Pal.PAPER);
        }
    }

    private void eye() {
        // Auge
        p.ellipse(cx + 12, cy - 9, 3, 3, Pal.INK);
        p.light((int) cx + 13, (int) cy - 10, open ? Pal.RED_5 : Pal.RUST_6);
        p.light((int) cx + 12, (int) cy - 10, Pal.RUST_5);
    }

    private void pectoralFin() {
        // Brustflosse
        double fin = wave * 5;
        p.poly(
                new double[] {cx - 2, cx - 16, cx - 8},
                new double[] {cy + 4, cy + 14 + fin, cy + 16 + fin},
                Pal.VIOLET_2);
    }

    private void glowSpots() {
        // Leuchtpunkte
        int[][] spots = {{-18, -6}, {-10, -12}, {-2, -15}, {6, -14}, {-20, 4}, {-12, 12}, {0, 13}};
        for (int[] s : spots) p.light((int) cx + s[0], (int) cy + s[1], Pal.TEAL_5);
    }

    private void lure() {
        // Köder an der Angel
        double stalkX = cx + 8, stalkY = cy - 19;
        double lureX = cx + 34 + wave * 2, lureY = cy - 34 + (resting ? 16 : 0);
        double midX = cx + 22, midY = cy - 42 + (resting ? 12 : 0);
        for (int i = 0; i <= LURE_LINE_STEPS; i++) {
            double t = i / LURE_LINE_STEPS_D;
            double x = (1 - t) * (1 - t) * stalkX + 2 * (1 - t) * t * midX + t * t * lureX;
            double y = (1 - t) * (1 - t) * stalkY + 2 * (1 - t) * t * midY + t * t * lureY;
            p.px((int) x, (int) y, Pal.VIOLET_2);
            p.px((int) x, (int) y + 1, Pal.VIOLET_1);
        }
        int lure = resting ? Pal.TEAL_3 : open ? Pal.WHITE : Pal.TEAL_6;
        p.ellipse(lureX, lureY + 2, 3.2, 3.2, Pal.TEAL_2);
        for (int y = -LURE_REACH_PX; y <= LURE_REACH_PX; y++)
            for (int x = -LURE_REACH_PX; x <= LURE_REACH_PX; x++)
                if (x * x + y * y <= LURE_RADIUS_SQUARED)
                    p.light(
                            (int) lureX + x,
                            (int) lureY + 2 + y,
                            x * x + y * y <= LURE_CORE_RADIUS_SQUARED ? Pal.WHITE : lure);
    }
}
