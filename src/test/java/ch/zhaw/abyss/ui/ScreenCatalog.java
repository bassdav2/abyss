package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.qa.golden.Hash64;
import ch.zhaw.abyss.qa.golden.ScreenFixtures;
import ch.zhaw.abyss.qa.golden.ScreenFixtures.Entrance;
import ch.zhaw.abyss.qa.golden.ScreenState;
import ch.zhaw.abyss.ui.ScreenStage.View;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Katalog der Bildschirmzustände für die Solldatei der Bordsystem-Bilder. Jeder Zustand entsteht
 * auf einer frischen Bühne mit frischem Speicher, wird {@value #FRAMES} Bilder lang gezeichnet und
 * ergibt eine Zeile: Name, Ansicht, Lage des Tauchgangs, Hash des ersten Bildes (ruhender Aufbau)
 * und Hash über alle Bilder (Animationen, Einblenden, Meldungen).
 *
 * <p>Die Zustände decken jede Ansicht mit dem Profil des ersten Starts, mit gefülltem Profil und
 * mit abweichenden Einstellungen ab, dazu jede Raumart, die einen eigenen Bildschirm hat.
 */
final class ScreenCatalog {
    /** Bilder je Bildschirmzustand: eine halbe Sekunde bei 60 Bildern je Sekunde. */
    static final int FRAMES = 30;

    /**
     * Systemeigenschaft: Verzeichnis, in das der Katalog das letzte Bild jedes Zustands als PNG
     * schreibt. Hilft bei einer abweichenden Zeile: dieselbe Aufnahme auf dem Stand der Sollwerte
     * und auf dem geänderten Stand nebeneinanderlegen.
     */
    static final String PICTURES_PROPERTY = "abyss.golden.pictures";

    /** Namen der neun Reiter des Archivs in den Solldateien. */
    private static final String[] ARCHIVE_TABS = {
        "taucher",
        "waffen",
        "faehigkeiten",
        "bauplaene",
        "ausruestung",
        "aussehen",
        "sammlung",
        "erfolge",
        "synergien"
    };

    /** Namen der neun Reiter der Laufbahn in den Solldateien. */
    private static final String[] CAREER_TABS = {
        "tiefe",
        "arsenal",
        "abgrund",
        "mechanikerin",
        "harpunier",
        "schweisserin",
        "koloss",
        "funkerin",
        "waffenmeisterschaft"
    };

    /** Anteil der Integrität beim Betreten der Werkstatt, damit die Reparatur etwas bewirkt. */
    private static final double WORN_HEALTH = .4;

    private final PixelFont font = PixelFont.load();
    private final SpriteBank bank = new SpriteBank();
    private final List<String> lines = new ArrayList<>();

    private ScreenCatalog() {}

    /**
     * @return eine Zeile je Bildschirmzustand
     */
    static List<String> lines() {
        var catalog = new ScreenCatalog();
        catalog.menus("", ScreenFixtures.fresh());
        catalog.plainMenus();
        catalog.firstDive();
        catalog.rooms();
        catalog.routes();
        catalog.levelUps();
        catalog.overviews();
        catalog.outcomes();
        catalog.menus("voll-", ScreenFixtures.veteran());
        catalog.veteranDive();
        catalog.settingsVariants();
        return catalog.lines;
    }

    // ---------------------------------------------------------------------------------------------
    // Menüs ausserhalb des Tauchgangs
    // ---------------------------------------------------------------------------------------------

    /** Ansichten, deren Bild vom Profil abhängt. */
    private void menus(String prefix, Profile profile) {
        show(prefix + "titel", stage(profile), stage -> stage.open(View.TITLE));
        show(prefix + "vorbereitung", stage(profile), stage -> stage.open(View.LOADOUT));
        show(prefix + "garderobe", stage(profile), stage -> stage.open(View.WARDROBE));
        for (int tab = 0; tab < ARCHIVE_TABS.length; tab++) {
            int index = tab;
            show(
                    prefix + "archiv-" + ARCHIVE_TABS[tab],
                    stage(profile),
                    stage -> stage.openArchive(index));
        }
        for (int tab = 0; tab < CAREER_TABS.length; tab++) {
            int index = tab;
            show(
                    prefix + "laufbahn-" + CAREER_TABS[tab],
                    stage(profile),
                    stage -> stage.openCareer(index));
        }
    }

    /** Ansichten, die nur von den Einstellungen abhängen. */
    private void plainMenus() {
        var profile = ScreenFixtures.fresh();
        show("optionen", stage(profile), stage -> stage.open(View.SETTINGS));
        show("steuerung", stage(profile), stage -> stage.open(View.HELP));
    }

    // ---------------------------------------------------------------------------------------------
    // Erster Tauchgang mit dem Profil des ersten Starts
    // ---------------------------------------------------------------------------------------------

    private void firstDive() {
        show("pause", firstRoom(false), stage -> stage.open(View.PAUSE));
        show("ausruestung-leer", firstRoom(false), stage -> stage.open(View.INVENTORY));
        show("karte", firstRoom(false), stage -> stage.open(View.MAP));
        show("optionen-im-tauchgang", firstRoom(false), ScreenStage::openSettingsInGame);
        show("steuerung-im-tauchgang", firstRoom(false), ScreenStage::openHelpInGame);
        show("bergung", firstRoom(true), stage -> stage.open(View.REWARD));
        show("route", firstRoom(true), stage -> stage.open(View.ROUTE));
        show(
                "bergung-genommen",
                firstRoom(true),
                stage -> {
                    stage.service().take(stage.run().view().offers().getFirst());
                    stage.open(View.REWARD);
                });
        show(
                "titel-mit-spielstand",
                stage(ScreenFixtures.fresh(), ScreenFixtures.entrance().build()),
                stage -> stage.open(View.TITLE));
    }

    /** Bühne im ersten Raum eines neuen Tauchgangs, auf Wunsch nach dem Sichern des Raums. */
    private ScreenStage firstRoom(boolean cleared) {
        var stage = stage(ScreenFixtures.fresh());
        stage.startDive(Loadout.DEFAULT, ScreenFixtures.SEED);
        if (cleared) ScreenFixtures.fight(stage.service(), GameRun.Phase.ROOM_CLEARED);
        return stage;
    }

    // ---------------------------------------------------------------------------------------------
    // Räume mit eigenem Bildschirm
    // ---------------------------------------------------------------------------------------------

    private void rooms() {
        show("bergung-vorrat", in(RoomPlan.Kind.CACHE), stage -> stage.open(View.REWARD));
        show("haendlerin", in(RoomPlan.Kind.MERCHANT), stage -> stage.open(View.REWARD));
        show(
                "haendlerin-ohne-schrott",
                resumed(ScreenFixtures.entrance().inKind(RoomPlan.Kind.MERCHANT).salvage(0)),
                stage -> stage.open(View.REWARD));
        show("werkstatt", in(RoomPlan.Kind.WORKSHOP), stage -> stage.open(View.REWARD));
        var worn = ScreenFixtures.entrance().inKind(RoomPlan.Kind.WORKSHOP).health(WORN_HEALTH);
        show(
                "werkstatt-repariert",
                resumed(worn),
                stage -> {
                    stage.service().repair();
                    stage.open(View.REWARD);
                });
        show("kapelle", in(RoomPlan.Kind.SHRINE), stage -> stage.open(View.SHRINE));
        show(
                "kapelle-nach-handel",
                in(RoomPlan.Kind.SHRINE),
                stage -> {
                    stage.service().acceptDeal(stage.run().view().deals().getFirst());
                    stage.open(View.SHRINE);
                });
        var secondMarket =
                ScreenFixtures.halfSynergyEntrance()
                        .inRoom(room -> room.kind() == RoomPlan.Kind.MERCHANT && room.sector() > 0);
        show("haendlerin-synergie", resumed(secondMarket), stage -> stage.open(View.REWARD));
        show("bergung-elite", fought(RoomPlan.Kind.ELITE), stage -> stage.open(View.REWARD));
        show("bergung-waechter", fought(RoomPlan.Kind.BOSS), stage -> stage.open(View.REWARD));
    }

    /** Bühne am Eingang des ersten Raums dieser Art, mit einem starken Build. */
    private ScreenStage in(RoomPlan.Kind kind) {
        return resumed(ScreenFixtures.strongEntrance().inKind(kind));
    }

    /** Bühne im ersten Raum dieser Art, nachdem der Testspieler ihn gesichert hat. */
    private ScreenStage fought(RoomPlan.Kind kind) {
        var stage = in(kind);
        ScreenFixtures.fight(stage.service(), GameRun.Phase.ROOM_CLEARED);
        return stage;
    }

    private void routes() {
        route("route-zum-waechter", 0, room -> room.kind() == RoomPlan.Kind.BOSS);
        route(
                "route-raumzustand",
                0,
                room -> room.condition() != RoomCondition.NONE && room.threat() == Threat.NONE);
        route(
                "route-bedrohung",
                1,
                room -> room.threat() != Threat.NONE && room.condition() == RoomCondition.NONE);
        route(
                "route-bedrohung-und-raumzustand",
                1,
                room -> room.threat() != Threat.NONE && room.condition() != RoomCondition.NONE);
        route("route-zur-bruecke", 0, room -> room.kind() == RoomPlan.Kind.BRIDGE);
        route("route-zur-elite", 0, room -> room.kind() == RoomPlan.Kind.ELITE);
        show("route-zur-werkstatt", fought(RoomPlan.Kind.BOSS), stage -> stage.open(View.ROUTE));
    }

    /** Routenwahl in einem friedlichen Raum, die einen Raum mit der Bedingung anbietet. */
    private void route(String name, int cycle, Predicate<RoomPlan> wanted) {
        var entrance = ScreenFixtures.strongEntrance().cycle(cycle).beforeRoom(wanted);
        show(name, resumed(entrance), stage -> stage.open(View.ROUTE));
    }

    private void levelUps() {
        show(
                "stufenaufstieg",
                resumed(ScreenFixtures.entrance().pendingLevelUps(1)),
                stage -> stage.open(View.LEVEL_UP));
        show(
                "stufenaufstieg-mehrere",
                resumed(ScreenFixtures.strongEntrance().pendingLevelUps(3)),
                stage -> stage.open(View.LEVEL_UP));
        var partners =
                ScreenFixtures.halfSynergyEntrance()
                        .inKind(RoomPlan.Kind.SHRINE)
                        .pendingLevelUps(1);
        show("stufenaufstieg-synergie", resumed(partners), stage -> stage.open(View.LEVEL_UP));
        var fourCards =
                stage(
                        ScreenFixtures.chooser(),
                        ScreenFixtures.entrance().pendingLevelUps(1).build());
        fourCards.resumeDive();
        show("stufenaufstieg-vier-karten", fourCards, stage -> stage.open(View.LEVEL_UP));
        show(
                "stufenaufstieg-evolution",
                resumed(ScreenFixtures.evolutionEntrance().pendingLevelUps(1)),
                stage -> stage.open(View.LEVEL_UP));
    }

    private void overviews() {
        var strong = ScreenFixtures.strongEntrance();
        show("ausruestung-module", resumed(strong), stage -> stage.open(View.INVENTORY));
        var evolved =
                ScreenFixtures.evolutionEntrance()
                        .item(Item.STORM_BLADES, 1)
                        .item(Item.GLASS_HULL, 1);
        show("ausruestung-evolution", resumed(evolved), stage -> stage.open(View.INVENTORY));
        var crowded = ScreenFixtures.crowdedEntrance();
        show("ausruestung-zwei-zeilen", resumed(crowded), stage -> stage.open(View.INVENTORY));
        var threatened =
                ScreenFixtures.strongEntrance()
                        .cycle(1)
                        .inRoom(room -> room.threat() != Threat.NONE);
        show("pause-bedrohung", resumed(threatened), stage -> stage.open(View.PAUSE));
        show(
                "karte-zweiter-durchlauf",
                resumed(ScreenFixtures.strongEntrance().cycle(1).inKind(RoomPlan.Kind.BRIDGE)),
                stage -> stage.open(View.MAP));
    }

    // ---------------------------------------------------------------------------------------------
    // Auswertung
    // ---------------------------------------------------------------------------------------------

    private void outcomes() {
        var defeated = stage(ScreenFixtures.fresh());
        defeated.startDive(Loadout.DEFAULT, ScreenFixtures.SEED);
        ScreenFixtures.idle(defeated.service(), GameRun.Phase.DEFEAT);
        show("auswertung-niederlage", defeated, stage -> stage.open(View.OUTCOME));
        var doomed = resumed(ScreenFixtures.doomedEntrance());
        ScreenFixtures.idle(doomed.service(), GameRun.Phase.DEFEAT);
        show("auswertung-niederlage-mit-build", doomed, stage -> stage.open(View.OUTCOME));
        var won = in(RoomPlan.Kind.BRIDGE);
        ScreenFixtures.fight(won.service(), GameRun.Phase.VICTORY);
        show("auswertung-sieg", won, stage -> stage.open(View.OUTCOME));
        var bridge = ScreenFixtures.strongEntrance().inKind(RoomPlan.Kind.BRIDGE).build();
        var promoted = stage(ScreenFixtures.rising(), bridge);
        promoted.resumeDive();
        ScreenFixtures.fight(promoted.service(), GameRun.Phase.VICTORY);
        show("auswertung-sieg-mit-aufstiegen", promoted, stage -> stage.open(View.OUTCOME));
    }

    // ---------------------------------------------------------------------------------------------
    // Gefülltes Profil und abweichende Einstellungen
    // ---------------------------------------------------------------------------------------------

    private void veteranDive() {
        var veteran = ScreenFixtures.veteran();
        var started = stage(veteran);
        started.startDive(veteran.loadout(), ScreenFixtures.SEED);
        show("voll-ausruestung", started, stage -> stage.open(View.INVENTORY));
        var bridge =
                ScreenFixtures.strongEntrance()
                        .diver(DiverClass.HARPOONER)
                        .pressure(veteran.loadout().pressure())
                        .inKind(RoomPlan.Kind.BRIDGE);
        var won = stage(veteran, bridge.build());
        won.resumeDive();
        ScreenFixtures.fight(won.service(), GameRun.Phase.VICTORY);
        show("voll-auswertung-sieg", won, stage -> stage.open(View.OUTCOME));
        show(
                "voll-titel-mit-spielstand",
                stage(veteran, bridge.build()),
                stage -> stage.open(View.TITLE));
    }

    private void settingsVariants() {
        var contrary = ScreenFixtures.fresh().withSettings(ScreenFixtures.contrarySettings());
        show("abweichend-optionen", stage(contrary), stage -> stage.open(View.SETTINGS));
        show("abweichend-titel", stage(contrary), stage -> stage.open(View.TITLE));
        show("abweichend-vorbereitung", stage(contrary), stage -> stage.open(View.LOADOUT));
        var paused = stage(contrary, ScreenFixtures.strongEntrance().build());
        paused.resumeDive();
        show("abweichend-pause", paused, stage -> stage.open(View.PAUSE));
        var cleared = stage(contrary, ScreenFixtures.strongEntrance().build());
        cleared.resumeDive();
        ScreenFixtures.fight(cleared.service(), GameRun.Phase.ROOM_CLEARED);
        show("abweichend-bergung", cleared, stage -> stage.open(View.REWARD));
    }

    // ---------------------------------------------------------------------------------------------
    // Bühne und Zeile
    // ---------------------------------------------------------------------------------------------

    private ScreenStage stage(Profile profile) {
        return stage(profile, null);
    }

    private ScreenStage stage(Profile profile, RunCheckpoint checkpoint) {
        return new ScreenStage(new ScreenFixtures.Memory(profile, checkpoint), font, bank, true);
    }

    /** Bühne mit dem Profil des ersten Starts, die diesen Raumeingang fortgesetzt hat. */
    private ScreenStage resumed(Entrance entrance) {
        var stage = stage(ScreenFixtures.fresh(), entrance.build());
        stage.resumeDive();
        return stage;
    }

    private void show(String name, ScreenStage stage, Consumer<ScreenStage> open) {
        open.accept(stage);
        var all = new Hash64();
        long first = 0;
        for (int frame = 0; frame < FRAMES; frame++) {
            stage.frame();
            long picture = stage.pixels();
            if (frame == 0) first = picture;
            all.add(picture);
        }
        String pictures = System.getProperty(PICTURES_PROPERTY);
        if (pictures != null) stage.savePicture(Path.of(pictures, name + ".png"));
        var calls = stage.takeCalls();
        lines.add(
                String.format(
                        Locale.ROOT,
                        "%-34s ansicht=%-14s lage=%-52s bilder=%d erstes=%s alle=%s aufrufe=%s",
                        name,
                        stage.view().label(),
                        situation(stage),
                        FRAMES,
                        Hash64.hex(first),
                        all.hex(),
                        calls.isEmpty() ? ScreenState.NOTHING : String.join(";", calls)));
    }

    /** Raum und Phase des Tauchgangs als lesbarer Kontext der Zeile. */
    private static String situation(ScreenStage stage) {
        var state = stage.state();
        if (!state.containsKey("raum")) return ScreenState.NOTHING;
        return state.get("raum") + ";" + state.get("phase");
    }
}
