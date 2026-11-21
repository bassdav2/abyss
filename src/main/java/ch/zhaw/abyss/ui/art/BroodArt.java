package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Brut: Brutnest und Brutei.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class BroodArt {
    private BroodArt() {}

    // --- Brutnest: organischer Rosthügel mit glühenden Brutlöchern
    // --------------------------------

    static void hive(Painter p, Anim anim, int f) {
        double pulse = Math.sin(f / (double) anim.frames() * Math.PI * 2) * .8;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 20, base = 38;
        double swell = charged ? 1.5 : pulse;
        p.sphere(
                cx,
                base - 12,
                17 + swell,
                12 + swell * .6,
                new int[] {0xFF3A1E14, Pal.RUST_2, Pal.RUST_3, Pal.RUST_4});
        p.sphere(
                cx - 4,
                base - 24,
                10 + swell * .5,
                9,
                new int[] {0xFF3A1E14, Pal.RUST_2, Pal.RUST_3, Pal.RUST_5});
        p.rect((int) cx - 18, (int) base - 2, 37, 2, Pal.RUST_1);
        int[][] holes = {{-9, -10}, {4, -6}, {10, -14}, {-4, -22}, {-12, -17}, {2, -27}};
        for (int i = 0; i < holes.length; i++) {
            int hx = (int) cx + holes[i][0], hy = (int) base + holes[i][1];
            p.ellipse(hx, hy, 2.5, 2, Pal.INK);
            boolean bright = charged && (i + f) % 2 == 0;
            p.light(hx, hy, bright ? Pal.WHITE : Pal.RED_4);
            p.glowOnly(hx + 1, hy, bright ? Pal.RED_5 : Pal.RED_3);
        }
        for (int i = 0; i < 6; i++) {
            double a = i * 1.1 + f * .3;
            p.px((int) (cx + Math.cos(a) * 15), (int) (base - 12 + Math.sin(a) * 9), Pal.RUST_5);
        }
        if (anim == Anim.STRIKE) {
            p.sphere(cx + 4, base - 7, 3, 2.4, EnemyRamps.RUST);
            p.light((int) cx + 6, (int) base - 8, Pal.RED_5);
        }
        if (anim == Anim.HURT) p.light((int) cx, (int) base - 14, Pal.WHITE);
    }

    // --- Brutei: durchscheinendes Ei mit zuckendem Embryo
    // -----------------------------------------

    static void egg(Painter p, Anim anim, int f) {
        double wobble = Math.sin(f * 1.7) * (anim == Anim.IDLE ? .5 : 1);
        double cx = 9 + wobble * .5, cy = 11;
        p.sphere(cx, cy, 6.5, 7.5, new int[] {Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_3, Pal.TEAL_6});
        p.ellipse(cx + .5, cy + 1, 3, 3.5, 0xFF1A2A30);
        p.px((int) cx - 1 + (f % 2), (int) cy, Pal.RUST_3);
        p.light((int) cx + 1, (int) cy + 1, f % 2 == 0 ? Pal.RED_4 : Pal.RED_3);
        p.light((int) cx - 3, (int) cy - 4, Pal.TEAL_6);
        p.glowOnly((int) cx, (int) cy - 6, Pal.TEAL_4);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }
}
