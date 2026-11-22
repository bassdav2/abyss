package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Zeichnet die Siegesszene: Das Boot steigt aus der Tiefe zur Oberfläche auf.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst).
 */
final class SubmarineEnding {
    /** Dauer des Aufstiegs in Sekunden. */
    private static final double RISE_SECONDS = 8.0;

    /** Faktor 3 der Glättungskurve {@code x * x * (3 - 2 * x)}. */
    private static final int SMOOTHSTEP_FACTOR = 3;

    /** Lage der Wasseroberfläche zu Beginn in Pixeln (über dem Bild). */
    private static final int SURFACE_START_Y_PX = -30;

    /** Weg der Wasseroberfläche nach unten in Pixeln. */
    private static final int SURFACE_TRAVEL_PX = 118;

    /** Linke Kante des Rumpfs zu Beginn in Pixeln. */
    private static final int SUB_START_X_PX = 30;

    /** Fahrt des Boots nach rechts über den Aufstieg in Pixeln. */
    private static final int SUB_TRAVEL_X_PX = 60;

    /** Vertikale Mitte des Rumpfs zu Beginn in Pixeln. */
    private static final int SUB_START_Y_PX = 236;

    /** Aufstieg des Boots in Pixeln. */
    private static final int SUB_RISE_PX = 124;

    /** Farbe des Umgebungslichts. */
    private static final int AMBIENT_COLOR = 0xFFC0DCF0;

    /** Stärke des Umgebungslichts zu Beginn. */
    private static final double AMBIENT_INTENSITY = .9;

    /** Zuwachs des Umgebungslichts über den Aufstieg. */
    private static final double AMBIENT_GAIN = .15;

    /** Länge des Rumpfs in Pixeln. */
    private static final int HULL_LENGTH_PX = 330;

    /** Höhe des Rumpfs in Pixeln. */
    private static final int HULL_HEIGHT_PX = 50;

    /** Fortschritt des Aufstiegs, ab dem Gischt spritzt. */
    private static final double SPRAY_MIN_EASE = .98;

    /** Stärke des Leuchtens. */
    private static final double BLOOM_STRENGTH = .9;

    /** Stärke der Randabdunklung. */
    private static final double VIGNETTE_STRENGTH = .3;

    /** Zeitpunkt, zu dem der Schriftzug einblendet, in Sekunden. */
    private static final double TITLE_AT_SECONDS = 1.2;

    /** Einblendtempo der Schrift in Deckkraft je Sekunde. */
    private static final double FADE_IN_PER_SECOND = 1.5;

    /** Waagrechte Bildmitte in Pixeln. */
    private static final int CENTER_X_PX = 240;

    /** Vergrösserung des Schriftzugs. */
    private static final int TITLE_SCALE = 3;

    /** Oberkante des Schriftzugs in Pixeln. */
    private static final int TITLE_Y_PX = 22;

    /** Zeitpunkt, zu dem die Unterzeile einblendet, in Sekunden. */
    private static final double SUBTITLE_AT_SECONDS = 2.8;

    /** Grundlinie der Unterzeile in Pixeln. */
    private static final int SUBTITLE_Y_PX = 52;

    /** Zeitpunkt, ab dem der Hinweis zum Weiterspielen blinkt, in Sekunden. */
    private static final int HINT_AT_SECONDS = 2;

    /** Grundlinie des Hinweises zum Weiterspielen in Pixeln. */
    private static final int HINT_Y_PX = 256;

    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final PixelFont font;
    private final SubmarineHull hull;
    private final SubmarineEndingBackdrop backdrop;

    /**
     * Merkt sich Zeichenziele und Mitarbeiter der Siegesszene.
     *
     * @param stage Zeichenziele der Szene (Farb- und Leuchtebene, Lichtkarte, Nachbearbeitung)
     * @param font Schrift für Schriftzug und Hinweise
     * @param hull Zeichner des Rumpfs
     */
    SubmarineEnding(SubmarineScene.Stage stage, PixelFont font, SubmarineHull hull) {
        this.frame = stage.frame();
        this.emissive = stage.emissive();
        this.lights = stage.lights();
        this.post = stage.post();
        this.font = font;
        this.hull = hull;
        this.backdrop = new SubmarineEndingBackdrop(frame, emissive);
    }

    /**
     * Zeichnet die Siegesszene: Himmel und Meer, Sonne, Lichtstrahlen, aufsteigendes Boot,
     * Wellenlinie, Gischt, Licht, Nachbearbeitung und Schrift, in dieser Reihenfolge.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param calm ruhige Darstellung ohne Bewegung und ohne Gischt
     */
    void draw(double t, boolean calm) {
        emissive.clear(0);
        double rise = Math.min(1, t / RISE_SECONDS);
        double ease = rise * rise * (SMOOTHSTEP_FACTOR - 2 * rise);
        int surface = (int) Math.round(SURFACE_START_Y_PX + ease * SURFACE_TRAVEL_PX);
        backdrop.drawSkyAndSea(surface, ease);
        backdrop.drawSun(surface);
        backdrop.drawRisingShafts(t, calm, surface, ease);
        int subX = (int) Math.round(SUB_START_X_PX + ease * SUB_TRAVEL_X_PX),
                subY = (int) Math.round(SUB_START_Y_PX - ease * SUB_RISE_PX);
        lights.ambient(AMBIENT_COLOR, AMBIENT_INTENSITY + AMBIENT_GAIN * ease);
        hull.draw(
                new SubmarineHull.Placement(subX, subY, HULL_LENGTH_PX, HULL_HEIGHT_PX),
                t,
                SubmarineHull.NO_ROOM,
                SubmarineHull.MARKS_NONE,
                calm);
        backdrop.drawWaveLine(t, surface);
        if (ease > SPRAY_MIN_EASE && !calm) backdrop.drawSpray(t, subX, surface);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, BLOOM_STRENGTH);
        post.vignette(frame, VIGNETTE_STRENGTH, Pal.INK);
        drawEndingTitles(t);
    }

    /**
     * Blendet Schriftzug und Unterzeile ein und lässt den Hinweis zum Weiterspielen blinken.
     *
     * @param t Sekunden seit Beginn der Szene
     */
    private void drawEndingTitles(double t) {
        double title = Math.max(0, Math.min(1, (t - TITLE_AT_SECONDS) * FADE_IN_PER_SECOND));
        if (title > 0) {
            String text = "BRÜCKE EROBERT";
            font.drawOutlined(
                    frame,
                    text,
                    CENTER_X_PX - font.width(text, TITLE_SCALE) / 2,
                    TITLE_Y_PX,
                    Argb.alpha(Pal.BONE, title),
                    Argb.alpha(Pal.OUTLINE, title),
                    TITLE_SCALE);
        }
        double sub = Math.max(0, Math.min(1, (t - SUBTITLE_AT_SECONDS) * FADE_IN_PER_SECOND));
        if (sub > 0)
            font.drawCentered(
                    frame,
                    "DAS BOOT STEIGT AUF. DU BESTIMMST DEN KURS.",
                    CENTER_X_PX,
                    SUBTITLE_Y_PX,
                    Argb.alpha(Pal.RUST_7, sub),
                    Argb.alpha(Pal.OUTLINE, sub),
                    1);
        if (t > HINT_AT_SECONDS && ((int) (t * 2)) % 2 == 0)
            font.drawCentered(
                    frame, "LEERTASTE · WEITER", CENTER_X_PX, HINT_Y_PX, Pal.BONE, Pal.OUTLINE, 1);
    }
}
