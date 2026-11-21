package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Meerestiere: Tiefseeaal, Glimmfisch und Speerfisch.
 *
 * <p>Nicht zuständig für die Quallen ({@link JellyArt}).
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class SeaLifeArt {
    /** Phasenschritt der Körperwelle des Aals je Animationsbild in Radiant. */
    private static final double EEL_WAVE_RADIANS_PER_FRAME = .9;

    /** Phasensprung der Körperwelle beim Biss in Radiant. */
    private static final double EEL_STRIKE_PHASE_RADIANS = 1.5;

    /** Zahl der Wirbelpunkte des Aals. */
    private static final int EEL_SEGMENT_COUNT = 12;

    /** Index des letzten Wirbelpunkts, des Schwanzendes. */
    private static final int EEL_LAST_SEGMENT = 11;

    /** Index des letzten Wirbelpunkts als Gleitkommazahl. */
    private static final double EEL_LAST_SEGMENT_D = EEL_LAST_SEGMENT;

    /** Phasenschritt der Körperwelle je Wirbelpunkt in Radiant. */
    private static final double EEL_WAVE_RADIANS_PER_SEGMENT = .6;

    /** Erster Wirbelpunkt mit Leuchtpunkt. */
    private static final int EEL_SPOT_FIRST = 2;

    /** Abstand der Wirbelpunkte mit Leuchtpunkt. */
    private static final int EEL_SPOT_SPACING = 2;

    /** Halbe Periode des Flossenschlags des Glimmfischs beim Schwimmen in Animationsbildern. */
    private static final int GLOWFISH_SWIM_HALF_PERIOD_FRAMES = 3;

    /** Halbe Periode des Flossenschlags des Glimmfischs sonst in Animationsbildern. */
    private static final int GLOWFISH_IDLE_HALF_PERIOD_FRAMES = 2;

    /** Halbe Periode des Flossenschlags des Speerfischs in Animationsbildern. */
    private static final int LANCER_HALF_PERIOD_FRAMES = 3;

    /** Länge der Leuchtspur hinter dem stossenden Speerfisch, Zahl der Punkte plus eins. */
    private static final int LANCER_TRAIL_END = 6;

    private SeaLifeArt() {}

    /**
     * Malt den Tiefseeaal: zwölf Wirbelpunkte auf einer Sinuswelle tragen Körper und Kopf.
     *
     * @param p Leinwand 54 x 28 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void eel(Painter p, Anim anim, int f) {
        double phase =
                f * EEL_WAVE_RADIANS_PER_FRAME
                        + (anim == Anim.STRIKE ? EEL_STRIKE_PHASE_RADIANS : 0);
        double headX = 42, headY = 15;
        double[] xs = new double[EEL_SEGMENT_COUNT], ys = new double[EEL_SEGMENT_COUNT];
        for (int i = 0; i < EEL_SEGMENT_COUNT; i++) {
            xs[i] = headX - i * 3.2;
            ys[i] =
                    headY
                            + Math.sin(phase + i * EEL_WAVE_RADIANS_PER_SEGMENT)
                                    * (anim == Anim.RECOVER ? 4 : 2.2)
                                    * (i / EEL_LAST_SEGMENT_D + .2);
        }
        eelBody(p, xs, ys);
        eelHead(p, anim, headX, headY);
    }

    /**
     * Malt die Körpersegmente vom Schwanz zum Kopf, damit vordere Segmente hintere überdecken,
     * danach Schwanzflosse und Leuchtpunkte.
     *
     * @param p Leinwand
     * @param xs Spalten der Wirbelpunkte in Pixeln, Index 0 am Kopf
     * @param ys Zeilen der Wirbelpunkte in Pixeln
     */
    private static void eelBody(Painter p, double[] xs, double[] ys) {
        for (int i = EEL_LAST_SEGMENT; i >= 0; i--) {
            double r = 1.5 + (EEL_LAST_SEGMENT - i) * .38;
            p.sphere(
                    xs[i], ys[i], r, r, new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_3});
        }
        p.thick(
                xs[EEL_LAST_SEGMENT],
                ys[EEL_LAST_SEGMENT],
                xs[EEL_LAST_SEGMENT] - 5,
                ys[EEL_LAST_SEGMENT] - 3,
                2,
                Pal.TEAL_1);
        p.thick(
                xs[EEL_LAST_SEGMENT],
                ys[EEL_LAST_SEGMENT],
                xs[EEL_LAST_SEGMENT] - 5,
                ys[EEL_LAST_SEGMENT] + 3,
                2,
                Pal.TEAL_1);
        for (int i = EEL_SPOT_FIRST; i < EEL_LAST_SEGMENT; i += EEL_SPOT_SPACING)
            p.light((int) xs[i], (int) ys[i] + 2, Pal.GREEN_4);
    }

    /**
     * Malt den Kopf, beim Ausholen und beim Biss mit offenem Maul und Zähnen.
     *
     * @param p Leinwand
     * @param anim Animation
     * @param headX Kopf, Spalte in Pixeln
     * @param headY Kopf, Zeile in Pixeln
     */
    private static void eelHead(Painter p, Anim anim, double headX, double headY) {
        boolean open = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.sphere(
                headX + 2,
                headY,
                5.5,
                4.5,
                new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_4});
        if (open) {
            p.poly(
                    new double[] {headX + 2, headX + 9, headX + 9},
                    new double[] {headY, headY - 4, headY + 4},
                    Pal.TRANSPARENT);
            p.rect((int) headX + 3, (int) headY - 1, 5, 2, Pal.RED_1);
            p.px((int) headX + 5, (int) headY - 2, Pal.BONE);
            p.px((int) headX + 7, (int) headY - 3, Pal.BONE);
            p.px((int) headX + 5, (int) headY + 2, Pal.BONE);
            p.px((int) headX + 7, (int) headY + 3, Pal.BONE);
        } else p.rect((int) headX + 4, (int) headY + 1, 4, 1, Pal.INK);
        p.light((int) headX + 3, (int) headY - 2, Pal.RUST_6);
        p.light((int) headX + 3, (int) headY + 5, Pal.GREEN_5);
    }

    /**
     * Malt den Glimmfisch: leuchtender Tiefseefisch mit schlagender Schwanzflosse.
     *
     * @param p Leinwand 24 x 16 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void glowfish(Painter p, Anim anim, int f) {
        double swish =
                Math.sin(
                                f
                                        * Math.PI
                                        / (anim == Anim.MOVE
                                                ? GLOWFISH_SWIM_HALF_PERIOD_FRAMES
                                                : GLOWFISH_IDLE_HALF_PERIOD_FRAMES))
                        * (anim == Anim.STRIKE ? 0 : 2);
        double cx = 12 + (anim == Anim.STRIKE ? 2 : 0), cy = 8;
        p.thick(cx - 6, cy, cx - 10, cy - 3 + swish, 2, Pal.VIOLET_2);
        p.thick(cx - 6, cy, cx - 10, cy + 3 + swish, 2, Pal.VIOLET_2);
        p.sphere(
                cx, cy, 6, 3.4, new int[] {Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4});
        p.rect((int) cx - 3, (int) cy + 2, 7, 1, Pal.TEAL_3);
        p.px((int) cx - 1, (int) cy - 3, Pal.VIOLET_4);
        p.lightRect((int) cx - 4, (int) cy, 5, 1, Pal.TEAL_4);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) cx + 4, (int) cy - 1, charged ? Pal.WHITE : Pal.TEAL_5);
        p.light((int) cx + 1, (int) cy - 5, Pal.TEAL_6);
        p.px((int) cx + 1, (int) cy - 4, Pal.VIOLET_3);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }

    /**
     * Malt den Speerfisch: schlanker Fisch mit Nadelschnauze, der beim Stoss eine Leuchtspur zieht.
     *
     * @param p Leinwand 34 x 14 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void lancer(Painter p, Anim anim, int f) {
        boolean dash = anim == Anim.STRIKE;
        double swish = dash ? 0 : Math.sin(f * Math.PI / LANCER_HALF_PERIOD_FRAMES) * 1.5;
        double cx = 15, cy = 7;
        p.thick(cx - 9, cy, cx - 14, cy - 4 + swish, 2, Pal.TEAL_2);
        p.thick(cx - 9, cy, cx - 14, cy + 4 + swish, 2, Pal.TEAL_2);
        p.sphere(cx - 2, cy, 8, 2.8, new int[] {Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_4, Pal.TEAL_6});
        p.line((int) cx + 6, (int) cy, (int) cx + 17, (int) cy, Pal.STEEL_6);
        p.px((int) cx + 6, (int) cy - 1, Pal.STEEL_5);
        p.thick(cx - 3, cy - 2, cx, cy - 5, 2, Pal.TEAL_3);
        p.lightRect((int) cx - 7, (int) cy + 1, 9, 1, Pal.TEAL_5);
        boolean charged = anim == Anim.WINDUP || dash;
        p.light((int) cx + 3, (int) cy - 1, charged ? Pal.WHITE : Pal.TEAL_6);
        if (charged) p.light((int) cx + 17, (int) cy, Pal.WHITE);
        if (dash)
            for (int k = 1; k < LANCER_TRAIL_END; k++)
                p.glowOnly((int) cx - 12 - k * 2, (int) cy, Pal.TEAL_5);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }
}
