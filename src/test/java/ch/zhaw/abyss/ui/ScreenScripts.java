package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.Hash64;
import ch.zhaw.abyss.qa.golden.ScreenFixtures;
import ch.zhaw.abyss.qa.golden.ScreenFixtures.Entrance;
import ch.zhaw.abyss.qa.golden.ScreenState;
import ch.zhaw.abyss.ui.ScreenStage.View;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Abläufe mit simulierten Eingaben auf den Bordsystem-Bildschirmen: Tastaturnavigation, Bestätigen,
 * Maus, Seed-Feld und Zifferntasten. Jede Eingabe ergibt eine Klartextzeile mit der Ansicht danach,
 * den ausgelösten Aufrufen an das Hauptfenster, den geänderten Werten von Profil, Speicher, Dienst
 * und Tauchgang, der Zahl der Bestätigungen und (in der Referenzstufe) dem Hash der Bilder.
 *
 * <p>Die Menüabläufe gibt es in zwei Fassungen: ohne Bild für die portable Stufe und mit Bild für
 * die Referenzstufe. Abläufe im Tauchgang hängen an der Simulation und gehören deshalb nur zur
 * Referenzstufe. Klickpunkte stehen als Bildpunkte in den Abläufen; sie sind Teil des geprüften
 * Verhaltens (ein verschobenes Bedienelement ändert die Zeile).
 *
 * <p>Jede Szene beginnt mit einem Bild ohne Eingabe: Erst das Ende des ersten Bildes legt den Fokus
 * fest, eine Bestätigung im ersten Bild verpufft (auch das hält ein Ablauf fest).
 */
final class ScreenScripts {
    private static final Gui.Nav UP = Gui.Nav.UP;
    private static final Gui.Nav DOWN = Gui.Nav.DOWN;
    private static final Gui.Nav LEFT = Gui.Nav.LEFT;
    private static final Gui.Nav RIGHT = Gui.Nav.RIGHT;

    /** Fester Rundgang mit den Pfeiltasten durch jede Ansicht. */
    private static final Gui.Nav[] TOUR = {
        DOWN, DOWN, RIGHT, RIGHT, UP, LEFT, DOWN, DOWN, DOWN, RIGHT, UP, UP, LEFT, LEFT
    };

    /** Bezeichnung des Bestätigens in den Zeilen. */
    private static final String CONFIRM = "bestaetigen";

    /** Bezeichnung des Bildes ohne Eingabe nach dem Öffnen einer Ansicht. */
    private static final String OPEN = "oeffnen";

    /** Hexadezimalziffern der gekürzten Einzel-Hashes mehrerer Bilder einer Zeile. */
    private static final int SHORT_HASH = 8;

    /** Zurück-Taste unten links in allen Menüs. */
    private static final Point BACK = new Point(86, 512);

    /** Haupttaste unten rechts in Garderobe, Einstellungen und Steuerung. */
    private static final Point APPLY = new Point(844, 511);

    /** Taste unten rechts in Bergung, Druckkapelle, Ausrüstung und Karte. */
    private static final Point LEAVE = new Point(864, 515);

    /** Stelle ohne Bedienelement. */
    private static final Point NOWHERE = new Point(480, 200);

    /** Startwert, den der Ablauf der Vorbereitung ins Seed-Feld tippt. */
    private static final long TYPED_SEED = 4242;

    /** Längster Startwert, den das Seed-Feld annimmt: zwölf Ziffern. */
    private static final long LONGEST_SEED = 424_299_999_999L;

    /** Datenkerne für die Spinde: reichen für zwei Klassen, die dritte bleibt zu teuer. */
    private static final int LOCKER_FUNDS = 40;

    /** Datenkerne für die Garderobe: reichen für drei Optionen, die vierte bleibt zu teuer. */
    private static final int WARDROBE_FUNDS = 10;

    /** Datenkerne für das Archiv: reichen für eine Freischaltung je Reiter und alle Ausrüstung. */
    private static final int ARCHIVE_FUNDS = 100;

    /** Schrott bei der Händlerin, der für ein Medkit und ein Modul reicht, nicht für mehr. */
    private static final int TIGHT_SALVAGE = 70;

    /** Schrott, der für alle Waren der Händlerin reicht. */
    private static final int AMPLE_SALVAGE = 400;

    /** Anteil der Integrität, bei dem Reparatur und Heilung etwas bewirken. */
    private static final double WORN_HEALTH = .4;

    /** Käufe hintereinander bei der Händlerin: vier Module, vier Medkits, dann ist alles voll. */
    private static final int MARKET_PURCHASES = 9;

    /** Schrott, der genau dem Preis des ersten Moduls der Händlerin entspricht. */
    private static final int EXACT_SALVAGE = 30;

    /** Zahl der Module im Build mit Evolution; so viele Schritte führen über jedes Modul. */
    private static final int EVOLVED_ITEMS = 6;

    /** Reiter des Archivs mit Freischaltungen; danach folgen Sammlung, Erfolge und Synergien. */
    private static final int UNLOCK_TABS = 6;

    /** Zahl aller Reiter des Archivs. */
    private static final int ARCHIVE_TABS = 9;

    /** Reiternummer weit ausserhalb jedes gültigen Bereichs. */
    private static final int OUT_OF_RANGE = 42;

    /** Zahl der Kippschalter in den Einstellungen. */
    private static final int TOGGLES = 5;

    /** Laufbahnerfahrung einer Klasse, mit der alle Knoten ihres Baums bezahlbar sind. */
    private static final long CAPSTONE_CLASS_XP = 24_400;

    /** Bildpunkt eines Klicks oder einer Mausbewegung. */
    private record Point(int x, int y) {
        String text() {
            return x + "," + y;
        }
    }

    private final boolean pictures;
    private final PixelFont font = PixelFont.load();
    private final SpriteBank bank = new SpriteBank();
    private final List<String> lines = new ArrayList<>();
    private ScreenStage stage;
    private String scene;
    private Runnable opener;
    private int number;
    private Map<String, String> before;

    private ScreenScripts(boolean pictures) {
        this.pictures = pictures;
    }

    /**
     * @param pictures {@code true} zeichnet den Hintergrund und nimmt die Hashes der Bilder auf
     * @return Zeilen der Abläufe in den Menüs ausserhalb des Tauchgangs
     */
    static List<String> menus(boolean pictures) {
        var scripts = new ScreenScripts(pictures);
        scripts.title();
        scripts.titleVariants();
        scripts.loadout();
        scripts.loadoutPurchases();
        scripts.loadoutVeteran();
        scripts.loadoutCorrections();
        if (!pictures) scripts.loadoutDaily();
        scripts.wardrobe();
        scripts.wardrobePurchases();
        scripts.archive();
        scripts.archivePurchases();
        scripts.tabLimits();
        scripts.career();
        scripts.careerVeteran();
        scripts.settings();
        scripts.help();
        return scripts.lines;
    }

    /**
     * @return Zeilen der Abläufe auf den Bildschirmen im Tauchgang, mit Bild
     */
    static List<String> dive() {
        var scripts = new ScreenScripts(true);
        scripts.pause();
        scripts.reward();
        scripts.merchant();
        scripts.workshop();
        scripts.shrine();
        scripts.route();
        scripts.levelUp();
        scripts.overviews();
        scripts.outcome();
        scripts.modalsInGame();
        return scripts.lines;
    }

    // ---------------------------------------------------------------------------------------------
    // Titel
    // ---------------------------------------------------------------------------------------------

    private void title() {
        scene("titel", stage(ScreenFixtures.fresh()), View.TITLE);
        walk();
        walk(RIGHT);
        walk(RIGHT, RIGHT);
        walk(RIGHT, RIGHT, RIGHT);
        walk(RIGHT, RIGHT, RIGHT, RIGHT);
        walk(LEFT);
        walk(UP);
        walk(DOWN);
        walk(DOWN, RIGHT);
        walk(DOWN, RIGHT, RIGHT);
        walk(DOWN, RIGHT, RIGHT, UP);
        walk(DOWN, UP);
        opener.run();
        act("bestaetigen-im-ersten-bild", confirm());
        act("maus(650,462),bestaetigen", hover(new Point(650, 462)), confirm());
        reopen();
        click(new Point(511, 462));
        reopen();
        click(NOWHERE);
        tour();
    }

    private void titleVariants() {
        scene(
                "titel-mit-spielstand",
                stage(ScreenFixtures.fresh(), ScreenFixtures.entrance().build()),
                View.TITLE);
        walk();
        walk(RIGHT);
        walk(LEFT);
        walk(RIGHT, RIGHT, RIGHT, RIGHT);
        walk(DOWN);
        tour();
        scene("titel-voll", stage(ScreenFixtures.veteran()), View.TITLE);
        walk(DOWN);
        tour();
    }

    // ---------------------------------------------------------------------------------------------
    // Vorbereitung
    // ---------------------------------------------------------------------------------------------

    /** Klickpunkt des Spinds einer Klasse. */
    private static Point locker(DiverClass diver) {
        return new Point(73 + diver.ordinal() * 122, 160);
    }

    /** Klickpunkt des linken ({@code -1}) oder rechten ({@code 1}) Pfeils eines Wahlschalters. */
    private static Point selector(int column, int direction) {
        return new Point(16 + column * 312 + (direction < 0 ? 14 : 290), 309);
    }

    private static final Point EXPLORER = new Point(60, 392);
    private static final Point SEED_FIELD = new Point(190, 434);
    private static final Point DAILY = new Point(462, 435);
    private static final Point TO_WARDROBE = new Point(262, 510);
    private static final Point DIVE = new Point(792, 424);

    private void loadout() {
        scene("vorbereitung", stage(ScreenFixtures.fresh()), View.LOADOUT);
        act(CONFIRM, confirm());
        click(SEED_FIELD);
        act("tippen(42a4-2)", type("42a4-2"));
        act("loeschen", erase());
        act("tippen(2)", type("2"));
        stage.expectSeed(TYPED_SEED);
        click(DIVE);
        act("tippen(99999999999999)", type("99999999999999"));
        click(DIVE);
        click(SEED_FIELD);
        act("tippen(99999999999999)", type("99999999999999"));
        stage.expectSeed(LONGEST_SEED);
        click(DIVE);
        click(locker(DiverClass.HARPOONER));
        click(selector(0, 1));
        click(DIVE);
        click(selector(0, -1));
        click(selector(0, -1));
        click(selector(1, 1));
        click(selector(2, 1));
        click(EXPLORER);
        click(DIVE);
        click(BACK);
        reopen();
        click(TO_WARDROBE);
        click(BACK);
        tour();
        act(CONFIRM, confirm());
    }

    private void loadoutPurchases() {
        scene("vorbereitung-kauf", stage(ScreenFixtures.funded(LOCKER_FUNDS)), View.LOADOUT);
        click(locker(DiverClass.HARPOONER));
        click(DIVE);
        click(locker(DiverClass.TITAN));
        click(locker(DiverClass.SPARK));
        click(locker(DiverClass.MECHANIC));
        click(DIVE);
        click(locker(DiverClass.TITAN));
        act("weg=HOCH,HOCH,bestaetigen", key(UP), key(UP), confirm());
        act("weg=LINKS,bestaetigen", key(LEFT), confirm());
        click(DIVE);
        click(BACK);
    }

    private void loadoutVeteran() {
        scene("vorbereitung-voll", stage(ScreenFixtures.veteran()), View.LOADOUT);
        for (int column = 0; column < 3; column++) {
            click(selector(column, 1));
            click(DIVE);
            click(selector(column, 1));
            click(DIVE);
            for (int turn = 0; turn < 3; turn++) click(selector(column, -1));
            click(DIVE);
        }
        click(locker(DiverClass.WELDER));
        click(locker(DiverClass.SPARK));
        click(DIVE);
        tour();
        act(CONFIRM, confirm());
        click(BACK);
    }

    private void loadoutCorrections() {
        var foreign = new Loadout(DiverClass.SPARK, Weapon.TESLA, ActiveModule.DRONE, 4, true);
        scene(
                "vorbereitung-fremde-klasse",
                stage(ScreenFixtures.withLoadout(ScreenFixtures.fresh(), foreign)),
                View.LOADOUT);
        click(BACK);
        var locked =
                new Loadout(DiverClass.MECHANIC, Weapon.SCYTHE, ActiveModule.OVERDRIVE, 0, false);
        scene(
                "vorbereitung-fremde-ausruestung",
                stage(ScreenFixtures.withLoadout(ScreenFixtures.fresh(), locked)),
                View.LOADOUT);
        click(BACK);
        var deep = new Loadout(DiverClass.HARPOONER, Weapon.GRAPPLE, ActiveModule.CRYO, 4, false);
        scene(
                "vorbereitung-druck-eins-zu-hoch",
                stage(ScreenFixtures.withLoadout(ScreenFixtures.veteran(), deep)),
                View.LOADOUT);
        click(BACK);
    }

    /** Tagestauchgang: Der Startwert hängt vom Kalendertag ab und erscheint nur als Bezeichnung. */
    private void loadoutDaily() {
        scene("vorbereitung-tagestauchgang", stage(ScreenFixtures.fresh()), View.LOADOUT);
        stage.nameSeed(GameService.dailySeed(LocalDate.now()), "tagestauchgang");
        click(DAILY);
        stage.nameSeed(GameService.dailySeed(LocalDate.now()), "tagestauchgang");
        click(DIVE);
    }

    // ---------------------------------------------------------------------------------------------
    // Garderobe
    // ---------------------------------------------------------------------------------------------

    /** Klickpunkt eines Pfeils des Wahlschalters einer Kategorie; rechts je nach Breite. */
    private static Point look(int category, int direction, boolean owned) {
        int x = direction < 0 ? 382 : owned ? 930 : 718;
        return new Point(x, 111 + category * 94);
    }

    /** Klickpunkt der Kauftaste einer gesperrten Option. */
    private static Point lookPurchase(int category) {
        return new Point(840, 121 + category * 94);
    }

    private void wardrobe() {
        scene("garderobe", stage(ScreenFixtures.fresh()), View.WARDROBE);
        act("RECHTS", key(RIGHT));
        click(APPLY);
        reopen();
        act("RECHTS", key(RIGHT));
        click(lookPurchase(0));
        click(APPLY);
        act("LINKS x2", key(LEFT), key(LEFT));
        click(APPLY);
        reopen();
        click(look(3, -1, true));
        click(APPLY);
        reopen();
        click(look(1, 1, true));
        click(look(1, 1, true));
        click(look(1, 1, false));
        click(look(1, 1, false));
        click(APPLY);
        tour();
        click(BACK);
        scene("garderobe-aus-vorbereitung", stage(ScreenFixtures.veteran()), View.LOADOUT);
        click(TO_WARDROBE);
        click(look(0, 1, true));
        click(look(0, 1, false));
        click(look(0, 1, false));
        click(APPLY);
    }

    private void wardrobePurchases() {
        scene("garderobe-kauf", stage(ScreenFixtures.funded(WARDROBE_FUNDS)), View.WARDROBE);
        click(look(0, 1, true));
        click(look(0, 1, true));
        click(look(0, 1, false));
        click(look(0, -1, false));
        click(lookPurchase(0));
        click(look(1, -1, true));
        click(lookPurchase(1));
        click(look(2, 1, true));
        click(look(2, 1, true));
        click(lookPurchase(2));
        click(look(3, 1, true));
        click(look(3, 1, true));
        click(lookPurchase(3));
        click(APPLY);
        click(look(3, -1, false));
        click(APPLY);
    }

    // ---------------------------------------------------------------------------------------------
    // Archiv
    // ---------------------------------------------------------------------------------------------

    /** Klickpunkt eines Reiters des Archivs. */
    private static Point archiveTab(int tab) {
        return new Point(112, 97 + tab * 44);
    }

    /** Klickpunkt einer Karte im Raster der Freischaltungen. */
    private static Point archiveCard(int slot) {
        return new Point(312 + (slot % 4) * 180, 101 + (slot / 4) * 56);
    }

    private void archive() {
        scene("archiv-ohne-kerne", stage(ScreenFixtures.fresh()), () -> stage.openArchive(0));
        click(archiveCard(0));
        act("weg=RECHTS,bestaetigen", key(RIGHT), confirm());
        tour();
        click(BACK);
        scene("archiv-voll", stage(ScreenFixtures.veteran()), () -> stage.openArchive(7));
        tour();
        click(archiveTab(0));
        click(archiveCard(0));
        click(archiveCard(2));
        click(archiveCard(3));
        click(BACK);
    }

    private void archivePurchases() {
        scene(
                "archiv-kauf",
                stage(ScreenFixtures.funded(ARCHIVE_FUNDS)),
                () -> stage.openArchive(0));
        for (int tab = 0; tab < UNLOCK_TABS; tab++) {
            click(archiveTab(tab));
            click(archiveCard(0));
            click(archiveCard(0));
        }
        click(archiveTab(4));
        click(archiveCard(2));
        click(archiveCard(1));
        click(archiveCard(2));
        click(archiveCard(3));
        click(archiveCard(4));
        for (int tab = UNLOCK_TABS; tab < ARCHIVE_TABS; tab++) {
            click(archiveTab(tab));
            act(
                    "weg=RECHTS,RECHTS,RUNTER,bestaetigen",
                    key(RIGHT),
                    key(RIGHT),
                    key(DOWN),
                    confirm());
        }
        click(archiveTab(1));
        act("weg=HOCH,bestaetigen,RECHTS,RECHTS,bestaetigen", archiveKeys());
    }

    /** Reiter ausserhalb des gültigen Bereichs landen auf dem ersten oder letzten Reiter. */
    private void tabLimits() {
        scene(
                "archiv-reitergrenzen",
                stage(ScreenFixtures.funded(ARCHIVE_FUNDS)),
                () -> stage.openArchive(-OUT_OF_RANGE));
        click(archiveCard(0));
        stage.openArchive(OUT_OF_RANGE);
        act(OPEN);
        click(archiveCard(0));
        scene(
                "laufbahn-reitergrenzen",
                stage(ScreenFixtures.veteran()),
                () -> stage.openCareer(-OUT_OF_RANGE));
        click(node(2, 2));
        click(BUY_NODE);
        stage.openCareer(OUT_OF_RANGE);
        act(OPEN);
        click(node(0, 0));
        click(BUY_NODE);
    }

    /** Einen Reiter höher, öffnen, in die zweite Karte gehen, kaufen. */
    private Runnable[] archiveKeys() {
        return new Runnable[] {key(UP), confirm(), key(RIGHT), key(RIGHT), confirm()};
    }

    // ---------------------------------------------------------------------------------------------
    // Laufbahn
    // ---------------------------------------------------------------------------------------------

    /** Klickpunkt eines Reiters der Laufbahn. */
    private static Point careerTab(int tab) {
        return new Point(64 + tab * 104, 77);
    }

    /** Klickpunkt eines Knotens nach Spalte und Zeile im Baum. */
    private static Point node(int column, int row) {
        return new Point(96 + column * 154, 155 + row * 82);
    }

    private static final Point BUY_NODE = new Point(836, 448);

    private void career() {
        scene("laufbahn", stage(ScreenFixtures.fresh()), () -> stage.openCareer(0));
        click(node(0, 0));
        click(BUY_NODE);
        click(careerTab(1));
        click(node(0, 0));
        click(BUY_NODE);
        click(careerTab(8));
        tour();
        click(BACK);
        scene("laufbahn-waffe", stage(capstoneReady()), () -> stage.openCareer(3));
        click(node(3, 1));
        click(BUY_NODE);
        click(BACK);
        stage.open(View.LOADOUT);
        act(OPEN);
        click(selector(0, -1));
        click(BACK);
    }

    private void careerVeteran() {
        scene("laufbahn-voll", stage(ScreenFixtures.veteran()), () -> stage.openCareer(0));
        click(node(2, 2));
        click(BUY_NODE);
        click(BUY_NODE);
        click(node(3, 2));
        click(BUY_NODE);
        click(careerTab(3));
        click(node(1, 2));
        click(BUY_NODE);
        click(node(2, 0));
        click(BUY_NODE);
        click(careerTab(6));
        click(node(0, 0));
        click(BUY_NODE);
        tour();
        act(CONFIRM, confirm());
        walk(RIGHT, RIGHT, DOWN, DOWN);
        act(
                "weg=RECHTS x4,RUNTER x2,bestaetigen",
                join(repeat(key(RIGHT), 4), key(DOWN), key(DOWN), confirm()));
    }

    /** Profil, dessen Mechanikerin alle Knoten ihres Baums ausser dem Schlussknoten besitzt. */
    private static Profile capstoneReady() {
        var career =
                new Career(
                        0,
                        Map.of(DiverClass.MECHANIC, CAPSTONE_CLASS_XP),
                        Map.of(),
                        Set.of("m.1", "m.2", "m.3", "m.4", "m.5", "m.6", "m.7"));
        ScreenFixtures.requireStableBonus(career);
        return ScreenFixtures.withCareer(ScreenFixtures.fresh(), career);
    }

    // ---------------------------------------------------------------------------------------------
    // Einstellungen und Steuerung
    // ---------------------------------------------------------------------------------------------

    /** Punkt auf einem der drei Regler bei einem Anteil seiner Länge. */
    private static Point slider(int index, double share) {
        return new Point(420 + (int) Math.round(share * 299), 113 + index * 38);
    }

    /** Klickpunkt eines der fünf Kippschalter. */
    private static Point toggle(int index) {
        return new Point(170, 246 + index * 40);
    }

    private void settings() {
        scene("optionen", stage(ScreenFixtures.fresh()), View.SETTINGS);
        act("LINKS", key(LEFT));
        click(APPLY);
        reopen();
        act("RECHTS x8", repeat(key(RIGHT), 8));
        act("weg=RUNTER,LINKS x10", join(key(DOWN), repeat(key(LEFT), 10)));
        act("weg=RUNTER,RECHTS", key(DOWN), key(RIGHT));
        click(APPLY);
        reopen();
        for (int index = 0; index < TOGGLES; index++) {
            click(toggle(index));
            click(APPLY);
            reopen();
        }
        act("weg=RUNTER x3,bestaetigen", join(repeat(key(DOWN), 3), confirm()));
        act("weg=RUNTER,bestaetigen", key(DOWN), confirm());
        click(BACK);
        reopen();
        drag(slider(0, .25), slider(0, .9), slider(0, 1.2));
        drag(slider(1, .5), slider(1, -.2));
        click(slider(2, .33));
        click(APPLY);
        tour();
        act(CONFIRM, confirm());
    }

    private void help() {
        scene("steuerung", stage(ScreenFixtures.fresh()), View.HELP);
        tour();
        act(CONFIRM, confirm());
        reopen();
        click(APPLY);
    }

    // ---------------------------------------------------------------------------------------------
    // Im Tauchgang: Pause, Bergung, Schwarzmarkt, Werkstatt, Druckkapelle
    // ---------------------------------------------------------------------------------------------

    private void pause() {
        dive("pause", ScreenFixtures.strongEntrance(), View.PAUSE);
        walk();
        walk(DOWN);
        walk(DOWN, DOWN);
        walk(DOWN, DOWN, DOWN);
        walk(DOWN, DOWN, DOWN, DOWN);
        walk(DOWN, DOWN, DOWN, DOWN, DOWN);
        walk(UP);
        tour();
    }

    /** Klickpunkt einer grossen Karte, wenn so viele Karten nebeneinander liegen. */
    private static Point card(int index, int count) {
        int width = count >= 4 ? 208 : 236;
        int gap = count >= 4 ? 14 : 22;
        int left = 480 - (count * width + (count - 1) * gap) / 2;
        return new Point(left + index * (width + gap) + width / 2, 270);
    }

    /** Klickpunkt einer kleinen Karte im Raster von Schwarzmarkt und Werkstatt. */
    private static Point shopCard(int index) {
        return new Point(129 + (index % 4) * 234, 156 + (index / 4) * 182);
    }

    private void reward() {
        fought("bergung", ScreenFixtures.strongEntrance(), View.REWARD);
        tour();
        walk(RIGHT);
        walk();
        fought("bergung-ziffer", ScreenFixtures.strongEntrance(), View.REWARD);
        act("ziffer(0)", digit(-1));
        act("ziffer(8)", digit(7));
        act("ziffer(3)", digit(2));
        reopen();
        act("ziffer(1)", digit(0));
        click(LEAVE);
        fought("bergung-maus", ScreenFixtures.strongEntrance(), View.REWARD);
        act("maus(" + card(2, 3).text() + ")", hover(card(2, 3)));
        act(CONFIRM, confirm());
        var cache = ScreenFixtures.strongEntrance().inKind(RoomPlan.Kind.CACHE);
        dive("bergung-vorrat", cache, View.REWARD);
        click(card(0, 1));
    }

    private void merchant() {
        var market = ScreenFixtures.strongEntrance().inKind(RoomPlan.Kind.MERCHANT);
        dive("haendlerin", market.salvage(TIGHT_SALVAGE), View.REWARD);
        click(shopCard(4));
        click(shopCard(0));
        click(shopCard(0));
        act("ziffer(1)", digit(0));
        act("ziffer(9)", digit(8));
        tour();
        click(LEAVE);
        dive("haendlerin-passend", market.salvage(EXACT_SALVAGE), View.REWARD);
        click(shopCard(0));
        click(shopCard(0));
        dive(
                "haendlerin-reich",
                market.salvage(AMPLE_SALVAGE).repairKits(0).health(WORN_HEALTH),
                View.REWARD);
        for (int purchase = 0; purchase < MARKET_PURCHASES; purchase++) click(shopCard(0));
        click(LEAVE);
    }

    private void workshop() {
        var bench =
                ScreenFixtures.strongEntrance().inKind(RoomPlan.Kind.WORKSHOP).health(WORN_HEALTH);
        dive("werkstatt", bench, View.REWARD);
        stage.service().repair();
        act("reparatur");
        click(shopCard(0));
        click(shopCard(1));
        click(shopCard(2));
        act("ziffer(1)", digit(0));
        click(LEAVE);
    }

    /** Klickpunkt eines Handels der Druckkapelle bei drei Angeboten. */
    private static Point deal(int index) {
        return new Point(192 + index * 288, 266);
    }

    private void shrine() {
        var chapel = ScreenFixtures.strongEntrance().inKind(RoomPlan.Kind.SHRINE);
        dive("kapelle", chapel, View.SHRINE);
        tour();
        act("ziffer(0)", digit(-1));
        act("ziffer(9)", digit(8));
        act("ziffer(1)", digit(0));
        reopen();
        click(deal(1));
        act("ziffer(2)", digit(1));
        click(LEAVE);
        dive("kapelle-ohne-mittel", chapel.salvage(0).repairKits(0), View.SHRINE);
        act("ziffer(2)", digit(1));
        click(deal(1));
        click(deal(2));
        dive("kapelle-tastatur", chapel.salvage(120).repairKits(2), View.SHRINE);
        walk(RIGHT);
    }

    // ---------------------------------------------------------------------------------------------
    // Im Tauchgang: Route, Levelaufstieg, Übersichten, Auswertung
    // ---------------------------------------------------------------------------------------------

    /** Klickpunkt einer Karte der Routenwahl bei zwei Räumen. */
    private static Point routeCard(int index) {
        return new Point(248 + index * 464, 290);
    }

    private static final Point STAY = new Point(136, 516);

    private void route() {
        var crossing = ScreenFixtures.strongEntrance().inKind(RoomPlan.Kind.CACHE);
        dive("route", crossing, View.ROUTE);
        tour();
        click(STAY);
        reopen();
        act("ziffer(0)", digit(-1));
        act("ziffer(6)", digit(5));
        act("ziffer(2)", digit(1));
        dive("route-tastatur", crossing, View.ROUTE);
        walk();
        dive("route-maus", crossing, View.ROUTE);
        click(routeCard(1));
        var guarded =
                ScreenFixtures.strongEntrance().beforeRoom(r -> r.kind() == RoomPlan.Kind.BOSS);
        dive("route-zum-waechter", guarded, View.ROUTE);
        act("ziffer(2)", digit(1));
        act("ziffer(1)", digit(0));
    }

    private void levelUp() {
        var pending = ScreenFixtures.strongEntrance().pendingLevelUps(2);
        dive("stufenaufstieg", pending, View.LEVEL_UP);
        tour();
        act("ziffer(0)", digit(-1));
        act("ziffer(9)", digit(8));
        act(CONFIRM, confirm());
        act("ziffer(2)", digit(1));
        var four = ScreenFixtures.entrance().pendingLevelUps(1).build();
        var value = stage(ScreenFixtures.chooser(), four);
        GameRun run = value.resumeDive();
        scene("stufenaufstieg-vier-karten", value, () -> boardAndOpen(run, View.LEVEL_UP));
        click(card(3, 4));
        var evolution = ScreenFixtures.evolutionEntrance().pendingLevelUps(1);
        dive("stufenaufstieg-evolution", evolution, View.LEVEL_UP);
        click(card(0, 3));
    }

    private void overviews() {
        dive("ausruestung", ScreenFixtures.strongEntrance(), View.INVENTORY);
        tour();
        act(CONFIRM, confirm());
        reopen();
        click(LEAVE);
        var evolved =
                ScreenFixtures.evolutionEntrance()
                        .item(Item.STORM_BLADES, 1)
                        .item(Item.GLASS_HULL, 1);
        dive("ausruestung-evolution", evolved, View.INVENTORY);
        act("weg=RECHTS x6", repeat(key(RIGHT), EVOLVED_ITEMS));
        dive("ausruestung-zwei-zeilen", ScreenFixtures.crowdedEntrance(), View.INVENTORY);
        tour();
        dive("ausruestung-leer", ScreenFixtures.entrance(), View.INVENTORY);
        act(CONFIRM, confirm());
        dive("karte", ScreenFixtures.strongEntrance(), View.MAP);
        tour();
        act(CONFIRM, confirm());
    }

    private void outcome() {
        decided("auswertung-niederlage", ScreenFixtures.doomedEntrance(), GameRun.Phase.DEFEAT);
        walk();
        walk(LEFT);
        walk(LEFT, LEFT);
        walk(LEFT, LEFT, LEFT);
        tour();
        var bridge = ScreenFixtures.strongEntrance().inKind(RoomPlan.Kind.BRIDGE);
        decided("auswertung-sieg", bridge, GameRun.Phase.VICTORY);
        walk();
        walk(LEFT, LEFT);
        tour();
    }

    private void modalsInGame() {
        dive("optionen-im-tauchgang", ScreenFixtures.strongEntrance(), View.PAUSE);
        walk(DOWN, DOWN, DOWN);
        act(OPEN);
        act("LINKS", key(LEFT));
        click(toggle(2));
        click(APPLY);
        walk(DOWN, DOWN, DOWN);
        click(BACK);
        walk(DOWN, DOWN, DOWN, DOWN);
        act(OPEN);
        act(CONFIRM, confirm());
    }

    // ---------------------------------------------------------------------------------------------
    // Szenen
    // ---------------------------------------------------------------------------------------------

    private ScreenStage stage(Profile profile) {
        return stage(profile, null);
    }

    private ScreenStage stage(Profile profile, RunCheckpoint checkpoint) {
        return new ScreenStage(
                new ScreenFixtures.Memory(profile, checkpoint), font, bank, pictures);
    }

    private void scene(String name, ScreenStage value, View view) {
        scene(name, value, () -> stage.open(view));
    }

    /**
     * Beginnt eine Szene: öffnet die Ansicht, schreibt den Ausgangszustand als Kopfzeile und
     * zeichnet das erste Bild ohne Eingabe.
     */
    private void scene(String name, ScreenStage value, Runnable open) {
        stage = value;
        scene = name;
        opener = open;
        number = 0;
        opener.run();
        before = stage.state();
        lines.add("== " + name + ": " + ScreenState.text(before));
        act(OPEN);
    }

    /** Szene im Tauchgang am Raumeingang, mit dem Profil des ersten Starts. */
    private void dive(String name, Entrance entrance, View view) {
        var value = stage(ScreenFixtures.fresh(), entrance.build());
        GameRun run = value.resumeDive();
        scene(name, value, () -> boardAndOpen(run, view));
    }

    /** Szene in der Bergung, nachdem der Testspieler den Raum gesichert hat. */
    private void fought(String name, Entrance entrance, View view) {
        var value = stage(ScreenFixtures.fresh(), entrance.build());
        GameRun run = value.resumeDive();
        ScreenFixtures.fight(value.service(), GameRun.Phase.ROOM_CLEARED);
        scene(name, value, () -> boardAndOpen(run, view));
    }

    /** Szene in der Auswertung: Sieg nach dem Kampf des Testspielers, Niederlage ohne Eingaben. */
    private void decided(String name, Entrance entrance, GameRun.Phase outcome) {
        var value = stage(ScreenFixtures.fresh(), entrance.build());
        GameRun run = value.resumeDive();
        if (outcome == GameRun.Phase.VICTORY) ScreenFixtures.fight(value.service(), outcome);
        else ScreenFixtures.idle(value.service(), outcome);
        scene(name, value, () -> boardAndOpen(run, View.OUTCOME));
    }

    /** Nimmt den Tauchgang wieder an Bord, falls ein Aufruf ihn beendet hat, und öffnet neu. */
    private void boardAndOpen(GameRun run, View view) {
        if (stage.run() != run) stage.board(run);
        stage.open(view);
    }

    /** Öffnet die Ansicht der Szene neu und zeichnet das erste Bild ohne Eingabe. */
    private void reopen() {
        opener.run();
        act(OPEN);
    }

    // ---------------------------------------------------------------------------------------------
    // Eingaben
    // ---------------------------------------------------------------------------------------------

    private Runnable key(Gui.Nav direction) {
        return () -> stage.gui().nav(direction);
    }

    private Runnable confirm() {
        return () -> stage.gui().confirm();
    }

    private Runnable hover(Point point) {
        return () -> stage.gui().mouse(point.x(), point.y());
    }

    private Runnable press(Point point) {
        return () -> {
            stage.gui().mouse(point.x(), point.y());
            stage.gui().mouseButton(true);
        };
    }

    private Runnable release() {
        return () -> stage.gui().mouseButton(false);
    }

    private Runnable type(String text) {
        return () -> stage.gui().type(text);
    }

    private Runnable erase() {
        return () -> stage.gui().backspace();
    }

    private Runnable digit(int index) {
        return () -> stage.digit(index);
    }

    /** Ein Bild ohne Eingabe. */
    private static Runnable idle() {
        return () -> {};
    }

    private static Runnable[] repeat(Runnable input, int count) {
        var inputs = new Runnable[count];
        Arrays.fill(inputs, input);
        return inputs;
    }

    private static Runnable[] join(Runnable first, Runnable[] rest) {
        var inputs = new ArrayList<Runnable>();
        inputs.add(first);
        inputs.addAll(List.of(rest));
        return inputs.toArray(Runnable[]::new);
    }

    private static Runnable[] join(Runnable[] first, Runnable... rest) {
        var inputs = new ArrayList<>(List.of(first));
        inputs.addAll(List.of(rest));
        return inputs.toArray(Runnable[]::new);
    }

    private static String label(Gui.Nav direction) {
        return switch (direction) {
            case UP -> "HOCH";
            case DOWN -> "RUNTER";
            case LEFT -> "LINKS";
            case RIGHT -> "RECHTS";
        };
    }

    /** Klick: Drücken und Loslassen der linken Maustaste in zwei aufeinanderfolgenden Bildern. */
    private void click(Point point) {
        act("klick(" + point.text() + ")", press(point), release());
    }

    /** Ziehen: Drücken am ersten Punkt, je ein Bild an jedem weiteren, dann Loslassen. */
    private void drag(Point from, Point... along) {
        var inputs = new ArrayList<Runnable>();
        var text = new StringJoiner(">", "ziehen(", ")");
        inputs.add(press(from));
        text.add(from.text());
        for (Point point : along) {
            inputs.add(hover(point));
            text.add(point.text());
        }
        inputs.add(release());
        act(text.toString(), inputs.toArray(Runnable[]::new));
    }

    /**
     * Öffnet die Ansicht der Szene neu, wartet ein Bild, geht einen Weg mit den Pfeiltasten und
     * bestätigt am Ziel.
     */
    private void walk(Gui.Nav... path) {
        opener.run();
        var inputs = new ArrayList<Runnable>();
        var text = new StringJoiner(",", "weg=", "");
        inputs.add(idle());
        for (Gui.Nav direction : path) {
            inputs.add(key(direction));
            text.add(label(direction));
        }
        inputs.add(confirm());
        text.add(CONFIRM);
        act(text.toString(), inputs.toArray(Runnable[]::new));
    }

    /** Öffnet die Ansicht der Szene neu, wartet ein Bild und geht den festen Rundgang. */
    private void tour() {
        opener.run();
        var inputs = new ArrayList<Runnable>();
        var text = new StringJoiner(",", "rundgang=", "");
        inputs.add(idle());
        for (Gui.Nav direction : TOUR) {
            inputs.add(key(direction));
            text.add(label(direction));
        }
        act(text.toString(), inputs.toArray(Runnable[]::new));
    }

    /** Ein Bild ohne Eingabe, etwa nach dem Öffnen oder nach einem Eingriff über den Dienst. */
    private void act(String label) {
        act(label, idle());
    }

    /**
     * Führt Eingaben aus, je eine pro Bild, und schreibt eine Zeile. Führt eine Eingabe aus der
     * Ansicht heraus in den laufenden Tauchgang, entfallen die Bilder der folgenden.
     */
    private void act(String label, Runnable... inputs) {
        int confirmations = stage.confirmations();
        var pictureHashes = new ArrayList<Long>();
        for (Runnable input : inputs) {
            input.run();
            if (stage.view() == View.PLAY) continue;
            stage.frame();
            if (pictures) pictureHashes.add(stage.pixels());
        }
        var after = stage.state();
        var calls = stage.takeCalls();
        String line =
                String.format(
                        Locale.ROOT,
                        "%s/%02d %s | ansicht=%s aufrufe=%s aenderung=%s klicks=%d",
                        scene,
                        ++number,
                        label,
                        stage.view().label(),
                        calls.isEmpty() ? ScreenState.NOTHING : String.join(";", calls),
                        ScreenState.changes(before, after),
                        stage.confirmations() - confirmations);
        lines.add(pictures ? line + pictureText(pictureHashes) : line);
        before = after;
    }

    /** Hash über alle Bilder einer Zeile; bei mehreren Bildern zusätzlich je Bild ein Kurz-Hash. */
    private static String pictureText(List<Long> pictureHashes) {
        var all = new Hash64();
        var single = new StringJoiner(",");
        for (long picture : pictureHashes) {
            all.add(picture);
            single.add(Hash64.hex(picture).substring(0, SHORT_HASH));
        }
        String text = " bilder=" + pictureHashes.size() + " bild=" + all.hex();
        return pictureHashes.size() > 1 ? text + " einzeln=" + single : text;
    }
}
