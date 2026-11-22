package ch.zhaw.abyss.ui.pixel;

import static ch.zhaw.abyss.ui.pixel.Argb.ALPHA_SHIFT;
import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MAX;
import static ch.zhaw.abyss.ui.pixel.Argb.OPAQUE_ALPHA;

/**
 * Überträgt ganze Bilder und Bildstreifen deckend oder gemischt in ein {@link Frame}, ohne sein
 * Clipping-Rechteck zu beachten.
 *
 * <p>Muster: Pure Fabrication (aus {@link Frame} gelöst).
 */
final class FrameTransfer {
    /** Farbe der Spalten ausserhalb der Quelle in {@link #copyStrip}: deckendes Schwarz. */
    private static final int OUTSIDE_SOURCE_COLOR = 0xFF000000;

    /** Bild, in das dieses Exemplar zeichnet; es gehört zu genau einem Frame. */
    private final Frame frame;

    /**
     * Bindet den Mitarbeiter an sein Bild.
     *
     * @param frame Bild, in das gezeichnet wird
     */
    FrameTransfer(Frame frame) {
        this.frame = frame;
    }

    /**
     * Überträgt ein kleineres Bild pixelgenau vergrössert, etwa die Pixelwelt auf die feinere
     * Oberflächenebene. Überschreibt den Inhalt deckend und beachtet das Clipping nicht.
     *
     * @param source Quellbild
     * @param factor ganzzahlige Vergrösserung ab 1
     */
    void upscale(Frame source, int factor) {
        int w = Math.min(frame.width, source.width * factor),
                h = Math.min(frame.height, source.height * factor);
        for (int y = 0; y < h; y++) {
            int row = (y / factor) * source.width;
            int out = y * frame.width;
            if (y % factor != 0) {
                System.arraycopy(frame.pixels, (y - 1) * frame.width, frame.pixels, out, w);
                continue;
            }
            for (int x = 0; x < w; x++)
                frame.pixels[out + x] = source.pixels[row + x / factor] | OPAQUE_ALPHA;
        }
    }

    /**
     * Kopiert einen Streifen in voller Bildbreite aus einem anderen Puffer, etwa das Raumbild.
     * Halbtransparente Quellpixel werden gemischt, Spalten ausserhalb der Quelle deckend schwarz;
     * das Clipping gilt nicht.
     *
     * @param source Quellpixel zeilenweise als ARGB
     * @param sourceWidth Breite der Quelle in Pixeln
     * @param sourceX Spalte der Quelle, die auf Spalte 0 dieses Bildes fällt
     * @param destY Zielzeile der ersten Quellzeile
     * @param rows Zahl der kopierten Zeilen
     */
    void copyStrip(int[] source, int sourceWidth, int sourceX, int destY, int rows) {
        int sourceHeight = source.length / sourceWidth;
        for (int y = 0; y < rows && y + destY < frame.height && y < sourceHeight; y++) {
            int dy = y + destY;
            if (dy < 0) continue;
            for (int x = 0; x < frame.width; x++) {
                int sx = sourceX + x;
                int c =
                        sx < 0 || sx >= sourceWidth
                                ? OUTSIDE_SOURCE_COLOR
                                : source[y * sourceWidth + sx];
                int a = c >>> ALPHA_SHIFT;
                if (a == CHANNEL_MAX) frame.pixels[dy * frame.width + x] = c;
                else if (a > 0)
                    frame.pixels[dy * frame.width + x] =
                            Argb.blend(frame.pixels[dy * frame.width + x], c, a);
            }
        }
    }
}
