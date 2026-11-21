package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Schildträgers aus der Gegnerfamilie Wachen: Wache in Lederrüstung mit Stahlschild.
 *
 * <p>Zeichnungsdaten: Raster 52 x 48 Pixel (Leinwand aus dem Register von {@link EnemyArt}),
 * Ursprung oben links.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class ShieldbearerArt {
    /** Ausschlag des Schrittpendels des Schildträgers in Pixeln. */
    private static final int SHIELDBEARER_STRIDE_PX = 3;

    /** Dunkle Stufe der Lederrüstung des Schildträgers, auch das hintere Bein. */
    private static final int HIDE_DARK = 0xFF3A3024;

    /** Warmer Ton des vorderen Beins des Schildträgers. */
    private static final int HIDE_WARM = 0xFF4E4130;

    /** Grundfarbe der Lederrüstung des Schildträgers, auch sein Arm. */
    private static final int HIDE = 0xFF5C4B34;

    /** Helle Stufe der Lederrüstung des Schildträgers. */
    private static final int HIDE_LIGHT = 0xFF7E6848;

    /** Zeile der ersten Niete unter der Schildoberkante in Pixeln. */
    private static final int SHIELD_RIVET_FIRST_DY = 3;

    /** Abstand der Nieten auf dem Schild in Pixeln. */
    private static final int SHIELD_RIVET_SPACING_PX = 6;

    /** Zeile unter der Schildoberkante, vor der Nieten und Warnstreifen enden, in Pixeln. */
    private static final int SHIELD_INNER_BOTTOM_DY = 28;

    /** Zeile des ersten Warnstreifens unter der Schildoberkante in Pixeln. */
    private static final int SHIELD_STRIPE_FIRST_DY = 20;

    /** Abstand der Warnstreifen auf dem Schild in Pixeln. */
    private static final int SHIELD_STRIPE_SPACING_PX = 2;

    private ShieldbearerArt() {}

    /**
     * Malt den Schildträger: Wache in Lederrüstung, die einen genieteten Stahlschild mit
     * Warnstreifen vorhält; beim Stoss schiebt sie ihn vor, in der Erholung senkt sie ihn.
     *
     * @param p Leinwand 52 x 48 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void shieldbearer(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        double hipX = 22, hipY = 31 + bob;
        double step = anim == Anim.MOVE ? Gait.stride(f, SHIELDBEARER_STRIDE_PX) : 0;
        p.thick(hipX - 3, hipY, hipX - 4 - step, 43, 5, HIDE_DARK);
        p.rect((int) (hipX - 8 - step), 42, 8, 3, Pal.STEEL_1);
        p.thick(hipX + 3, hipY, hipX + 4 + step, 43, 5, HIDE_WARM);
        p.rect((int) (hipX + step), 42, 8, 3, Pal.STEEL_2);
        p.box((int) hipX - 7, (int) hipY - 15, 14, 16, new int[] {HIDE_DARK, HIDE, HIDE_LIGHT});
        p.rect((int) hipX - 7, (int) hipY - 4, 14, 2, Pal.RUST_2);
        p.box(
                (int) hipX - 4,
                (int) hipY - 25,
                10,
                10,
                new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6});
        p.rect((int) hipX + 1, (int) hipY - 21, 5, 2, Pal.INK);
        p.light((int) hipX + 2, (int) hipY - 21, Pal.RUST_6);
        p.light((int) hipX + 4, (int) hipY - 21, Pal.RUST_6);
        double shieldX = hipX + 8 + (anim == Anim.STRIKE ? 5 : anim == Anim.WINDUP ? -2 : 0);
        boolean lowered = anim == Anim.RECOVER;
        int top = (int) hipY - (lowered ? 14 : 26);
        p.box((int) shieldX, top, 9, 30, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6});
        for (int y = top + SHIELD_RIVET_FIRST_DY;
                y < top + SHIELD_INNER_BOTTOM_DY;
                y += SHIELD_RIVET_SPACING_PX) {
            p.px((int) shieldX + 2, y, Pal.STEEL_7);
            p.px((int) shieldX + 6, y, Pal.STEEL_7);
        }
        for (int y = top + SHIELD_STRIPE_FIRST_DY;
                y < top + SHIELD_INNER_BOTTOM_DY;
                y += SHIELD_STRIPE_SPACING_PX)
            p.rect((int) shieldX + 1, y, 7, 1, (y / 2) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        p.rect((int) shieldX + 3, top + 7, 3, 4, Pal.TEAL_1);
        p.light((int) shieldX + 4, top + 8, Pal.TEAL_5);
        p.thick(hipX + 3, hipY - 12, shieldX + 1, hipY - 10, 4, HIDE);
    }
}
