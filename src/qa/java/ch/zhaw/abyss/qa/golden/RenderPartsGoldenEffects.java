package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.Effects;
import ch.zhaw.abyss.ui.render.HudRenderer;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Teil des Golden-Master-Ziels «Renderer-Bausteine»: das Effektsystem und die Anzeige. Die Effekte
 * laufen nach einem festen Drehbuch (jede Partikelart, Ringe, Blitze, Texte, Nachbilder,
 * Explosionen, Lichtblitze, Flecken, Partikelbudget, Obergrenzen, Altern, Löschen) und werden in
 * jedem Bild gezeichnet; am Ende steht der Stand ihrer Zufallsquelle. Die Anzeige zeigt Meldungen,
 * Banner, Raumkarte, Auftritt eines Wächters und Tastenhinweise sowie das ganze HUD am Eingang
 * eines Raums.
 */
final class RenderPartsGoldenEffects {
    /** Gruppe der Zeilen zum Effektsystem. */
    private static final String EFFECTS = "effekte";

    /** Gruppe der Zeilen zur Anzeige. */
    private static final String HUD = "anzeige";

    /** Bilder je Abschnitt des Drehbuchs und je Zeile: eine halbe Sekunde. */
    private static final int SECTION_FRAMES = 30;

    /** Kameraversatz der Effektprobe in Pixeln, waagrecht und senkrecht. */
    private static final int CAMERA_X = 37, CAMERA_Y = 2;

    /** Mehr Aufrufe, als irgendeine Obergrenze des Effektsystems zulässt. */
    private static final int FLOOD = 100;

    /** Partikelzahl, die die Obergrenze des Effektsystems sicher überschreitet. */
    private static final int PARTICLE_FLOOD = 2000;

    /** Partikelbudget der ruhigen Darstellung. */
    private static final double CALM_BUDGET = .35;

    /** Startwert der Tauchgänge, deren Raumeingang die Anzeige zeigt. */
    private static final long HUD_SEED = 2024;

    /** Dauer eines Bildes der Meldungsprobe in Sekunden. */
    private static final double MESSAGE_STEP_SECONDS = .05;

    /** Bilder der Meldungsprobe: acht Sekunden, länger als jede Meldung lebt. */
    private static final int MESSAGE_FRAMES = 160;

    /** Bilder je Zeile der Meldungsprobe: eine Sekunde. */
    private static final int MESSAGE_SECTION = 20;

    /** Baustein einer Meldung, die breiter ist als die kompakte Darstellung. */
    private static final String LONG_TOAST = "Sehr lange Meldung. ";

    /** Wiederholungen des Bausteins, bis die Meldung gekürzt werden muss. */
    private static final int LONG_TOAST_REPEATS = 6;

    /** Raumposition des Raums, dessen Karte die Meldungsprobe zeigt. */
    private static final int CARD_DEPTH = 2;

    /** Raumposition des ersten Wächters. */
    private static final int GUARDIAN_DEPTH = 4;

    /** Zeit seit dem Betreten, zu der das HUD am Raumeingang gezeichnet wird, in Sekunden. */
    private static final double CARD_SECONDS = .5;

    private RenderPartsGoldenEffects() {}

    /**
     * @return alle Zeilen zu Effekten und Anzeige
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(effects());
        lines.addAll(messages());
        lines.addAll(hud());
        return lines;
    }

    /** Ein Abschnitt des Drehbuchs: löst zu Beginn Effekte aus. */
    @FunctionalInterface
    private interface Cue {
        /**
         * @param fx Effektsystem
         */
        void start(Effects fx);
    }

    private static List<String> effects() {
        var fx = new Effects();
        var stage = new EffectStage(fx);
        List<Cue> script =
                List.of(
                        RenderPartsGoldenEffects::everyParticle,
                        RenderPartsGoldenEffects::shapes,
                        RenderPartsGoldenEffects::explosions,
                        RenderPartsGoldenEffects::calmBudget,
                        RenderPartsGoldenEffects::floods,
                        RenderPartsGoldenEffects::nothing,
                        RenderPartsGoldenEffects::clearing);
        for (var cue : script) {
            cue.start(fx);
            for (int frame = 0; frame < SECTION_FRAMES; frame++) stage.frame();
        }
        var lines = new ArrayList<>(stage.reel.lines());
        lines.add(EFFECTS + " zufallsstand " + Hash64.hex(fx.random().nextLong()));
        return lines;
    }

    private static void everyParticle(Effects fx) {
        for (var kind : Effects.Kind.values())
            fx.burst(
                    kind,
                    40 + kind.ordinal() * 34,
                    150 - kind.ordinal() * 4,
                    7,
                    60 + kind.ordinal() * 9,
                    -Math.PI / 2 + kind.ordinal() * .2,
                    1.2,
                    Pal.prism(kind.ordinal() / 12.0));
    }

    private static void shapes(Effects fx) {
        fx.ring(120, 120, 4, 46, .4, Pal.TEAL_5);
        fx.ring(300, 90, 30, 6, .9, Pal.RED_4);
        fx.bolt(60, 60, 260, 170, .25, Pal.TEAL_6);
        fx.bolt(400, 40, 380, 200, .6, Pal.VIOLET_4);
        fx.text("128", 200, 100, .8, Pal.BONE, 1);
        fx.text("KRITISCH 1.2M", 260, 140, .45, Pal.RUST_6, 2);
        fx.ghost(PixelGoldenInputs.stencil(), 150, 170, false, Pal.TEAL_5, .25);
        fx.ghost(PixelGoldenInputs.stencil(), 180, 170, true, Pal.MYTHIC, .5);
        fx.ghost(null, 10, 10, false, Pal.WHITE, 1);
        fx.flash(240, 135, 90, Pal.WHITE, 1.6, .35);
        fx.decal(330, RoomArt.FLOOR, 30, 0xFF140E0C);
        fx.decal(90, RoomArt.FLOOR, 7, 0xFF9ACBE0);
    }

    private static void explosions(Effects fx) {
        fx.explosion(140, RoomArt.FLOOR - 6, 22, false);
        fx.explosion(330, 80, 16, true);
        fx.explosion(430, RoomArt.FLOOR - 2, 9, true);
    }

    private static void calmBudget(Effects fx) {
        fx.budget(CALM_BUDGET);
        everyParticle(fx);
        fx.explosion(240, 120, 18, false);
        fx.budget(1);
    }

    private static void floods(Effects fx) {
        fx.burst(Effects.Kind.SPARK, 240, 100, PARTICLE_FLOOD, 120, 0, Math.PI * 2, Pal.RUST_6);
        for (int index = 0; index < FLOOD; index++) {
            fx.ring(20 + index * 4, 60, 2, 10 + index % 7, .3 + index * .01, Pal.TEAL_4);
            fx.bolt(index * 5, 20, index * 5 + 12, 50 + index % 9, .2 + index * .01, Pal.RUST_7);
            fx.text("" + index, 30 + index * 4, 200 - index, .5 + index * .01, Pal.BONE, 1);
            fx.flash(index * 5, 130, 20, Pal.RED_4, .4, .2 + index * .01);
            fx.decal(index * 5, RoomArt.FLOOR, 6 + index % 5, 0xFF2A1208);
            fx.explosion(10 + index * 4.5, 40 + index, 3 + index % 4, index % 3 == 0);
        }
    }

    /** Abschnitt ohne neue Effekte: Die vorhandenen altern und verschwinden von selbst. */
    private static void nothing(Effects fx) {}

    private static void clearing(Effects fx) {
        fx.clear();
        fx.burst(Effects.Kind.STAR, 240, 135, 12, 90, 0, Math.PI * 2, Pal.MYTHIC);
        fx.text("LEER", 240, 60, .4, Pal.WHITE, 3);
    }

    /** Bildebenen der Effektprobe und die Folge je Bild: fortschreiben, zeichnen, beleuchten. */
    private static final class EffectStage {
        private final Effects fx;
        private final PixelFont font = PixelFont.load();
        private final Frame frame = new Frame(WorldRenderer.W, WorldRenderer.H);
        private final Frame emissive = new Frame(WorldRenderer.W, WorldRenderer.H);
        private final Frame texts = new Frame(WorldRenderer.UW, WorldRenderer.UH);
        private final LightMap lights =
                new LightMap(WorldRenderer.W, WorldRenderer.H, WorldRenderer.UI);
        private final RenderPartsGoldenReel reel =
                new RenderPartsGoldenReel(EFFECTS, SECTION_FRAMES, "bild", "leuchten", "texte");

        EffectStage(Effects fx) {
            this.fx = fx;
        }

        void frame() {
            fx.update(RenderPartsGolden.FRAME_SECONDS);
            frame.clear(Pal.DEEP);
            emissive.clear(0);
            texts.clear(0);
            fx.drawDecals(frame, CAMERA_X, CAMERA_Y);
            fx.draw(frame, emissive, CAMERA_X, CAMERA_Y);
            lights.ambient(Pal.WHITE, .5);
            fx.light(lights, CAMERA_X);
            lights.apply(frame, emissive, 0);
            fx.drawTexts(texts, font, CAMERA_X, CAMERA_Y, WorldRenderer.UI);
            reel.add(frame, emissive, texts);
        }
    }

    /**
     * Meldungen der Anzeige über einem Tauchgang am Raumeingang: jede Art, ihr Altern und ihr
     * gegenseitiges Verdrängen. Eine Ebene zeigt das ganze HUD, die andere nur die kurzen Meldungen
     * in beiden Darstellungen der Menüs.
     */
    private static List<String> messages() {
        var hud = new HudRenderer(PixelFont.load());
        var run = new GameRun(RunSetup.standard(HUD_SEED, DiverClass.values()[0]));
        var plan = new RoomGenerator(HUD_SEED, 0, 0).room(CARD_DEPTH, 1);
        var full = new Frame(HudRenderer.W, HudRenderer.H);
        var brief = new Frame(HudRenderer.W, HudRenderer.H);
        var reel = new RenderPartsGoldenReel(HUD + " meldungen", MESSAGE_SECTION, "hud", "kurz");
        for (int frame = 0; frame < MESSAGE_FRAMES; frame++) {
            announce(hud, frame, plan);
            hud.update(MESSAGE_STEP_SECONDS);
            full.clear(0);
            hud.draw(full, run, frame * MESSAGE_STEP_SECONDS);
            brief.clear(0);
            hud.drawMessagesOnly(brief);
            hud.drawMessagesCompact(brief);
            reel.add(full, brief);
        }
        var lines = new ArrayList<>(reel.lines());
        full.clear(0);
        hud.keyPrompt(full, "E", "ÖFFNEN", 200, 100);
        hud.keyPrompt(full, "LEERTASTE", "Weiter", 600, 300);
        lines.add(HUD + " tastenhinweis " + ArtGoldenSprites.frameText(full));
        return lines;
    }

    /** Löst zu festen Bildern Meldungen aus; die Bildnummern sind das Drehbuch der Probe. */
    private static void announce(HudRenderer hud, int frame, RoomPlan plan) {
        switch (frame) {
            case 0 -> {
                hud.toast("Strom wiederhergestellt", Pal.RUST_6);
                hud.toast(" ", Pal.WHITE);
                hud.toast(null, Pal.WHITE);
            }
            case 4 -> hud.toast("Zweite Meldung", Pal.TEAL_5);
            case 8 -> {
                hud.toast(LONG_TOAST.repeat(LONG_TOAST_REPEATS), Pal.RED_4);
                hud.toast("Die vierte Meldung verdrängt die erste", Pal.GREEN_4);
            }
            case 14 -> hud.toast("Zweite Meldung", Pal.TEAL_5);
            case 20 -> hud.banner("RAUM GESICHERT", "Weiter zum Schott", Pal.RUST_6, 1.2);
            case 30 -> hud.roomCard(plan);
            case 34 -> hud.banner("WARTET", "bis die Raumkarte verschwunden ist", Pal.TEAL_5, .5);
            case 100 -> hud.bossIntro("DER SCHOTTMEISTER", "Wächter der Hecksektion");
            case 106 -> hud.pickup("SCRAP", 3);
            case 112 -> {
                hud.toast("Vor dem Löschen", Pal.WHITE);
                hud.clearToasts();
                hud.toast("Nach dem Löschen", Pal.WHITE);
            }
            case 156 -> hud.clear();
            default -> {}
        }
    }

    /**
     * Das ganze HUD am Eingang eines Raums: je Klasse am Start mit Raumkarte, dazu ein Raum mit
     * Wächter.
     */
    private static List<String> hud() {
        var lines = new ArrayList<String>();
        for (var diver : DiverClass.values())
            lines.add(
                    hudLine(
                            "klasse=" + diver.name(),
                            new GameRun(RunSetup.standard(HUD_SEED, diver))));
        lines.add(
                hudLine("waechter", RenderPartsGoldenMachines.enter(HUD_SEED, GUARDIAN_DEPTH, 0)));
        return lines;
    }

    private static String hudLine(String label, GameRun run) {
        var hud = new HudRenderer(PixelFont.load());
        hud.roomCard(run.view().room());
        hud.update(CARD_SECONDS);
        var frame = new Frame(HudRenderer.W, HudRenderer.H);
        hud.draw(frame, run, CARD_SECONDS);
        return HUD
                + " raumeingang "
                + label
                + " "
                + StateDigest.roomText(run.view().room(), run.view().cycle())
                + " "
                + ArtGoldenSprites.frameText(frame);
    }
}
