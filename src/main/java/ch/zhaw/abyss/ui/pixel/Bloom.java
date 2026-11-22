package ch.zhaw.abyss.ui.pixel;

import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MASK;
import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MAX;
import static ch.zhaw.abyss.ui.pixel.Argb.GREEN_SHIFT;
import static ch.zhaw.abyss.ui.pixel.Argb.OPAQUE_ALPHA;
import static ch.zhaw.abyss.ui.pixel.Argb.RED_SHIFT;

/**
 * Addiert einen weichen Schein um helle Leuchtpixel; hält dafür den verkleinerten Bloom-Puffer.
 *
 * <p>Muster: Pure Fabrication (aus {@link PostProcess} gelöst).
 */
final class Bloom {
    /** Verkleinerungsfaktor des Bloom-Puffers je Achse. */
    private static final int DOWNSAMPLE_FACTOR = 4;

    /** {@link #DOWNSAMPLE_FACTOR} als Gleitkommazahl für die bilineare Rückvergrösserung. */
    private static final double DOWNSAMPLE_FACTOR_D = DOWNSAMPLE_FACTOR;

    /** Zahl der Bildpixel, die ein Pixel des Bloom-Puffers mittelt. */
    private static final int PIXELS_PER_BLOOM_PIXEL = 16;

    /** Versatz zur Pixelmitte beim Abtasten des Bloom-Puffers, in Pufferpixeln. */
    private static final double PIXEL_CENTER_OFFSET = .5;

    /** Halbe Breite des Weichzeichners in Pixeln des Bloom-Puffers. */
    private static final int BLUR_RADIUS = 2;

    /** Gewicht des mittleren Pixels im Weichzeichner; die Nachbarn zählen einfach. */
    private static final int BLUR_CENTER_WEIGHT = 2;

    /** Breite und Höhe des Bildes, für das dieses Exemplar gebaut ist, in Pixeln. */
    private final int width, height;

    /** Breite und Höhe des Bloom-Puffers in Pufferpixeln. */
    private final int bloomWidth, bloomHeight;

    /**
     * Bloom-Puffer und Zwischenpuffer des Weichzeichners, je {@code bloomWidth * bloomHeight}
     * RGB-Werte.
     */
    private final int[] bloom, temp;

    /**
     * Legt die Bloom-Puffer für eine Bildgrösse an.
     *
     * @param width Breite des Bildes in Pixeln
     * @param height Höhe des Bildes in Pixeln
     */
    Bloom(int width, int height) {
        this.width = width;
        this.height = height;
        bloomWidth = width / DOWNSAMPLE_FACTOR;
        bloomHeight = height / DOWNSAMPLE_FACTOR;
        bloom = new int[bloomWidth * bloomHeight];
        temp = new int[bloomWidth * bloomHeight];
    }

    /**
     * Addiert den Schein: verkleinern, zweimal waagrecht und senkrecht weichzeichnen, bilinear
     * vergrössern und gesättigt addieren.
     *
     * @param frame Ziel in der Grösse dieses Exemplars
     * @param emissive Leuchtebene in derselben Grösse
     * @param strength Faktor auf den Schein, üblich 0 bis 1
     */
    void apply(Frame frame, Frame emissive, double strength) {
        downsample(emissive);
        blur(bloom, temp, true);
        blur(temp, bloom, false);
        blur(bloom, temp, true);
        blur(temp, bloom, false);
        composite(frame, strength);
    }

    /**
     * Verkleinert die Leuchtebene blockweise gemittelt in den Bloom-Puffer.
     *
     * @param emissive Leuchtebene in der Grösse dieses Exemplars
     */
    private void downsample(Frame emissive) {
        int[] e = emissive.pixels;
        for (int y = 0; y < bloomHeight; y++)
            for (int x = 0; x < bloomWidth; x++) {
                int r = 0, g = 0, b = 0;
                for (int oy = 0; oy < DOWNSAMPLE_FACTOR; oy++)
                    for (int ox = 0; ox < DOWNSAMPLE_FACTOR; ox++) {
                        int c =
                                e[
                                        (y * DOWNSAMPLE_FACTOR + oy) * width
                                                + x * DOWNSAMPLE_FACTOR
                                                + ox];
                        r += (c >> RED_SHIFT) & CHANNEL_MASK;
                        g += (c >> GREEN_SHIFT) & CHANNEL_MASK;
                        b += c & CHANNEL_MASK;
                    }
                bloom[y * bloomWidth + x] =
                        (r / PIXELS_PER_BLOOM_PIXEL) << RED_SHIFT
                                | (g / PIXELS_PER_BLOOM_PIXEL) << GREEN_SHIFT
                                | (b / PIXELS_PER_BLOOM_PIXEL);
            }
    }

    /**
     * Vergrössert den weichgezeichneten Bloom-Puffer bilinear und addiert ihn gesättigt auf das
     * Bild.
     *
     * @param frame Ziel in der Grösse dieses Exemplars
     * @param strength Faktor auf den Schein, üblich 0 bis 1
     */
    private void composite(Frame frame, double strength) {
        int[] px = frame.pixels;
        for (int y = 0; y < height; y++) compositeRow(px, y, strength);
    }

    /**
     * Vergrössert eine Bildzeile des Bloom-Puffers bilinear und addiert sie gesättigt.
     *
     * @param px Pixel des Ziels
     * @param y Bildzeile in Pixeln
     * @param strength Faktor auf den Schein, üblich 0 bis 1
     */
    private void compositeRow(int[] px, int y, double strength) {
        double fy = y / DOWNSAMPLE_FACTOR_D - PIXEL_CENTER_OFFSET;
        int y0 = Math.max(0, Math.min(bloomHeight - 1, (int) Math.floor(fy)));
        int y1 = Math.min(bloomHeight - 1, y0 + 1);
        double ty = Math.max(0, Math.min(1, fy - y0));
        for (int x = 0; x < width; x++) {
            double fx = x / DOWNSAMPLE_FACTOR_D - PIXEL_CENTER_OFFSET;
            int x0 = Math.max(0, Math.min(bloomWidth - 1, (int) Math.floor(fx)));
            int x1 = Math.min(bloomWidth - 1, x0 + 1);
            double tx = Math.max(0, Math.min(1, fx - x0));
            int a = bloom[y0 * bloomWidth + x0], b = bloom[y0 * bloomWidth + x1];
            int c = bloom[y1 * bloomWidth + x0], d = bloom[y1 * bloomWidth + x1];
            double r =
                    lerp2(
                            a >> RED_SHIFT & CHANNEL_MASK,
                            b >> RED_SHIFT & CHANNEL_MASK,
                            c >> RED_SHIFT & CHANNEL_MASK,
                            d >> RED_SHIFT & CHANNEL_MASK,
                            tx,
                            ty);
            double g =
                    lerp2(
                            a >> GREEN_SHIFT & CHANNEL_MASK,
                            b >> GREEN_SHIFT & CHANNEL_MASK,
                            c >> GREEN_SHIFT & CHANNEL_MASK,
                            d >> GREEN_SHIFT & CHANNEL_MASK,
                            tx,
                            ty);
            double bl =
                    lerp2(
                            a & CHANNEL_MASK,
                            b & CHANNEL_MASK,
                            c & CHANNEL_MASK,
                            d & CHANNEL_MASK,
                            tx,
                            ty);
            int i = y * width + x, p = px[i];
            px[i] = addBloom(p, r, g, bl, strength);
        }
    }

    /**
     * Addiert den Schein eines Pixels kanalweise mit Sättigung bei 255.
     *
     * @param p Bildpixel als ARGB
     * @param r interpolierter Rotwert des Scheins
     * @param g interpolierter Grünwert des Scheins
     * @param bl interpolierter Blauwert des Scheins
     * @param strength Faktor auf den Schein
     * @return deckendes Pixel
     */
    private static int addBloom(int p, double r, double g, double bl, double strength) {
        int nr = Math.min(CHANNEL_MAX, (p >> RED_SHIFT & CHANNEL_MASK) + (int) (r * strength));
        int ng = Math.min(CHANNEL_MAX, (p >> GREEN_SHIFT & CHANNEL_MASK) + (int) (g * strength));
        int nb = Math.min(CHANNEL_MAX, (p & CHANNEL_MASK) + (int) (bl * strength));
        return OPAQUE_ALPHA | nr << RED_SHIFT | ng << GREEN_SHIFT | nb;
    }

    /**
     * Interpoliert bilinear zwischen vier Kanalwerten; erst waagrecht oben und unten, dann
     * senkrecht.
     *
     * @param a Wert oben links
     * @param b Wert oben rechts
     * @param c Wert unten links
     * @param d Wert unten rechts
     * @param tx waagrechter Anteil 0 bis 1
     * @param ty senkrechter Anteil 0 bis 1
     * @return interpolierter Kanalwert
     */
    private static double lerp2(int a, int b, int c, int d, double tx, double ty) {
        double top = a + (b - a) * tx, bottom = c + (d - c) * tx;
        return top + (bottom - top) * ty;
    }

    /**
     * Zeichnet den Bloom-Puffer in einer Richtung weich; Pixel ausserhalb des Puffers fallen aus
     * dem Mittel heraus.
     *
     * @param src Quellpuffer
     * @param dst Zielpuffer
     * @param horizontal {@code true} waagrecht, sonst senkrecht
     */
    private void blur(int[] src, int[] dst, boolean horizontal) {
        for (int y = 0; y < bloomHeight; y++)
            for (int x = 0; x < bloomWidth; x++) {
                int r = 0, g = 0, b = 0, n = 0;
                for (int k = -BLUR_RADIUS; k <= BLUR_RADIUS; k++) {
                    int sx = horizontal ? x + k : x, sy = horizontal ? y : y + k;
                    if (sx < 0 || sy < 0 || sx >= bloomWidth || sy >= bloomHeight) continue;
                    int c = src[sy * bloomWidth + sx];
                    int w = k == 0 ? BLUR_CENTER_WEIGHT : 1;
                    r += (c >> RED_SHIFT & CHANNEL_MASK) * w;
                    g += (c >> GREEN_SHIFT & CHANNEL_MASK) * w;
                    b += (c & CHANNEL_MASK) * w;
                    n += w;
                }
                dst[y * bloomWidth + x] = (r / n) << RED_SHIFT | (g / n) << GREEN_SHIFT | (b / n);
            }
    }
}
