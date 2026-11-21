package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Flugmaschinen: Wachdrohne, Suchlichtsonde, Schmugglerdrohne,
 * Kugelbombe und Nanodrohne.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class DroneArt {
    /** Warmes Weiss des Scheinwerfers der Suchlichtsonde in Ruhe. */
    private static final int SEARCHLIGHT_WARM = 0xFFFFF0B8;

    /** Halbe Kantenlänge des Rasters um die Scheinwerferlinse in Pixeln. */
    private static final int LENS_REACH_PX = 2;

    /** Quadrat des Linsenradius der Suchlichtsonde in Pixeln zum Quadrat. */
    private static final int LENS_RADIUS_SQUARED = 5;

    /** Schritt von der linken Seite (-1) zur rechten (+1). */
    private static final int SIDE_STEP = 2;

    /** Länge eines Laufzyklus in Animationsbildern (Bildzahl von {@link Anim#MOVE}). */
    private static final double MOVE_CYCLE_FRAMES = 6.0;

    /** Periode, durch die das Bild ausserhalb der Bewegung geteilt wird, in Animationsbildern. */
    private static final double IDLE_CYCLE_FRAMES = 4.0;

    /** Anteil des Zyklus, um den die Leuchtbänder ausserhalb der Bewegung weiterwandern. */
    private static final double IDLE_BAND_DRIFT_SHARE = .2;

    /** Zahl der umlaufenden Leuchtbänder der Kugelbombe. */
    private static final int BAND_COUNT = 2;

    /** Halbe Höhe eines Leuchtbands in Pixeln. */
    private static final int BAND_HALF_HEIGHT_PX = 5;

    /** Radius der Kugelbombe, innerhalb dessen das Leuchtband sichtbar ist, in Pixeln. */
    private static final int BOMB_RADIUS_PX = 7;

    /** Halbe Kantenlänge des Blinkrasters der scharfen Kugelbombe in Pixeln. */
    private static final int BLINK_REACH_PX = 6;

    /** Abstand der Punkte im Blinkraster in Pixeln. */
    private static final int BLINK_SPACING_PX = 3;

    /** Radius, innerhalb dessen das Blinkraster leuchtet, in Pixeln. */
    private static final double BLINK_RADIUS_PX = 6.5;

    private DroneArt() {}

    /**
     * Malt die Wachdrohne: Kugel mit Rotor und Linse.
     *
     * @param p Leinwand 32 x 30 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void drone(Painter p, Anim anim, int f) {
        int bob = anim == Anim.IDLE || anim == Anim.MOVE ? (f % 2) : 0;
        double cx = 16, cy = 17 + bob;
        boolean wide = f % 2 == 0;
        p.rect(15, (int) cy - 10, 2, 3, Pal.STEEL_3);
        p.rect(wide ? 6 : 10, (int) cy - 11, wide ? 20 : 12, 1, Pal.STEEL_5);
        p.rect(wide ? 9 : 12, (int) cy - 12, wide ? 14 : 8, 1, Pal.STEEL_6);
        p.rect(7, (int) cy - 1, 3, 4, Pal.STEEL_3);
        p.sphere(cx, cy, 7, 6.5, EnemyRamps.STEEL);
        p.rect((int) cx - 6, (int) cy + 1, 13, 1, Pal.STEEL_3);
        p.rect((int) cx + 2, (int) cy + 5, 7, 2, Pal.STEEL_2);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.ellipse(cx + 3.5, cy - 1, 2.8, 2.8, Pal.INK);
        p.light((int) cx + 3, (int) cy - 2, charged ? Pal.RED_5 : Pal.RED_4);
        p.light((int) cx + 4, (int) cy - 2, charged ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 4, (int) cy - 1, Pal.RED_3);
        p.light((int) cx + 3, (int) cy - 1, Pal.RED_3);
        if (charged) p.light((int) cx + 9, (int) cy + 5, Pal.RED_5);
        if (anim == Anim.HURT) p.light((int) cx - 2, (int) cy - 3, Pal.WHITE);
    }

    /**
     * Malt die Suchlichtsonde: flache Scheibe mit grossem Scheinwerfer.
     *
     * @param p Leinwand 34 x 30 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void seeker(Painter p, Anim anim, int f) {
        int bob = anim == Anim.IDLE || anim == Anim.MOVE ? (f % 2) : 0;
        double cx = 16, cy = 14 + bob;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        // Antenne und Stabilisatoren
        p.line((int) cx - 4, (int) cy - 6, (int) cx - 7, (int) cy - 12, Pal.STEEL_4);
        p.light((int) cx - 7, (int) cy - 13, f % 2 == 0 ? Pal.RED_4 : Pal.RED_3);
        p.rect((int) cx - 13, (int) cy - 1, 4, 2, Pal.STEEL_3);
        p.rect((int) cx - 14, (int) cy - 3, 2, 6, Pal.STEEL_2);
        // Körper
        p.sphere(cx, cy, 10, 5.5, EnemyRamps.STEEL);
        p.rect((int) cx - 9, (int) cy + 2, 19, 1, Pal.STEEL_2);
        p.rect((int) cx - 6, (int) cy - 5, 9, 1, Pal.STEEL_6);
        // Scheinwerfer vorn
        p.ellipse(cx + 7, cy, 4, 4, Pal.STEEL_1);
        p.ellipse(cx + 7.5, cy, 3, 3, Pal.INK);
        int lens = charged ? Pal.WHITE : SEARCHLIGHT_WARM;
        for (int y = -LENS_REACH_PX; y <= LENS_REACH_PX; y++)
            for (int x = -LENS_REACH_PX; x <= LENS_REACH_PX; x++)
                if (x * x + y * y <= LENS_RADIUS_SQUARED)
                    p.light((int) cx + 8 + x, (int) cy + y, lens);
        if (charged) p.light((int) cx + 11, (int) cy, Pal.RED_5);
        // Düsen unten
        int jet = f % 2 == 0 ? Pal.TEAL_5 : Pal.TEAL_4;
        p.light((int) cx - 4, (int) cy + 5, jet);
        p.light((int) cx + 2, (int) cy + 5, jet);
        if (anim == Anim.MOVE) {
            p.light((int) cx - 4, (int) cy + 6, Pal.TEAL_3);
            p.light((int) cx + 2, (int) cy + 6, Pal.TEAL_3);
        }
        if (anim == Anim.HURT) p.light((int) cx - 3, (int) cy - 2, Pal.WHITE);
    }

    /**
     * Malt die Schmugglerdrohne: Stahlkugel mit zwei Rotoren und einer Frachtkiste an Seilen.
     *
     * @param p Leinwand 38 x 34 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void smuggler(Painter p, Anim anim, int f) {
        int bob = f % 2;
        double cx = 19, cy = 12 + bob;
        boolean wide = f % 2 == 0;
        for (int side = -1; side <= 1; side += SIDE_STEP) {
            int rx = (int) cx + side * 10;
            p.rect(rx - 1, (int) cy - 6, 2, 4, Pal.STEEL_3);
            p.rect(rx - (wide ? 6 : 3), (int) cy - 7, wide ? 12 : 6, 1, Pal.STEEL_6);
        }
        p.sphere(cx, cy, 8, 5, EnemyRamps.STEEL);
        p.rect((int) cx - 7, (int) cy + 2, 15, 1, Pal.STEEL_2);
        p.light((int) cx + 4, (int) cy - 1, Pal.RUST_6);
        p.light((int) cx + 5, (int) cy - 1, f % 2 == 0 ? Pal.RUST_7 : Pal.RUST_5);
        // Frachtkiste an Seilen
        p.line((int) cx - 4, (int) cy + 3, (int) cx - 5, (int) cy + 9, Pal.STEEL_4);
        p.line((int) cx + 4, (int) cy + 3, (int) cx + 5, (int) cy + 9, Pal.STEEL_4);
        p.box((int) cx - 7, (int) cy + 9, 14, 9, new int[] {Pal.RUST_2, Pal.RUST_3, Pal.RUST_5});
        p.rect((int) cx - 7, (int) cy + 12, 14, 1, Pal.RUST_1);
        p.light((int) cx, (int) cy + 14, Pal.RUST_6);
        if (anim == Anim.HURT) p.light((int) cx - 3, (int) cy - 2, Pal.WHITE);
    }

    /**
     * Malt die Kugelbombe: dunkle Kugel mit umlaufenden Leuchtbändern, die scharf blinkt.
     *
     * @param p Leinwand 26 x 24 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void bomber(Painter p, Anim anim, int f) {
        double cx = 13, cy = 13;
        p.sphere(cx, cy, 7.5, 7.5, EnemyRamps.DARK);
        double phase =
                anim == Anim.MOVE
                        ? f / MOVE_CYCLE_FRAMES
                        : f / IDLE_CYCLE_FRAMES * IDLE_BAND_DRIFT_SHARE;
        for (int k = 0; k < BAND_COUNT; k++) {
            double a = (phase + k * .5) * Math.PI * 2;
            double sx = Math.sin(a);
            if (Math.cos(a) < 0) continue;
            int x = (int) Math.round(cx + sx * 6);
            for (int y = -BAND_HALF_HEIGHT_PX; y <= BAND_HALF_HEIGHT_PX; y++)
                if (Math.hypot(x - cx, y) < BOMB_RADIUS_PX) p.light(x, (int) cy + y, Pal.RUST_5);
        }
        p.rect((int) cx - 1, (int) cy - 10, 2, 3, Pal.STEEL_3);
        boolean blink = anim == Anim.WINDUP && f % 2 == 0 || anim == Anim.STRIKE;
        p.light((int) cx, (int) cy - 11, blink ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 3, (int) cy - 2, blink ? Pal.RED_5 : Pal.RED_3);
        p.light((int) cx + 4, (int) cy - 2, blink ? Pal.RED_5 : Pal.RED_3);
        if (blink)
            for (int y = -BLINK_REACH_PX; y <= BLINK_REACH_PX; y += BLINK_SPACING_PX)
                for (int x = -BLINK_REACH_PX; x <= BLINK_REACH_PX; x += BLINK_SPACING_PX)
                    if (Math.hypot(x, y) < BLINK_RADIUS_PX)
                        p.light((int) cx + x, (int) cy + y, Pal.RED_3);
    }

    /**
     * Malt die Nanodrohne: Kugel mit zwei Rotorblättern und rotem Auge.
     *
     * @param p Leinwand 20 x 18 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void nanodrone(Painter p, Anim anim, int f) {
        int bob = anim == Anim.IDLE || anim == Anim.MOVE ? f % 2 : 0;
        double cx = 10, cy = 10 + bob;
        boolean wide = f % 2 == 0;
        p.rect(9, (int) cy - 6, 2, 2, Pal.STEEL_3);
        p.rect(wide ? 3 : 6, (int) cy - 7, wide ? 14 : 8, 1, Pal.STEEL_5);
        p.sphere(cx, cy, 4.6, 4.2, EnemyRamps.DARK);
        p.rect((int) cx - 4, (int) cy + 1, 9, 1, Pal.STEEL_2);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) cx + 2, (int) cy - 1, charged ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 3, (int) cy - 1, charged ? Pal.RED_5 : Pal.RED_3);
        if (charged) p.light((int) cx, (int) cy + 4, Pal.RED_4);
        if (anim == Anim.HURT) p.light((int) cx - 1, (int) cy - 2, Pal.WHITE);
    }
}
