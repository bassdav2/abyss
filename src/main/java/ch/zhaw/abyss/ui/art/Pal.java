package ch.zhaw.abyss.ui.art;

/**
 * Gemeinsame Tiefsee-Palette. Alle Pixelgrafiken verwenden diese Farbrampen, damit Figuren, Räume
 * und Effekte zusammenpassen.
 */
public final class Pal {
    /** Zahl der Farbtonsektoren der HSV-Umrechnung. */
    private static final int HUE_SECTOR_COUNT = 6;

    /** Höchstwert eines Farbkanals. */
    private static final int CHANNEL_MAX = 255;

    /** Maske eines Farbkanals nach dem Schieben. */
    private static final int CHANNEL_MASK = 255;

    /** Schiebeweite des Rotkanals in Bit. */
    private static final int RED_SHIFT = 16;

    /** Schiebeweite des Grünkanals in Bit. */
    private static final int GREEN_SHIFT = 8;

    /** Alphakanal einer voll deckenden Farbe, zugleich Maske des Alphakanals. */
    private static final int OPAQUE = 0xFF000000;

    /** Vorgabesättigung der schillernden Farbe, Anteil 0 bis 1. */
    private static final double DEFAULT_PRISM_SATURATION = .62;

    /** Helligkeitsfaktor der dunklen Rampenstufe. */
    private static final double DARK_SHADE_FACTOR = .55;

    /** Nachtblau, in das die dunkle Rampenstufe getönt wird. */
    private static final int NIGHT_TINT = 0xFF101428;

    /** Anteil der Nachtblau-Tönung in der dunklen Rampenstufe. */
    private static final double DARK_TINT_SHARE = .25;

    /** Helligkeitsfaktor der hellen Rampenstufe. */
    private static final double LIGHT_SHADE_FACTOR = 1.25;

    /** Warmweiss, in das die helle Rampenstufe getönt wird. */
    private static final int WARM_TINT = 0xFFFFF0D0;

    /** Anteil der Warmweiss-Tönung in der hellen Rampenstufe. */
    private static final double LIGHT_TINT_SHARE = .15;

    /** Helligkeitsfaktor der Glanzstufe. */
    private static final double GLOSS_SHADE_FACTOR = 1.5;

    /** Anteil der Weiss-Tönung in der Glanzstufe. */
    private static final double GLOSS_TINT_SHARE = .35;

    private Pal() {}

    // Konturen und Tinte
    public static final int OUTLINE = 0xFF070A12;
    public static final int INK = 0xFF05070D;
    public static final int NIGHT = 0xFF0A1020;
    public static final int DEEP = 0xFF0F1A2E;
    public static final int ABYSS = 0xFF16263D;
    public static final int DUSK = 0xFF1F3550;
    public static final int SEA = 0xFF2B4766;
    public static final int TIDE = 0xFF3A5D80;

    // Stahl
    public static final int STEEL_0 = 0xFF121417;
    public static final int STEEL_1 = 0xFF1D2126;
    public static final int STEEL_2 = 0xFF2A3037;
    public static final int STEEL_3 = 0xFF3B434B;
    public static final int STEEL_4 = 0xFF525C66;
    public static final int STEEL_5 = 0xFF6E7A85;
    public static final int STEEL_6 = 0xFF95A1AB;
    public static final int STEEL_7 = 0xFFC4CCD2;

    // Rost und Messing
    public static final int RUST_0 = 0xFF2A1208;
    public static final int RUST_1 = 0xFF45200E;
    public static final int RUST_2 = 0xFF6B3414;
    public static final int RUST_3 = 0xFF94501C;
    public static final int RUST_4 = 0xFFC07426;
    public static final int RUST_5 = 0xFFE09B3A;
    public static final int RUST_6 = 0xFFF5C45E;
    public static final int RUST_7 = 0xFFFFE29A;

    // Cyan und Türkis
    public static final int TEAL_0 = 0xFF0B2B2E;
    public static final int TEAL_1 = 0xFF114448;
    public static final int TEAL_2 = 0xFF1A6166;
    public static final int TEAL_3 = 0xFF268A8A;
    public static final int TEAL_4 = 0xFF3FB5AD;
    public static final int TEAL_5 = 0xFF6FE0D0;
    public static final int TEAL_6 = 0xFFB4FFF0;

    // Gefahr
    public static final int RED_0 = 0xFF3A0B12;
    public static final int RED_1 = 0xFF6A1420;
    public static final int RED_2 = 0xFFA3222C;
    public static final int RED_3 = 0xFFD8403A;
    public static final int RED_4 = 0xFFFF6B4F;
    public static final int RED_5 = 0xFFFF9F80;

    // Biolumineszenz und Pflanzen
    public static final int GREEN_0 = 0xFF0E2A14;
    public static final int GREEN_1 = 0xFF1B4A22;
    public static final int GREEN_2 = 0xFF2E6E30;
    public static final int GREEN_3 = 0xFF4F9A3C;
    public static final int GREEN_4 = 0xFF86C95A;
    public static final int GREEN_5 = 0xFFC6EF8A;
    public static final int VIOLET_0 = 0xFF1E0F33;
    public static final int VIOLET_1 = 0xFF3A1A5C;
    public static final int VIOLET_2 = 0xFF5E2F8A;
    public static final int VIOLET_3 = 0xFF8F52C2;
    public static final int VIOLET_4 = 0xFFC48CF0;
    public static final int VIOLET_5 = 0xFFEBCBFF;

    // Neutrale Helltöne
    public static final int BONE = 0xFFF4F1E8;
    public static final int PAPER = 0xFFD9D4C3;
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

    /** Schillerndes Rosa der Entfesselungen. */
    public static final int MYTHIC = 0xFFFF8AE6;

    /**
     * Schillernde Regenbogenfarbe für Prismageschosse und die Prismenkaiserin.
     *
     * @param hue Farbton, wird auf 0 bis 1 gefaltet
     * @param saturation Sättigung 0 bis 1
     * @return helle, gesättigte Farbe
     */
    public static int prism(double hue, double saturation) {
        double h = (hue % 1 + 1) % 1 * HUE_SECTOR_COUNT;
        int sector = (int) h;
        double f = h - sector;
        double v = 1, p = 1 - saturation, q = 1 - saturation * f, t = 1 - saturation * (1 - f);
        double r, g, b;
        switch (sector) {
            case 0 -> {
                r = v;
                g = t;
                b = p;
            }
            case 1 -> {
                r = q;
                g = v;
                b = p;
            }
            case 2 -> {
                r = p;
                g = v;
                b = t;
            }
            case 3 -> {
                r = p;
                g = q;
                b = v;
            }
            case 4 -> {
                r = t;
                g = p;
                b = v;
            }
            default -> {
                r = v;
                g = p;
                b = q;
            }
        }
        return pack(r, g, b);
    }

    private static int pack(double r, double g, double b) {
        return OPAQUE
                | (int) Math.round(r * CHANNEL_MAX) << RED_SHIFT
                | (int) Math.round(g * CHANNEL_MAX) << GREEN_SHIFT
                | (int) Math.round(b * CHANNEL_MAX);
    }

    /**
     * @param hue Farbton 0 bis 1
     * @return schillernde Farbe mittlerer Sättigung
     */
    public static int prism(double hue) {
        return prism(hue, DEFAULT_PRISM_SATURATION);
    }

    /**
     * Hellt eine Farbe auf oder dunkelt sie ab.
     *
     * @param argb Farbe
     * @param factor Faktor; über 1 heller, unter 1 dunkler
     * @return neue Farbe mit gleichem Alpha
     */
    public static int shade(int argb, double factor) {
        int a = argb & OPAQUE;
        int r = (int) Math.min(CHANNEL_MAX, ((argb >> RED_SHIFT) & CHANNEL_MASK) * factor);
        int g = (int) Math.min(CHANNEL_MAX, ((argb >> GREEN_SHIFT) & CHANNEL_MASK) * factor);
        int b = (int) Math.min(CHANNEL_MAX, (argb & CHANNEL_MASK) * factor);
        return a | r << RED_SHIFT | g << GREEN_SHIFT | b;
    }

    /**
     * Verschiebt eine Farbe zur Zielfarbe.
     *
     * @param a Ausgangsfarbe
     * @param b Zielfarbe
     * @param t Anteil 0 bis 1
     * @return Mischfarbe mit Alpha von {@code a}
     */
    public static int mix(int a, int b, double t) {
        int r =
                (int)
                        Math.round(
                                ((a >> RED_SHIFT) & CHANNEL_MASK) * (1 - t)
                                        + ((b >> RED_SHIFT) & CHANNEL_MASK) * t);
        int g =
                (int)
                        Math.round(
                                ((a >> GREEN_SHIFT) & CHANNEL_MASK) * (1 - t)
                                        + ((b >> GREEN_SHIFT) & CHANNEL_MASK) * t);
        int bl = (int) Math.round((a & CHANNEL_MASK) * (1 - t) + (b & CHANNEL_MASK) * t);
        return (a & OPAQUE) | r << RED_SHIFT | g << GREEN_SHIFT | bl;
    }

    /**
     * Farbrampe aus einer Grundfarbe: dunkel, mittel, hell, Glanz.
     *
     * @param base Grundfarbe
     * @return vier Stufen
     */
    public static int[] ramp(int base) {
        return new int[] {
            mix(shade(base, DARK_SHADE_FACTOR), NIGHT_TINT, DARK_TINT_SHARE),
            base,
            mix(shade(base, LIGHT_SHADE_FACTOR), WARM_TINT, LIGHT_TINT_SHARE),
            mix(shade(base, GLOSS_SHADE_FACTOR), WHITE, GLOSS_TINT_SHARE)
        };
    }
}
