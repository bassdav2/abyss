package ch.zhaw.abyss.ui.pixel;

/**
 * Rechnet mit gepackten ARGB-Farben: Kanalmasken, Mischen, gesättigtes Addieren und Alpha setzen.
 */
public final class Argb {
    /** Bitversatz des Alphakanals in einer gepackten ARGB-Farbe. */
    static final int ALPHA_SHIFT = 24;

    /** Bitversatz des Rotkanals in einer gepackten ARGB-Farbe. */
    static final int RED_SHIFT = 16;

    /** Bitversatz des Grünkanals in einer gepackten ARGB-Farbe. */
    static final int GREEN_SHIFT = 8;

    /** Maske für einen Farbkanal, nachdem er an die niedrigsten Bits geschoben wurde. */
    static final int CHANNEL_MASK = 0xFF;

    /** Höchstwert eines Farbkanals; als Alpha bedeutet er voll deckend. */
    static final int CHANNEL_MAX = 255;

    /** {@link #CHANNEL_MAX} als Gleitkommazahl für Teilungen in {@code double}. */
    static final double CHANNEL_MAX_D = CHANNEL_MAX;

    /** Alphabits einer voll deckenden Farbe; mit {@code |} gesetzt wird jede Farbe deckend. */
    static final int OPAQUE_ALPHA = 0xFF000000;

    /** Maske der drei Farbkanäle ohne Alpha. */
    static final int RGB_MASK = 0xFFFFFF;

    private Argb() {}

    /**
     * Mischt eine Vordergrundfarbe über eine Hintergrundfarbe; jeder Kanal wird ganzzahlig durch
     * 255 geteilt und damit abgerundet.
     *
     * @param dst Hintergrund als ARGB
     * @param src Vordergrund als ARGB, sein Alpha wird ignoriert
     * @param a Deckkraft des Vordergrunds 0 bis 255
     * @return deckende Mischfarbe
     */
    public static int blend(int dst, int src, int a) {
        int ia = CHANNEL_MAX - a;
        int r =
                (((src >> RED_SHIFT) & CHANNEL_MASK) * a + ((dst >> RED_SHIFT) & CHANNEL_MASK) * ia)
                        / CHANNEL_MAX;
        int g =
                (((src >> GREEN_SHIFT) & CHANNEL_MASK) * a
                                + ((dst >> GREEN_SHIFT) & CHANNEL_MASK) * ia)
                        / CHANNEL_MAX;
        int b = ((src & CHANNEL_MASK) * a + (dst & CHANNEL_MASK) * ia) / CHANNEL_MAX;
        return OPAQUE_ALPHA | r << RED_SHIFT | g << GREEN_SHIFT | b;
    }

    /**
     * Addiert eine Farbe kanalweise mit Sättigung bei 255; der Beitrag je Kanal wird abgeschnitten.
     *
     * @param dst Ausgangsfarbe als ARGB
     * @param rgb addierte Farbe, Alpha wird ignoriert
     * @param intensity Faktor auf die addierte Farbe
     * @return deckende Summe
     */
    public static int addColor(int dst, int rgb, double intensity) {
        int r =
                Math.min(
                        CHANNEL_MAX,
                        ((dst >> RED_SHIFT) & CHANNEL_MASK)
                                + (int) (((rgb >> RED_SHIFT) & CHANNEL_MASK) * intensity));
        int g =
                Math.min(
                        CHANNEL_MAX,
                        ((dst >> GREEN_SHIFT) & CHANNEL_MASK)
                                + (int) (((rgb >> GREEN_SHIFT) & CHANNEL_MASK) * intensity));
        int b =
                Math.min(
                        CHANNEL_MAX,
                        (dst & CHANNEL_MASK) + (int) ((rgb & CHANNEL_MASK) * intensity));
        return OPAQUE_ALPHA | r << RED_SHIFT | g << GREEN_SHIFT | b;
    }

    /**
     * Interpoliert linear zwischen zwei Farben.
     *
     * @param a erste Farbe als ARGB
     * @param b zweite Farbe als ARGB
     * @param t Anteil der zweiten Farbe, wird auf 0 bis 1 begrenzt
     * @return Mischfarbe mit voller Deckkraft
     */
    public static int mix(int a, int b, double t) {
        return blend(a, b, (int) Math.round(Math.max(0, Math.min(1, t)) * CHANNEL_MAX));
    }

    /**
     * Ersetzt das Alpha einer Farbe.
     *
     * @param argb Farbe, ihr bisheriges Alpha wird verworfen
     * @param alpha neue Deckkraft, wird auf 0 bis 1 begrenzt und auf 0 bis 255 gerundet
     * @return Farbe mit gesetztem Alpha
     */
    public static int alpha(int argb, double alpha) {
        return ((int) Math.round(Math.max(0, Math.min(1, alpha)) * CHANNEL_MAX) << ALPHA_SHIFT)
                | (argb & RGB_MASK);
    }
}
