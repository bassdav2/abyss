package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_UI_PX;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiColors;

/**
 * Zeichnet den Titelbildschirm mit Hauptmenü, Statistikzeile und Versionsangabe.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class TitleScreen implements Screen {
    /** Zahl der Tasten in der Hauptreihe mit gespeichertem Tauchgang: {@value}. */
    private static final int MAIN_ROW_COUNT_WITH_RESUME = 5;

    /** Zahl der Tasten in der Hauptreihe ohne gespeicherten Tauchgang: {@value}. */
    private static final int MAIN_ROW_COUNT = 4;

    /** Breite einer Taste der Hauptreihe mit Taste FORTSETZEN in Oberflächenpixeln: {@value}. */
    private static final int MAIN_BUTTON_WIDTH_WITH_RESUME_UI_PX = 172;

    /** Breite einer Taste der Hauptreihe ohne Taste FORTSETZEN in Oberflächenpixeln: {@value}. */
    private static final int MAIN_BUTTON_WIDTH_UI_PX = 200;

    /** Abstand zwischen zwei Tasten der Hauptreihe in Oberflächenpixeln: {@value}. */
    private static final int MAIN_BUTTON_GAP_UI_PX = 10;

    /** Oberkante der Hauptreihe in Oberflächenpixeln: {@value}. */
    private static final int MAIN_ROW_Y_UI_PX = 400;

    /** Höhe einer Taste der Hauptreihe in Oberflächenpixeln: {@value}. */
    private static final int MAIN_BUTTON_HEIGHT_UI_PX = 36;

    /** Platz der Taste AUSSEHEN rechts von NEUER TAUCHGANG, in Tasten gezählt: {@value}. */
    private static final int WARDROBE_SLOT_OFFSET = 2;

    /** Platz der Taste OPTIONEN rechts von NEUER TAUCHGANG, in Tasten gezählt: {@value}. */
    private static final int SETTINGS_SLOT_OFFSET = 3;

    /** Abstand der Versionsangabe vom rechten Bildrand in Oberflächenpixeln: {@value}. */
    private static final int VERSION_RIGHT_MARGIN_UI_PX = 12;

    /** Abstand der Versionsangabe vom unteren Bildrand in Oberflächenpixeln: {@value}. */
    private static final int VERSION_BOTTOM_MARGIN_UI_PX = 16;

    /** Abstand der Taste TALENTE links von der Bildmitte in Oberflächenpixeln: {@value}. */
    private static final int CAREER_BUTTON_LEFT_OF_CENTER_UI_PX = 250;

    /** Oberkante der Taste TALENTE in Oberflächenpixeln: {@value}. */
    private static final int CAREER_BUTTON_Y_UI_PX = 448;

    /** Breite der Taste TALENTE in Oberflächenpixeln: {@value}. */
    private static final int CAREER_BUTTON_WIDTH_UI_PX = 200;

    /** Höhe der Taste TALENTE in Oberflächenpixeln: {@value}. */
    private static final int CAREER_BUTTON_HEIGHT_UI_PX = 28;

    /** Oberkante der kleinen Tasten STEUERUNG und BEENDEN in Oberflächenpixeln: {@value}. */
    private static final int SMALL_BUTTON_Y_UI_PX = 452;

    /** Höhe der kleinen Tasten STEUERUNG und BEENDEN in Oberflächenpixeln: {@value}. */
    private static final int SMALL_BUTTON_HEIGHT_UI_PX = 20;

    /** Abstand der Taste STEUERUNG links von der Bildmitte in Oberflächenpixeln: {@value}. */
    private static final int HELP_BUTTON_LEFT_OF_CENTER_UI_PX = 34;

    /** Breite der Taste STEUERUNG in Oberflächenpixeln: {@value}. */
    private static final int HELP_BUTTON_WIDTH_UI_PX = 130;

    /** Abstand der Taste BEENDEN rechts von der Bildmitte in Oberflächenpixeln: {@value}. */
    private static final int QUIT_BUTTON_RIGHT_OF_CENTER_UI_PX = 110;

    /** Breite der Taste BEENDEN in Oberflächenpixeln: {@value}. */
    private static final int QUIT_BUTTON_WIDTH_UI_PX = 120;

    /** Grundlinie der Statistikzeile in Oberflächenpixeln: {@value}. */
    private static final int STATS_LINE_Y_UI_PX = 500;

    private final ScreenNavigation navigation;
    private final ScreenServices services;

    /**
     * Erzeugt den Titelbildschirm.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    TitleScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
    }

    /**
     * Zeichnet den Titelbildschirm und führt die ausgelöste Taste aus. Gibt es einen gesicherten
     * Tauchgang, steht FORTSETZEN vorn und ist vorgewählt.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var service = services.service();
        var profile = service.profile();
        boolean saved = service.saved().isPresent();
        int count = saved ? MAIN_ROW_COUNT_WITH_RESUME : MAIN_ROW_COUNT;
        int w = saved ? MAIN_BUTTON_WIDTH_WITH_RESUME_UI_PX : MAIN_BUTTON_WIDTH_UI_PX;
        int gap = MAIN_BUTTON_GAP_UI_PX;
        int x = CX - (count * w + (count - 1) * gap) / 2, y = MAIN_ROW_Y_UI_PX;
        g.prefer(saved ? "resume" : "new");
        if (saved) {
            if (g.button(
                    "resume", x, y, w, MAIN_BUTTON_HEIGHT_UI_PX, "FORTSETZEN", Tone.AMBER, true))
                services.resume();
            x += w + gap;
        }
        menuButtons(g, saved, x, w, gap);
        secondRow(g, profile);
        statsLine(g, profile);
        g.right(
                WIDTH_UI_PX - VERSION_RIGHT_MARGIN_UI_PX,
                HEIGHT_UI_PX - VERSION_BOTTOM_MARGIN_UI_PX,
                "V1.7",
                GuiColors.PLATE_EDGE_LIGHT);
    }

    /**
     * Zeichnet die vier Tasten der Hauptreihe ab NEUER TAUCHGANG; ihre Oberkante ist {@link
     * #MAIN_ROW_Y_UI_PX}.
     */
    private void menuButtons(Gui g, boolean saved, int x, int w, int gap) {
        if (g.button(
                "new",
                x,
                MAIN_ROW_Y_UI_PX,
                w,
                MAIN_BUTTON_HEIGHT_UI_PX,
                "NEUER TAUCHGANG",
                saved ? Tone.STEEL : Tone.AMBER,
                true)) navigation.loadout();
        if (g.button(
                "archive",
                x + (w + gap),
                MAIN_ROW_Y_UI_PX,
                w,
                MAIN_BUTTON_HEIGHT_UI_PX,
                "FREISCHALTEN",
                Tone.STEEL,
                true)) navigation.archive(0);
        if (g.button(
                "wardrobe",
                x + WARDROBE_SLOT_OFFSET * (w + gap),
                MAIN_ROW_Y_UI_PX,
                w,
                MAIN_BUTTON_HEIGHT_UI_PX,
                "AUSSEHEN",
                Tone.STEEL,
                true)) navigation.wardrobe();
        if (g.button(
                "settings",
                x + SETTINGS_SLOT_OFFSET * (w + gap),
                MAIN_ROW_Y_UI_PX,
                w,
                MAIN_BUTTON_HEIGHT_UI_PX,
                "OPTIONEN",
                Tone.STEEL,
                true)) navigation.settings(false);
    }

    private void secondRow(Gui g, Profile profile) {
        if (g.button(
                "career",
                CX - CAREER_BUTTON_LEFT_OF_CENTER_UI_PX,
                CAREER_BUTTON_Y_UI_PX,
                CAREER_BUTTON_WIDTH_UI_PX,
                CAREER_BUTTON_HEIGHT_UI_PX,
                "TALENTE · RANG " + profile.career().rank(),
                Tone.VIOLET,
                true)) navigation.career();
        if (g.button(
                "help",
                CX - HELP_BUTTON_LEFT_OF_CENTER_UI_PX,
                SMALL_BUTTON_Y_UI_PX,
                HELP_BUTTON_WIDTH_UI_PX,
                SMALL_BUTTON_HEIGHT_UI_PX,
                "STEUERUNG",
                Tone.QUIET,
                true)) navigation.help(false);
        if (g.button(
                "quit",
                CX + QUIT_BUTTON_RIGHT_OF_CENTER_UI_PX,
                SMALL_BUTTON_Y_UI_PX,
                QUIT_BUTTON_WIDTH_UI_PX,
                SMALL_BUTTON_HEIGHT_UI_PX,
                "BEENDEN",
                Tone.QUIET,
                true)) services.quit();
    }

    private static void statsLine(Gui g, Profile profile) {
        g.center(
                CX,
                STATS_LINE_Y_UI_PX,
                "♦ "
                        + profile.cores()
                        + "   ·   "
                        + profile.runs()
                        + " TAUCHGÄNGE   ·   "
                        + profile.wins()
                        + " BRÜCKEN   ·   BESTER RAUM "
                        + profile.bestRoom()
                        + "/"
                        + RoomGenerator.ROOM_COUNT
                        + "   ·   RANG "
                        + profile.career().rank(),
                Gui.MUTED);
    }

    /** Ist der Titel: immer {@code true}. */
    @Override
    public boolean showsTitle() {
        return true;
    }

    /** Zeigt die Titelszene unverdunkelt: immer {@code false}. */
    @Override
    public boolean dimsTitleScene() {
        return false;
    }
}
