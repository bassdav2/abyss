package ch.zhaw.abyss.ui.pixel;

import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MASK;
import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MAX;
import static ch.zhaw.abyss.ui.pixel.Argb.GREEN_SHIFT;
import static ch.zhaw.abyss.ui.pixel.Argb.OPAQUE_ALPHA;
import static ch.zhaw.abyss.ui.pixel.Argb.RED_SHIFT;

/**
 * Bearbeitet ein fertiges Pixelbild nach: Bloom aus der Leuchtebene, Farbstimmung, Vignette,
 * chromatische Aberration, Bildblitz und Wellenverzerrung. Reine Pixelarithmetik ohne JavaFX.
 *
 * <p>Nicht zuständig für Reihenfolge und Parameter der Schritte; die wählt der Aufrufer je Bild.
 * Ein Exemplar gehört zu einer Bildgrösse und hält Arbeitspuffer, die vorberechnete Vignettenmaske
 * und den Zwischenspeicher der Farbstimmung.
 */
public final class PostProcess {
    /** Gewicht der waagrechten Achse im Abstandsmass der Vignette (Bild ist breiter als hoch). */
    private static final double VIGNETTE_HORIZONTAL_WEIGHT = .8;

    /** Normierter Abstand zur Bildmitte, ab dem die Vignette einsetzt. */
    private static final double VIGNETTE_INNER_RADIUS = .55;

    /** Normierte Strecke, über die die Vignette von 0 auf volle Stärke ansteigt. */
    private static final double VIGNETTE_FALLOFF = .75;

    /** Maske des Grünkanals in einer gepackten Farbe. */
    private static final int GREEN_CHANNEL_BITS = 0xFF00;

    /** Kleinste Wellenamplitude in Pixeln, die {@link #ripple} noch zeichnet. */
    private static final double MIN_RIPPLE_AMPLITUDE_PX = .5;

    /** Phasenzuwachs der Welle je Bildzeile in Radiant. */
    private static final double RIPPLE_RADIANS_PER_ROW = .18;

    /** Phasenzuwachs der Welle je Sekunde in Radiant. */
    private static final int RIPPLE_RADIANS_PER_SECOND = 9;

    /** Breite und Höhe des Bildes, für das dieses Exemplar gebaut ist, in Pixeln. */
    private final int width, height;

    /** Bloom aus der Leuchtebene mit eigenen Puffern für diese Bildgrösse. */
    private final Bloom bloom;

    /** Farbstimmung mit dem Zwischenspeicher ihrer Farbtabellen. */
    private final ColorGrade grade;

    /** Vignettenstärke je Bildpixel, 0 (unberührt) bis 1 (voll abgedunkelt). */
    private final float[] vignette;

    /**
     * Legt die Arbeitspuffer an und berechnet die Vignettenmaske für eine Bildgrösse.
     *
     * @param width Breite des Bildes in Pixeln
     * @param height Höhe des Bildes in Pixeln
     */
    public PostProcess(int width, int height) {
        this.width = width;
        this.height = height;
        bloom = new Bloom(width, height);
        grade = new ColorGrade(width);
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
     * Addiert einen weichen Schein um helle Leuchtpixel: verkleinern, zweimal waagrecht und
     * senkrecht weichzeichnen, bilinear vergrössern und gesättigt addieren.
     *
     * <p>Leitet weiter an {@code Bloom.apply}.
     *
     * @param frame Ziel in der Grösse dieses Exemplars
     * @param emissive Leuchtebene in derselben Grösse
     * @param strength Faktor auf den Schein, üblich 0 bis 1
     */
    public void bloom(Frame frame, Frame emissive, double strength) {
        bloom.apply(frame, emissive, strength);
    }

    /**
     * Wendet eine Farbstimmung an: Schatten werden in Richtung {@code shadow}, Lichter in Richtung
     * {@code highlight} verschoben, dazu leicht erhöhter Kontrast. Die Farbtabellen werden nur neu
     * gebaut, wenn sich der Schlüssel aus Farben und Stärke ändert.
     *
     * <p>Leitet weiter an {@code ColorGrade.apply}.
     *
     * @param frame Ziel in der Grösse dieses Exemplars
     * @param shadow Farbe der Schatten als RGB
     * @param highlight Farbe der Lichter als RGB
     * @param amount Stärke 0 bis 1
     * @param top erste betroffene Zeile; alle Aufrufer im Spiel übergeben 0
     */
    public void grade(Frame frame, int shadow, int highlight, double amount, int top) {
        grade.apply(frame, shadow, highlight, amount, top);
    }

    /**
     * Dunkelt die Bildränder ab oder färbt sie ein, etwa Rot bei niedrigem Leben.
     *
     * @param frame Ziel in der Grösse dieses Exemplars
     * @param strength Faktor auf die Vignettenmaske, üblich 0 bis 1
     * @param rgb Farbe am Rand
     */
    public void vignette(Frame frame, double strength, int rgb) {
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

    /**
     * Verschiebt Rot- und Blaukanal waagrecht gegeneinander; am Bildrand wird das Randpixel
     * wiederholt.
     *
     * @param frame Ziel in der Grösse dieses Exemplars
     * @param offset Verschiebung je Kanal in Pixeln; bis 0 ohne Wirkung
     */
    public void aberration(Frame frame, int offset) {
        if (offset <= 0) return;
        int[] px = frame.pixels;
        int[] row = new int[width];
        for (int y = 0; y < height; y++) {
            System.arraycopy(px, y * width, row, 0, width);
            for (int x = 0; x < width; x++) {
                int r = row[Math.min(width - 1, x + offset)] >> RED_SHIFT & CHANNEL_MASK;
                int b = row[Math.max(0, x - offset)] & CHANNEL_MASK;
                int c = row[x];
                px[y * width + x] = OPAQUE_ALPHA | r << RED_SHIFT | (c & GREEN_CHANNEL_BITS) | b;
            }
        }
    }

    /**
     * Mischt das ganze Bild mit einer Farbe. Läuft über alle Pixel des Ziels und taugt deshalb auch
     * für Bilder anderer Grösse, etwa die Oberflächenebene.
     *
     * @param frame Ziel beliebiger Grösse
     * @param rgb Mischfarbe, Alpha wird ignoriert
     * @param amount Anteil der Mischfarbe, über 1 wie 1; bis 0 ohne Wirkung
     */
    public void flash(Frame frame, int rgb, double amount) {
        if (amount <= 0) return;
        int a = (int) Math.round(Math.min(1, amount) * CHANNEL_MAX);
        int[] px = frame.pixels;
        for (int i = 0; i < px.length; i++) px[i] = Argb.blend(px[i], rgb, a);
    }

    /**
     * Verschiebt die Bildzeilen sinusförmig waagrecht, etwa bei Druckwellen oder Wassereinbruch.
     *
     * <p>Im Spiel ohne Aufrufer; bleibt wegen der öffentlichen Signatur und weil das
     * Golden-Master-Netz sie prüft.
     *
     * @param frame Ziel in der Grösse dieses Exemplars
     * @param time Zeit in Sekunden
     * @param amplitude grösste Verschiebung in Pixeln; unter einem halben Pixel ohne Wirkung
     */
    public void ripple(Frame frame, double time, double amplitude) {
        if (amplitude < MIN_RIPPLE_AMPLITUDE_PX) return;
        int[] px = frame.pixels;
        int[] row = new int[width];
        for (int y = 0; y < height; y++) {
            int shift =
                    (int)
                            Math.round(
                                    Math.sin(
                                                    y * RIPPLE_RADIANS_PER_ROW
                                                            + time * RIPPLE_RADIANS_PER_SECOND)
                                            * amplitude);
            if (shift == 0) continue;
            System.arraycopy(px, y * width, row, 0, width);
            for (int x = 0; x < width; x++)
                px[y * width + x] = row[Math.max(0, Math.min(width - 1, x - shift))];
        }
    }
}
