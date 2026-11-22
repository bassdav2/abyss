package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.qa.golden.WorldFrameCatalog.Entry;
import ch.zhaw.abyss.qa.golden.WorldFrameCatalog.Gear;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;
import ch.zhaw.abyss.ui.render.SpriteBank;

import java.util.ArrayList;
import java.util.List;

/**
 * Bilder ausserhalb des Kampfes: das Boot im Titel, unter den Menüs, auf der Karte, im Auftakt und
 * im Abspann zu festen Zeiten, jeweils auch in ruhiger Darstellung, und die Meldungen der Anzeige
 * (kurze Meldungen, Banner, Raumkarten, Auftritt eines Wächters). Gezeichnet wird über dieselben
 * Zweige wie in der Spielschleife des Fensters.
 */
public final class WorldFrameStills {
    /** Art der Einheit am Anfang jeder Zeile mit dem Boot. */
    public static final String BOAT_UNIT = "boot";

    /** Art der Einheit am Anfang jeder Zeile mit Meldungen der Anzeige. */
    public static final String HUD_UNIT = "anzeige";

    /** Art der Einheit am Anfang der Zeile mit direkt aufgerufener Nachbearbeitung. */
    public static final String PIXEL_UNIT = "pixel";

    /** Bilder je Sekunde der Standbilder: die längste Bilddauer, die das Fenster zulässt. */
    private static final int RATE = 10;

    /** Gezeigte Sekunden des Titelbilds. */
    private static final double TITLE_SECONDS = 2;

    /** Gezeigte Sekunden des Titelbilds unter einem Menü. */
    private static final double MENU_SECONDS = 1.5;

    /** Dauer des Auftakts in Sekunden; das Fenster beendet ihn nach neun Sekunden. */
    private static final double INTRO_SECONDS = 9.2;

    /** Dauer des Abspanns in Sekunden, wie im Fenster. */
    private static final double ENDING_SECONDS = 10;

    /** Bilder der Karte je Position. */
    private static final int MAP_FRAMES = 4;

    /** Raumpositionen auf der Karte: Heck, Maschinendeck, Labor, Brücke. */
    private static final List<Integer> MAP_DEPTHS = List.of(0, 9, 16, 23);

    /** Bilder je Meldung der Anzeige: eine halbe Sekunde zum Einblenden. */
    private static final int MESSAGE_FRAMES = 5;

    /** Bilder für den Auftritt eines Wächters: Balken fahren ein, der Name blendet auf. */
    private static final int INTRO_FRAMES = 9;

    /** Dauer eines Banners der Anzeige in Sekunden. */
    private static final double BANNER_SECONDS = 2;

    /** Wiederholungen eines Satzes, mit denen eine Meldung breiter wird als ihre Kopfzeile. */
    private static final int LONG_TOAST_REPEATS = 8;

    /** Raumeingänge, deren Raumkarte einen Raumzustand meldet: Alarm, Leck, Stromausfall. */
    private static final List<Entry> CONDITION_ROOMS =
            List.of(
                    Entry.of(2, 21, 0, Gear.STARTER),
                    Entry.of(2, 2, 0, Gear.STARTER),
                    Entry.of(1, 2, 0, Gear.STARTER));

    /** Auslenkung des Welleneffekts in Pixeln: unter der Wirkschwelle und darüber. */
    private static final double[] RIPPLE_AMPLITUDES = {.3, 3};

    /** Zeitpunkt des Welleneffekts in Sekunden. */
    private static final double RIPPLE_TIME_SECONDS = 1.5;

    private final PixelFont font;
    private final SpriteBank bank;
    private final WorldFrameImages images;

    /**
     * @param font Pixelschrift
     * @param bank Grafikspeicher
     * @param images Ablage für Soll- und Ist-Bilder
     */
    public WorldFrameStills(PixelFont font, SpriteBank bank, WorldFrameImages images) {
        this.font = font;
        this.bank = bank;
        this.images = images;
    }

    /**
     * Zeichnet alle Bootsszenen und Meldungen.
     *
     * @return eine Zeile je Einheit
     */
    public List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(boat("", Settings.DEFAULT));
        lines.addAll(boat("-ruhig", WorldFrameCatalog.CALM));
        lines.add(map());
        lines.addAll(messages());
        lines.add(ripple());
        return lines;
    }

    private List<String> boat(String suffix, Settings settings) {
        return List.of(
                title(suffix, settings),
                menu(suffix, settings),
                intro(suffix, settings),
                ending(suffix, settings));
    }

    private String title(String suffix, Settings settings) {
        var stage = stage(settings);
        var track = track(BOAT_UNIT, "titel" + suffix);
        stage.hud().toast("Spielstand geladen", Pal.TEAL_5);
        for (int frame = 0; frame < frames(TITLE_SECONDS); frame++) {
            stage.drawTitle(1.0 / RATE, true);
            track.still(stage);
        }
        return track.line(stage, "");
    }

    private String menu(String suffix, Settings settings) {
        var stage = stage(settings);
        var track = track(BOAT_UNIT, "menue" + suffix);
        String sentence = "Vom Heck bis zur Brücke ".repeat(LONG_TOAST_REPEATS);
        stage.hud().toast("Kein gültiger Spielstand", Pal.TEAL_5);
        int frames = frames(MENU_SECONDS);
        for (int frame = 0; frame < frames; frame++) {
            if (frame == frames / 2)
                stage.hud().toast("ERFOLG: " + sentence + "· +3 KERNE", Pal.RUST_6);
            stage.drawTitle(1.0 / RATE, false);
            track.still(stage);
        }
        return track.line(stage, "");
    }

    private String intro(String suffix, Settings settings) {
        var stage = stage(settings);
        var track = track(BOAT_UNIT, "auftakt" + suffix);
        for (int frame = 0; frame <= frames(INTRO_SECONDS); frame++) {
            stage.drawIntro(1.0 / RATE, (double) frame / RATE);
            track.still(stage);
        }
        return track.line(stage, "");
    }

    private String ending(String suffix, Settings settings) {
        var stage = stage(settings);
        var track = track(BOAT_UNIT, "abspann" + suffix);
        stage.hud().toast("ERFOLG: Kapitän · +5 KERNE", Pal.RUST_6);
        for (int frame = 0; frame <= frames(ENDING_SECONDS); frame++) {
            stage.drawEnding(1.0 / RATE, (double) frame / RATE);
            track.still(stage);
        }
        return track.line(stage, "");
    }

    private String map() {
        var stage = stage(Settings.DEFAULT);
        var track = track(BOAT_UNIT, "karte");
        for (int depth : MAP_DEPTHS) {
            var run = Entry.of(0, depth, 0, Gear.STARTER).run();
            for (int frame = 0; frame < MAP_FRAMES; frame++) {
                stage.drawMap(run, 1.0 / RATE);
                track.still(stage);
            }
        }
        return track.line(stage, "");
    }

    /**
     * Meldungen der Anzeige über einem ruhigen Raum (Händlerin): Raumkarte des Raums, Banner in
     * beiden Schriftgrössen, kurze Meldungen bis zum Überlauf, Schrottzähler, Raumkarten mit
     * Raumzustand, Auftritt eines Wächters in beiden Schriftgrössen, dazwischen das Entfernen der
     * Meldungen.
     */
    private List<String> messages() {
        var stage = stage(Settings.DEFAULT);
        var run = Entry.of(0, 2, 1, Gear.STARTER).run();
        stage.begin(run);
        var hud = stage.hud();
        var lines = new ArrayList<String>();
        lines.add(shown(stage, run, "raumkarte", () -> {}, MESSAGE_FRAMES));
        lines.add(shown(stage, run, "alles-entfernt", hud::clear, MESSAGE_FRAMES));
        lines.add(shown(stage, run, "banner-lang", () -> longBanner(stage), MESSAGE_FRAMES));
        lines.add(shown(stage, run, "banner-kurz", () -> shortBanner(stage), MESSAGE_FRAMES));
        lines.add(shown(stage, run, "meldungen", () -> toasts(stage), MESSAGE_FRAMES));
        lines.add(shown(stage, run, "meldung-erneut", () -> repeatToast(stage), MESSAGE_FRAMES));
        lines.add(shown(stage, run, "schrott", () -> hud.pickup("SCRAP", 3), MESSAGE_FRAMES));
        lines.add(shown(stage, run, "meldungen-entfernt", hud::clearToasts, MESSAGE_FRAMES));
        for (var room : CONDITION_ROOMS)
            lines.add(
                    shown(
                            stage,
                            run,
                            "raumkarte-" + room.cycle() + "-" + room.depth(),
                            () -> hud.roomCard(room.run().view().room()),
                            MESSAGE_FRAMES));
        lines.add(shown(stage, run, "auftritt", () -> bossIntro(stage), INTRO_FRAMES));
        lines.add(shown(stage, run, "auftritt-lang", () -> longBossIntro(stage), INTRO_FRAMES));
        return lines;
    }

    private static void toasts(WorldFrameStage stage) {
        var hud = stage.hud();
        hud.toast("Erste Meldung", Pal.TEAL_5);
        hud.toast("Zweite Meldung", Pal.RUST_6);
        hud.toast("Dritte Meldung", Pal.GREEN_4);
        hud.toast("Vierte Meldung verdrängt die erste", Pal.RED_4);
        hud.toast(" ", Pal.RED_4);
        hud.toast(null, Pal.RED_4);
    }

    private static void repeatToast(WorldFrameStage stage) {
        stage.hud().toast("Zweite Meldung", Pal.TEAL_5);
    }

    private static void longBanner(WorldFrameStage stage) {
        stage.hud()
                .banner(
                        "EIN BANNER MIT SEHR LANGEM TITEL FÜR DIE KLEINE SCHRIFT",
                        "Ein Untertitel, der breiter ist als das Bild und deshalb in der kleinen"
                                + " Schrift erscheint, damit er noch ganz zu lesen ist",
                        Pal.RED_4,
                        BANNER_SECONDS);
    }

    private static void shortBanner(WorldFrameStage stage) {
        stage.hud().banner("KURZ", "", Pal.TEAL_5, BANNER_SECONDS);
    }

    private static void bossIntro(WorldFrameStage stage) {
        stage.hud().bossIntro(EnemyKind.EMPRESS.title(), "Licht am Grund des Abgrunds");
    }

    private static void longBossIntro(WorldFrameStage stage) {
        stage.hud()
                .bossIntro(
                        "Der Herr über die versunkene Brücke", "Ein Name für die kleine Schrift");
    }

    private String shown(
            WorldFrameStage stage, GameRun run, String name, Runnable message, int frames) {
        var track = track(HUD_UNIT, name);
        message.run();
        new WorldFrameScript(stage, track, 1.0 / RATE).play(run, frames, WorldFrameScript.IDLE);
        return track.line(stage, "");
    }

    /**
     * Welleneffekt der Nachbearbeitung über dem Titelbild. Die Darstellung benutzt ihn derzeit
     * nicht; er ist aber öffentlich und wird deshalb direkt festgehalten, einmal unter und einmal
     * über der Schwelle, ab der er wirkt.
     */
    private String ripple() {
        var stage = stage(Settings.DEFAULT);
        var track = track(PIXEL_UNIT, "welle");
        var post = new PostProcess(stage.picture().width(), stage.picture().height());
        for (double amplitude : RIPPLE_AMPLITUDES) {
            stage.drawTitle(1.0 / RATE, true);
            post.ripple(stage.picture(), RIPPLE_TIME_SECONDS, amplitude);
            track.still(stage);
        }
        return track.line(stage, "");
    }

    private WorldFrameStage stage(Settings settings) {
        return new WorldFrameStage(font, bank, settings, Cosmetics.DEFAULT);
    }

    private WorldFrameTrack track(String unit, String name) {
        return new WorldFrameTrack(unit + " " + name, unit + "-" + name, RATE, images);
    }

    private static int frames(double seconds) {
        return (int) Math.round(seconds * RATE);
    }
}
