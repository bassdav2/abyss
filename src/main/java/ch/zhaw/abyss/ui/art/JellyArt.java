package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Quallen: Leuchtqualle und Prismaqualle.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class JellyArt {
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

    private JellyArt() {}

    /**
     * Malt die Leuchtqualle: pulsierende violette Glocke mit leuchtendem Kern über fünf Tentakeln.
     *
     * @param p Leinwand 36 x 44 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void jelly(Painter p, Anim anim, int f) {
        double pulse =
                anim == Anim.IDLE || anim == Anim.MOVE
                        ? Math.sin(f / PULSE_PERIOD_FRAMES * Math.PI * 2)
                        : 0;
        double cx = 18, cy = 12 - pulse;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        jellyTentacles(p, f, cx, cy, charged);
        jellyBell(p, cx, cy, pulse, charged);
    }

    private static void jellyTentacles(Painter p, int f, double cx, double cy, boolean charged) {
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
    }

    private static void jellyBell(Painter p, double cx, double cy, double pulse, boolean charged) {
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

    /**
     * Malt die Prismaqualle: pulsierende kristalline Glocke mit schillernden Facetten über vier
     * Tentakeln.
     *
     * @param p Leinwand 30 x 38 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void prism(Painter p, Anim anim, int f) {
        double pulse =
                anim == Anim.IDLE || anim == Anim.MOVE
                        ? Math.sin(f / PULSE_PERIOD_FRAMES * Math.PI * 2)
                        : 0;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 15, cy = 11 - pulse;
        prismTentacles(p, f, cx, cy);
        double rx = 10 + pulse * .6 + (charged ? 1 : 0), ry = 8;
        prismBell(p, new Bell(cx, cy, rx, ry), charged, f);
        prismHighlights(p, cx, cy, rx, charged);
    }

    private static void prismTentacles(Painter p, int f, double cx, double cy) {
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
    }

    /**
     * Malt die Glocke Pixel für Pixel: Farbton je Facette nach dem Winkel zur Mitte, Sättigung zur
     * Kante hin steigend, Helligkeit zur Mitte hin; die Kante und die geladene Glocke leuchten.
     *
     * @param p Leinwand
     * @param bell Mitte und Halbachsen der Glocke
     * @param charged ob die Qualle geladen ist (Ausholen oder Angriff); der Farbton wandert dann
     *     mit dem Bild
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    private static void prismBell(Painter p, Bell bell, boolean charged, int f) {
        double cx = bell.cx(), cy = bell.cy(), rx = bell.rx(), ry = bell.ry();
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
    }

    private static void prismHighlights(
            Painter p, double cx, double cy, double rx, boolean charged) {
        for (int x = (int) (cx - rx); x <= cx + rx; x += PRISM_SPARKLE_SPACING_PX)
            p.light(x, (int) cy + 4, Pal.WHITE);
        p.light((int) cx, (int) cy - 1, charged ? Pal.WHITE : Pal.prism(PRISM_EYE_HUE));
        p.light((int) cx - 1, (int) cy, Pal.prism(PRISM_LEFT_SPOT_HUE));
        p.light((int) cx + 1, (int) cy - 2, Pal.prism(PRISM_UPPER_SPOT_HUE));
    }

    /**
     * Mitte und Halbachsen der Glocke der Prismaqualle für ein Bild.
     *
     * @param cx Mitte, Spalte in Pixeln
     * @param cy Mitte, Zeile in Pixeln
     * @param rx waagrechte Halbachse in Pixeln
     * @param ry senkrechte Halbachse in Pixeln
     */
    private record Bell(double cx, double cy, double rx, double ry) {}
}
