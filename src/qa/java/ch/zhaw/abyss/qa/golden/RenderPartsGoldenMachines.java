package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Teil des Golden-Master-Ziels «Renderer-Bausteine»: die Raumtechnik. Der Maler der Anlagen lässt
 * sich nur über den Renderer erreichen; deshalb spielt der Testspieler je Anlagenart eine kurze
 * Szene in einem festen Raum, der diese Anlage enthält, und die Pixelwelt jedes Bildes geht in den
 * Hash. Die Szene läuft in der Folge der Spielschleife; Zeitfaktor und Trefferpause der Darstellung
 * gehen mit ein. Je Sekunde entsteht eine Zeile, die auch nennt, in wie vielen Bildern die Anlage
 * bisher im Bild war, gewirkt und vorgewarnt hat.
 */
final class RenderPartsGoldenMachines {
    /** Gruppe der Zeilen zur Raumtechnik. */
    private static final String GROUP = "anlage";

    /** Dauer einer Szene in simulierten Sekunden. */
    private static final double SCENE_SECONDS = 8;

    /** Bilder je Sekunde der Szenen. */
    private static final int FRAMES_PER_SECOND = 30;

    /** Abstand in Pixeln, den der Maler Anlagen über den Bildrand hinaus noch zeichnet. */
    private static final int DRAW_MARGIN = 20;

    /** Stärke, mit der das Spiel die Welt unter einem Menü abdunkelt. */
    private static final double MENU_DIM = .6;

    /** Klasse, mit der die Szenen gespielt werden. */
    private static final DiverClass DIVER = DiverClass.values()[0];

    /**
     * Fester Raumeingang im ersten Zyklus.
     *
     * @param kind Anlagenart, die der Raum enthält
     * @param seed Startwert der Route
     * @param depth Raumposition
     * @param branch Abzweig
     */
    record Site(Fixture.Kind kind, long seed, int depth, int branch) {}

    /** Je Anlagenart ein Raum, in dem der Testspieler an der Anlage vorbeikommt. */
    private static final List<Site> SITES =
            List.of(
                    new Site(Fixture.Kind.CONVEYOR, 6, 1, 0),
                    new Site(Fixture.Kind.VENT_PAD, 7, 6, 0),
                    new Site(Fixture.Kind.FAN, 54, 6, 0),
                    new Site(Fixture.Kind.PRESS, 11, 1, 0),
                    new Site(Fixture.Kind.LASER, 1, 18, 1),
                    new Site(Fixture.Kind.CONSOLE, 4, 1, 1));

    private RenderPartsGoldenMachines() {}

    /**
     * @return alle Zeilen zur Raumtechnik
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        for (var site : SITES) lines.addAll(scene(site));
        return lines;
    }

    /**
     * Betritt einen Raum des ersten Zyklus mit der Startausrüstung, ohne die Räume davor zu
     * spielen.
     *
     * @param seed Startwert der Route
     * @param depth Raumposition
     * @param branch Abzweig dieses Raums; davor gilt überall Abzweig 0
     * @return Tauchgang am Eingang des Raums
     */
    static GameRun enter(long seed, int depth, int branch) {
        var setup = RunSetup.standard(seed, DIVER);
        var start = new GameRun(setup).view().checkpoint();
        var route = new ArrayList<Integer>();
        for (int before = 0; before < depth; before++) route.add(0);
        route.add(branch);
        return GameRun.restore(moved(start, route), setup.itemPool(), setup.weaponPool());
    }

    /**
     * @param start Raum-Sicherung am Beginn eines Tauchgangs
     * @param route Abzweige bis einschliesslich des Zielraums
     * @return dieselbe Sicherung am Eingang des Zielraums
     */
    private static RunCheckpoint moved(RunCheckpoint start, List<Integer> route) {
        return new RunCheckpoint(
                start.seed(),
                start.cycle(),
                start.pressure(),
                route.size() - 1,
                route.getLast(),
                start.diver(),
                start.weapon(),
                start.weaponLevel(),
                start.module(),
                start.explorer(),
                start.health(),
                start.energy(),
                start.salvage(),
                start.repairKits(),
                start.items(),
                start.kills(),
                start.elapsed(),
                route,
                start.cores(),
                start.reviveUsed(),
                start.rushStacks(),
                start.healthPenalty(),
                start.bonusHealth(),
                start.level(),
                start.xp(),
                start.pendingLevelUps());
    }

    /**
     * @param site fester Raumeingang
     * @return Zeilen der Szene, je Sekunde eine
     */
    static List<String> scene(Site site) {
        var run = enter(site.seed(), site.depth(), site.branch());
        String label =
                GROUP
                        + " "
                        + site.kind().name()
                        + " startwert="
                        + site.seed()
                        + " "
                        + StateDigest.roomText(run.view().room(), run.view().cycle());
        if (run.view().fixtures().stream().noneMatch(fixture -> fixture.kind() == site.kind()))
            return List.of(label + " anlage-fehlt-im-raum");
        var watch =
                new Watch(site.kind(), new RenderPartsGoldenReel(label, FRAMES_PER_SECOND, "welt"));
        Replay.playFrames(
                run,
                Replay.Options.standard().withMaxSeconds(SCENE_SECONDS),
                1.0 / FRAMES_PER_SECOND,
                watch,
                watch);
        var lines = new ArrayList<>(watch.reel.lines());
        lines.add(label + " " + watch.paused(run));
        return lines;
    }

    /** Darstellung und Beobachter einer Szene: zeichnet jedes Bild und zählt mit. */
    private static final class Watch implements Replay.Stage, Replay.Observer {
        private final WorldRenderer renderer =
                new WorldRenderer(PixelFont.load(), new SpriteBank());
        private final Fixture.Kind kind;
        private final RenderPartsGoldenReel reel;
        private int visible;
        private int active;
        private int warning;

        Watch(Fixture.Kind kind, RenderPartsGoldenReel reel) {
            this.kind = kind;
            this.reel = reel;
        }

        @Override
        public double timeScale() {
            return renderer.timeScale();
        }

        @Override
        public void event(GameRun run, GameEvent event) {
            renderer.event(event, run, Settings.DEFAULT);
        }

        @Override
        public double takeHitStop() {
            return renderer.takeHitStop();
        }

        @Override
        public void draw(GameRun run, double frameSeconds) {
            renderer.update(frameSeconds, run, Settings.DEFAULT);
            renderer.render(run, Settings.DEFAULT, false);
        }

        @Override
        public void frame(GameRun run, Replay.Frame frame) {
            boolean seen = false;
            boolean acting = false;
            boolean warned = false;
            for (var fixture : run.view().fixtures()) {
                if (fixture.kind() != kind || !onScreen(fixture)) continue;
                seen = true;
                acting |= fixture.active();
                warned |= fixture.warning();
            }
            if (seen) visible++;
            if (acting) active++;
            if (warned) warning++;
            reel.mix(frame.timeScale());
            reel.mix(frame.hitStop());
            reel.note("im-bild=" + visible + " wirkt=" + active + " warnt=" + warning);
            reel.add(renderer.frame());
        }

        /**
         * Wechsel in ein Menü über dem Spiel: Effekte entfernen, ein Bild mit HUD zeichnen und
         * abdunkeln.
         *
         * @param run Tauchgang am Ende der Szene
         * @return Klartext mit dem Hash der Pixelwelt und der abgedunkelten Oberflächenebene
         */
        String paused(GameRun run) {
            renderer.clearEffects();
            renderer.update(1.0 / FRAMES_PER_SECOND, run, Settings.DEFAULT);
            renderer.render(run, Settings.DEFAULT, true);
            renderer.dim(MENU_DIM);
            return "menue-darueber welt="
                    + ArtGoldenSprites.frameText(renderer.frame())
                    + " oberflaeche="
                    + ArtGoldenSprites.frameText(renderer.ui());
        }

        private boolean onScreen(Fixture fixture) {
            double half = fixture.width() * RoomArt.PX / 2 + DRAW_MARGIN;
            double x = renderer.screenX(fixture.x());
            return x + half >= 0 && x - half <= WorldRenderer.W;
        }
    }
}
