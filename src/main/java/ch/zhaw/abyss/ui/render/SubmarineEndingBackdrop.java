package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den Hintergrund der Siegesszene: Himmel und Meer mit Raster, Sonne, Lichtstrahlen unter
 * Wasser, die Wellenlinie und die Gischt am Bug.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineEnding} gelöst).
 */
final class SubmarineEndingBackdrop {
    /** Farbe des Himmels am oberen Bildrand. */
    private static final int SKY_TOP = 0xFF6FA6DA;

    /** Farbe des Himmels am Horizont. */
    private static final int SKY_HORIZON = 0xFFFFC08A;

    /** Tiefe, über die das Meer ganz abdunkelt, in Pixeln. */
    private static final double SEA_FADE_DEPTH_PX = 210.0;

    /** Farbe des Meers unter der Oberfläche zu Beginn des Aufstiegs. */
    private static final int SEA_SHALLOW_DARK = 0xFF0E2A48;

    /** Farbe des Meers unter der Oberfläche am Ende des Aufstiegs. */
    private static final int SEA_SHALLOW_LIT = 0xFF4AA2C4;

    /** Farbe des Meers in der Tiefe. */
    private static final int SEA_DEEP = 0xFF050E1C;

    /** Exponent, mit dem das Meer zur Tiefe hin abdunkelt. */
    private static final double SEA_FADE_EXPONENT = .7;

    /** Rasterstufe, über der ein Pixel abgedunkelt wird. */
    private static final int DITHER_THRESHOLD = 13;

    /** Schwarz zum Abdunkeln der Rasterpixel. */
    private static final int BLACK = 0xFF000000;

    /** Anteil Schwarz in einem abgedunkelten Rasterpixel. */
    private static final double DITHER_DARKEN_SHARE = .06;

    /** Höhe der Oberfläche, ab der die Sonne sichtbar ist, in Pixeln. */
    private static final int SUN_MIN_SURFACE_PX = 12;

    /** Höhe der Sonne über der Oberfläche in Pixeln. */
    private static final int SUN_LIFT_PX = 20;

    /** Lage der Sonne in Pixeln. */
    private static final int SUN_X_PX = 424;

    /** Radius der Sonnenscheibe in Pixeln. */
    private static final int SUN_RADIUS_PX = 11;

    /** Farbe der Sonnenscheibe. */
    private static final int SUN_COLOR = 0xFFFFF2CC;

    /** Radius des Sonnenleuchtens in Pixeln. */
    private static final int SUN_GLOW_RADIUS_PX = 28;

    /** Farbe des Sonnenleuchtens. */
    private static final int SUN_GLOW_COLOR = 0xFFFFE0A0;

    /** Stärke des Sonnenleuchtens. */
    private static final double SUN_GLOW_INTENSITY = .9;

    /** Anzahl der Lichtstrahlen unter Wasser. */
    private static final int SHAFT_COUNT = 7;

    /** Schwankweite der Lichtstrahlen in Pixeln. */
    private static final int SHAFT_SWAY_PX = 5;

    /** Lage des ersten Lichtstrahls in Pixeln. */
    private static final int SHAFT_LEFT_PX = 20;

    /** Abstand der Lichtstrahlen in Pixeln. */
    private static final int SHAFT_SPACING_PX = 70;

    /** Zeilen je Pixel Neigung der Lichtstrahlen. */
    private static final int SHAFT_SLANT_ROWS_PER_PX = 3;

    /** Geringste Breite eines Lichtstrahls in Pixeln. */
    private static final int SHAFT_MIN_WIDTH_PX = 10;

    /** Anzahl der Breitenstufen der Lichtstrahlen. */
    private static final int SHAFT_WIDTH_LEVELS = 3;

    /** Zusätzliche Breite je Breitenstufe in Pixeln. */
    private static final int SHAFT_WIDTH_STEP_PX = 4;

    /** Farbe der Lichtstrahlen. */
    private static final int SHAFT_COLOR = 0xFFBFE8FF;

    /** Stärke der Lichtstrahlen an der Oberfläche am Ende des Aufstiegs. */
    private static final double SHAFT_INTENSITY = .09;

    /** Tiefe, über die die Lichtstrahlen ausblenden, in Pixeln. */
    private static final double SHAFT_FADE_DEPTH_PX = 270.0;

    /** Wellenfrequenz der Oberfläche in Bogenmass je Pixel. */
    private static final double WAVE_RADIANS_PER_PX = .09;

    /** Wellentempo der Oberfläche in Bogenmass je Sekunde. */
    private static final double WAVE_RADIANS_PER_SECOND = 2.2;

    /** Wellenhöhe der Oberfläche in Pixeln. */
    private static final double WAVE_AMPLITUDE_PX = 1.5;

    /** Dicke der Wellenlinie in Pixeln. */
    private static final int WAVE_THICKNESS_PX = 2;

    /** Farbe der Wellenlinie. */
    private static final int FOAM_COLOR = 0xFFE8F8FF;

    /** Anzahl der Gischttropfen. */
    private static final int SPRAY_COUNT = 16;

    /** Lage der Gischt hinter der linken Kante des Rumpfs in Pixeln. */
    private static final int SPRAY_OFFSET_X_PX = 200;

    /** Tempo der Gischt in Bogenmass je Sekunde. */
    private static final int SPRAY_RADIANS_PER_SECOND = 3;

    /** Phasenversatz je Gischttropfen in Bogenmass. */
    private static final double SPRAY_PHASE_STEP_RADIANS = 1.7;

    /** Streuweite der Gischt in Pixeln. */
    private static final int SPRAY_SPREAD_PX = 30;

    /** Anzahl der Höhenlagen der Gischttropfen. */
    private static final int SPRAY_ROW_COUNT = 3;

    /** Farbe der Gischt. */
    private static final int SPRAY_COLOR = 0xFFFFFFFF;

    private final Frame frame, emissive;

    /**
     * Merkt sich die zwei Zeichenebenen.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    SubmarineEndingBackdrop(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    /**
     * Füllt das Bild zeilenweise: Himmelsverlauf über der Oberfläche, Meeresverlauf darunter,
     * beides mit Raster.
     *
     * @param surface Bildzeile der Wasseroberfläche in Pixeln
     * @param ease geglätteter Fortschritt des Aufstiegs, 0 bis 1
     */
    void drawSkyAndSea(int surface, double ease) {
        for (int y = 0; y < frame.height(); y++) {
            int color;
            if (y < surface)
                color = Pal.mix(SKY_TOP, SKY_HORIZON, y / (double) Math.max(1, surface));
            else {
                double depth = Math.min(1, (y - surface) / SEA_FADE_DEPTH_PX);
                color =
                        Pal.mix(
                                Pal.mix(SEA_SHALLOW_DARK, SEA_SHALLOW_LIT, ease),
                                SEA_DEEP,
                                Math.pow(depth, SEA_FADE_EXPONENT));
            }
            for (int x = 0; x < frame.width(); x++) {
                int dither =
                        SubmarineScene.BAYER[
                                (y & SubmarineScene.BAYER_MASK) * SubmarineScene.BAYER_SIZE
                                        + (x & SubmarineScene.BAYER_MASK)];
                frame.pixel(
                        x,
                        y,
                        dither > DITHER_THRESHOLD
                                ? Pal.mix(color, BLACK, DITHER_DARKEN_SHARE)
                                : color);
            }
        }
    }

    /**
     * Zeichnet die Sonne über der Oberfläche, sobald diese tief genug im Bild liegt.
     *
     * @param surface Bildzeile der Wasseroberfläche in Pixeln
     */
    void drawSun(int surface) {
        if (surface > SUN_MIN_SURFACE_PX) {
            int sunY = surface - SUN_LIFT_PX;
            frame.disc(SUN_X_PX, sunY, SUN_RADIUS_PX, SUN_COLOR);
            emissive.glow(SUN_X_PX, sunY, SUN_GLOW_RADIUS_PX, SUN_GLOW_COLOR, SUN_GLOW_INTENSITY);
        }
    }

    /**
     * Zeichnet die Lichtstrahlen unter Wasser, die mit dem Aufstieg heller werden.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param calm ruhige Darstellung ohne Schwanken
     * @param surface Bildzeile der Wasseroberfläche in Pixeln
     * @param ease geglätteter Fortschritt des Aufstiegs, 0 bis 1
     */
    void drawRisingShafts(double t, boolean calm, int surface, double ease) {
        for (int k = 0; k < SHAFT_COUNT; k++) {
            double sway = calm ? 0 : Math.sin(t * .5 + k) * SHAFT_SWAY_PX;
            int sx = SHAFT_LEFT_PX + k * SHAFT_SPACING_PX + (int) sway;
            for (int y = Math.max(0, surface); y < frame.height(); y++)
                frame.addRect(
                        sx + (y - surface) / SHAFT_SLANT_ROWS_PER_PX,
                        y,
                        SHAFT_MIN_WIDTH_PX + k % SHAFT_WIDTH_LEVELS * SHAFT_WIDTH_STEP_PX,
                        1,
                        SHAFT_COLOR,
                        SHAFT_INTENSITY * ease * (1 - (y - surface) / SHAFT_FADE_DEPTH_PX));
        }
    }

    /**
     * Zeichnet die bewegte Wellenlinie der Oberfläche.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param surface Bildzeile der Wasseroberfläche in Pixeln
     */
    void drawWaveLine(double t, int surface) {
        for (int x = 0; x < frame.width(); x++) {
            int wy =
                    surface
                            + (int)
                                    Math.round(
                                            Math.sin(
                                                            x * WAVE_RADIANS_PER_PX
                                                                    + t * WAVE_RADIANS_PER_SECOND)
                                                    * WAVE_AMPLITUDE_PX);
            frame.fill(x, wy, 1, WAVE_THICKNESS_PX, FOAM_COLOR);
        }
    }

    /**
     * Zeichnet die Gischt am Bug des aufgetauchten Boots.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param subX linke Kante des Rumpfs in Pixeln
     * @param surface Bildzeile der Wasseroberfläche in Pixeln
     */
    void drawSpray(double t, int subX, int surface) {
        for (int k = 0; k < SPRAY_COUNT; k++) {
            int fx =
                    subX
                            + SPRAY_OFFSET_X_PX
                            + (int)
                                    (Math.sin(
                                                    t * SPRAY_RADIANS_PER_SECOND
                                                            + k * SPRAY_PHASE_STEP_RADIANS)
                                            * SPRAY_SPREAD_PX);
            frame.pixel(fx, surface - 1 - (k % SPRAY_ROW_COUNT), SPRAY_COLOR);
        }
    }
}
