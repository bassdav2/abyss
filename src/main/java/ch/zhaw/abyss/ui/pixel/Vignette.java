package ch.zhaw.abyss.ui.pixel;

import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MASK;
import static ch.zhaw.abyss.ui.pixel.Argb.GREEN_SHIFT;
import static ch.zhaw.abyss.ui.pixel.Argb.OPAQUE_ALPHA;
import static ch.zhaw.abyss.ui.pixel.Argb.RED_SHIFT;

/**
 * Dunkelt die Bildränder ab oder färbt sie ein und hält dafür die vorberechnete Maske.
 *
 * <p>Muster: Pure Fabrication (aus {@link PostProcess} gelöst).
 */
final class Vignette {
    /** Gewicht der waagrechten Achse im Abstandsmass der Vignette (Bild ist breiter als hoch). */
    private static final double VIGNETTE_HORIZONTAL_WEIGHT = .8;

    /** Normierter Abstand zur Bildmitte, ab dem die Vignette einsetzt. */
    private static final double VIGNETTE_INNER_RADIUS = .55;

    /** Normierte Strecke, über die die Vignette von 0 auf volle Stärke ansteigt. */
    private static final double VIGNETTE_FALLOFF = .75;

    /** Vignettenstärke je Bildpixel, 0 (unberührt) bis 1 (voll abgedunkelt). */
    private final float[] vignette;

    /**
     * Berechnet die Vignettenmaske für eine Bildgrösse.
     *
     * @param width Breite des Bildes in Pixeln
     * @param height Höhe des Bildes in Pixeln
     */
    Vignette(int width, int height) {
        vignette = new float[width * height];
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                double dx = (x - width / 2.0) / (width / 2.0),
                        dy = (y - height / 2.0) / (height / 2.0);
                double d = Math.sqrt(dx * dx * VIGNETTE_HORIZONTAL_WEIGHT + dy * dy);
                vignette[y * width + x] =
                        (float)
                                Math.max(
                                        0,
                                        Math.min(
                                                1, (d - VIGNETTE_INNER_RADIUS) / VIGNETTE_FALLOFF));
            }
    }

    /**
     * Dunkelt die Bildränder ab oder färbt sie ein, etwa Rot bei niedrigem Leben.
     *
     * @param frame Ziel in der Bildgrösse dieses Exemplars
     * @param strength Faktor auf die Vignettenmaske, üblich 0 bis 1
     * @param rgb Farbe am Rand
     */
    void apply(Frame frame, double strength, int rgb) {
        int[] px = frame.pixels;
        int vr = rgb >> RED_SHIFT & CHANNEL_MASK,
                vg = rgb >> GREEN_SHIFT & CHANNEL_MASK,
                vb = rgb & CHANNEL_MASK;
        for (int i = 0; i < px.length; i++) {
            double v = vignette[i] * strength;
            if (v <= 0) continue;
            int c = px[i];
            int r = (int) ((c >> RED_SHIFT & CHANNEL_MASK) * (1 - v) + vr * v);
            int g = (int) ((c >> GREEN_SHIFT & CHANNEL_MASK) * (1 - v) + vg * v);
            int b = (int) ((c & CHANNEL_MASK) * (1 - v) + vb * v);
            px[i] = OPAQUE_ALPHA | r << RED_SHIFT | g << GREEN_SHIFT | b;
        }
    }
}
