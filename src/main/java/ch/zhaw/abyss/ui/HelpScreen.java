package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_OFFSET_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_UI_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiMetrics;

/**
 * Zeichnet den Bildschirm Steuerung mit der Tastenbelegung für Tauchgang und Menüs.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class HelpScreen implements Screen {
    /** Linke Kante der Schottplatte in Oberflächenpixeln. */
    private static final int PANEL_X_UI_PX = 40;

    /** Oberkante der Schottplatte in Oberflächenpixeln. */
    private static final int PANEL_Y_UI_PX = 70;

    /** Breite der Schottplatte in Oberflächenpixeln. */
    private static final int PANEL_WIDTH_UI_PX = 880;

    /** Höhe der Schottplatte in Oberflächenpixeln. */
    private static final int PANEL_HEIGHT_UI_PX = 404;

    /** Linke Kante des eingelassenen Monitors in Oberflächenpixeln. */
    private static final int MONITOR_X_UI_PX = 56;

    /** Oberkante des eingelassenen Monitors in Oberflächenpixeln. */
    private static final int MONITOR_Y_UI_PX = 86;

    /** Breite des eingelassenen Monitors in Oberflächenpixeln. */
    private static final int MONITOR_WIDTH_UI_PX = 848;

    /** Höhe des eingelassenen Monitors in Oberflächenpixeln. */
    private static final int MONITOR_HEIGHT_UI_PX = 372;

    /** Oberkante der ersten Zeile der Tastenliste in Oberflächenpixeln. */
    private static final int ROW_TOP_UI_PX = 104;

    /** Zeilenabstand der Tastenliste in Oberflächenpixeln. */
    private static final int ROW_STEP_UI_PX = 30;

    /** Anzahl Zeilen der Tastenliste; der Warnhinweis steht darunter. */
    private static final int ROW_COUNT = 11;

    /** Linke Kante der Tastenspalte und des Warnhinweises in Oberflächenpixeln. */
    private static final int KEY_X_UI_PX = 80;

    /** Vergrösserung der Pixelschrift in der Tastenspalte. */
    private static final int KEY_TEXT_SCALE = 2;

    /** Linke Kante der Beschreibungsspalte in Oberflächenpixeln. */
    private static final int DESCRIPTION_X_UI_PX = 400;

    /** Versatz der Beschreibung unter die Oberkante ihrer Zeile in Oberflächenpixeln. */
    private static final int DESCRIPTION_OFFSET_Y_UI_PX = 4;

    /** Umbruchbreite der Beschreibung in Oberflächenpixeln. */
    private static final int DESCRIPTION_WIDTH_UI_PX = 488;

    /** Höchstzahl Zeilen einer Beschreibung. */
    private static final int DESCRIPTION_MAX_LINES = 1;

    /**
     * Versatz des Warnhinweises unter die Oberkante der Zeile nach der Liste in Oberflächenpixeln.
     */
    private static final int WARNING_OFFSET_Y_UI_PX = 4;

    /** Vergrösserung der Pixelschrift im Warnhinweis. */
    private static final int WARNING_TEXT_SCALE = 1;

    private final ScreenNavigation navigation;

    /**
     * Erzeugt den Bildschirm Steuerung.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     */
    HelpScreen(ScreenNavigation navigation) {
        this.navigation = navigation;
    }

    /**
     * Zeichnet die Tastenbelegung; die Taste VERSTANDEN führt zurück.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGame {@code true}, wenn die Steuerung aus der Pause geöffnet wurde; der Rückweg
     *     führt dann in die Pause, sonst zum Titel
     */
    @Override
    public void draw(Gui g, boolean inGame) {
        g.header("STEUERUNG", "LIES DEN RAUM. DANN HANDLE.", Tone.AMBER);
        String[][] controls = {
            {"A / D  ·  ← / →", "Bewegen"},
            {"LEERTASTE / W", "Springen · halten für höhere Sprünge"},
            {"S + LEERTASTE", "Durch einen Laufsteg nach unten fallen"},
            {"J / LINKE MAUS", "Angriff · halten für Kombination · in der Luft Luftangriff"},
            {"SHIFT / L", "Ausweichen · kurz unverwundbar, auch in der Luft"},
            {"K / RECHTE MAUS", "Fähigkeit · kostet Energie"},
            {"E", "Beute, Händlerin, Werkstatt, Schrein, Tür, Schalter"},
            {"Q", "Medkit · +35 Leben"},
            {"I / TAB  ·  M", "Ausrüstung mit allen Upgrades  ·  Bootskarte"},
            {"ESC · F11 · F12", "Pause · Vollbild · Bildschirmfoto"},
            {
                "MENÜS",
                "Pfeile oder Maus · Enter/Leertaste wählt · Ziffern wählen Karten · Esc zurück"
            }
        };
        g.panel(PANEL_X_UI_PX, PANEL_Y_UI_PX, PANEL_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        g.screen(
                MONITOR_X_UI_PX,
                MONITOR_Y_UI_PX,
                MONITOR_WIDTH_UI_PX,
                MONITOR_HEIGHT_UI_PX,
                Tone.AMBER);
        controlRows(g, controls);
        g.prefer("ok");
        foot(g);
        if (g.button(
                "ok",
                WIDTH_UI_PX - GuiMetrics.SCREEN_MARGIN_UI_PX - PRIMARY_BUTTON_WIDTH_UI_PX,
                FOOT + PRIMARY_BUTTON_OFFSET_Y_UI_PX,
                PRIMARY_BUTTON_WIDTH_UI_PX,
                PRIMARY_BUTTON_HEIGHT_UI_PX,
                "VERSTANDEN",
                Tone.AMBER,
                true)) ScreenChrome.back(navigation, inGame);
    }

    private static void controlRows(Gui g, String[][] controls) {
        for (int i = 0; i < controls.length; i++) {
            int y = ROW_TOP_UI_PX + i * ROW_STEP_UI_PX;
            g.big(KEY_X_UI_PX, y, controls[i][0], Pal.RUST_6, KEY_TEXT_SCALE);
            g.wrap(
                    DESCRIPTION_X_UI_PX,
                    y + DESCRIPTION_OFFSET_Y_UI_PX,
                    DESCRIPTION_WIDTH_UI_PX,
                    controls[i][1],
                    Gui.MUTED,
                    DESCRIPTION_MAX_LINES);
        }
        g.big(
                KEY_X_UI_PX,
                ROW_TOP_UI_PX + ROW_COUNT * ROW_STEP_UI_PX + WARNING_OFFSET_Y_UI_PX,
                "ROTE MARKIERUNGEN KÜNDIGEN ANGRIFFE AN.",
                Pal.RED_4,
                WARNING_TEXT_SCALE);
    }

    /**
     * Dämpft die Musik wie unter der Pause, wenn aus der Pause geöffnet, sonst gar nicht.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return Dämpfung von 0 (keine) bis 1
     */
    @Override
    public double musicDamping(boolean inGameModal) {
        return inGameModal ? PAUSE_MUSIC_DAMPING_SHARE : 0;
    }

    /**
     * Liegt über der angehaltenen Welt, wenn aus der Pause geöffnet.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return {@code true}, wenn der Bildschirm über der angehaltenen Welt liegt
     */
    @Override
    public boolean overPausedRun(boolean inGameModal) {
        return inGameModal;
    }

    /**
     * Führt zurück in die Pause, wenn aus der Pause geöffnet, sonst zum Titel.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        if (context.screens().inGameModal()) context.screens().pause();
        else context.screens().title();
    }
}
