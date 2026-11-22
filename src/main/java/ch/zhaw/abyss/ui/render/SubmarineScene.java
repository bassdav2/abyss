package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Zeichnet die Szenen mit dem Boot im Längsschnitt: Titelbild, Auftakt und Siegesszene über je eine
 * Szenenklasse, die Bootskarte mit markierter Position selbst. Vom Heck (links) bis zur Brücke
 * (rechts) liegen 24 beleuchtete Räume in vier farbig gekennzeichneten Sektionen.
 *
 * <p>Muster: Fassade (Szenen des Boots), Mitspieler {@link SubmarineTitle}, {@link SubmarineIntro},
 * {@link SubmarineEnding} und {@link SubmarineHull}.
 */
public final class SubmarineScene {
    /** Tempo, mit dem das Meer hinter der Bootskarte vorbeizieht, in Pixeln je Sekunde. */
    private static final int MAP_DRIFT_PX_PER_SECOND = 4;

    /** Sektion, deren Farbstimmung das Meer hinter der Bootskarte zeigt. */
    private static final int MAP_SEA_SECTOR = 3;

    /** Farbe des Umgebungslichts der Bootskarte. */
    private static final int MAP_AMBIENT_COLOR = 0xFF7896B4;

    /** Stärke des Umgebungslichts der Bootskarte. */
    private static final double MAP_AMBIENT_INTENSITY = .9;

    /** Linke Kante des Rumpfs auf der Bootskarte in Pixeln. */
    public static final int MAP_HULL_X_PX = 20;

    /** Vertikale Mitte des Rumpfs auf der Bootskarte in Pixeln. */
    private static final int MAP_HULL_CENTER_Y_PX = 138;

    /** Länge des Rumpfs auf der Bootskarte in Pixeln. */
    public static final int MAP_HULL_LENGTH_PX = 440;

    /** Teil der Rumpflänge ohne Raumfenster in Pixeln: {@value}. */
    public static final int ROOMLESS_HULL_LENGTH_PX = 110;

    /** Abstand des ersten Raumfensters von der linken Rumpfkante in Pixeln: {@value}. */
    public static final int FIRST_ROOM_OFFSET_PX = 40;

    /** Höhe des Rumpfs auf der Bootskarte in Pixeln. */
    private static final int MAP_HULL_HEIGHT_PX = 76;

    /** Stärke des Leuchtens auf der Bootskarte. */
    private static final double MAP_BLOOM_STRENGTH = .8;

    /** Stärke der Randabdunklung auf der Bootskarte. */
    private static final double MAP_VIGNETTE_STRENGTH = .5;

    /** Seitenlänge der Rastermatrix {@link #BAYER} in Pixeln. */
    static final int BAYER_SIZE = 4;

    /** Maske für die Lage eines Pixels in der Rastermatrix {@link #BAYER}. */
    static final int BAYER_MASK = 3;

    /** Anzahl der Stufen der Rastermatrix {@link #BAYER}. */
    static final double BAYER_LEVELS = 16.0;

    /** Geordnete 4 x 4-Rastermatrix (Bayer), Werte 0 bis 15; geteilt von Rumpf und Siegesszene. */
    static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final Ocean ocean;
    private final SubmarineHull hull;
    private final SubmarineTitle titleScene;
    private final SubmarineIntro introScene;
    private final SubmarineEnding endingScene;

    /**
     * Zeichenziele einer Szene.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param lights Lichtkarte
     * @param post Nachbearbeitung
     */
    record Stage(Frame frame, Frame emissive, LightMap lights, PostProcess post) {}

    /**
     * Baut Rumpf und Szenen; alle zeichnen in die Puffer, die {@link WorldRenderer} übergibt.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param lights Lichtkarte
     * @param post Nachbearbeitung
     * @param ocean Meer hinter dem Boot; seine Zeit zählt {@link WorldRenderer} weiter
     * @param font Schrift für Schriftzüge und Kennung
     */
    SubmarineScene(
            Frame frame,
            Frame emissive,
            LightMap lights,
            PostProcess post,
            Ocean ocean,
            PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.lights = lights;
        this.post = post;
        this.ocean = ocean;
        this.hull = new SubmarineHull(frame, emissive, lights, font);
        var stage = new Stage(frame, emissive, lights, post);
        this.titleScene = new SubmarineTitle(stage, ocean, font, hull);
        this.introScene = new SubmarineIntro(stage, ocean, font, hull);
        this.endingScene = new SubmarineEnding(stage, font, hull);
    }

    /**
     * Titelbild mit Schriftzug.
     *
     * @param time Zeit in Sekunden
     * @param calm ruhige Darstellung
     * @param showTitle Schriftzug zeichnen
     */
    void title(double time, boolean calm, boolean showTitle) {
        titleScene.draw(time, calm, showTitle);
    }

    /**
     * Kurzer Auftakt vor dem ersten Tauchgang: Das Boot treibt durch die Tiefe, drei Zeilen
     * erzählen die Ausgangslage.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param calm ruhige Darstellung
     */
    void intro(double t, boolean calm) {
        introScene.draw(t, calm);
    }

    /**
     * Abschluss nach dem Sieg: Das Boot steigt aus der Tiefe zur Oberfläche auf.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param calm ruhige Darstellung
     */
    void ending(double t, boolean calm) {
        endingScene.draw(t, calm);
    }

    /**
     * Bootskarte mit Position und Route.
     *
     * @param time Zeit in Sekunden
     * @param current aktuelle Raumtiefe oder {@link SubmarineHull#NO_ROOM}
     * @param bossDepths ob die Tiefen der Wächter markiert werden
     */
    void map(double time, int current, boolean bossDepths) {
        emissive.clear(0);
        ocean.draw(frame, emissive, time * MAP_DRIFT_PX_PER_SECOND, MAP_SEA_SECTOR, true);
        lights.ambient(MAP_AMBIENT_COLOR, MAP_AMBIENT_INTENSITY);
        hull.draw(
                new SubmarineHull.Placement(
                        MAP_HULL_X_PX,
                        MAP_HULL_CENTER_Y_PX,
                        MAP_HULL_LENGTH_PX,
                        MAP_HULL_HEIGHT_PX),
                time,
                current,
                bossDepths ? SubmarineHull.MARKS_SHOWN : SubmarineHull.MARKS_HIDDEN,
                false);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, MAP_BLOOM_STRENGTH);
        post.vignette(frame, MAP_VIGNETTE_STRENGTH, Pal.INK);
    }
}
