package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Meerestiere: Leuchtqualle, Tiefseeaal, Glimmfisch, Prismaqualle und
 * Speerfisch.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class SeaLifeArt {
    /** Pulsperiode von Leuchtqualle und Prismaqualle in Animationsbildern. */
    private static final double PULSE_PERIOD_FRAMES = 4.0;

    /** Zahl der Tentakel der Leuchtqualle. */
    private static final int JELLY_TENTACLE_COUNT = 5;

    /** Zahl der Glieder je Tentakel der Leuchtqualle. */
    private static final int JELLY_SEGMENT_COUNT = 8;

    /** Phasenschritt der Tentakelwelle der Leuchtqualle je Glied in Radiant. */
    private static final double JELLY_SWAY_RADIANS_PER_SEGMENT = .8;

    /** Phasenschritt der Tentakelwelle der Leuchtqualle je Animationsbild in Radiant. */
    private static final double JELLY_SWAY_RADIANS_PER_FRAME = 1.3;

    /** Halbe Breite der ausgesparten Unterkante der Glocke in Pixeln. */
    private static final int JELLY_RIM_REACH_PX = 10;

    /** Halbe Breite der Fransenreihe unter der Glocke in Pixeln. */
    private static final int JELLY_FRILL_REACH_PX = 9;

    /** Abstand der Fransen unter der Glocke in Pixeln. */
    private static final int JELLY_FRILL_SPACING_PX = 2;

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

    /** Zahl der Tentakel der Prismaqualle. */
    private static final int PRISM_TENTACLE_COUNT = 4;

    /** Zahl der Tentakel der Prismaqualle als Gleitkommazahl für den Farbton. */
    private static final double PRISM_TENTACLE_COUNT_D = PRISM_TENTACLE_COUNT;

    /** Zahl der Glieder je Tentakel der Prismaqualle. */
    private static final int PRISM_SEGMENT_COUNT = 8;

    /** Phasenschritt der Tentakelwelle der Prismaqualle je Glied in Radiant. */
    private static final double PRISM_SWAY_RADIANS_PER_SEGMENT = .9;

    /** Phasenschritt der Tentakelwelle der Prismaqualle je Animationsbild in Radiant. */
    private static final double PRISM_SWAY_RADIANS_PER_FRAME = 1.4;

    /** Sättigung der Tentakel der Prismaqualle (0 bis 1). */
    private static final double PRISM_TENTACLE_SATURATION = .35;

    /** Farbtonversatz der Tentakelspitzen gegen ihr Tentakel, Anteil des Farbkreises. */
    private static final double PRISM_TIP_HUE_SHIFT = .5;

    /** Sättigung der Tentakelspitzen der Prismaqualle (0 bis 1). */
    private static final double PRISM_TIP_SATURATION = .5;

    /** Zeile, bis zu der die Glocke der Prismaqualle reicht, Versatz zur Mitte in Pixeln. */
    private static final int PRISM_BELL_BOTTOM_DY = 4;

    /** Abtastpunkt in der Mitte eines Pixels, Anteil einer Pixelkante. */
    private static final double PIXEL_CENTER = .5;

    /** Versatz, der den Winkel von -1/2 bis 1/2 Umdrehung auf den Farbkreis 0 bis 1 schiebt. */
    private static final double HALF_TURN = .5;

    /** Zahl der Facetten der Glocke im Farbkreis. */
    private static final int FACET_COUNT = 6;

    /** Wandern des Farbtons der geladenen Glocke je Animationsbild, Anteil des Farbkreises. */
    private static final double PRISM_CHARGED_HUE_PER_FRAME = .1;

    /** Sättigung einer Facette in der Glockenmitte (0 bis 1). */
    private static final double FACET_SATURATION = .3;

    /** Zuwachs der Sättigung zur Glockenkante hin. */
    private static final double FACET_RIM_SATURATION_GAIN = .4;

    /** Helligkeit einer Facette an der Glockenkante (0 bis 1). */
    private static final double FACET_RIM_LIGHT = .55;

    /** Zuwachs der Helligkeit zur Glockenmitte hin. */
    private static final double FACET_CENTER_LIGHT_GAIN = .45;

    /** Abstand zur Kante (quadriert, 0 Mitte bis 1 Kante), ab dem eine Facette leuchtet. */
    private static final double FACET_GLOW_FROM = .7;

    /** Abstand der Glanzpunkte an der Glockenunterkante in Pixeln. */
    private static final int PRISM_SPARKLE_SPACING_PX = 2;

    /** Farbton des Auges der Prismaqualle in Ruhe, Anteil des Farbkreises. */
    private static final double PRISM_EYE_HUE = .6;

    /** Farbton des linken Glanzpunkts neben dem Auge, Anteil des Farbkreises. */
    private static final double PRISM_LEFT_SPOT_HUE = .8;

    /** Farbton des oberen Glanzpunkts neben dem Auge, Anteil des Farbkreises. */
    private static final double PRISM_UPPER_SPOT_HUE = .2;

    /** Halbe Periode des Flossenschlags des Speerfischs in Animationsbildern. */
    private static final int LANCER_HALF_PERIOD_FRAMES = 3;

    /** Länge der Leuchtspur hinter dem stossenden Speerfisch, Zahl der Punkte plus eins. */
    private static final int LANCER_TRAIL_END = 6;

    private SeaLifeArt() {}

    // --- Leuchtqualle --------------------------------------------------------------------------

    static void jelly(Painter p, Anim anim, int f) {
        double pulse =
                anim == Anim.IDLE || anim == Anim.MOVE
                        ? Math.sin(f / PULSE_PERIOD_FRAMES * Math.PI * 2)
                        : 0;
        double cx = 18, cy = 12 - pulse;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        for (int t = 0; t < JELLY_TENTACLE_COUNT; t++) {
            double x0 = cx - 7 + t * 3.5;
            double prevX = x0, prevY = cy + 5;
            for (int s = 1; s <= JELLY_SEGMENT_COUNT; s++) {
                double y = cy + 5 + s * 2.6;
                double x =
                        x0
                                + Math.sin(
                                                s * JELLY_SWAY_RADIANS_PER_SEGMENT
                                                        + f * JELLY_SWAY_RADIANS_PER_FRAME
                                                        + t)
                                        * (1 + s * .25);
                p.line(
                        (int) prevX,
                        (int) prevY,
                        (int) x,
                        (int) y,
                        t % 2 == 0 ? Pal.VIOLET_2 : Pal.VIOLET_3);
                prevX = x;
                prevY = y;
            }
            p.light((int) prevX, (int) prevY, charged ? Pal.TEAL_6 : Pal.TEAL_5);
        }
        int[] bell =
                charged
                        ? new int[] {Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4, Pal.VIOLET_5}
                        : new int[] {Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4};
        p.sphere(cx, cy, 10 + pulse * .6, 7.5, bell);
        for (int x = (int) cx - JELLY_RIM_REACH_PX; x <= cx + JELLY_RIM_REACH_PX; x++)
            p.px(x, (int) cy + 5, Pal.TRANSPARENT);
        for (int x = (int) cx - JELLY_FRILL_REACH_PX;
                x <= cx + JELLY_FRILL_REACH_PX;
                x += JELLY_FRILL_SPACING_PX) p.px(x, (int) cy + 4, Pal.VIOLET_4);
        p.ellipse(cx, cy, 4, 3, Pal.VIOLET_1);
        p.light((int) cx, (int) cy, charged ? Pal.WHITE : Pal.TEAL_6);
        p.light((int) cx - 1, (int) cy, Pal.TEAL_5);
        p.light((int) cx + 1, (int) cy - 1, Pal.TEAL_5);
        int[][] spots = {{-6, -2}, {5, -3}, {-3, -5}, {7, 1}, {-8, 2}};
        for (int[] s : spots)
            p.light((int) cx + s[0], (int) cy + s[1], charged ? Pal.TEAL_6 : Pal.TEAL_4);
    }

    // --- Tiefseeaal ------------------------------------------------------------------------------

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

    // --- Glimmfisch: leuchtender Tiefseefisch mit Schwanzflosse
    // -----------------------------------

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

    // --- Prismaqualle: kristalline Glocke mit schillernden Facetten ------------------------------

    static void prism(Painter p, Anim anim, int f) {
        double pulse =
                anim == Anim.IDLE || anim == Anim.MOVE
                        ? Math.sin(f / PULSE_PERIOD_FRAMES * Math.PI * 2)
                        : 0;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 15, cy = 11 - pulse;
        for (int t = 0; t < PRISM_TENTACLE_COUNT; t++) {
            double x0 = cx - 6 + t * 4;
            double prevX = x0, prevY = cy + 5;
            for (int s = 1; s <= PRISM_SEGMENT_COUNT; s++) {
                double y = cy + 5 + s * 2.7;
                double x =
                        x0
                                + Math.sin(
                                                s * PRISM_SWAY_RADIANS_PER_SEGMENT
                                                        + f * PRISM_SWAY_RADIANS_PER_FRAME
                                                        + t)
                                        * (1 + s * .2);
                p.line(
                        (int) prevX,
                        (int) prevY,
                        (int) x,
                        (int) y,
                        Pal.prism(t / PRISM_TENTACLE_COUNT_D, PRISM_TENTACLE_SATURATION));
                prevX = x;
                prevY = y;
            }
            p.light(
                    (int) prevX,
                    (int) prevY,
                    Pal.prism(
                            t / PRISM_TENTACLE_COUNT_D + PRISM_TIP_HUE_SHIFT,
                            PRISM_TIP_SATURATION));
        }
        double rx = 10 + pulse * .6 + (charged ? 1 : 0), ry = 8;
        for (int y = (int) (cy - ry); y <= cy + PRISM_BELL_BOTTOM_DY; y++)
            for (int x = (int) (cx - rx); x <= cx + rx; x++) {
                double dx = (x + PIXEL_CENTER - cx) / rx, dy = (y + PIXEL_CENTER - cy) / ry;
                if (dx * dx + dy * dy > 1) continue;
                // Facetten: Farbton nach Winkel, hell an der Kante
                double angle = Math.atan2(dy, dx) / (Math.PI * 2) + HALF_TURN;
                double facet = Math.floor(angle * FACET_COUNT) / FACET_COUNT;
                double rim = dx * dx + dy * dy;
                int c =
                        Pal.prism(
                                facet + (charged ? f * PRISM_CHARGED_HUE_PER_FRAME : 0),
                                FACET_SATURATION + rim * FACET_RIM_SATURATION_GAIN);
                p.px(x, y, Pal.shade(c, FACET_RIM_LIGHT + FACET_CENTER_LIGHT_GAIN * (1 - rim)));
                if (rim > FACET_GLOW_FROM || charged) p.glowOnly(x, y, c);
            }
        for (int x = (int) (cx - rx); x <= cx + rx; x += PRISM_SPARKLE_SPACING_PX)
            p.light(x, (int) cy + 4, Pal.WHITE);
        p.light((int) cx, (int) cy - 1, charged ? Pal.WHITE : Pal.prism(PRISM_EYE_HUE));
        p.light((int) cx - 1, (int) cy, Pal.prism(PRISM_LEFT_SPOT_HUE));
        p.light((int) cx + 1, (int) cy - 2, Pal.prism(PRISM_UPPER_SPOT_HUE));
    }

    // --- Speerfisch: schlanker Fisch mit Nadelschnauze
    // --------------------------------------------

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
