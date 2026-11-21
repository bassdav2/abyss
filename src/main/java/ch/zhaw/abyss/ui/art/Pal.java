package ch.zhaw.abyss.ui.art;

/**
 * Gemeinsame Tiefsee-Palette: benannte Farben, die alle Pixelgrafiken und die Oberfläche verwenden,
 * damit Figuren, Räume und Effekte zusammenpassen.
 *
 * <p>Nicht zuständig für die Farbrechnung ({@link ColorMath}); {@link #prism(double, double)},
 * {@link #shade}, {@link #mix} und {@link #ramp} leiten dorthin weiter.
 *
 * <p>Muster: Pure Fabrication (Farbtafel für alle Zeichner), Mitspieler {@link ColorMath}.
 */
public final class Pal {
    /** Vorgabesättigung der schillernden Farbe, Anteil 0 bis 1. */
    private static final double DEFAULT_PRISM_SATURATION = .62;

    private Pal() {}

    // Konturen und Tinte
    /** Konturfarbe aller Grafiken. */
    public static final int OUTLINE = 0xFF070A12;

    /** Tinte: fast schwarze Füllung für Öffnungen und Augen. */
    public static final int INK = 0xFF05070D;

    /**
     * Nachtblau, dunkelster Ton der Tiefsee; in {@code src/main} ohne Aufrufer, bleibt wegen des
     * Netzes.
     */
    public static final int NIGHT = 0xFF0A1020;

    /** Tiefseeblau, zweite Stufe; in {@code src/main} ohne Aufrufer, bleibt wegen des Netzes. */
    public static final int DEEP = 0xFF0F1A2E;

    /** Abgrundblau, dritte Stufe; in {@code src/main} ohne Aufrufer, bleibt wegen des Netzes. */
    public static final int ABYSS = 0xFF16263D;

    /** Dämmerblau, vierte Stufe; in {@code src/main} ohne Aufrufer, bleibt wegen des Netzes. */
    public static final int DUSK = 0xFF1F3550;

    /** Meerblau, fünfte Stufe; in {@code src/main} ohne Aufrufer, bleibt wegen des Netzes. */
    public static final int SEA = 0xFF2B4766;

    /** Gezeitenblau, hellster Ton der Tiefsee. */
    public static final int TIDE = 0xFF3A5D80;

    // Stahl
    /** Stahl, Stufe 0 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_0 = 0xFF121417;

    /** Stahl, Stufe 1 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_1 = 0xFF1D2126;

    /** Stahl, Stufe 2 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_2 = 0xFF2A3037;

    /** Stahl, Stufe 3 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_3 = 0xFF3B434B;

    /** Stahl, Stufe 4 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_4 = 0xFF525C66;

    /** Stahl, Stufe 5 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_5 = 0xFF6E7A85;

    /** Stahl, Stufe 6 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_6 = 0xFF95A1AB;

    /** Stahl, Stufe 7 von 0 (dunkel) bis 7 (hell). */
    public static final int STEEL_7 = 0xFFC4CCD2;

    // Rost und Messing
    /** Rost und Messing, Stufe 0 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_0 = 0xFF2A1208;

    /** Rost und Messing, Stufe 1 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_1 = 0xFF45200E;

    /** Rost und Messing, Stufe 2 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_2 = 0xFF6B3414;

    /** Rost und Messing, Stufe 3 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_3 = 0xFF94501C;

    /** Rost und Messing, Stufe 4 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_4 = 0xFFC07426;

    /** Rost und Messing, Stufe 5 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_5 = 0xFFE09B3A;

    /** Rost und Messing, Stufe 6 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_6 = 0xFFF5C45E;

    /** Rost und Messing, Stufe 7 von 0 (dunkel) bis 7 (hell). */
    public static final int RUST_7 = 0xFFFFE29A;

    // Cyan und Türkis
    /** Cyan und Türkis, Stufe 0 von 0 (dunkel) bis 6 (hell). */
    public static final int TEAL_0 = 0xFF0B2B2E;

    /** Cyan und Türkis, Stufe 1 von 0 (dunkel) bis 6 (hell). */
    public static final int TEAL_1 = 0xFF114448;

    /** Cyan und Türkis, Stufe 2 von 0 (dunkel) bis 6 (hell). */
    public static final int TEAL_2 = 0xFF1A6166;

    /** Cyan und Türkis, Stufe 3 von 0 (dunkel) bis 6 (hell). */
    public static final int TEAL_3 = 0xFF268A8A;

    /** Cyan und Türkis, Stufe 4 von 0 (dunkel) bis 6 (hell). */
    public static final int TEAL_4 = 0xFF3FB5AD;

    /** Cyan und Türkis, Stufe 5 von 0 (dunkel) bis 6 (hell). */
    public static final int TEAL_5 = 0xFF6FE0D0;

    /** Cyan und Türkis, Stufe 6 von 0 (dunkel) bis 6 (hell). */
    public static final int TEAL_6 = 0xFFB4FFF0;

    // Gefahr
    /** Gefahrenrot, Stufe 0 von 0 (dunkel) bis 5 (hell). */
    public static final int RED_0 = 0xFF3A0B12;

    /** Gefahrenrot, Stufe 1 von 0 (dunkel) bis 5 (hell). */
    public static final int RED_1 = 0xFF6A1420;

    /** Gefahrenrot, Stufe 2 von 0 (dunkel) bis 5 (hell). */
    public static final int RED_2 = 0xFFA3222C;

    /** Gefahrenrot, Stufe 3 von 0 (dunkel) bis 5 (hell). */
    public static final int RED_3 = 0xFFD8403A;

    /** Gefahrenrot, Stufe 4 von 0 (dunkel) bis 5 (hell). */
    public static final int RED_4 = 0xFFFF6B4F;

    /** Gefahrenrot, Stufe 5 von 0 (dunkel) bis 5 (hell). */
    public static final int RED_5 = 0xFFFF9F80;

    // Biolumineszenz und Pflanzen
    /** Grün der Pflanzen und der Biolumineszenz, Stufe 0 von 0 (dunkel) bis 5 (hell). */
    public static final int GREEN_0 = 0xFF0E2A14;

    /** Grün der Pflanzen und der Biolumineszenz, Stufe 1 von 0 (dunkel) bis 5 (hell). */
    public static final int GREEN_1 = 0xFF1B4A22;

    /** Grün der Pflanzen und der Biolumineszenz, Stufe 2 von 0 (dunkel) bis 5 (hell). */
    public static final int GREEN_2 = 0xFF2E6E30;

    /** Grün der Pflanzen und der Biolumineszenz, Stufe 3 von 0 (dunkel) bis 5 (hell). */
    public static final int GREEN_3 = 0xFF4F9A3C;

    /** Grün der Pflanzen und der Biolumineszenz, Stufe 4 von 0 (dunkel) bis 5 (hell). */
    public static final int GREEN_4 = 0xFF86C95A;

    /** Grün der Pflanzen und der Biolumineszenz, Stufe 5 von 0 (dunkel) bis 5 (hell). */
    public static final int GREEN_5 = 0xFFC6EF8A;

    /** Violett der Biolumineszenz, Stufe 0 von 0 (dunkel) bis 5 (hell). */
    public static final int VIOLET_0 = 0xFF1E0F33;

    /** Violett der Biolumineszenz, Stufe 1 von 0 (dunkel) bis 5 (hell). */
    public static final int VIOLET_1 = 0xFF3A1A5C;

    /** Violett der Biolumineszenz, Stufe 2 von 0 (dunkel) bis 5 (hell). */
    public static final int VIOLET_2 = 0xFF5E2F8A;

    /** Violett der Biolumineszenz, Stufe 3 von 0 (dunkel) bis 5 (hell). */
    public static final int VIOLET_3 = 0xFF8F52C2;

    /** Violett der Biolumineszenz, Stufe 4 von 0 (dunkel) bis 5 (hell). */
    public static final int VIOLET_4 = 0xFFC48CF0;

    /** Violett der Biolumineszenz, Stufe 5 von 0 (dunkel) bis 5 (hell). */
    public static final int VIOLET_5 = 0xFFEBCBFF;

    // Neutrale Helltöne
    /** Knochenweiss. */
    public static final int BONE = 0xFFF4F1E8;

    /** Papiergrau für Zifferblätter und Zähne. */
    public static final int PAPER = 0xFFD9D4C3;

    /** Reines Weiss. */
    public static final int WHITE = 0xFFFFFFFF;

    /** Farbwert «transparent»: Alpha 0, löscht beim Malen ein Pixel. */
    public static final int TRANSPARENT = 0;

    /** Heller Flammenkern, etwa in Laternen und Kerzen. */
    public static final int FLAME_LIGHT = 0xFFFFD27A;

    /** Tiefe Flammenfarbe, wechselt mit {@link #FLAME_LIGHT} beim Flackern. */
    public static final int FLAME_DEEP = 0xFFFFB050;

    /** Bläulicher Schweissfunke. */
    public static final int WELD_SPARK = 0xFFBFE8FF;

    /** Helles Mündungs- und Brennerfeuer. */
    public static final int MUZZLE_FLASH = 0xFFFFE9A8;

    /** Kryoblau für Eis und Kühlung. */
    public static final int CRYO_BLUE = 0xFF4A8ACF;

    /** Schillerndes Rosa der Evolutionen. */
    public static final int MYTHIC = 0xFFFF8AE6;

    /**
     * Schillernde Regenbogenfarbe für Prismageschosse und die Prismenkaiserin. Leitet weiter an
     * {@link ColorMath#prism}.
     *
     * @param hue Farbton, wird auf 0 bis 1 gefaltet
     * @param saturation Sättigung 0 bis 1
     * @return helle, gesättigte Farbe
     */
    public static int prism(double hue, double saturation) {
        return ColorMath.prism(hue, saturation);
    }

    /**
     * Schillernde Regenbogenfarbe mit der Vorgabesättigung.
     *
     * @param hue Farbton 0 bis 1, wird gefaltet
     * @return schillernde Farbe mittlerer Sättigung
     */
    public static int prism(double hue) {
        return prism(hue, DEFAULT_PRISM_SATURATION);
    }

    /**
     * Hellt eine Farbe auf oder dunkelt sie ab. Leitet weiter an {@link ColorMath#shade}.
     *
     * @param argb Farbe
     * @param factor Faktor; über 1 heller, unter 1 dunkler
     * @return neue Farbe mit gleichem Alpha
     */
    public static int shade(int argb, double factor) {
        return ColorMath.shade(argb, factor);
    }

    /**
     * Verschiebt eine Farbe zur Zielfarbe. Leitet weiter an {@link ColorMath#mix}.
     *
     * @param a Ausgangsfarbe
     * @param b Zielfarbe
     * @param t Anteil 0 bis 1
     * @return Mischfarbe mit Alpha von {@code a}
     */
    public static int mix(int a, int b, double t) {
        return ColorMath.mix(a, b, t);
    }

    /**
     * Farbrampe aus einer Grundfarbe: dunkel, mittel, hell, Glanz. Leitet weiter an {@link
     * ColorMath#ramp}.
     *
     * @param base Grundfarbe
     * @return vier Stufen
     */
    public static int[] ramp(int base) {
        return ColorMath.ramp(base);
    }
}
