package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.Weapon;

/**
 * Waffenstempel der Taucherfigur: stempelt die Waffe gedreht in die vordere Hand.
 *
 * <p>Zeichnungsdaten: Bitmaps mit einem Zeichen je Pixel, Drehpunkt in Pixeln der Bitmap.
 *
 * <p>Muster: Pure Fabrication (aus {@link DiverArt} gelöst), Mitspieler {@link Stamp}.
 */
final class WeaponStamps {
    /**
     * Legende der Waffenstempel als Paare aus Zeichen und Farbe: Griff, Stahlstufen, Messing, Glut,
     * Mündungsfeuer und Plasma. Grossbuchstaben ausser {@code O} leuchten.
     */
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
        Pal.MUZZLE_FLASH,
        "O",
        Pal.RUST_5,
        "C",
        Pal.TEAL_5,
        "t",
        Pal.RUST_2,
        "g",
        Pal.STEEL_3
    };

    /** Gemeinsame Zeichenlegende aller Waffenstempel. */
    private static final StampLegend LEGEND = new StampLegend(WEAPON_COLORS);

    /** Stempel: Rohrzange, Drehpunkt am Griff. */
    private static final Stamp WRENCH_STAMP =
            new Stamp(
                    new String[] {
                        "..........kkk", ".rrmmmmmmmkk.", ".rrmmmmmmmkk.", "..........kkk"
                    },
                    LEGEND,
                    2,
                    2);

    /** Stempel: Bergungsmesser, Drehpunkt am Griff. */
    private static final Stamp KNIVES_STAMP =
            new Stamp(new String[] {".rrgwwww.", ".rrgwwwww"}, LEGEND, 2, 1);

    /**
     * Stempel der Schweisslanze mit glühender Spitze; die leere dritte Zeile vergrössert nur das
     * Suchfenster beim Drehen und bleibt deshalb stehen.
     */
    private static final Stamp TORCH_LANCE_STAMP =
            new Stamp(
                    new String[] {
                        ".rrmmmmmmmmmmmmbBY.", ".rrmmmmmmmmmmmmbBYY", ".....................",
                    },
                    LEGEND,
                    2,
                    1);

    /** Stempel: Ankerhammer, Drehpunkt am Griff. */
    private static final Stamp ANCHOR_STAMP =
            new Stamp(
                    new String[] {
                        "...........kk..",
                        "...........kkk.",
                        ".ttmmmmmmmmkkkk",
                        ".ttmmmmmmmmkkkk",
                        "...........kkk.",
                        "...........kk.."
                    },
                    LEGEND,
                    2,
                    2.5);

    /** Stempel: Harpunenwerfer, Drehpunkt am Griff. */
    private static final Stamp HARPOON_STAMP =
            new Stamp(
                    new String[] {
                        ".....ggggggggkw.",
                        "ddddddddddddd...",
                        "..tt............",
                        "..tt............"
                    },
                    LEGEND,
                    4,
                    1.5);

    /** Stempel: Enterhaken, Drehpunkt am Griff. */
    private static final Stamp GRAPPLE_STAMP =
            new Stamp(
                    new String[] {
                        "............kk.", ".rrmmmmmmmmmk.k", ".rrmmmmmmmmmkk.", "............kkk"
                    },
                    LEGEND,
                    2,
                    1.5);

    /** Stempel: Tiefenbohrer, Drehpunkt am Griff. */
    private static final Stamp DRILL_STAMP =
            new Stamp(
                    new String[] {".rrmmmmmOOkkk..", ".rrmmmmmOOkkkkw", ".rrmmmmmOOkkk.."},
                    LEGEND,
                    2,
                    1);

    /** Stempel: Plasmawerfer, Drehpunkt am Griff. */
    private static final Stamp PLASMA_STAMP =
            new Stamp(
                    new String[] {
                        "....mmmmmmmmC..", "ddddmmmmmmmmCCY", "..tt.......C...", "..tt..........."
                    },
                    LEGEND,
                    4,
                    1.5);

    /** Stempel: Tiefseesense, Drehpunkt am Griff. */
    private static final Stamp SCYTHE_STAMP =
            new Stamp(
                    new String[] {
                        "...........kkkw", "............kkk", ".ttggggggggg.kk", ".ttggggggggg..k"
                    },
                    LEGEND,
                    2,
                    2);

    private WeaponStamps() {}

    /**
     * Stempelt die Waffe gedreht mit ihrem Griff in die Hand. Der Tesla-Handschuh hat keinen
     * Stempel; die Figur malt ihn als eigenen Handschuh.
     *
     * @param p Leinwand der Figur
     * @param weapon Waffe in der Hand
     * @param x Hand, Spalte in Pixeln
     * @param y Hand, Zeile in Pixeln
     * @param angle Drehung der Waffe in Radiant
     */
    static void paint(Painter p, Weapon weapon, double x, double y, double angle) {
        switch (weapon) {
            case WRENCH -> WRENCH_STAMP.paint(p, x, y, angle, false);
            case KNIVES -> KNIVES_STAMP.paint(p, x, y, angle, false);
            case TORCH_LANCE -> TORCH_LANCE_STAMP.paint(p, x, y, angle, false);
            case ANCHOR -> ANCHOR_STAMP.paint(p, x, y, angle, false);
            case HARPOON -> HARPOON_STAMP.paint(p, x, y, angle, false);
            case TESLA -> {}
            case GRAPPLE -> GRAPPLE_STAMP.paint(p, x, y, angle, false);
            case DRILL -> DRILL_STAMP.paint(p, x, y, angle, false);
            case PLASMA -> PLASMA_STAMP.paint(p, x, y, angle, false);
            case SCYTHE -> SCYTHE_STAMP.paint(p, x, y, angle, false);
        }
    }
}
