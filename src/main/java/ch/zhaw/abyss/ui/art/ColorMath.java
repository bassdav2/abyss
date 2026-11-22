package ch.zhaw.abyss.ui.art;

/**
 * Farbrechnung der Palette: schillernde HSV-Farben, Aufhellen und Abdunkeln, Mischen und
 * vierstufige Farbrampen.
 *
 * <p>Muster: Pure Fabrication (trennt die Farbrechnung von der Farbtafel {@link Pal}).
 */
final class ColorMath {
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

    private ColorMath() {}

    /**
     * Schillernde Regenbogenfarbe für Prismageschosse und die Prismenkaiserin.
     *
     * @param hue Farbton, wird auf 0 bis 1 gefaltet
     * @param saturation Sättigung 0 bis 1
     * @return helle, gesättigte Farbe
     */
    static int prism(double hue, double saturation) {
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

    /**
     * Packt drei Kanäle zu einer deckenden ARGB-Farbe; jeder Kanal wird gerundet.
     *
     * @param r Rotanteil 0 bis 1
     * @param g Grünanteil 0 bis 1
     * @param b Blauanteil 0 bis 1
     * @return deckende Farbe
     */
    private static int pack(double r, double g, double b) {
        return OPAQUE
                | (int) Math.round(r * CHANNEL_MAX) << RED_SHIFT
                | (int) Math.round(g * CHANNEL_MAX) << GREEN_SHIFT
                | (int) Math.round(b * CHANNEL_MAX);
    }

    /**
     * Hellt eine Farbe auf oder dunkelt sie ab.
     *
     * @param argb Farbe
     * @param factor Faktor; über 1 heller, unter 1 dunkler
     * @return neue Farbe mit gleichem Alpha
     */
    static int shade(int argb, double factor) {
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
    static int mix(int a, int b, double t) {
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
    static int[] ramp(int base) {
        return new int[] {
            mix(shade(base, DARK_SHADE_FACTOR), NIGHT_TINT, DARK_TINT_SHARE),
            base,
            mix(shade(base, LIGHT_SHADE_FACTOR), WARM_TINT, LIGHT_TINT_SHARE),
            mix(shade(base, GLOSS_SHADE_FACTOR), Pal.WHITE, GLOSS_TINT_SHARE)
        };
    }
}
