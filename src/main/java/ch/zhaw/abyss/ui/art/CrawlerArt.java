package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Krabbler: Schrottläufer, Rostmilbe, Säurespucker, Zündmilbe und
 * Panzerkrabbe.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class CrawlerArt {
    /** Zahl der Beine des Schrottläufers. */
    private static final int SCUTTLER_LEG_COUNT = 4;

    /** Beine je Seite des Schrottläufers und des Säurespuckers; die ersten zeigen nach links. */
    private static final int LEGS_PER_SIDE = 2;

    /** Zahl der Beinpaare der Rostmilbe. */
    private static final int MITE_LEG_PAIRS = 3;

    /** Zahl der Beinpaare der Zündmilbe. */
    private static final int FUSE_LEG_PAIRS = 3;

    /** Zahl der Beinpaare der Panzerkrabbe. */
    private static final int CRAB_LEG_PAIRS = 3;

    /** Phasenversatz je Beinpaar als Anteil des Laufzyklus. */
    private static final double LEG_PAIR_PHASE_SHARE = .33;

    /** Index des mittleren Beinpaars, das heller gemalt wird. */
    private static final int MIDDLE_PAIR = 1;

    /** Schritt von der linken Seite (-1) zur rechten (+1). */
    private static final int SIDE_STEP = 2;

    /** Aufblähung des Säurespuckers beim Ausholen in Pixeln. */
    private static final double SPITTER_CHARGED_SWELL_PX = 1.6;

    /** Aufblähung des Säurespuckers beim Spucken in Pixeln (er schrumpft). */
    private static final double SPITTER_STRIKE_SWELL_PX = -.6;

    /** Phasenschritt des Atmens des Säurespuckers je Animationsbild in Radiant. */
    private static final double SPITTER_BREATH_RADIANS_PER_FRAME = .9;

    /** Ausschlag des Atmens des Säurespuckers in Pixeln. */
    private static final double SPITTER_BREATH_PX = .4;

    /** Zahl der Stummelbeine des Säurespuckers. */
    private static final int SPITTER_LEG_COUNT = 4;

    /** Phasenversatz je Stummelbein als Anteil des Laufzyklus. */
    private static final double SPITTER_LEG_PHASE_SHARE = .25;

    /** Schrittweite der Stummelbeine in Pixeln. */
    private static final double SPITTER_STRIDE_PX = 1.5;

    /** Oberste Zeile des Glühfadens über der Sprengsackmitte, Versatz in Pixeln. */
    private static final int FUSE_GLOW_TOP_DY = -4;

    /** Unterste Zeile des Glühfadens, Versatz in Pixeln. */
    private static final int FUSE_GLOW_BOTTOM_DY = 1;

    /** Stufe der Sprengsackrampe, in der der Glühfaden leuchtet. */
    private static final int FUSE_GLOW_STEP = 2;

    /** Halbe Breite der Nietenreihe auf dem Krabbenpanzer in Pixeln. */
    private static final int CRAB_RIVET_REACH_PX = 9;

    /** Abstand der Nieten auf dem Krabbenpanzer in Pixeln. */
    private static final int CRAB_RIVET_SPACING_PX = 3;

    private CrawlerArt() {}

    /**
     * Malt den Schrottläufer: rostige Kuppel auf vier Beinen mit Scheren.
     *
     * @param p Leinwand 36 x 26 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void scuttler(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        double lunge = anim == Anim.STRIKE ? 3 : anim == Anim.WINDUP ? -2 : 0;
        double cx = 17 + lunge, cy = 13 + bob + (anim == Anim.WINDUP ? 2 : 0);
        double[] attach = {cx - 6, cx - 2.5, cx + 2.5, cx + 6};
        for (int i = 0; i < SCUTTLER_LEG_COUNT; i++) {
            double phase = anim == Anim.MOVE ? Gait.walkCycle(f, i * .5) : 0;
            double side = i < LEGS_PER_SIDE ? -1 : 1;
            double footX = attach[i] + side * 5 + phase * 2.5;
            double footY = 23 - Math.max(0, phase) * 2;
            double kneeX = attach[i] + side * 4, kneeY = cy - 3 - Math.abs(phase);
            int color = i % 2 == 0 ? Pal.STEEL_2 : Pal.STEEL_3;
            p.thick(attach[i], cy + 2, kneeX, kneeY, 2, color);
            p.thick(kneeX, kneeY, footX, footY, 2, color);
            p.px((int) kneeX, (int) kneeY, Pal.STEEL_5);
        }
        p.sphere(cx, cy, 8.5, 5.5, EnemyRamps.RUST);
        p.rect((int) cx - 7, (int) cy + 2, 15, 2, Pal.RUST_2);
        p.rect((int) cx - 5, (int) cy - 1, 1, 3, Pal.RUST_2);
        p.rect((int) cx + 1, (int) cy - 3, 1, 3, Pal.RUST_2);
        p.line((int) cx - 3, (int) cy - 5, (int) cx - 6, (int) cy - 10, Pal.STEEL_4);
        p.light((int) cx - 6, (int) cy - 11, Pal.RED_4);
        // Scheren
        double clawX = cx + 9 + (anim == Anim.STRIKE ? 4 : 0);
        double clawY = cy + (anim == Anim.WINDUP ? -4 : 1);
        p.thick(cx + 6, cy + 1, clawX, clawY, 2, Pal.STEEL_3);
        p.rect((int) clawX, (int) clawY - 2, 3, 1, Pal.STEEL_5);
        p.rect((int) clawX, (int) clawY + 1, 3, 1, Pal.STEEL_5);
        p.light((int) cx + 6, (int) cy - 1, anim == Anim.WINDUP ? Pal.RED_5 : Pal.RED_4);
        p.light((int) cx + 7, (int) cy - 1, Pal.RED_3);
        if (anim == Anim.HURT) p.light((int) cx + 6, (int) cy - 1, Pal.WHITE);
    }

    /**
     * Malt die Rostmilbe: winzige Rostkuppel auf sechs Beinchen.
     *
     * @param p Leinwand 22 x 16 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void mite(Painter p, Anim anim, int f) {
        int bob = anim == Anim.MOVE ? f % 2 : 0;
        double lunge = anim == Anim.STRIKE ? 2 : anim == Anim.WINDUP ? -1 : 0;
        double cx = 11 + lunge, cy = 9 - bob + (anim == Anim.WINDUP ? 1 : 0);
        for (int i = 0; i < MITE_LEG_PAIRS; i++) {
            double phase = anim == Anim.MOVE ? Gait.walkCycle(f, i * LEG_PAIR_PHASE_SHARE) : 0;
            for (int side = -1; side <= 1; side += SIDE_STEP) {
                double hip = cx + (i - 1) * 2.5;
                double foot = hip + side * 3 + phase * 1.6 * side;
                p.line(
                        (int) hip,
                        (int) cy + 2,
                        (int) foot,
                        13,
                        i == MIDDLE_PAIR ? Pal.STEEL_3 : Pal.STEEL_2);
            }
        }
        p.sphere(cx, cy, 4.8, 3.6, EnemyRamps.RUST);
        p.rect((int) cx - 4, (int) cy + 1, 9, 1, Pal.RUST_2);
        p.px((int) cx - 2, (int) cy - 2, Pal.RUST_6);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) cx + 3, (int) cy - 1, charged ? Pal.RED_5 : Pal.RED_4);
        p.light((int) cx + 4, (int) cy, charged ? Pal.WHITE : Pal.RED_3);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy - 2, Pal.WHITE);
    }

    /** Säurerampe des Säurespuckers von dunkel nach hell (nur gelesen). */
    private static final int[] ACID = {Pal.GREEN_1, Pal.GREEN_2, Pal.GREEN_3, Pal.GREEN_5};

    /**
     * Malt den Säurespucker: aufgeblähter Säuresack auf vier Stummelbeinen.
     *
     * @param p Leinwand 26 x 22 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void spitter(Painter p, Anim anim, int f) {
        int bob = anim == Anim.MOVE ? f % 2 : 0;
        boolean charged = anim == Anim.WINDUP;
        double swell =
                charged
                        ? SPITTER_CHARGED_SWELL_PX
                        : anim == Anim.STRIKE
                                ? SPITTER_STRIKE_SWELL_PX
                                : Math.sin(f * SPITTER_BREATH_RADIANS_PER_FRAME)
                                        * SPITTER_BREATH_PX;
        double cx = 12, cy = 11 - bob;
        for (int i = 0; i < SPITTER_LEG_COUNT; i++) {
            double hip = cx - 5 + i * 3.3;
            double phase =
                    anim == Anim.MOVE
                            ? Gait.walkCycle(f, i * SPITTER_LEG_PHASE_SHARE) * SPITTER_STRIDE_PX
                            : 0;
            double foot = hip + (i < LEGS_PER_SIDE ? -2 : 2) + phase;
            p.line((int) hip, (int) cy + 3, (int) foot, 19, i % 2 == 0 ? Pal.STEEL_2 : Pal.STEEL_3);
        }
        p.sphere(cx - 1, cy, 7 + swell, 5.5 + swell * .6, ACID);
        p.rect((int) cx - 7, (int) cy + 2, 12, 1, Pal.GREEN_1);
        p.rect((int) cx - 5, (int) cy - 2, 1, 4, Pal.GREEN_2);
        p.thick(cx + 5, cy - 2, cx + 10, cy - 5, 3, Pal.STEEL_3);
        p.px((int) cx + 10, (int) cy - 6, Pal.STEEL_5);
        p.light((int) cx - 3, (int) cy - 3, Pal.GREEN_5);
        p.light((int) cx, (int) cy + 1, Pal.GREEN_4);
        p.light((int) cx + 3, (int) cy - 3, charged ? Pal.WHITE : Pal.RED_4);
        if (anim == Anim.STRIKE) {
            p.light((int) cx + 12, (int) cy - 7, Pal.GREEN_5);
            p.light((int) cx + 13, (int) cy - 8, Pal.GREEN_5);
        }
        if (anim == Anim.HURT) p.light((int) cx - 1, (int) cy - 2, Pal.WHITE);
    }

    /**
     * Malt die Zündmilbe: Rostkäfer mit glühendem Sprengsack und Zündschnur.
     *
     * @param p Leinwand 22 x 18 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void fuse(Painter p, Anim anim, int f) {
        int bob = anim == Anim.MOVE ? f % 2 : 0;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 11, cy = 10 - bob;
        for (int i = 0; i < FUSE_LEG_PAIRS; i++) {
            double phase = anim == Anim.MOVE ? Gait.walkCycle(f, i * LEG_PAIR_PHASE_SHARE) : 0;
            for (int side = -1; side <= 1; side += SIDE_STEP) {
                double hip = cx + (i - 1) * 2.5;
                double foot = hip + side * 3 + phase * 1.8 * side;
                p.line((int) hip, (int) cy + 2, (int) foot, 15, Pal.STEEL_2);
            }
        }
        p.sphere(cx + 2, cy + 1, 5, 3.4, EnemyRamps.RUST);
        boolean blink = charged && f % 2 == 0;
        int[] bomb =
                blink
                        ? new int[] {Pal.RED_2, Pal.RED_4, Pal.RED_5, Pal.WHITE}
                        : new int[] {Pal.RUST_3, Pal.RUST_5, Pal.RUST_6, Pal.RUST_7};
        p.sphere(cx - 2, cy - 2, 4.5, 4, bomb);
        for (int y = FUSE_GLOW_TOP_DY; y <= FUSE_GLOW_BOTTOM_DY; y++)
            p.light((int) cx - 2, (int) cy + y - 1, bomb[FUSE_GLOW_STEP]);
        p.line((int) cx - 2, (int) cy - 6, (int) cx - 4, (int) cy - 8, Pal.STEEL_4);
        p.light((int) cx - 4, (int) cy - 9 + (f % 2), charged ? Pal.WHITE : Pal.RUST_6);
        p.light((int) cx + 6, (int) cy, charged ? Pal.WHITE : Pal.RED_4);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy - 2, Pal.WHITE);
    }

    /**
     * Malt die Panzerkrabbe: breiter Stahlpanzer mit grosser Schere vorn.
     *
     * @param p Leinwand 34 x 24 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void crab(Painter p, Anim anim, int f) {
        int bob = anim == Anim.MOVE ? f % 2 : 0;
        double cx = 15, cy = 13 - bob;
        for (int i = 0; i < CRAB_LEG_PAIRS; i++) {
            double phase = anim == Anim.MOVE ? Gait.walkCycle(f, i * LEG_PAIR_PHASE_SHARE) : 0;
            for (int side = -1; side <= 1; side += SIDE_STEP) {
                double hip = cx + side * (3 + i * 2.5);
                p.line(
                        (int) hip,
                        (int) cy + 2,
                        (int) (hip + side * (3 + phase)),
                        23,
                        i == MIDDLE_PAIR ? Pal.STEEL_3 : Pal.STEEL_2);
            }
        }
        p.sphere(cx, cy, 11, 6, EnemyRamps.STEEL);
        for (int x = (int) cx - CRAB_RIVET_REACH_PX;
                x <= cx + CRAB_RIVET_REACH_PX;
                x += CRAB_RIVET_SPACING_PX) p.px(x, (int) cy - 4, Pal.STEEL_7);
        p.rect((int) cx - 10, (int) cy + 3, 21, 1, Pal.STEEL_1);
        p.rect((int) cx - 6, (int) cy - 2, 2, 2, Pal.RUST_3);
        p.rect((int) cx + 3, (int) cy - 1, 2, 2, Pal.RUST_3);
        double open = anim == Anim.WINDUP ? 3 : anim == Anim.STRIKE ? 0 : 1.5;
        double reach = anim == Anim.STRIKE ? 7 : 3;
        double clawX = cx + 9 + reach, clawY = cy - 2;
        p.thick(cx + 8, cy, clawX, clawY, 3, Pal.STEEL_4);
        p.thick(clawX, clawY, clawX + 5, clawY - open, 3, Pal.RUST_4);
        p.thick(clawX, clawY + 1, clawX + 5, clawY + 1 + open, 2, Pal.RUST_3);
        p.line((int) cx + 4, (int) cy - 5, (int) cx + 5, (int) cy - 8, Pal.STEEL_3);
        p.line((int) cx + 7, (int) cy - 5, (int) cx + 8, (int) cy - 8, Pal.STEEL_3);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) cx + 5, (int) cy - 9, charged ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 8, (int) cy - 9, charged ? Pal.WHITE : Pal.RED_4);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy - 3, Pal.WHITE);
    }
}
