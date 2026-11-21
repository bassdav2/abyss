package ch.zhaw.abyss.ui.pixel;

import static ch.zhaw.abyss.ui.pixel.Frame.CHANNEL_MASK;
import static ch.zhaw.abyss.ui.pixel.Frame.CHANNEL_MAX;
import static ch.zhaw.abyss.ui.pixel.Frame.CHANNEL_MAX_D;
import static ch.zhaw.abyss.ui.pixel.Frame.GREEN_SHIFT;
import static ch.zhaw.abyss.ui.pixel.Frame.OPAQUE_ALPHA;
import static ch.zhaw.abyss.ui.pixel.Frame.RED_SHIFT;

import java.util.Arrays;

/**
 * Sammelt farbiges Licht in verkleinerter Auflösung und multipliziert es gestuft auf ein Pixelbild.
 * Grundlicht, Punkt- und Kegellichter und Lichtschächte addieren Farbe; beim Anwenden wird das
 * Licht in Stufen quantisiert und mit einer Bayer-Matrix gerastert. Das ergibt die typischen
 * gestuften Lichtkegel von Pixelspielen statt weicher Verläufe.
 *
 * <p>Die Kanäle summieren in {@code float}; die Summe hängt von der Reihenfolge der Lichtquellen ab
 * und entscheidet über die Stufe. {@link #ambient} setzt alles zurück und beginnt jedes Bild.
 */
public final class LightMap {
    /** Geordnete 4 × 4-Bayer-Matrix zeilenweise, Schwellenstufen 0 bis 15. */
    private static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    /** Zahl der Helligkeitsstufen je Lichtfaktor 1 beim Quantisieren. */
    private static final double STEPS = 9;

    /** Kantenlänge der Bayer-Matrix in Pixeln. */
    private static final int BAYER_SIZE = 4;

    /** Maske, die eine Koordinate auf eine Zeile oder Spalte der Bayer-Matrix abbildet. */
    private static final int BAYER_INDEX_MASK = 3;

    /** Zahl der Stufen der Bayer-Matrix als Gleitkommazahl; normiert die Schwelle auf 0 bis 1. */
    private static final double BAYER_LEVELS_D = 16.0;

    /** Versatz, der die Schwelle in die Mitte ihrer Bayer-Stufe legt. */
    private static final double BAYER_LEVEL_CENTER = .5;

    /** Versatz von der Ecke zur Mitte einer Zelle der Lichtkarte. */
    private static final double CELL_CENTER_OFFSET = .5;

    /** Radius in Frame-Pixeln, bis zu dem ein Punktlicht nichts beiträgt. */
    private static final int MIN_POINT_RADIUS_PX = 1;

    /** Quadrat des Mindestabstands in Zellen zum Kegelursprung; näher fehlt eine Richtung. */
    private static final double MIN_CONE_DISTANCE_SQUARED = .01;

    /** Verstärkung des Übergangs am Kegelrand; je grösser, desto härter die Kante. */
    private static final double CONE_EDGE_GAIN = 2.5;

    /** Höchster Lichtfaktor vor dem Quantisieren; Werte über 1 hellen das Albedo auf. */
    private static final double MAX_LIGHT_FACTOR = 1.6;

    /** Breite und Höhe der Lichtkarte in Zellen. */
    private final int width, height;

    /** Kantenlänge einer Zelle in Frame-Pixeln. */
    private final int scale;

    /** Lichtfaktor je Zelle und Kanal, zeilenweise; 1 lässt das Albedo unverändert. */
    private final float[] red, green, blue;

    /**
     * Legt eine dunkle Lichtkarte an, die das Ziel-Frame mit Zellen der Kantenlänge {@code scale}
     * abdeckt (aufgerundet).
     *
     * @param frameWidth Breite des Ziel-Frames in Pixeln
     * @param frameHeight Höhe des Ziel-Frames in Pixeln
     * @param scale Kantenlänge einer Zelle in Frame-Pixeln, im Spiel 2
     */
    public LightMap(int frameWidth, int frameHeight, int scale) {
        this.scale = scale;
        width = (frameWidth + scale - 1) / scale;
        height = (frameHeight + scale - 1) / scale;
        red = new float[width * height];
        green = new float[width * height];
        blue = new float[width * height];
    }

    /**
     * Setzt das Grundlicht in allen Zellen und verwirft damit alles bisher gesammelte Licht.
     *
     * @param rgb Lichtfarbe
     * @param intensity Helligkeit, üblich 0 bis 1
     */
    public void ambient(int rgb, double intensity) {
        Arrays.fill(red, (float) (((rgb >> RED_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity));
        Arrays.fill(
                green, (float) (((rgb >> GREEN_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity));
        Arrays.fill(blue, (float) ((rgb & CHANNEL_MASK) / CHANNEL_MAX_D * intensity));
    }

    /**
     * Fügt ein weiches Punktlicht hinzu; die Helligkeit fällt quadratisch zum Rand ab. Radien bis
     * ein Pixel und Intensitäten bis 0 tragen nichts bei.
     *
     * @param x Mittelpunkt, Spalte in Frame-Pixeln
     * @param y Mittelpunkt, Zeile in Frame-Pixeln
     * @param radius Radius in Frame-Pixeln
     * @param rgb Lichtfarbe
     * @param intensity Helligkeit in der Mitte, üblich 0 bis 1
     */
    public void point(double x, double y, double radius, int rgb, double intensity) {
        if (radius <= MIN_POINT_RADIUS_PX || intensity <= 0) return;
        double cx = x / scale, cy = y / scale, r = radius / scale, r2 = r * r;
        float cr = (float) (((rgb >> RED_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        float cg = (float) (((rgb >> GREEN_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        float cb = (float) ((rgb & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        int x0 = Math.max(0, (int) (cx - r)), x1 = Math.min(width - 1, (int) (cx + r));
        int y0 = Math.max(0, (int) (cy - r)), y1 = Math.min(height - 1, (int) (cy + r));
        for (int yy = y0; yy <= y1; yy++) {
            double dy = yy + CELL_CENTER_OFFSET - cy;
            for (int xx = x0; xx <= x1; xx++) {
                double dx = xx + CELL_CENTER_OFFSET - cx, d = dx * dx + dy * dy;
                if (d >= r2) continue;
                float f = (float) (1 - d / r2);
                f *= f;
                int i = yy * width + xx;
                red[i] += cr * f;
                green[i] += cg * f;
                blue[i] += cb * f;
            }
        }
    }

    /**
     * Fügt einen Lichtkegel hinzu, etwa die Stirnlampe. Die Helligkeit fällt mit dem Abstand
     * quadratisch und zum Kegelrand hin weich ab.
     *
     * @param x Ursprung, Spalte in Frame-Pixeln
     * @param y Ursprung, Zeile in Frame-Pixeln
     * @param angle Richtung der Kegelachse in Radiant
     * @param spread halber Öffnungswinkel in Radiant
     * @param length Reichweite in Frame-Pixeln
     * @param rgb Lichtfarbe
     * @param intensity Helligkeit auf der Achse, üblich 0 bis 1
     */
    public void cone(
            double x,
            double y,
            double angle,
            double spread,
            double length,
            int rgb,
            double intensity) {
        double cx = x / scale, cy = y / scale, r = length / scale, r2 = r * r;
        float cr = (float) (((rgb >> RED_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        float cg = (float) (((rgb >> GREEN_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        float cb = (float) ((rgb & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        int x0 = Math.max(0, (int) (cx - r)), x1 = Math.min(width - 1, (int) (cx + r));
        int y0 = Math.max(0, (int) (cy - r)), y1 = Math.min(height - 1, (int) (cy + r));
        double cos = Math.cos(angle), sin = Math.sin(angle);
        for (int yy = y0; yy <= y1; yy++)
            for (int xx = x0; xx <= x1; xx++) {
                double dx = xx + CELL_CENTER_OFFSET - cx,
                        dy = yy + CELL_CENTER_OFFSET - cy,
                        d = dx * dx + dy * dy;
                if (d >= r2 || d < MIN_CONE_DISTANCE_SQUARED) continue;
                double along = (dx * cos + dy * sin) / Math.sqrt(d);
                double edge = Math.cos(spread);
                if (along <= edge) continue;
                float f =
                        (float)
                                ((1 - d / r2)
                                        * Math.min(
                                                1, (along - edge) / (1 - edge) * CONE_EDGE_GAIN));
                int i = yy * width + xx;
                red[i] += cr * f;
                green[i] += cg * f;
                blue[i] += cb * f;
            }
    }

    /**
     * Fügt einen senkrechten Lichtschacht hinzu, etwa Licht durch ein Bullauge. Er wird nach unten
     * linear schwächer; die äusserste Zellspalte jeder Seite bekommt die halbe Helligkeit.
     *
     * @param x linke Kante in Frame-Pixeln
     * @param y obere Kante in Frame-Pixeln
     * @param w Breite in Frame-Pixeln
     * @param h Höhe in Frame-Pixeln
     * @param rgb Lichtfarbe
     * @param intensity Helligkeit oben, üblich 0 bis 1; nach unten schwächer
     */
    public void shaft(double x, double y, double w, double h, int rgb, double intensity) {
        float cr = (float) (((rgb >> RED_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        float cg = (float) (((rgb >> GREEN_SHIFT) & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        float cb = (float) ((rgb & CHANNEL_MASK) / CHANNEL_MAX_D * intensity);
        int x0 = Math.max(0, (int) (x / scale)), x1 = Math.min(width, (int) ((x + w) / scale));
        int y0 = Math.max(0, (int) (y / scale)), y1 = Math.min(height, (int) ((y + h) / scale));
        for (int yy = y0; yy < y1; yy++) {
            float f = 1 - (float) (yy - y0) / Math.max(1, y1 - y0);
            for (int xx = x0; xx < x1; xx++) {
                float edge = Math.min(1, Math.min(xx - x0 + 1, x1 - xx) / 2f);
                int i = yy * width + xx;
                red[i] += cr * f * edge;
                green[i] += cg * f * edge;
                blue[i] += cb * f * edge;
            }
        }
    }

    /**
     * Multipliziert das Albedo mit dem gestuften, gerasterten Licht und addiert die Leuchtebene;
     * jeder Kanal sättigt bei 255.
     *
     * @param albedo Farbbild, wird überschrieben
     * @param emissive Leuchtebene in derselben Grösse oder {@code null}
     * @param top erste Zeile, die beleuchtet wird; darüber bleibt das Bild unverändert. Alle
     *     Aufrufer im Spiel übergeben 0
     */
    public void apply(Frame albedo, Frame emissive, int top) {
        int fw = albedo.width, fh = albedo.height;
        int[] px = albedo.pixels;
        int[] glow = emissive == null ? null : emissive.pixels;
        for (int y = Math.max(0, top); y < fh; y++) {
            int ly = Math.min(height - 1, y / scale);
            for (int x = 0; x < fw; x++) {
                int li = ly * width + Math.min(width - 1, x / scale);
                double threshold =
                        (BAYER[(y & BAYER_INDEX_MASK) * BAYER_SIZE + (x & BAYER_INDEX_MASK)]
                                        + BAYER_LEVEL_CENTER)
                                / BAYER_LEVELS_D;
                double lr = quantize(red[li], threshold);
                double lg = quantize(green[li], threshold);
                double lb = quantize(blue[li], threshold);
                int i = y * fw + x, c = px[i];
                int r = (int) (((c >> RED_SHIFT) & CHANNEL_MASK) * lr);
                int g = (int) (((c >> GREEN_SHIFT) & CHANNEL_MASK) * lg);
                int b = (int) ((c & CHANNEL_MASK) * lb);
                if (glow != null) {
                    int e = glow[i];
                    r += (e >> RED_SHIFT) & CHANNEL_MASK;
                    g += (e >> GREEN_SHIFT) & CHANNEL_MASK;
                    b += e & CHANNEL_MASK;
                }
                px[i] =
                        OPAQUE_ALPHA
                                | Math.min(CHANNEL_MAX, r) << RED_SHIFT
                                | Math.min(CHANNEL_MAX, g) << GREEN_SHIFT
                                | Math.min(CHANNEL_MAX, b);
            }
        }
    }

    /**
     * Rundet einen Lichtfaktor auf seine Stufe; die Bayer-Schwelle entscheidet, ob er auf- oder
     * abgerundet wird.
     *
     * @param value Lichtfaktor einer Zelle, über {@value #MAX_LIGHT_FACTOR} wie dieser Wert
     * @param threshold Schwelle der Bayer-Matrix für dieses Pixel, 0 bis 1
     * @return gestufter Lichtfaktor
     */
    private static double quantize(float value, double threshold) {
        double v = Math.min(MAX_LIGHT_FACTOR, value) * STEPS;
        return Math.floor(v + threshold) / STEPS;
    }
}
