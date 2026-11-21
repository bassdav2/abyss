package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Das Boot im Längsschnitt: für den Titelbildschirm langsam durch die Tiefe gleitend, für die
 * Bootskarte mit markierter Position. Vom Heck (links) bis zur Brücke (rechts) liegen 24
 * beleuchtete Räume in vier farbig gekennzeichneten Sektionen.
 */
public final class SubmarineScene {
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
     * @param time Zeit
     * @param current aktuelle Raumtiefe
     * @param bossDepths ob Bosspositionen markiert werden
     */
    void map(double time, int current, boolean bossDepths) {
        emissive.clear(0);
        ocean.draw(frame, emissive, time * 4, 3, true);
        lights.ambient(0xFF7896B4, .9);
        hull.draw(
                new SubmarineHull.Placement(20, 138, 440, 76),
                time,
                current,
                bossDepths ? 1 : 0,
                false);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, .8);
        post.vignette(frame, .5, Pal.INK);
    }
}
