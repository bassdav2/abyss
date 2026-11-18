package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Teil des Golden-Master-Ziels «Renderer-Bausteine»: die Szenen mit dem Boot im Längsschnitt.
 * Titelbild, Auftakt vor dem ersten Tauchgang, Abspann nach dem Sieg und Bootskarte laufen Bild für
 * Bild in der Folge der Spielschleife (erst Zeit vergehen lassen, dann zeichnen); je Abschnitt
 * entsteht eine Zeile mit einem Hash der Pixelwelt und der Oberflächenebene. Dazu kommt das
 * Abdunkeln für überlagernde Menüs.
 */
final class RenderPartsGoldenScenes {
    /** Gruppe der Zeilen zu den Szenen mit dem Boot. */
    private static final String GROUP = "boot";

    /** Dauer eines Bildes in Sekunden: die längste, die die Spielschleife zulässt. */
    private static final double STEP_SECONDS = .1;

    /** Dauer eines Bildes der ruhigen Darstellung in Sekunden; dort bewegt sich fast nichts. */
    private static final double CALM_STEP_SECONDS = .5;

    /** Bilder je Zeile. */
    private static final int SECTION_FRAMES = 5;

    /** Dauer des Titelbilds in der Probe in Sekunden. */
    private static final double TITLE_SECONDS = 3;

    /** Dauer des Auftakts in Sekunden; das Spiel beendet ihn nach 9 Sekunden. */
    private static final double INTRO_SECONDS = 9.5;

    /** Dauer des Abspanns in Sekunden; das Spiel beendet ihn nach 10 Sekunden. */
    private static final double ENDING_SECONDS = 10.5;

    /** Dauer der Bootskarte in der Probe in Sekunden. */
    private static final double MAP_SECONDS = 1;

    /** Startwert der Tauchgänge, deren Position die Bootskarte zeigt. */
    private static final long MAP_SEED = 7919;

    /** Raumpositionen auf der Bootskarte: Heck, mitten im zweiten Sektor, Brücke. */
    private static final int[] MAP_DEPTHS = {0, 9, RoomGenerator.ROOM_COUNT - 1};

    /** Stärken des Abdunkelns: keine, die beiden des Spiels, voll. */
    private static final double[] DIM_AMOUNTS = {0, .6, .78, 1};

    /** Einstellungen mit ruhiger Darstellung, sonst wie die Vorgabe. */
    private static final Settings CALM =
            new Settings(
                    Settings.DEFAULT.masterVolume(),
                    Settings.DEFAULT.musicVolume(),
                    true,
                    Settings.DEFAULT.fullscreen(),
                    Settings.DEFAULT.explorer(),
                    Settings.DEFAULT.screenShake(),
                    Settings.DEFAULT.retroFilter(),
                    Settings.DEFAULT.damageNumbers());

    /** Zeichnet ein Bild einer Szene. */
    @FunctionalInterface
    private interface Scene {
        /**
         * @param renderer Renderer
         * @param seconds Sekunden seit Beginn der Szene
         * @param settings Einstellungen
         */
        void render(WorldRenderer renderer, double seconds, Settings settings);
    }

    private RenderPartsGoldenScenes() {}

    /**
     * @return alle Zeilen zu Titelbild, Auftakt, Abspann, Bootskarte und Abdunkeln
     */
    static List<String> lines() {
        var font = PixelFont.load();
        var lines = new ArrayList<String>();
        Scene title = (renderer, seconds, settings) -> renderer.renderTitle(settings, true);
        Scene plain = (renderer, seconds, settings) -> renderer.renderTitle(settings, false);
        Scene intro = WorldRenderer::renderIntro;
        Scene ending = WorldRenderer::renderEnding;
        lines.addAll(film("titel", fresh(font), Settings.DEFAULT, TITLE_SECONDS, title));
        lines.addAll(film("titel-ohne-schriftzug", fresh(font), Settings.DEFAULT, 1, plain));
        lines.addAll(film("titel-ruhig", fresh(font), CALM, TITLE_SECONDS, title));
        lines.addAll(film("auftakt", fresh(font), Settings.DEFAULT, INTRO_SECONDS, intro));
        lines.addAll(film("auftakt-ruhig", fresh(font), CALM, INTRO_SECONDS, intro));
        lines.addAll(film("abspann", announcing(font), Settings.DEFAULT, ENDING_SECONDS, ending));
        lines.addAll(film("abspann-ruhig", announcing(font), CALM, ENDING_SECONDS, ending));
        for (int depth : MAP_DEPTHS) lines.addAll(map(font, depth));
        lines.addAll(dimming(font));
        return lines;
    }

    private static WorldRenderer fresh(PixelFont font) {
        return new WorldRenderer(font, new SpriteBank());
    }

    /** Der Abspann zeichnet kurze Meldungen mit; die Probe beginnt deshalb mit einer Meldung. */
    private static WorldRenderer announcing(PixelFont font) {
        var renderer = fresh(font);
        renderer.hud().toast("Erfolg: Brücke erobert", Pal.RUST_6);
        return renderer;
    }

    /**
     * Spielt eine Szene: je Bild erst die Zeit fortschreiben, dann zeichnen, wie die Spielschleife.
     * Die ruhige Darstellung läuft in gröberen Schritten.
     */
    private static List<String> film(
            String label, WorldRenderer renderer, Settings settings, double seconds, Scene scene) {
        double stepSeconds = settings.reducedMotion() ? CALM_STEP_SECONDS : STEP_SECONDS;
        var reel =
                new RenderPartsGoldenReel(
                        GROUP + " " + label, SECTION_FRAMES, "welt", "oberflaeche");
        double elapsed = 0;
        long frames = Math.round(seconds / stepSeconds);
        for (long frame = 0; frame < frames; frame++) {
            elapsed += stepSeconds;
            renderer.update(stepSeconds, null, settings);
            scene.render(renderer, elapsed, settings);
            reel.add(renderer.frame(), renderer.ui());
        }
        return reel.lines();
    }

    private static List<String> map(PixelFont font, int depth) {
        var run = enter(depth);
        Scene scene = (renderer, seconds, settings) -> renderer.renderMap(run);
        return film("karte raum=" + depth, fresh(font), Settings.DEFAULT, MAP_SECONDS, scene);
    }

    private static GameRun enter(int depth) {
        if (depth == 0) return new GameRun(RunSetup.standard(MAP_SEED, DiverClass.values()[0]));
        return RenderPartsGoldenMachines.enter(MAP_SEED, depth, 0);
    }

    private static List<String> dimming(PixelFont font) {
        var lines = new ArrayList<String>();
        for (double amount : DIM_AMOUNTS) {
            var renderer = fresh(font);
            renderer.update(STEP_SECONDS, null, Settings.DEFAULT);
            renderer.renderTitle(Settings.DEFAULT, true);
            renderer.dim(amount);
            lines.add(
                    GROUP
                            + " abdunkeln staerke="
                            + amount
                            + " welt="
                            + ArtGoldenSprites.frameText(renderer.frame())
                            + " oberflaeche="
                            + ArtGoldenSprites.frameText(renderer.ui()));
        }
        return lines;
    }
}
