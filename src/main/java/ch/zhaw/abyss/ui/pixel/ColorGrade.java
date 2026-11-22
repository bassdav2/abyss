package ch.zhaw.abyss.ui.pixel;

import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MASK;
import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MAX;
import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MAX_D;
import static ch.zhaw.abyss.ui.pixel.Argb.GREEN_SHIFT;
import static ch.zhaw.abyss.ui.pixel.Argb.OPAQUE_ALPHA;
import static ch.zhaw.abyss.ui.pixel.Argb.RED_SHIFT;

/**
 * Färbt ein Pixelbild nach einer Farbstimmung um und hält die zuletzt gebauten Farbtabellen.
 *
 * <p>Muster: Pure Fabrication (aus {@link PostProcess} gelöst).
 */
final class ColorGrade {
    /** Zahl der Einträge einer Farbtabelle, einer je Kanalwert. */
    private static final int LUT_SIZE = 256;

    /** Multiplikator der Schattenfarbe im Schlüssel der Farbstimmung. */
    private static final int GRADE_KEY_SHADOW_FACTOR = 31;

    /** Multiplikator der Lichterfarbe im Schlüssel der Farbstimmung. */
    private static final int GRADE_KEY_HIGHLIGHT_FACTOR = 17;

    /** Auflösung der Stärke im Schlüssel der Farbstimmung (Tausendstel). */
    private static final int GRADE_KEY_AMOUNT_SCALE = 1000;

    /**
     * Helligkeit, an der die S-Kurve des Kontrasts von quadratisch steigend zu fallend wechselt.
     */
    private static final double CONTRAST_CURVE_MIDPOINT = .5;

    /** Anteil der S-Kurve an der Helligkeit; erhöht den Kontrast leicht. */
    private static final double CONTRAST_SHARE = .35;

    /** Stärke, mit der die Schattenfarbe dunkle Töne einfärbt. */
    private static final double SHADOW_TINT_SHARE = .35;

    /** Stärke, mit der die Lichterfarbe helle Töne einfärbt. */
    private static final double HIGHLIGHT_TINT_SHARE = .25;

    /** Kanalanteil der Lichterfarbe, der nichts verschiebt; darunter dunkelt sie ab. */
    private static final double HIGHLIGHT_NEUTRAL_SHARE = .5;

    /** Breite des Bildes, für das dieses Exemplar gebaut ist, in Pixeln. */
    private final int width;

    /** Farbtabellen der Farbstimmung je Kanal: Eingangswert 0 bis 255 zu Ausgangswert. */
    private final int[] lutR = new int[LUT_SIZE],
            lutG = new int[LUT_SIZE],
            lutB = new int[LUT_SIZE];

    /**
     * Schlüssel der zuletzt gebauten Farbtabellen; {@link Integer#MIN_VALUE} heisst «noch keine».
     * Zwei Farbstimmungen mit gleichem Schlüssel teilen die Tabellen.
     */
    private int gradeKey = Integer.MIN_VALUE;

    /**
     * Legt die Farbstimmung für eine Bildbreite an; die Tabellen entstehen beim ersten Aufruf.
     *
     * @param width Breite des Bildes in Pixeln
     */
    ColorGrade(int width) {
        this.width = width;
    }

    /**
     * Wendet die Farbstimmung an; baut die Farbtabellen nur neu, wenn sich der Schlüssel aus Farben
     * und Stärke ändert.
     *
     * @param frame Ziel in der Bildbreite dieses Exemplars
     * @param shadow Farbe der Schatten als RGB
     * @param highlight Farbe der Lichter als RGB
     * @param amount Stärke 0 bis 1
     * @param top erste betroffene Zeile; alle Aufrufer im Spiel übergeben 0
     */
    void apply(Frame frame, int shadow, int highlight, double amount, int top) {
        int key =
                shadow * GRADE_KEY_SHADOW_FACTOR
                        + highlight * GRADE_KEY_HIGHLIGHT_FACTOR
                        + (int) (amount * GRADE_KEY_AMOUNT_SCALE);
        if (key != gradeKey) {
            gradeKey = key;
            buildLut(
                    lutR,
                    shadow >> RED_SHIFT & CHANNEL_MASK,
                    highlight >> RED_SHIFT & CHANNEL_MASK,
                    amount);
            buildLut(
                    lutG,
                    shadow >> GREEN_SHIFT & CHANNEL_MASK,
                    highlight >> GREEN_SHIFT & CHANNEL_MASK,
                    amount);
            buildLut(lutB, shadow & CHANNEL_MASK, highlight & CHANNEL_MASK, amount);
        }
        int[] px = frame.pixels;
        for (int i = Math.max(0, top) * width; i < px.length; i++) {
            int c = px[i];
            px[i] =
                    OPAQUE_ALPHA
                            | lutR[c >> RED_SHIFT & CHANNEL_MASK] << RED_SHIFT
                            | lutG[c >> GREEN_SHIFT & CHANNEL_MASK] << GREEN_SHIFT
                            | lutB[c & CHANNEL_MASK];
        }
    }

    /**
     * Füllt die Farbtabelle eines Kanals: Kontrastkurve plus Tönung durch Schatten- und
     * Lichterfarbe, gerundet und auf 0 bis 255 begrenzt.
     *
     * @param lut Ziel mit {@value #LUT_SIZE} Einträgen
     * @param shadow Kanalwert der Schattenfarbe 0 bis 255
     * @param highlight Kanalwert der Lichterfarbe 0 bis 255
     * @param amount Stärke der Tönung 0 bis 1
     */
    private static void buildLut(int[] lut, int shadow, int highlight, double amount) {
        for (int v = 0; v < LUT_SIZE; v++) {
            double t = v / CHANNEL_MAX_D;
            double curve = t < CONTRAST_CURVE_MIDPOINT ? 2 * t * t : 1 - 2 * (1 - t) * (1 - t);
            double contrast = t + (curve - t) * CONTRAST_SHARE;
            double tinted =
                    contrast
                            + ((shadow / CHANNEL_MAX_D) * (1 - t) * SHADOW_TINT_SHARE
                                            + (highlight / CHANNEL_MAX_D - HIGHLIGHT_NEUTRAL_SHARE)
                                                    * t
                                                    * HIGHLIGHT_TINT_SHARE)
                                    * amount;
            lut[v] = (int) Math.max(0, Math.min(CHANNEL_MAX, Math.round(tinted * CHANNEL_MAX)));
        }
    }
}
