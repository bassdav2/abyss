package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/** Zeichnet die fernen Leuchtwesen der Tiefsee, die mit eigener Parallaxe treiben und pulsieren. */
final class OceanGlowCreatures {
    /** Anzahl der fernen Leuchtwesen. */
    private static final int GLOW_CREATURE_COUNT = 8;

    /** Abstand der Leuchtwesen in Pixeln. */
    private static final int GLOW_SPACING_PX = 67;

    /** Drifttempo der Leuchtwesen in Bogenmass je Sekunde. */
    private static final double GLOW_DRIFT_RADIANS_PER_SECOND = .3;

    /** Driftweite der Leuchtwesen in Pixeln. */
    private static final int GLOW_DRIFT_PX = 20;

    /** Parallaxe der Leuchtwesen als Anteil der Kamerabewegung. */
    private static final double GLOW_PARALLAX_FACTOR = .25;

    /** Höhe des obersten Leuchtwesens in Pixeln. */
    private static final int GLOW_TOP_PX = 40;

    /** Schritt der Höhenfolge der Leuchtwesen in Pixeln. */
    private static final int GLOW_ROW_STEP_PX = 53;

    /** Spanne der Höhen der Leuchtwesen in Pixeln. */
    private static final int GLOW_ROW_RANGE_PX = 150;

    /** Auf- und Abbewegung der Leuchtwesen in Pixeln. */
    private static final int GLOW_BOB_PX = 6;

    /** Tempo der Auf- und Abbewegung der Leuchtwesen in Bogenmass je Sekunde. */
    private static final double GLOW_BOB_RADIANS_PER_SECOND = .5;

    /** Mitte des auf 0 bis 1 abgebildeten Sinuspulses. */
    private static final double PULSE_CENTER = .5;

    /** Ausschlag des Sinuspulses um {@link #PULSE_CENTER}, so dass er von 0 bis 1 reicht. */
    private static final double PULSE_AMPLITUDE = .5;

    /** Pulstempo der Leuchtwesen in Bogenmass je Sekunde. */
    private static final double GLOW_PULSE_RADIANS_PER_SECOND = 1.5;

    /** Jedes wievielte Leuchtwesen violett leuchtet. */
    private static final int GLOW_VIOLET_EVERY = 3;

    /** Grösste Leuchtstärke eines Leuchtwesens. */
    private static final double GLOW_INTENSITY = .35;

    /** Anteil der Leuchtfarbe im sichtbaren Pixel eines Leuchtwesens. */
    private static final double GLOW_COLOR_SHARE = .5;

    private final int width;

    /**
     * Merkt sich die Bildbreite.
     *
     * @param width Bildbreite in Pixeln
     */
    OceanGlowCreatures(int width) {
        this.width = width;
    }

    /**
     * Zeichnet die pulsierenden Leuchtwesen; jedes {@value #GLOW_VIOLET_EVERY}. leuchtet violett,
     * die übrigen türkis.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraposition in Pixeln
     * @param t Zeit in Sekunden, 0 bei ruhiger Darstellung
     * @param far ferne, dunkelste Farbe der Sektion als ARGB
     */
    void drawGlowCreatures(Frame frame, Frame emissive, double camX, double t, int far) {
        // Ferne Leuchtwesen
        for (int k = 0; k < GLOW_CREATURE_COUNT; k++) {
            double x =
                    ((k * GLOW_SPACING_PX
                                                    + Math.sin(
                                                                    t
                                                                                    * GLOW_DRIFT_RADIANS_PER_SECOND
                                                                            + k)
                                                            * GLOW_DRIFT_PX
                                                    - camX * GLOW_PARALLAX_FACTOR)
                                            % width
                                    + width)
                            % width;
            double y =
                    GLOW_TOP_PX
                            + (k * GLOW_ROW_STEP_PX) % GLOW_ROW_RANGE_PX
                            + Math.sin(t * GLOW_BOB_RADIANS_PER_SECOND + k * 2) * GLOW_BOB_PX;
            double pulse =
                    PULSE_CENTER
                            + PULSE_AMPLITUDE * Math.sin(t * GLOW_PULSE_RADIANS_PER_SECOND + k);
            int color = k % GLOW_VIOLET_EVERY == 0 ? Pal.VIOLET_4 : Pal.TEAL_5;
            emissive.add((int) x, (int) y, color, GLOW_INTENSITY * pulse);
            frame.pixel((int) x, (int) y, Pal.mix(far, color, GLOW_COLOR_SHARE));
        }
    }
}
