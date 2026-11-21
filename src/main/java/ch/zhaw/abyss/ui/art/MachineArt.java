package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Fahrzeuge und Geschütze: Schweissroboter, Geschützturm und
 * Minenleger.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class MachineArt {
    /** Zahl der Laufräder des Schweissroboters. */
    private static final int WELDER_WHEEL_COUNT = 4;

    /** Breite der Lüftungsreihe des Schweissroboters in Pixeln. */
    private static final int WELDER_VENT_SPAN_PX = 18;

    /** Abstand der Lüftungsschlitze des Schweissroboters in Pixeln. */
    private static final int WELDER_VENT_SPACING_PX = 4;

    /** Erste Spalte des Sehschlitzes des Schweissroboters in Pixeln. */
    private static final int WELDER_VISOR_FIRST_X = 19;

    /** Spalte, vor der der Sehschlitz des Schweissroboters endet, in Pixeln. */
    private static final int WELDER_VISOR_END_X = 25;

    /** Bild des Schusses, in dem der Geschützturm zurückstösst und das Mündungsfeuer zeigt. */
    private static final int TURRET_RECOIL_FRAME = 0;

    /** Zahl der Laufräder des Minenlegers. */
    private static final int MINELAYER_WHEEL_COUNT = 6;

    /** Dunkle Stufe des olivgrünen Aufbaus des Minenlegers, auch seine Trennlinie. */
    private static final int OLIVE_DARK = 0xFF2F3B2A;

    /** Grundfarbe des olivgrünen Aufbaus des Minenlegers. */
    private static final int OLIVE = 0xFF4C5E3C;

    /** Helle Stufe des olivgrünen Aufbaus des Minenlegers. */
    private static final int OLIVE_LIGHT = 0xFF6F8757;

    /** Zahl der Minen auf dem Heck des Minenlegers. */
    private static final int MINELAYER_MINE_COUNT = 3;

    /** Winkel des Werferrohrs beim Abwurf in Radiant. */
    private static final double LAUNCHER_STRIKE_RADIANS = -.7;

    /** Winkel des Werferrohrs beim Ausholen in Radiant. */
    private static final double LAUNCHER_WINDUP_RADIANS = -1.0;

    /** Winkel des Werferrohrs in Ruhe in Radiant. */
    private static final double LAUNCHER_REST_RADIANS = -.85;

    /** Erste Spalte der Lampenreihe am Werfer in Pixeln. */
    private static final int MINELAYER_LAMP_FIRST_X = 31;

    /** Spalte, vor der die Lampenreihe am Werfer endet, in Pixeln. */
    private static final int MINELAYER_LAMP_END_X = 36;

    private MachineArt() {}

    /**
     * Malt den Schweissroboter: Rostrumpf auf Laufrädern mit Stahlkopf und ausfahrendem
     * Schweissarm.
     *
     * @param p Leinwand 44 x 38 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void welder(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        p.box(9, 28, 24, 7, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_3});
        for (int i = 0; i < WELDER_WHEEL_COUNT; i++) {
            int wx = 12 + i * 6 + (anim == Anim.MOVE ? f % 2 : 0);
            p.ellipse(wx, 31.5, 2, 2, Pal.STEEL_4);
            p.px(wx, 31, Pal.STEEL_1);
        }
        p.box(12, 15 + bob, 18, 13, new int[] {Pal.RUST_2, Pal.RUST_4, Pal.RUST_5});
        for (int x = 0; x < WELDER_VENT_SPAN_PX; x += WELDER_VENT_SPACING_PX) {
            p.rect(12 + x, 24 + bob, 2, 3, Pal.INK);
        }
        p.rect(12, 23 + bob, 18, 1, Pal.RUST_2);
        p.sphere(19, 12 + bob, 5.5, 4.5, EnemyRamps.STEEL);
        p.rect(19, 11 + bob, 6, 2, Pal.INK);
        for (int x = WELDER_VISOR_FIRST_X; x < WELDER_VISOR_END_X; x++)
            p.light(x, 11 + bob, Pal.GREEN_4);
        p.rect(8, 16 + bob, 4, 8, Pal.STEEL_3);
        p.rect(7, 15 + bob, 2, 3, Pal.RED_2);
        double reach = anim == Anim.STRIKE ? 13 : anim == Anim.WINDUP ? 7 : 9;
        p.thick(27, 19 + bob, 27 + reach * .6, 21 + bob, 3, Pal.STEEL_4);
        p.thick(27 + reach * .6, 21 + bob, 29 + reach, 20 + bob, 3, Pal.STEEL_3);
        int nx = (int) (30 + reach);
        p.rect(nx - 1, 19 + bob, 3, 3, Pal.STEEL_5);
        boolean hot = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light(nx + 2, 20 + bob, hot ? Pal.WELD_SPARK : Pal.RUST_5);
        if (hot) p.light(nx + 3, 20 + bob, Pal.WHITE);
    }

    /**
     * Malt den Geschützturm, der von der Decke hängt.
     *
     * @param p Leinwand 34 x 44 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void turret(Painter p, Anim anim, int f) {
        p.box(8, 0, 18, 4, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect(15, 4, 4, 16, Pal.STEEL_2);
        p.rect(16, 4, 1, 16, Pal.STEEL_4);
        p.rect(13, 12, 8, 3, Pal.STEEL_3);
        double cx = 17, cy = 30;
        double recoil = anim == Anim.STRIKE && f == TURRET_RECOIL_FRAME ? -2 : 0;
        p.thick(cx + 3, cy + 2, cx + 13 + recoil, cy + 8, 3, Pal.STEEL_2);
        p.rect((int) (cx + 12 + recoil), (int) cy + 7, 3, 3, Pal.STEEL_4);
        p.sphere(cx, cy, 8, 7, EnemyRamps.STEEL);
        p.rect((int) cx - 8, (int) cy - 1, 17, 2, Pal.STEEL_3);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.ellipse(cx + 3, cy + 2, 2.6, 2.6, Pal.INK);
        p.light((int) cx + 3, (int) cy + 1, charged ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 4, (int) cy + 2, Pal.RED_4);
        p.light((int) cx + 2, (int) cy + 2, Pal.RED_3);
        if (anim == Anim.STRIKE && f == TURRET_RECOIL_FRAME) {
            p.light((int) (cx + 16), (int) cy + 8, Pal.RUST_7);
            p.light((int) (cx + 17), (int) cy + 9, Pal.RUST_6);
        }
    }

    /**
     * Malt den Minenleger: olivgrüner Aufbau auf Laufrädern mit Minen auf dem Heck und Werfer.
     *
     * @param p Leinwand 46 x 34 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void minelayer(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        p.box(5, 24, 36, 7, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_3});
        for (int i = 0; i < MINELAYER_WHEEL_COUNT; i++)
            p.ellipse(9 + i * 6 + (anim == Anim.MOVE ? f % 2 : 0), 27.5, 2, 2, Pal.STEEL_4);
        p.box(8, 13 + bob, 28, 11, new int[] {OLIVE_DARK, OLIVE, OLIVE_LIGHT});
        p.rect(8, 19 + bob, 28, 1, OLIVE_DARK);
        // Minen auf dem Heck
        for (int i = 0; i < MINELAYER_MINE_COUNT; i++) {
            p.sphere(12 + i * 5, 10 + bob, 2.4, 2.4, EnemyRamps.DARK);
            p.light(12 + i * 5, 9 + bob, Pal.RED_4);
        }
        double angle =
                anim == Anim.STRIKE
                        ? LAUNCHER_STRIKE_RADIANS
                        : anim == Anim.WINDUP ? LAUNCHER_WINDUP_RADIANS : LAUNCHER_REST_RADIANS;
        double bx = 30, by = 13 + bob;
        p.thick(bx, by, bx + Math.cos(angle) * 11, by + Math.sin(angle) * 11, 4, Pal.STEEL_3);
        p.px((int) (bx + Math.cos(angle) * 11), (int) (by + Math.sin(angle) * 11), Pal.INK);
        p.rect(30, 16 + bob, 6, 3, Pal.INK);
        for (int x = MINELAYER_LAMP_FIRST_X; x < MINELAYER_LAMP_END_X; x++)
            p.light(x, 17 + bob, anim == Anim.WINDUP ? Pal.RUST_7 : Pal.RUST_5);
    }
}
