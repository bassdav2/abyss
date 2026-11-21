package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BAR;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.SECONDS_PER_MINUTE;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.ArrayList;

/**
 * Zeichnet das Ergebnis eines beendeten Tauchgangs: Kennzahlen, Build, Laufbahnbericht und die Wege
 * zurück ins Menü oder in den nächsten Tauchgang.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class OutcomeScreen {
    /** Oberkante der Tafel mit den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STATS_PANEL_Y_UI_PX = 66;

    /** Breite der Tafel mit den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STATS_PANEL_WIDTH_UI_PX = 928;

    /** Höhe der Tafel mit den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STATS_PANEL_HEIGHT_UI_PX = 112;

    /** Anzahl der grossen Kennzahlen: {@value}. */
    private static final int STAT_COUNT = 4;

    /** Linke Kante der ersten Kennzahl und der Unterzeile in Oberflächenpixeln: {@value}. */
    private static final int STAT_X_UI_PX = 40;

    /** Abstand der linken Kanten zweier Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STAT_SPACING_UI_PX = 228;

    /** Oberkante der Kennzahlwerte in Oberflächenpixeln: {@value}. */
    private static final int STAT_VALUE_Y_UI_PX = 86;

    /** Vergrösserung der Kennzahlwerte: {@value}. */
    private static final int STAT_VALUE_SCALE = 4;

    /** Oberkante der Kennzahlnamen in Oberflächenpixeln: {@value}. */
    private static final int STAT_NAME_Y_UI_PX = 128;

    /** Abstand der Trennlinie links vor einer Kennzahl in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_OFFSET_UI_PX = 16;

    /** Oberkante der Trennlinien zwischen den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_Y_UI_PX = 82;

    /** Breite der Trennlinien zwischen den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_WIDTH_UI_PX = 1;

    /** Höhe der Trennlinien zwischen den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_HEIGHT_UI_PX = 80;

    /** Trennlinie zwischen den Kennzahlen (ARGB). */
    private static final int DIVIDER = 0xFF2A3440;

    /**
     * Oberkante der Unterzeile mit Durchlauf, Schwierigkeit und Level in Oberflächenpixeln:
     * {@value}.
     */
    private static final int SUMMARY_Y_UI_PX = 150;

    /** Oberkante der Überschrift BUILD in Oberflächenpixeln: {@value}. */
    private static final int BUILD_LABEL_Y_UI_PX = 192;

    /** Höchstzahl gezeigter Upgrade-Symbole: {@value}. */
    private static final int BUILD_MAX_ICONS = 48;

    /** Upgrade-Symbole je Reihe: {@value}. */
    private static final int BUILD_ICONS_PER_ROW = 24;

    /** Rasterabstand der Upgrade-Symbole in Oberflächenpixeln: {@value}. */
    private static final int BUILD_ICON_SPACING_UI_PX = 38;

    /** Oberkante der ersten Reihe Upgrade-Symbole in Oberflächenpixeln: {@value}. */
    private static final int BUILD_GRID_Y_UI_PX = 208;

    /** Seitenlänge eines Upgrade-Feldes in Oberflächenpixeln: {@value}. */
    private static final int BUILD_SLOT_UI_PX = 34;

    /** Grund eines Upgrade-Feldes (ARGB). */
    private static final int BUILD_SLOT_FILL = 0xFF061018;

    /** Deckkraft des Rahmens in Seltenheitsfarbe um ein Upgrade-Feld: {@value}. */
    private static final double BUILD_SLOT_EDGE_ALPHA = .6;

    /** Vergrösserung der Upgrade-Symbole: {@value}. */
    private static final int BUILD_ICON_SCALE = 2;

    /** Oberkante des Hinweises ohne Upgrades in Oberflächenpixeln: {@value}. */
    private static final int BUILD_EMPTY_Y_UI_PX = 212;

    /** Oberkante des Waffensymbols in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_ICON_Y_UI_PX = 290;

    /** Vergrösserung des Waffensymbols: {@value}. */
    private static final int WEAPON_ICON_SCALE = 2;

    /** Linke Kante des Waffennamens in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_TEXT_X_UI_PX = 58;

    /** Oberkante des Waffennamens in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_TEXT_Y_UI_PX = 302;

    /** Oberkante der Zeile mit Rang-XP und Rängen in Oberflächenpixeln: {@value}. */
    private static final int CAREER_LINE_Y_UI_PX = 336;

    /** Vergrösserung der Zeile mit Rang-XP und Rängen: {@value}. */
    private static final int CAREER_LINE_SCALE = 1;

    /** Oberkante der Zeile mit gestiegener Meisterschaft in Oberflächenpixeln: {@value}. */
    private static final int MASTERY_LINE_Y_UI_PX = 354;

    /** Oberkante der Zeile mit den Kernen zum Freischalten in Oberflächenpixeln: {@value}. */
    private static final int CORES_LINE_Y_UI_PX = 384;

    /** Vergrösserung der Zeile mit den Kernen zum Freischalten: {@value}. */
    private static final int CORES_LINE_SCALE = 2;

    /** Um so viel beginnt die Fusszeile dieses Bildschirms höher in Oberflächenpixeln: {@value}. */
    private static final int FOOT_RAISE_UI_PX = 6;

    /** Abstand der Taste zum Hauptmenü von der Fusszeilenkante in Oberflächenpixeln: {@value}. */
    private static final int MENU_BUTTON_TOP_UI_PX = 12;

    /** Breite der Taste zum Hauptmenü in Oberflächenpixeln: {@value}. */
    private static final int MENU_BUTTON_WIDTH_UI_PX = 170;

    /** Höhe der Taste zum Hauptmenü in Oberflächenpixeln: {@value}. */
    private static final int MENU_BUTTON_HEIGHT_UI_PX = 24;

    /** Linke Kante der Taste TALENTE in Oberflächenpixeln: {@value}. */
    private static final int CAREER_BUTTON_X_UI_PX = 300;

    /** Linke Kante der Taste FREISCHALTEN in Oberflächenpixeln: {@value}. */
    private static final int ARCHIVE_BUTTON_X_UI_PX = 494;

    /**
     * Abstand der Tasten TALENTE und FREISCHALTEN von der Fusszeilenkante in Oberflächenpixeln:
     * {@value}.
     */
    private static final int SIDE_BUTTON_TOP_UI_PX = 6;

    /** Breite der Tasten TALENTE und FREISCHALTEN in Oberflächenpixeln: {@value}. */
    private static final int SIDE_BUTTON_WIDTH_UI_PX = 180;

    /** Höhe der Tasten TALENTE und FREISCHALTEN in Oberflächenpixeln: {@value}. */
    private static final int SIDE_BUTTON_HEIGHT_UI_PX = 32;

    /** Breite der Haupttaste in Oberflächenpixeln: {@value}. */
    private static final int PRIMARY_BUTTON_WIDTH_UI_PX = 256;

    /** Höhe der Haupttaste in Oberflächenpixeln: {@value}. */
    private static final int PRIMARY_BUTTON_HEIGHT_UI_PX = 40;

    private final Navigator nav;

    OutcomeScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var run = nav.run();
        var service = nav.service();
        var f = g.frame();
        boolean won = run.phase() == GameRun.Phase.VICTORY;
        g.header(
                won ? "BRÜCKE EROBERT" : "SIGNAL VERLOREN",
                won ? "DU BESTIMMST DEN KURS." : "DAS BOOT FÄHRT WEITER. DU AUCH.",
                won ? Tone.AMBER : Tone.RED);
        drawStats(g, f, run, service, won);
        drawBuild(g, f, run);
        drawCareer(g, run, service);
        g.big(
                MARGIN_UI_PX,
                CORES_LINE_Y_UI_PX,
                "♦ " + service.profile().cores() + " KERNE ZUM FREISCHALTEN",
                Pal.TEAL_5,
                CORES_LINE_SCALE);
        drawFooter(g, service, won);
    }

    private static void drawStats(Gui g, Frame f, GameRun run, GameService service, boolean won) {
        g.panel(
                MARGIN_UI_PX,
                STATS_PANEL_Y_UI_PX,
                STATS_PANEL_WIDTH_UI_PX,
                STATS_PANEL_HEIGHT_UI_PX);
        String[] values = {
            String.format("%02d/%d", run.room().depth() + 1, RoomGenerator.ROOM_COUNT),
            "" + run.kills(),
            String.format(
                    "%02d:%02d",
                    (int) run.elapsed() / SECONDS_PER_MINUTE,
                    (int) run.elapsed() % SECONDS_PER_MINUTE),
            "+" + service.lastCoreReward()
        };
        String[] names = {"ERREICHTER RAUM", "GEGNER BESIEGT", "TAUCHZEIT", "KERNE"};
        for (int i = 0; i < STAT_COUNT; i++) {
            int x = STAT_X_UI_PX + i * STAT_SPACING_UI_PX;
            g.big(x, STAT_VALUE_Y_UI_PX, values[i], won ? Pal.RUST_6 : Gui.TEXT, STAT_VALUE_SCALE);
            g.text(x, STAT_NAME_Y_UI_PX, names[i], Gui.DIM);
            if (i > 0)
                f.fill(
                        x - DIVIDER_OFFSET_UI_PX,
                        DIVIDER_Y_UI_PX,
                        DIVIDER_WIDTH_UI_PX,
                        DIVIDER_HEIGHT_UI_PX,
                        DIVIDER);
        }
        g.text(
                STAT_X_UI_PX,
                SUMMARY_Y_UI_PX,
                "DURCHLAUF "
                        + (run.cycle() + 1)
                        + "  ·  SCHWIERIGKEIT "
                        + run.pressure()
                        + (run.escalation() > 0 ? "  ·  ESKALATION " + run.escalation() : "")
                        + "  ·  LEVEL "
                        + run.player().level(),
                Gui.MUTED);
    }

    private static void drawBuild(Gui g, Frame f, GameRun run) {
        g.text(MARGIN_UI_PX, BUILD_LABEL_Y_UI_PX, "BUILD", Pal.TEAL_5);
        int i = 0;
        for (var item : Item.values())
            if (run.player().stacks(item) > 0 && i < BUILD_MAX_ICONS) {
                int x = MARGIN_UI_PX + (i % BUILD_ICONS_PER_ROW) * BUILD_ICON_SPACING_UI_PX,
                        y =
                                BUILD_GRID_Y_UI_PX
                                        + (i / BUILD_ICONS_PER_ROW) * BUILD_ICON_SPACING_UI_PX;
                f.fill(x, y, BUILD_SLOT_UI_PX, BUILD_SLOT_UI_PX, BUILD_SLOT_FILL);
                f.rect(
                        x,
                        y,
                        BUILD_SLOT_UI_PX,
                        BUILD_SLOT_UI_PX,
                        Frame.alpha(MenuScreens.rarityColor(item.rarity()), BUILD_SLOT_EDGE_ALPHA));
                g.icon(IconArt.item(item), x + 1, y + 1, BUILD_ICON_SCALE);
                i++;
            }
        if (i == 0) g.text(MARGIN_UI_PX, BUILD_EMPTY_Y_UI_PX, "Keine Upgrades.", Gui.MUTED);
        g.icon(
                IconArt.weapon(run.player().weapon()),
                MARGIN_UI_PX,
                WEAPON_ICON_Y_UI_PX,
                WEAPON_ICON_SCALE);
        g.text(
                WEAPON_TEXT_X_UI_PX,
                WEAPON_TEXT_Y_UI_PX,
                run.player().weapon().title() + " · Stufe " + run.player().weaponLevel(),
                Gui.MUTED);
    }

    private static void drawCareer(Gui g, GameRun run, GameService service) {
        var report = service.lastCareer();
        if (report.xp() > 0) {
            String line =
                    "+"
                            + report.xp()
                            + " RANG-XP  ·  RANG "
                            + report.rank()
                            + (report.rankUps() > 0 ? " (+" + report.rankUps() + ")" : "")
                            + "  ·  "
                            + run.player().diver().title().toUpperCase()
                            + " RANG "
                            + report.classRank()
                            + (report.classRankUps() > 0
                                    ? " (+" + report.classRankUps() + ")"
                                    : "");
            g.big(
                    MARGIN_UI_PX,
                    CAREER_LINE_Y_UI_PX,
                    line,
                    report.rankUps() + report.classRankUps() > 0 ? Pal.VIOLET_5 : Pal.VIOLET_4,
                    CAREER_LINE_SCALE);
            if (!report.masteryUps().isEmpty()) {
                var upgraded = new ArrayList<String>();
                for (var weapon : report.masteryUps()) upgraded.add(weapon.title());
                g.text(
                        MARGIN_UI_PX,
                        MASTERY_LINE_Y_UI_PX,
                        "MEISTERSCHAFT ↑ " + String.join(", ", upgraded),
                        Pal.RUST_6);
            }
        }
    }

    private void drawFooter(Gui g, GameService service, boolean won) {
        var fb = g.frame();
        fb.fill(0, FOOT - FOOT_RAISE_UI_PX, W, H - FOOT + FOOT_RAISE_UI_PX, FOOT_BAR);
        fb.fill(0, FOOT - FOOT_RAISE_UI_PX, W, FOOT_EDGE_UI_PX, FOOT_EDGE);
        drawMenuButtons(g);
        if (won) {
            if (g.button(
                    "primary",
                    W - MARGIN_UI_PX - PRIMARY_BUTTON_WIDTH_UI_PX,
                    FOOT,
                    PRIMARY_BUTTON_WIDTH_UI_PX,
                    PRIMARY_BUTTON_HEIGHT_UI_PX,
                    "NÄCHSTER DURCHLAUF  →",
                    Tone.AMBER,
                    true)) nav.nextCycle();
        } else if (g.button(
                "primary",
                W - MARGIN_UI_PX - PRIMARY_BUTTON_WIDTH_UI_PX,
                FOOT,
                PRIMARY_BUTTON_WIDTH_UI_PX,
                PRIMARY_BUTTON_HEIGHT_UI_PX,
                "ERNEUT TAUCHEN [R]",
                Tone.AMBER,
                true)) nav.startRun(service.profile().loadout(), System.nanoTime());
        g.prefer("primary");
    }

    private void drawMenuButtons(Gui g) {
        if (g.button(
                "menu",
                MARGIN_UI_PX,
                FOOT + MENU_BUTTON_TOP_UI_PX,
                MENU_BUTTON_WIDTH_UI_PX,
                MENU_BUTTON_HEIGHT_UI_PX,
                "ZUM HAUPTMENÜ",
                Tone.QUIET,
                true)) nav.title();
        if (g.button(
                "career",
                CAREER_BUTTON_X_UI_PX,
                FOOT + SIDE_BUTTON_TOP_UI_PX,
                SIDE_BUTTON_WIDTH_UI_PX,
                SIDE_BUTTON_HEIGHT_UI_PX,
                "TALENTE",
                Tone.VIOLET,
                true)) nav.career();
        if (g.button(
                "archive",
                ARCHIVE_BUTTON_X_UI_PX,
                FOOT + SIDE_BUTTON_TOP_UI_PX,
                SIDE_BUTTON_WIDTH_UI_PX,
                SIDE_BUTTON_HEIGHT_UI_PX,
                "FREISCHALTEN",
                Tone.STEEL,
                true)) nav.archive(0);
    }
}
