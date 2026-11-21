package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die ortsfesten Schichten der Tiefsee: Lichtschächte von oben und Tang am Grund.
 *
 * <p>Muster: Pure Fabrication (aus {@link Ocean} gelöst).
 */
final class OceanScenery {
    /** Anzahl der Lichtschächte. */
    private static final int SHAFT_COUNT = 4;

    /** Abstand der Lichtschächte in Pixeln. */
    private static final int SHAFT_SPACING_PX = 173;

    /** Parallaxe der Lichtschächte als Anteil der Kamerabewegung. */
    private static final double SHAFT_PARALLAX_FACTOR = .08;

    /** Schwanktempo der Lichtschächte in Bogenmass je Sekunde. */
    private static final double SHAFT_SWAY_RADIANS_PER_SECOND = .2;

    /** Schwankweite der Lichtschächte in Pixeln. */
    private static final int SHAFT_SWAY_PX = 20;

    /** Zusätzliche Breite des Umlaufs der Lichtschächte über die Bildbreite in Pixeln. */
    private static final int SHAFT_WRAP_MARGIN_PX = 160;

    /** Versatz des Umlaufs der Lichtschächte nach links in Pixeln. */
    private static final int SHAFT_WRAP_OFFSET_PX = 80;

    /** Länge der Lichtschächte als Anteil der Bildhöhe. */
    private static final double SHAFT_LENGTH_SHARE = .75;

    /** Neigung der Lichtschächte in Pixeln je Bildzeile. */
    private static final double SHAFT_SLANT_PX_PER_ROW = .35;

    /** Breite des ersten Lichtschachts in Pixeln. */
    private static final int SHAFT_BASE_WIDTH_PX = 18;

    /** Zusätzliche Breite je weiterem Lichtschacht in Pixeln. */
    private static final int SHAFT_WIDTH_STEP_PX = 5;

    /** Maske des Rasters, das jedes vierte Pixel eines Lichtschachts auslässt. */
    private static final int SHAFT_DITHER_MASK = 3;

    /** Farbe der Lichtschächte. */
    private static final int SHAFT_COLOR = 0xFF6FB8C8;

    /** Stärke der Lichtschächte am oberen Bildrand. */
    private static final double SHAFT_INTENSITY = .06;

    /** Anzahl der Tangstängel. */
    private static final int KELP_COUNT = 14;

    /** Abstand der Tangstängel in Pixeln. */
    private static final int KELP_SPACING_PX = 91;

    /** Parallaxe des Tangs als Anteil der Kamerabewegung. */
    private static final double KELP_PARALLAX_FACTOR = .32;

    /** Zusätzliche Breite des Umlaufs des Tangs über die Bildbreite in Pixeln. */
    private static final int KELP_WRAP_MARGIN_PX = 60;

    /** Versatz des Umlaufs des Tangs nach links in Pixeln. */
    private static final int KELP_WRAP_OFFSET_PX = 30;

    /** Geringste Länge eines Tangstängels in Pixeln. */
    private static final int KELP_MIN_LENGTH_PX = 50;

    /** Schritt der Längenfolge der Tangstängel in Pixeln. */
    private static final int KELP_LENGTH_STEP_PX = 37;

    /** Spanne der zusätzlichen Länge eines Tangstängels in Pixeln. */
    private static final int KELP_LENGTH_RANGE_PX = 70;

    /** Wellenfrequenz entlang eines Tangstängels in Bogenmass je Pixel. */
    private static final double KELP_WAVE_RADIANS_PER_PX = .08;

    /** Wellentempo des Tangs in Bogenmass je Sekunde. */
    private static final double KELP_WAVE_RADIANS_PER_SECOND = .8;

    /** Ausschlag des Tangs in Pixeln je Pixel Höhe. */
    private static final double KELP_SWAY_PER_PX = .12;

    /** Anteil der fernen Farbe im Tang. */
    private static final double KELP_FAR_SHARE = .35;

    /** Abstand der Blätter am Tangstängel in Pixeln. */
    private static final int KELP_LEAF_PERIOD_PX = 9;

    /** Lage des Blatts innerhalb einer Blattperiode in Pixeln. */
    private static final int KELP_LEAF_PHASE_PX = 4;

    private final int width, height;

    /**
     * Merkt sich die Bildmasse.
     *
     * @param width Bildbreite in Pixeln
     * @param height Bildhöhe in Pixeln
     */
    OceanScenery(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Zeichnet schräg einfallende, gerasterte Lichtschächte, die nach unten ausblenden.
     *
     * @param frame Farbebene
     * @param camX Kameraposition in Pixeln
     * @param t Zeit in Sekunden, 0 bei ruhiger Darstellung
     */
    void drawLightShafts(Frame frame, double camX, double t) {
        // Lichtschächte von oben
        for (int s = 0; s < SHAFT_COUNT; s++) {
            double base =
                    ((s * SHAFT_SPACING_PX
                                                            - camX * SHAFT_PARALLAX_FACTOR
                                                            + Math.sin(
                                                                            t
                                                                                            * SHAFT_SWAY_RADIANS_PER_SECOND
                                                                                    + s)
                                                                    * SHAFT_SWAY_PX)
                                                    % (width + SHAFT_WRAP_MARGIN_PX)
                                            + width
                                            + SHAFT_WRAP_MARGIN_PX)
                                    % (width + SHAFT_WRAP_MARGIN_PX)
                            - SHAFT_WRAP_OFFSET_PX;
            for (int y = 0; y < height * SHAFT_LENGTH_SHARE; y++) {
                double fade = 1 - y / (height * SHAFT_LENGTH_SHARE);
                int x0 = (int) (base + y * SHAFT_SLANT_PX_PER_ROW);
                for (int w = 0; w < SHAFT_BASE_WIDTH_PX + s * SHAFT_WIDTH_STEP_PX; w++)
                    if (((x0 + w + y) & SHAFT_DITHER_MASK) != 0)
                        frame.add(x0 + w, y, SHAFT_COLOR, SHAFT_INTENSITY * fade);
            }
        }
    }

    /**
     * Zeichnet die wiegenden Tangstängel mit Blättern vom Grund aus.
     *
     * @param frame Farbebene
     * @param camX Kameraposition in Pixeln
     * @param t Zeit in Sekunden, 0 bei ruhiger Darstellung
     * @param far ferne, dunkelste Farbe der Sektion als ARGB
     */
    void drawKelp(Frame frame, double camX, double t, int far) {
        // Tang
        for (int k = 0; k < KELP_COUNT; k++) {
            double x =
                    ((k * KELP_SPACING_PX - camX * KELP_PARALLAX_FACTOR)
                                                    % (width + KELP_WRAP_MARGIN_PX)
                                            + width
                                            + KELP_WRAP_MARGIN_PX)
                                    % (width + KELP_WRAP_MARGIN_PX)
                            - KELP_WRAP_OFFSET_PX;
            int len = KELP_MIN_LENGTH_PX + (k * KELP_LENGTH_STEP_PX) % KELP_LENGTH_RANGE_PX;
            for (int y = 0; y < len; y++) {
                int px =
                        (int)
                                (x
                                        + Math.sin(
                                                        y * KELP_WAVE_RADIANS_PER_PX
                                                                + t * KELP_WAVE_RADIANS_PER_SECOND
                                                                + k)
                                                * (y * KELP_SWAY_PER_PX));
                frame.pixel(px, height - y, Pal.mix(Pal.GREEN_0, far, KELP_FAR_SHARE));
                if (y % KELP_LEAF_PERIOD_PX == KELP_LEAF_PHASE_PX)
                    frame.pixel(px + 1, height - y, Pal.GREEN_1);
            }
        }
    }
}
