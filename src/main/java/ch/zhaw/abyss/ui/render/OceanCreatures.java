package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Lebewesen der Tiefsee: den gelegentlich vorbeiziehenden Leviathan und die
 * Fischschwärme.
 *
 * <p>Nicht zuständig für die fernen Leuchtwesen ({@link OceanGlowCreatures}).
 */
final class OceanCreatures {
    /** Abstand zweier Durchzüge des Leviathans in Sekunden. */
    private static final int LEVIATHAN_PERIOD_SECONDS = 45;

    /** Dauer eines Durchzugs des Leviathans in Sekunden. */
    private static final int LEVIATHAN_PASS_SECONDS = 14;

    /** Startlage des Leviathans rechts ausserhalb des Bildes in Pixeln. */
    private static final int LEVIATHAN_ENTRY_PX = 120;

    /** Zusätzlicher Weg des Leviathans über die Bildbreite in Pixeln. */
    private static final int LEVIATHAN_EXTRA_TRAVEL_PX = 400;

    /** Schwimmhöhe des Leviathans als Anteil der Bildhöhe. */
    private static final double LEVIATHAN_DEPTH_SHARE = .38;

    /** Auf- und Abbewegung des Leviathans in Pixeln. */
    private static final int LEVIATHAN_BOB_PX = 8;

    /** Tempo der Auf- und Abbewegung des Leviathans in Bogenmass je Sekunde. */
    private static final double LEVIATHAN_BOB_RADIANS_PER_SECOND = .5;

    /** Schwarz zum Abdunkeln des Leviathans. */
    private static final int BLACK = 0xFF000000;

    /** Anteil Schwarz in der Farbe des Leviathans. */
    private static final double LEVIATHAN_DARKEN_SHARE = .55;

    /** Länge des Leviathans in Pixelspalten. */
    private static final int LEVIATHAN_LENGTH_PX = 180;

    /** Grösster zusätzlicher Halbmesser des Leibs in Pixeln. */
    private static final int LEVIATHAN_GIRTH_PX = 22;

    /** Spalte, ab der der Leib nicht mehr dicker wird, in Pixeln. */
    private static final double LEVIATHAN_TAPER_PX = 170.0;

    /** Geringster Halbmesser des Leibs in Pixeln. */
    private static final int LEVIATHAN_MIN_GIRTH_PX = 3;

    /** Wellenfrequenz entlang des Leibs in Bogenmass je Pixelspalte. */
    private static final double LEVIATHAN_WAVE_RADIANS_PER_PX = .05;

    /** Wellenausschlag des Leibs in Pixeln. */
    private static final int LEVIATHAN_WAVE_PX = 6;

    /** Anteil des Halbmessers oberhalb der Mittellinie. */
    private static final double LEVIATHAN_BACK_SHARE = .6;

    /** Höhe des Leibs als Vielfaches des Halbmessers. */
    private static final double LEVIATHAN_HEIGHT_FACTOR = 1.2;

    /** Lage des Auges hinter der Schnauze in Pixeln. */
    private static final int LEVIATHAN_EYE_X_PX = 14;

    /** Lage des Glanzpunkts im Auge hinter der Schnauze in Pixeln. */
    private static final int LEVIATHAN_EYE_GLINT_X_PX = 15;

    /** Höhe des Auges über der Mittellinie in Pixeln. */
    private static final int LEVIATHAN_EYE_LIFT_PX = 4;

    /** Leuchtstärke des Auges. */
    private static final double LEVIATHAN_EYE_INTENSITY = .9;

    /** Leuchtstärke des Glanzpunkts im Auge. */
    private static final double LEVIATHAN_EYE_GLINT_INTENSITY = .6;

    /** Anzahl der Fischschwärme. */
    private static final int SCHOOL_COUNT = 3;

    /** Tempo des ersten Schwarms in Pixeln je Sekunde. */
    private static final int SCHOOL_BASE_SPEED_PX_PER_SECOND = 12;

    /** Zusätzliches Tempo je weiterem Schwarm in Pixeln je Sekunde. */
    private static final int SCHOOL_SPEED_STEP_PX_PER_SECOND = 5;

    /** Abstand der Schwärme in Pixeln. */
    private static final int SCHOOL_SPACING_PX = 200;

    /** Parallaxe der Schwärme als Anteil der Kamerabewegung. */
    private static final double SCHOOL_PARALLAX_FACTOR = .4;

    /** Zusätzliche Breite des Umlaufs der Schwärme über die Bildbreite in Pixeln. */
    private static final int SCHOOL_WRAP_MARGIN_PX = 200;

    /** Versatz des Umlaufs der Schwärme nach links in Pixeln. */
    private static final int SCHOOL_WRAP_OFFSET_PX = 100;

    /** Höhe des obersten Schwarms in Pixeln. */
    private static final int SCHOOL_TOP_PX = 60;

    /** Höhenabstand der Schwärme in Pixeln. */
    private static final int SCHOOL_ROW_PX = 45;

    /** Anzahl Fische je Schwarm. */
    private static final int FISH_PER_SCHOOL = 9;

    /** Anzahl Fische je Reihe eines Schwarms. */
    private static final int FISH_PER_ROW = 3;

    /** Waagrechter Abstand der Fische in Pixeln. */
    private static final int FISH_SPACING_PX = 7;

    /** Senkrechter Abstand der Fischreihen in Pixeln. */
    private static final int FISH_ROW_PX = 5;

    /** Tempo der senkrechten Schwimmbewegung in Bogenmass je Sekunde. */
    private static final double FISH_BOB_RADIANS_PER_SECOND = 1.7;

    /** Länge eines Fischs in Pixeln. */
    private static final int FISH_LENGTH_PX = 3;

    /** Anteil der Gezeitenfarbe im Fischleib. */
    private static final double FISH_BODY_SHARE = .6;

    /** Anteil der Gezeitenfarbe im Fischschwanz. */
    private static final double FISH_TAIL_SHARE = .4;

    private final int width, height;

    /**
     * Merkt sich die Bildmasse.
     *
     * @param width Bildbreite in Pixeln
     * @param height Bildhöhe in Pixeln
     */
    OceanCreatures(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Zeichnet den Leviathan, der alle {@value #LEVIATHAN_PERIOD_SECONDS} Sekunden von rechts nach
     * links vorbeizieht, samt leuchtendem Auge.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param t Zeit in Sekunden, 0 bei ruhiger Darstellung
     * @param calm ruhige Darstellung ohne Leviathan
     * @param far ferne, dunkelste Farbe der Sektion als ARGB
     */
    void drawLeviathan(Frame frame, Frame emissive, double t, boolean calm, int far) {
        // Leviathan zieht alle 45 Sekunden vorbei
        double cycle = t % LEVIATHAN_PERIOD_SECONDS;
        if (!calm && cycle < LEVIATHAN_PASS_SECONDS) {
            double lx =
                    width
                            + LEVIATHAN_ENTRY_PX
                            - cycle / LEVIATHAN_PASS_SECONDS * (width + LEVIATHAN_EXTRA_TRAVEL_PX);
            int ly =
                    (int)
                            (height * LEVIATHAN_DEPTH_SHARE
                                    + Math.sin(cycle * LEVIATHAN_BOB_RADIANS_PER_SECOND)
                                            * LEVIATHAN_BOB_PX);
            int dark = Pal.mix(far, BLACK, LEVIATHAN_DARKEN_SHARE);
            for (int i = 0; i < LEVIATHAN_LENGTH_PX; i++) {
                double r =
                        LEVIATHAN_GIRTH_PX * Math.sin(Math.PI * Math.min(1, i / LEVIATHAN_TAPER_PX))
                                + LEVIATHAN_MIN_GIRTH_PX;
                int cx = (int) (lx + i);
                int cy =
                        (int)
                                (ly
                                        + Math.sin(i * LEVIATHAN_WAVE_RADIANS_PER_PX + cycle)
                                                * LEVIATHAN_WAVE_PX);
                frame.fill(
                        cx,
                        (int) (cy - r * LEVIATHAN_BACK_SHARE),
                        1,
                        (int) (r * LEVIATHAN_HEIGHT_FACTOR),
                        dark);
            }
            drawLeviathanEye(emissive, lx, ly);
        }
    }

    /**
     * Zeichnet das leuchtende Auge des Leviathans samt Glanzpunkt.
     *
     * @param emissive Leuchtebene
     * @param lx Lage der Schnauze in Pixeln
     * @param ly Höhe der Mittellinie in Pixeln
     */
    private static void drawLeviathanEye(Frame emissive, double lx, int ly) {
        emissive.add(
                (int) lx + LEVIATHAN_EYE_X_PX,
                ly - LEVIATHAN_EYE_LIFT_PX,
                Pal.RUST_6,
                LEVIATHAN_EYE_INTENSITY);
        emissive.add(
                (int) lx + LEVIATHAN_EYE_GLINT_X_PX,
                ly - LEVIATHAN_EYE_LIFT_PX,
                Pal.RUST_5,
                LEVIATHAN_EYE_GLINT_INTENSITY);
    }

    /**
     * Zeichnet die Fischschwärme, die mit eigener Parallaxe durchs Bild ziehen.
     *
     * @param frame Farbebene
     * @param camX Kameraposition in Pixeln
     * @param t Zeit in Sekunden, 0 bei ruhiger Darstellung
     * @param far ferne, dunkelste Farbe der Sektion als ARGB
     */
    void drawFishSchools(Frame frame, double camX, double t, int far) {
        // Fischschwarm
        for (int k = 0; k < SCHOOL_COUNT; k++) {
            double sx =
                    ((t * (SCHOOL_BASE_SPEED_PX_PER_SECOND + k * SCHOOL_SPEED_STEP_PX_PER_SECOND)
                                                            + k * SCHOOL_SPACING_PX
                                                            - camX * SCHOOL_PARALLAX_FACTOR)
                                                    % (width + SCHOOL_WRAP_MARGIN_PX)
                                            + width
                                            + SCHOOL_WRAP_MARGIN_PX)
                                    % (width + SCHOOL_WRAP_MARGIN_PX)
                            - SCHOOL_WRAP_OFFSET_PX;
            int sy = SCHOOL_TOP_PX + k * SCHOOL_ROW_PX;
            for (int f = 0; f < FISH_PER_SCHOOL; f++) {
                int fx =
                        (int) (sx + (f % FISH_PER_ROW) * FISH_SPACING_PX + Math.sin(t * 2 + f) * 2);
                int fy =
                        (int)
                                (sy
                                        + (f / FISH_PER_ROW) * FISH_ROW_PX
                                        + Math.cos(t * FISH_BOB_RADIANS_PER_SECOND + f) * 2);
                frame.fill(fx, fy, FISH_LENGTH_PX, 1, Pal.mix(far, Pal.TIDE, FISH_BODY_SHARE));
                frame.pixel(fx - 1, fy, Pal.mix(far, Pal.TIDE, FISH_TAIL_SHARE));
            }
        }
    }
}
