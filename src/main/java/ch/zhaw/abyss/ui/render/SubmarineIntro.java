package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Zeichnet den Auftakt vor dem ersten Tauchgang: das treibende Boot, drei Erzählzeilen und den
 * Schriftzug.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst).
 */
final class SubmarineIntro {
    /** Tempo, mit dem das Meer am Boot vorbeizieht, in Pixeln je Sekunde. */
    private static final int DRIFT_PX_PER_SECOND = 10;

    /** Sektion, deren Farbstimmung das Meer zeigt. */
    private static final int SEA_SECTOR = 0;

    /** Farbe des Umgebungslichts. */
    private static final int AMBIENT_COLOR = 0xFF6A7A8A;

    /** Stärke des Umgebungslichts. */
    private static final double AMBIENT_INTENSITY = .6;

    /** Linke Kante des Rumpfs zu Beginn der Szene in Pixeln. */
    private static final int BOAT_START_X_PX = -150;

    /** Fahrt des Boots in Pixeln je Sekunde. */
    private static final int BOAT_SPEED_PX_PER_SECOND = 24;

    /** Vertikale Mitte des Rumpfs in Pixeln. */
    private static final int HULL_CENTER_Y_PX = 158;

    /** Länge des Rumpfs in Pixeln. */
    private static final int HULL_LENGTH_PX = 280;

    /** Höhe des Rumpfs in Pixeln. */
    private static final int HULL_HEIGHT_PX = 42;

    /** Ursprung des Lichtkegels hinter der linken Kante des Rumpfs in Pixeln. */
    private static final int CONE_OFFSET_X_PX = 274;

    /** Höhe des Ursprungs des Lichtkegels in Pixeln. */
    private static final int CONE_Y_PX = 160;

    /** Richtung des Lichtkegels in Bogenmass (nach rechts). */
    private static final int CONE_ANGLE_RADIANS = 0;

    /** Halber Öffnungswinkel des Lichtkegels in Bogenmass. */
    private static final double CONE_SPREAD_RADIANS = .28;

    /** Reichweite des Lichtkegels in Pixeln. */
    private static final int CONE_LENGTH_PX = 230;

    /** Farbe des Lichtkegels. */
    private static final int SEARCHLIGHT_COLOR = 0xFFBFE8FF;

    /** Stärke des Lichtkegels. */
    private static final double CONE_INTENSITY = .8;

    /** Stärke des Leuchtens. */
    private static final double BLOOM_STRENGTH = .8;

    /** Stärke der Randabdunklung. */
    private static final double VIGNETTE_STRENGTH = .7;

    /** Zeitpunkt, zu dem die Schrift ganz ausgeblendet ist, in Sekunden. */
    private static final double TEXT_GONE_AT_SECONDS = 8.6;

    /** Rechter Rand des Hinweises zum Überspringen in Pixeln. */
    private static final int SKIP_RIGHT_PX = 474;

    /** Grundlinie des Hinweises zum Überspringen in Pixeln. */
    private static final int SKIP_Y_PX = 258;

    /** Farbe des Hinweises zum Überspringen. */
    private static final int SKIP_COLOR = 0x90C8D4DC;

    /** Zeitpunkt, ab dem das Bild in Schwarz abblendet, in Sekunden. */
    private static final double BLACKOUT_AT_SECONDS = 8.2;

    /** Dauer der Abblende in Sekunden. */
    private static final double BLACKOUT_SECONDS = .8;

    /** Zeitpunkt, zu dem die erste Erzählzeile einblendet, in Sekunden. */
    private static final double STORY_AT_SECONDS = .6;

    /** Abstand der Einblendungen der Erzählzeilen in Sekunden. */
    private static final double STORY_LINE_STEP_SECONDS = 1.6;

    /** Einblendtempo der Schrift in Deckkraft je Sekunde. */
    private static final double FADE_IN_PER_SECOND = 1.5;

    /** Waagrechte Bildmitte in Pixeln. */
    private static final int CENTER_X_PX = 240;

    /** Grundlinie der ersten Erzählzeile in Pixeln. */
    private static final int STORY_TOP_PX = 44;

    /** Zeilenabstand der Erzählzeilen in Pixeln. */
    private static final int STORY_LINE_PX = 16;

    /** Zeitpunkt, zu dem der Schriftzug einblendet, in Sekunden. */
    private static final double TITLE_AT_SECONDS = 5.4;

    /** Vergrösserung des Schriftzugs. */
    private static final int TITLE_SCALE = 2;

    /** Oberkante des Schriftzugs in Pixeln. */
    private static final int TITLE_Y_PX = 214;

    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final Ocean ocean;
    private final PixelFont font;
    private final SubmarineHull hull;

    /**
     * Merkt sich Zeichenziele und Mitarbeiter des Auftakts.
     *
     * @param stage Zeichenziele der Szene (Farb- und Leuchtebene, Lichtkarte, Nachbearbeitung)
     * @param ocean Meer hinter dem Boot
     * @param font Schrift für Erzählzeilen und Schriftzug
     * @param hull Zeichner des Rumpfs
     */
    SubmarineIntro(SubmarineScene.Stage stage, Ocean ocean, PixelFont font, SubmarineHull hull) {
        this.frame = stage.frame();
        this.emissive = stage.emissive();
        this.lights = stage.lights();
        this.post = stage.post();
        this.ocean = ocean;
        this.font = font;
        this.hull = hull;
    }

    /**
     * Zeichnet den Auftakt: Meer, treibendes Boot, Licht, Nachbearbeitung, Erzählzeilen,
     * Schriftzug, Hinweis zum Überspringen und zum Schluss die Abblende.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param calm ruhige Darstellung ohne Bewegung
     */
    void draw(double t, boolean calm) {
        emissive.clear(0);
        ocean.draw(frame, emissive, calm ? 0 : t * DRIFT_PX_PER_SECOND, SEA_SECTOR, calm);
        lights.ambient(AMBIENT_COLOR, AMBIENT_INTENSITY);
        int boatX = (int) Math.round(BOAT_START_X_PX + t * BOAT_SPEED_PX_PER_SECOND);
        hull.draw(
                new SubmarineHull.Placement(
                        boatX, HULL_CENTER_Y_PX, HULL_LENGTH_PX, HULL_HEIGHT_PX),
                t,
                SubmarineHull.NO_ROOM,
                SubmarineHull.MARKS_NONE,
                calm);
        lights.cone(
                boatX + CONE_OFFSET_X_PX,
                CONE_Y_PX,
                CONE_ANGLE_RADIANS,
                CONE_SPREAD_RADIANS,
                CONE_LENGTH_PX,
                SEARCHLIGHT_COLOR,
                CONE_INTENSITY);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, BLOOM_STRENGTH);
        post.vignette(frame, VIGNETTE_STRENGTH, Pal.INK);
        String[] lines = {
            "U-24. SEIT JAHREN TAUCHT DAS BOOT DURCH DIE TIEFE.",
            "VORN AUF DER BRÜCKE BESTIMMT DER LOTSE DEN KURS.",
            "HINTEN IM HECK HAST DU NICHTS MEHR ZU VERLIEREN."
        };
        double out = Math.max(0, Math.min(1, (TEXT_GONE_AT_SECONDS - t) * 2));
        drawStoryLines(lines, t, out);
        drawIntroTitle(t, out);
        drawSkipHint();
        if (t > BLACKOUT_AT_SECONDS)
            post.flash(frame, Pal.INK, Math.min(1, (t - BLACKOUT_AT_SECONDS) / BLACKOUT_SECONDS));
    }

    /** Zeichnet rechts unten den Hinweis, dass eine Taste den Auftakt überspringt. */
    private void drawSkipHint() {
        String skip = "TASTE · ÜBERSPRINGEN";
        font.drawShadow(
                frame,
                skip,
                SKIP_RIGHT_PX - font.width(skip, 1),
                SKIP_Y_PX,
                SKIP_COLOR,
                Pal.OUTLINE,
                1);
    }

    /**
     * Blendet die Erzählzeilen nacheinander ein.
     *
     * @param lines Erzählzeilen von oben nach unten
     * @param t Sekunden seit Beginn der Szene
     * @param out Deckkraft des gemeinsamen Ausblendens, 0 bis 1
     */
    private void drawStoryLines(String[] lines, double t, double out) {
        for (int i = 0; i < lines.length; i++) {
            double a =
                    Math.max(
                                    0,
                                    Math.min(
                                            1,
                                            (t - STORY_AT_SECONDS - i * STORY_LINE_STEP_SECONDS)
                                                    * FADE_IN_PER_SECOND))
                            * out;
            if (a > 0)
                font.drawCentered(
                        frame,
                        lines[i],
                        CENTER_X_PX,
                        STORY_TOP_PX + i * STORY_LINE_PX,
                        Argb.alpha(Pal.BONE, a),
                        Argb.alpha(Pal.OUTLINE, a),
                        1);
        }
    }

    /**
     * Blendet den Schriftzug unter dem Boot ein.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param out Deckkraft des gemeinsamen Ausblendens, 0 bis 1
     */
    private void drawIntroTitle(double t, double out) {
        double title = Math.max(0, Math.min(1, (t - TITLE_AT_SECONDS) * FADE_IN_PER_SECOND)) * out;
        if (title > 0) {
            String text = "VOM HECK BIS ZUR BRÜCKE";
            font.drawOutlined(
                    frame,
                    text,
                    CENTER_X_PX - font.width(text, TITLE_SCALE) / 2,
                    TITLE_Y_PX,
                    Argb.alpha(Pal.RUST_6, title),
                    Argb.alpha(Pal.OUTLINE, title),
                    TITLE_SCALE);
        }
    }
}
