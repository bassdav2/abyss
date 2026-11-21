package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt.Anim;

/**
 * Waffenstempel der Taucherfigur: stempelt die Waffe gedreht in die vordere Hand.
 *
 * <p>Zeichnungsdaten: Bitmaps mit einem Zeichen je Pixel, Drehpunkt in Pixeln der Bitmap.
 *
 * <p>Muster: Pure Fabrication (aus {@link DiverArt} gelöst), Mitspieler {@link Stamp}.
 */
final class WeaponStamps {
    private WeaponStamps() {}

    private static final Object[] WEAPON_COLORS = {
        "r",
        Pal.RED_2,
        "d",
        Pal.STEEL_2,
        "m",
        Pal.STEEL_4,
        "k",
        Pal.STEEL_6,
        "w",
        Pal.STEEL_7,
        "b",
        Pal.RUST_4,
        "B",
        Pal.RUST_6,
        "Y",
        0xFFFFE9A8,
        "O",
        Pal.RUST_5,
        "C",
        Pal.TEAL_5,
        "t",
        Pal.RUST_2,
        "g",
        Pal.STEEL_3
    };

    static void weapon(Painter p, Weapon weapon, double x, double y, double angle, Anim anim) {
        switch (weapon) {
            case WRENCH ->
                    p.stamp(
                            new String[] {
                                "..........kkk", ".rrmmmmmmmkk.", ".rrmmmmmmmkk.", "..........kkk"
                            },
                            WEAPON_COLORS,
                            2,
                            2,
                            x,
                            y,
                            angle,
                            false);
            case KNIVES ->
                    p.stamp(
                            new String[] {".rrgwwww.", ".rrgwwwww"},
                            WEAPON_COLORS,
                            2,
                            1,
                            x,
                            y,
                            angle,
                            false);
            case TORCH_LANCE ->
                    p.stamp(
                            new String[] {
                                ".rrmmmmmmmmmmmmbBY.",
                                ".rrmmmmmmmmmmmmbBYY",
                                ".....................",
                            },
                            WEAPON_COLORS,
                            2,
                            1,
                            x,
                            y,
                            angle,
                            false);
            case ANCHOR ->
                    p.stamp(
                            new String[] {
                                "...........kk..",
                                "...........kkk.",
                                ".ttmmmmmmmmkkkk",
                                ".ttmmmmmmmmkkkk",
                                "...........kkk.",
                                "...........kk.."
                            },
                            WEAPON_COLORS,
                            2,
                            2.5,
                            x,
                            y,
                            angle,
                            false);
            case HARPOON ->
                    p.stamp(
                            new String[] {
                                ".....ggggggggkw.",
                                "ddddddddddddd...",
                                "..tt............",
                                "..tt............"
                            },
                            WEAPON_COLORS,
                            4,
                            1.5,
                            x,
                            y,
                            angle,
                            false);
            case TESLA -> {}
            case GRAPPLE ->
                    p.stamp(
                            new String[] {
                                "............kk.",
                                ".rrmmmmmmmmmk.k",
                                ".rrmmmmmmmmmkk.",
                                "............kkk"
                            },
                            WEAPON_COLORS,
                            2,
                            1.5,
                            x,
                            y,
                            angle,
                            false);
            case DRILL ->
                    p.stamp(
                            new String[] {".rrmmmmmOOkkk..", ".rrmmmmmOOkkkkw", ".rrmmmmmOOkkk.."},
                            WEAPON_COLORS,
                            2,
                            1,
                            x,
                            y,
                            angle,
                            false);
            case PLASMA ->
                    p.stamp(
                            new String[] {
                                "....mmmmmmmmC..",
                                "ddddmmmmmmmmCCY",
                                "..tt.......C...",
                                "..tt..........."
                            },
                            WEAPON_COLORS,
                            4,
                            1.5,
                            x,
                            y,
                            angle,
                            false);
            case SCYTHE ->
                    p.stamp(
                            new String[] {
                                "...........kkkw",
                                "............kkk",
                                ".ttggggggggg.kk",
                                ".ttggggggggg..k"
                            },
                            WEAPON_COLORS,
                            2,
                            2,
                            x,
                            y,
                            angle,
                            false);
        }
    }
}
