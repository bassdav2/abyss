package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Brut: Brutnest und Brutei.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class BroodArt {
    /** Ausschlag des Pulsierens des Brutnests in Pixeln. */
    private static final double HIVE_PULSE_AMPLITUDE_PX = .8;

    /** Aufblähung des Brutnests beim Angriff in Pixeln. */
    private static final double HIVE_CHARGED_SWELL_PX = 1.5;

    /** Dunkelste Stufe des Brutnests, rohes Fleisch unter dem Rost. */
    private static final int HIVE_FLESH_DARK = 0xFF3A1E14;

    /** Zahl der kreisenden Sporen um das Brutnest. */
    private static final int HIVE_SPORE_COUNT = 6;

    /** Winkelabstand der Sporen um das Brutnest in Radiant. */
    private static final double HIVE_SPORE_SPACING_RADIANS = 1.1;

    /** Drehung der Sporen je Animationsbild in Radiant. */
    private static final double HIVE_SPORE_RADIANS_PER_FRAME = .3;

    /** Phasenschritt des Wackelns des Bruteis je Animationsbild in Radiant. */
    private static final double EGG_WOBBLE_RADIANS_PER_FRAME = 1.7;

    /** Ausschlag des Wackelns des Bruteis in Ruhe in Pixeln (sonst ein Pixel). */
    private static final double EGG_IDLE_WOBBLE_PX = .5;

    /** Schatten des Embryos im Brutei. */
    private static final int EGG_EMBRYO_SHADOW = 0xFF1A2A30;

    private BroodArt() {}

    /**
     * Malt das Brutnest: organischer Rosthügel mit glühenden Brutlöchern und kreisenden Sporen.
     *
     * @param p Leinwand 40 x 40 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void hive(Painter p, Anim anim, int f) {
        double pulse = Math.sin(f / (double) anim.frames() * Math.PI * 2) * HIVE_PULSE_AMPLITUDE_PX;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 20, base = 38;
        double swell = charged ? HIVE_CHARGED_SWELL_PX : pulse;
        p.sphere(
                cx,
                base - 12,
                17 + swell,
                12 + swell * .6,
                new int[] {HIVE_FLESH_DARK, Pal.RUST_2, Pal.RUST_3, Pal.RUST_4});
        p.sphere(
                cx - 4,
                base - 24,
                10 + swell * .5,
                9,
                new int[] {HIVE_FLESH_DARK, Pal.RUST_2, Pal.RUST_3, Pal.RUST_5});
        p.rect((int) cx - 18, (int) base - 2, 37, 2, Pal.RUST_1);
        int[][] holes = {{-9, -10}, {4, -6}, {10, -14}, {-4, -22}, {-12, -17}, {2, -27}};
        for (int i = 0; i < holes.length; i++) {
            int hx = (int) cx + holes[i][0], hy = (int) base + holes[i][1];
            p.ellipse(hx, hy, 2.5, 2, Pal.INK);
            boolean bright = charged && (i + f) % 2 == 0;
            p.light(hx, hy, bright ? Pal.WHITE : Pal.RED_4);
            p.glowOnly(hx + 1, hy, bright ? Pal.RED_5 : Pal.RED_3);
        }
        for (int i = 0; i < HIVE_SPORE_COUNT; i++) {
            double a = i * HIVE_SPORE_SPACING_RADIANS + f * HIVE_SPORE_RADIANS_PER_FRAME;
            p.px((int) (cx + Math.cos(a) * 15), (int) (base - 12 + Math.sin(a) * 9), Pal.RUST_5);
        }
        if (anim == Anim.STRIKE) {
            p.sphere(cx + 4, base - 7, 3, 2.4, EnemyRamps.RUST);
            p.light((int) cx + 6, (int) base - 8, Pal.RED_5);
        }
        if (anim == Anim.HURT) p.light((int) cx, (int) base - 14, Pal.WHITE);
    }

    /**
     * Malt das Brutei: durchscheinendes Ei mit zuckendem Embryo.
     *
     * @param p Leinwand 18 x 20 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void egg(Painter p, Anim anim, int f) {
        double wobble =
                Math.sin(f * EGG_WOBBLE_RADIANS_PER_FRAME)
                        * (anim == Anim.IDLE ? EGG_IDLE_WOBBLE_PX : 1);
        double cx = 9 + wobble * .5, cy = 11;
        p.sphere(cx, cy, 6.5, 7.5, new int[] {Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_3, Pal.TEAL_6});
        p.ellipse(cx + .5, cy + 1, 3, 3.5, EGG_EMBRYO_SHADOW);
        p.px((int) cx - 1 + (f % 2), (int) cy, Pal.RUST_3);
        p.light((int) cx + 1, (int) cy + 1, f % 2 == 0 ? Pal.RED_4 : Pal.RED_3);
        p.light((int) cx - 3, (int) cy - 4, Pal.TEAL_6);
        p.glowOnly((int) cx, (int) cy - 6, Pal.TEAL_4);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }
}
