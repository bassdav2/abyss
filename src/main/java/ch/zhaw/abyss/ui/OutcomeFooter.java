package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BAR;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_UI_PX;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Fusszeile des Ergebnisbildschirms mit den Wegen zurück ins Hauptmenü, zu Talenten
 * und Freischaltungen und der Haupttaste für den nächsten Durchlauf oder einen neuen Tauchgang.
 * Jede Taste wechselt den Bildschirm sofort; danach liest die Fusszeile nichts neu.
 */
final class OutcomeFooter {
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

    private final ScreenNavigation navigation;
    private final ScreenServices services;

    /**
     * Erzeugt die Fusszeile des Ergebnisbildschirms.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    OutcomeFooter(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
    }

    /**
     * Zeichnet die Fusszeile mit vier Tasten; jede wechselt den Bildschirm sofort.
     *
     * @param g Oberfläche des Bildes
     * @param service Anwendungsdienst, am Anfang des Bildes gelesen
     * @param won ob der Tauchgang mit dem Sieg endete
     */
    void drawFooter(Gui g, GameService service, boolean won) {
        var fb = g.frame();
        fb.fill(
                0,
                FOOT - FOOT_RAISE_UI_PX,
                WIDTH_UI_PX,
                HEIGHT_UI_PX - FOOT + FOOT_RAISE_UI_PX,
                FOOT_BAR);
        fb.fill(0, FOOT - FOOT_RAISE_UI_PX, WIDTH_UI_PX, FOOT_EDGE_UI_PX, FOOT_EDGE);
        drawMenuButtons(g);
        if (won) {
            if (g.button(
                    "primary",
                    WIDTH_UI_PX - MARGIN_UI_PX - PRIMARY_BUTTON_WIDTH_UI_PX,
                    FOOT,
                    PRIMARY_BUTTON_WIDTH_UI_PX,
                    PRIMARY_BUTTON_HEIGHT_UI_PX,
                    "NÄCHSTER DURCHLAUF  →",
                    Tone.AMBER,
                    true)) services.nextCycle();
        } else if (g.button(
                "primary",
                WIDTH_UI_PX - MARGIN_UI_PX - PRIMARY_BUTTON_WIDTH_UI_PX,
                FOOT,
                PRIMARY_BUTTON_WIDTH_UI_PX,
                PRIMARY_BUTTON_HEIGHT_UI_PX,
                "ERNEUT TAUCHEN [R]",
                Tone.AMBER,
                true)) services.startRun(service.profile().loadout(), System.nanoTime());
        g.prefer("primary");
    }

    /**
     * Zeichnet die Tasten zum Hauptmenü, zu Talenten und zu Freischaltungen.
     *
     * @param g Oberfläche des Bildes
     */
    private void drawMenuButtons(Gui g) {
        if (g.button(
                "menu",
                MARGIN_UI_PX,
                FOOT + MENU_BUTTON_TOP_UI_PX,
                MENU_BUTTON_WIDTH_UI_PX,
                MENU_BUTTON_HEIGHT_UI_PX,
                "ZUM HAUPTMENÜ",
                Tone.QUIET,
                true)) navigation.title();
        if (g.button(
                "career",
                CAREER_BUTTON_X_UI_PX,
                FOOT + SIDE_BUTTON_TOP_UI_PX,
                SIDE_BUTTON_WIDTH_UI_PX,
                SIDE_BUTTON_HEIGHT_UI_PX,
                "TALENTE",
                Tone.VIOLET,
                true)) navigation.career();
        if (g.button(
                "archive",
                ARCHIVE_BUTTON_X_UI_PX,
                FOOT + SIDE_BUTTON_TOP_UI_PX,
                SIDE_BUTTON_WIDTH_UI_PX,
                SIDE_BUTTON_HEIGHT_UI_PX,
                "FREISCHALTEN",
                Tone.STEEL,
                true)) navigation.archive(0);
    }
}
