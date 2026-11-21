package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Zeichnet das Titelbild: Meer mit Lichtschächten, das gleitende Boot und den Schriftzug.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst).
 */
final class SubmarineTitle {
    /** Tempo, mit dem das Meer am Boot vorbeizieht, in Pixeln je Sekunde. */
    private static final int DRIFT_PX_PER_SECOND = 6;

    /** Sektion, deren Farbstimmung das Meer zeigt. */
    private static final int SEA_SECTOR = 3;

    /** Anzahl der Lichtschächte von der Oberfläche. */
    private static final int SHAFT_COUNT = 6;

    /** Schwanktempo der Lichtschächte in Bogenmass je Sekunde. */
    private static final double SHAFT_SWAY_RADIANS_PER_SECOND = .3;

    /** Phasenversatz des Schwankens je Lichtschacht in Bogenmass. */
    private static final double SHAFT_PHASE_STEP_RADIANS = 1.3;

    /** Schwankweite der Lichtschächte in Pixeln. */
    private static final int SHAFT_SWAY_PX = 6;

    /** Lage des ersten Lichtschachts in Pixeln. */
    private static final int SHAFT_LEFT_PX = 30;

    /** Abstand der Lichtschächte in Pixeln. */
    private static final int SHAFT_SPACING_PX = 84;

    /** Geringste Breite eines Lichtschachts in Pixeln. */
    private static final int SHAFT_MIN_WIDTH_PX = 14;

    /** Schritt der Breitenfolge der Lichtschächte in Pixeln. */
    private static final int SHAFT_WIDTH_STEP_PX = 7;

    /** Spanne der zusätzlichen Breite eines Lichtschachts in Pixeln. */
    private static final int SHAFT_WIDTH_RANGE_PX = 12;

    /** Länge der Lichtschächte in Pixeln. */
    private static final int SHAFT_LENGTH_PX = 230;

    /** Länge {@link #SHAFT_LENGTH_PX} als Gleitkommazahl. */
    private static final double SHAFT_LENGTH_PX_D = SHAFT_LENGTH_PX;

    /** Geringste Stärke eines Lichtschachts. */
    private static final double SHAFT_INTENSITY = .05;

    /** Zusätzliche Stärke je Stufe eines Lichtschachts. */
    private static final double SHAFT_INTENSITY_STEP = .02;

    /** Schritt der Stufenfolge der Lichtschächte. */
    private static final int SHAFT_LEVEL_SEQUENCE_STEP = 5;

    /** Anzahl der Stärkestufen der Lichtschächte. */
    private static final int SHAFT_LEVEL_COUNT = 3;

    /** Nenner der Neigung der Lichtschächte: zwei Pixel je {@value} Zeilen. */
    private static final int SHAFT_SLANT_ROWS = 5;

    /** Farbe der Lichtschächte. */
    private static final int SHAFT_COLOR = 0xFF9CC8E8;

    /** Tempo des Auf- und Abschwebens des Boots in Bogenmass je Sekunde. */
    private static final double BOB_RADIANS_PER_SECOND = .6;

    /** Farbe des Umgebungslichts. */
    private static final int AMBIENT_COLOR = 0xFF7896B4;

    /** Stärke des Umgebungslichts. */
    private static final double AMBIENT_INTENSITY = .92;

    /** Linke Kante des Rumpfs in Pixeln. */
    private static final int HULL_X_PX = 24;

    /** Vertikale Mitte des Rumpfs in Pixeln. */
    private static final int HULL_CENTER_Y_PX = 150;

    /** Länge des Rumpfs in Pixeln. */
    private static final int HULL_LENGTH_PX = 432;

    /** Höhe des Rumpfs in Pixeln. */
    private static final int HULL_HEIGHT_PX = 64;

    /** Lage des Punktlichts am Bug in Pixeln. */
    private static final int BOW_LIGHT_X_PX = 440;

    /** Radius des Punktlichts am Bug in Pixeln. */
    private static final int BOW_LIGHT_RADIUS_PX = 120;

    /** Farbe von Bugscheinwerfer und Lichtkegel. */
    private static final int SEARCHLIGHT_COLOR = 0xFFBFE8FF;

    /** Stärke des Punktlichts am Bug. */
    private static final double BOW_LIGHT_INTENSITY = .6;

    /** Ursprung des Lichtkegels in Pixeln. */
    private static final int CONE_X_PX = 456;

    /** Richtung des Lichtkegels in Bogenmass (nach rechts). */
    private static final int CONE_ANGLE_RADIANS = 0;

    /** Halber Öffnungswinkel des Lichtkegels in Bogenmass. */
    private static final double CONE_SPREAD_RADIANS = .3;

    /** Reichweite des Lichtkegels in Pixeln. */
    private static final int CONE_LENGTH_PX = 260;

    /** Stärke des Lichtkegels. */
    private static final double CONE_INTENSITY = .8;

    /** Stärke des Leuchtens. */
    private static final double BLOOM_STRENGTH = .9;

    /** Farbe, in deren Richtung die Schatten verschoben werden. */
    private static final int GRADE_SHADOW = 0xFF0A1A36;

    /** Farbe, in deren Richtung die Lichter verschoben werden. */
    private static final int GRADE_HIGHLIGHT = 0xFFB8E0FF;

    /** Stärke der Farbstimmung. */
    private static final double GRADE_AMOUNT = .7;

    /** Stärke der Randabdunklung. */
    private static final double VIGNETTE_STRENGTH = .55;

    /** Vergrösserung des Schriftzugs. */
    private static final int LOGO_SCALE = 7;

    /** Waagrechte Bildmitte in Pixeln. */
    private static final int CENTER_X_PX = 240;

    /** Oberkante des Schriftzugs in Pixeln. */
    private static final int LOGO_Y_PX = 30;

    /** Erste umgefärbte Zeile unter der Oberkante des Schriftzugs in Pixeln. */
    private static final int LOGO_TINT_TOP_PX = 28;

    /** Letzte umgefärbte Zeile (ausschliesslich) unter der Oberkante des Schriftzugs in Pixeln. */
    private static final int LOGO_TINT_BOTTOM_PX = 49;

    /** Seitlicher Rand der Umfärbung um den Schriftzug in Pixeln. */
    private static final int LOGO_TINT_MARGIN_PX = 2;

    /** Zeilen, über die der Schriftzug zum Türkis übergeht, in Pixeln. */
    private static final double LOGO_TINT_HEIGHT_PX = 24.0;

    /** Abstand der Unterzeile unter der Oberkante des Schriftzugs in Pixeln. */
    private static final int SUBTITLE_OFFSET_PX = 58;

    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final Ocean ocean;
    private final PixelFont font;
    private final SubmarineHull hull;

    /**
     * Merkt sich Zeichenziele und Mitarbeiter der Titelszene.
     *
     * @param stage Zeichenziele der Szene (Farb- und Leuchtebene, Lichtkarte, Nachbearbeitung)
     * @param ocean Meer hinter dem Boot
     * @param font Schrift für den Schriftzug
     * @param hull Zeichner des Rumpfs
     */
    SubmarineTitle(SubmarineScene.Stage stage, Ocean ocean, PixelFont font, SubmarineHull hull) {
        this.frame = stage.frame();
        this.emissive = stage.emissive();
        this.lights = stage.lights();
        this.post = stage.post();
        this.ocean = ocean;
        this.font = font;
        this.hull = hull;
    }

    /**
     * Zeichnet das Titelbild: Meer, Lichtschächte, Boot, Licht, Nachbearbeitung und auf Wunsch den
     * Schriftzug, in dieser Reihenfolge.
     *
     * @param time Zeit in Sekunden
     * @param calm ruhige Darstellung ohne Bewegung
     * @param showTitle Schriftzug zeichnen
     */
    void draw(double time, boolean calm, boolean showTitle) {
        emissive.clear(0);
        double drift = calm ? 0 : time * DRIFT_PX_PER_SECOND;
        ocean.draw(frame, emissive, drift, SEA_SECTOR, calm);
        drawSurfaceShafts(time, calm);
        int bob = calm ? 0 : (int) Math.round(Math.sin(time * BOB_RADIANS_PER_SECOND) * 2);
        lights.ambient(AMBIENT_COLOR, AMBIENT_INTENSITY);
        hull.draw(
                new SubmarineHull.Placement(
                        HULL_X_PX, HULL_CENTER_Y_PX + bob, HULL_LENGTH_PX, HULL_HEIGHT_PX),
                time,
                SubmarineHull.NO_ROOM,
                SubmarineHull.MARKS_NONE,
                calm);
        lights.point(
                BOW_LIGHT_X_PX,
                HULL_CENTER_Y_PX + bob,
                BOW_LIGHT_RADIUS_PX,
                SEARCHLIGHT_COLOR,
                BOW_LIGHT_INTENSITY);
        lights.cone(
                CONE_X_PX,
                HULL_CENTER_Y_PX + bob,
                CONE_ANGLE_RADIANS,
                CONE_SPREAD_RADIANS,
                CONE_LENGTH_PX,
                SEARCHLIGHT_COLOR,
                CONE_INTENSITY);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, BLOOM_STRENGTH);
        post.grade(frame, GRADE_SHADOW, GRADE_HIGHLIGHT, GRADE_AMOUNT, 0);
        post.vignette(frame, VIGNETTE_STRENGTH, Pal.INK);
        if (showTitle) drawLogo();
    }

    /**
     * Zeichnet die schräg einfallenden Lichtschächte von der Oberfläche.
     *
     * @param time Zeit in Sekunden
     * @param calm ruhige Darstellung ohne Schwanken
     */
    private void drawSurfaceShafts(double time, boolean calm) {
        // Lichtschächte von der Oberfläche
        for (int k = 0; k < SHAFT_COUNT; k++) {
            double sway =
                    calm
                            ? 0
                            : Math.sin(
                                            time * SHAFT_SWAY_RADIANS_PER_SECOND
                                                    + k * SHAFT_PHASE_STEP_RADIANS)
                                    * SHAFT_SWAY_PX;
            int sx = SHAFT_LEFT_PX + k * SHAFT_SPACING_PX + (int) sway;
            int width = SHAFT_MIN_WIDTH_PX + (k * SHAFT_WIDTH_STEP_PX) % SHAFT_WIDTH_RANGE_PX;
            for (int yy = 0; yy < SHAFT_LENGTH_PX; yy++) {
                double fade =
                        (1 - yy / SHAFT_LENGTH_PX_D)
                                * (SHAFT_INTENSITY
                                        + SHAFT_INTENSITY_STEP
                                                * ((k * SHAFT_LEVEL_SEQUENCE_STEP)
                                                        % SHAFT_LEVEL_COUNT));
                frame.addRect(sx + yy * 2 / SHAFT_SLANT_ROWS, yy, width, 1, SHAFT_COLOR, fade);
            }
        }
    }

    /**
     * Zeichnet den Schriftzug, färbt seine untere Hälfte im fertigen Bild zum Türkis um und setzt
     * die Unterzeile darunter.
     */
    private void drawLogo() {
        int w = font.width("ABYSS", LOGO_SCALE);
        int x = CENTER_X_PX - w / 2, y = LOGO_Y_PX;
        font.drawOutlined(frame, "ABYSS", x, y, Pal.BONE, Pal.OUTLINE, LOGO_SCALE);
        for (int yy = y + LOGO_TINT_TOP_PX; yy < y + LOGO_TINT_BOTTOM_PX; yy++)
            for (int xx = x - LOGO_TINT_MARGIN_PX; xx < x + w + LOGO_TINT_MARGIN_PX; xx++) {
                int c = frame.pixels()[yy * frame.width() + xx];
                if (c == Pal.BONE)
                    frame.pixels()[yy * frame.width() + xx] =
                            Pal.mix(
                                    Pal.BONE,
                                    Pal.TEAL_5,
                                    (yy - y - LOGO_TINT_TOP_PX) / LOGO_TINT_HEIGHT_PX);
            }
        font.drawCentered(
                frame,
                "VOM HECK BIS ZUR BRÜCKE",
                CENTER_X_PX,
                y + SUBTITLE_OFFSET_PX,
                Pal.RUST_6,
                Pal.OUTLINE,
                1);
    }
}
