package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_OFFSET_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.backButton;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_UI_PX;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiMetrics;

/**
 * Zeichnet den Bildschirm Optionen und hält den Entwurf der Einstellungen bis zum Übernehmen.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class SettingsScreen implements Screen {
    /** Linke Kante der Schottplatte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_X_UI_PX = 120;

    /** Oberkante der Schottplatte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_Y_UI_PX = 72;

    /** Breite der Schottplatte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_WIDTH_UI_PX = 720;

    /** Höhe der Schottplatte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_HEIGHT_UI_PX = 404;

    /** Linke Kante des eingelassenen Monitors in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_X_UI_PX = 136;

    /** Oberkante des eingelassenen Monitors in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_Y_UI_PX = 88;

    /** Breite des eingelassenen Monitors in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_WIDTH_UI_PX = 688;

    /** Höhe des eingelassenen Monitors in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_HEIGHT_UI_PX = 372;

    /** Index des Reglers Gesamtlautstärke: {@value}. */
    private static final int MASTER_VOLUME_SLIDER = 0;

    /** Index des Reglers Musik: {@value}. */
    private static final int MUSIC_VOLUME_SLIDER = 1;

    /** Index des Reglers Kamerawackeln: {@value}. */
    private static final int SCREEN_SHAKE_SLIDER = 2;

    /** Index des Schalters Röhrenfilter: {@value}. */
    private static final int RETRO_FILTER_TOGGLE = 0;

    /** Index des Schalters Schadenszahlen: {@value}. */
    private static final int DAMAGE_NUMBERS_TOGGLE = 1;

    /** Index des Schalters ruhige Darstellung: {@value}. */
    private static final int REDUCED_MOTION_TOGGLE = 2;

    /** Index des Schalters Vollbild: {@value}. */
    private static final int FULLSCREEN_TOGGLE = 3;

    /** Index des Schalters Entdecker als Vorgabe: {@value}. */
    private static final int EXPLORER_TOGGLE = 4;

    /** Zahl der Regler: {@value}. */
    private static final int SLIDER_COUNT = 3;

    /** Linke Kante der Reglerbeschriftungen und der Kippschalter in Oberflächenpixeln: {@value}. */
    private static final int LABEL_X_UI_PX = 160;

    /** Oberkante der ersten Reglerbeschriftung in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_LABEL_Y_UI_PX = 110;

    /** Vergrösserung der Pixelschrift der Reglerbeschriftungen: {@value}. */
    private static final int SLIDER_LABEL_TEXT_SCALE = 1;

    /** Linke Kante der Regler in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_X_UI_PX = 420;

    /** Oberkante des ersten Reglers in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_Y_UI_PX = 108;

    /** Abstand von Regler zu Regler in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_STEP_UI_PX = 38;

    /** Breite eines Reglers in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_WIDTH_UI_PX = 300;

    /** Oberkante des ersten Kippschalters in Oberflächenpixeln: {@value}. */
    private static final int TOGGLE_Y_UI_PX = 240;

    /** Abstand von Kippschalter zu Kippschalter in Oberflächenpixeln: {@value}. */
    private static final int TOGGLE_STEP_UI_PX = 40;

    /** Breite einer Zeile mit Kippschalter in Oberflächenpixeln: {@value}. */
    private static final int TOGGLE_WIDTH_UI_PX = 640;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private Settings draft;

    /**
     * Erzeugt den Bildschirm Optionen.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    SettingsScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
    }

    /** Lädt die gespeicherten Einstellungen des Profils in den Entwurf. */
    void open() {
        draft = services.service().profile().settings();
    }

    /**
     * Zeichnet Regler und Schalter, schreibt jede Eingabe in den Entwurf und übernimmt ihn mit der
     * Taste ÜBERNEHMEN. Die Zurück-Taste übernimmt nichts.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGame {@code true}, wenn die Optionen aus der Pause geöffnet wurden; der Rückweg
     *     führt dann in die Pause, sonst zum Titel
     */
    @Override
    public void draw(Gui g, boolean inGame) {
        g.header("BORDCOMPUTER", "EINSTELLUNGEN", Tone.TEAL);
        g.panel(PANEL_X_UI_PX, PANEL_Y_UI_PX, PANEL_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        g.screen(
                MONITOR_X_UI_PX,
                MONITOR_Y_UI_PX,
                MONITOR_WIDTH_UI_PX,
                MONITOR_HEIGHT_UI_PX,
                Tone.TEAL);
        double[] values = sliders(g);
        boolean[] flags = toggles(g);
        draft =
                new Settings(
                        values[MASTER_VOLUME_SLIDER],
                        values[MUSIC_VOLUME_SLIDER],
                        flags[REDUCED_MOTION_TOGGLE],
                        flags[FULLSCREEN_TOGGLE],
                        flags[EXPLORER_TOGGLE],
                        values[SCREEN_SHAKE_SLIDER],
                        flags[RETRO_FILTER_TOGGLE],
                        flags[DAMAGE_NUMBERS_TOGGLE]);
        g.prefer("slider.0");
        foot(g);
        if (backButton(g)) ScreenChrome.back(navigation, inGame);
        if (g.button(
                "apply",
                WIDTH_UI_PX - GuiMetrics.SCREEN_MARGIN_UI_PX - PRIMARY_BUTTON_WIDTH_UI_PX,
                FOOT + PRIMARY_BUTTON_OFFSET_Y_UI_PX,
                PRIMARY_BUTTON_WIDTH_UI_PX,
                PRIMARY_BUTTON_HEIGHT_UI_PX,
                "ÜBERNEHMEN",
                Tone.AMBER,
                true)) {
            services.applySettings(draft);
            ScreenChrome.back(navigation, inGame);
        }
    }

    private double[] sliders(Gui g) {
        String[] labels = {"GESAMTLAUTSTÄRKE", "MUSIK", "KAMERAWACKELN"};
        double[] values = {draft.masterVolume(), draft.musicVolume(), draft.screenShake()};
        for (int i = 0; i < SLIDER_COUNT; i++) {
            g.big(
                    LABEL_X_UI_PX,
                    SLIDER_LABEL_Y_UI_PX + i * SLIDER_STEP_UI_PX,
                    labels[i],
                    Gui.MUTED,
                    SLIDER_LABEL_TEXT_SCALE);
            values[i] =
                    g.slider(
                            "slider." + i,
                            SLIDER_X_UI_PX,
                            SLIDER_Y_UI_PX + i * SLIDER_STEP_UI_PX,
                            SLIDER_WIDTH_UI_PX,
                            values[i]);
        }
        return values;
    }

    private boolean[] toggles(Gui g) {
        String[] toggles = {
            "Röhrenfilter · feine Bildschirmzeilen",
            "Schadenszahlen anzeigen",
            "Ruhige Darstellung · weniger Partikel",
            "Vollbild (auch F11)",
            "Entdecker als Vorgabe"
        };
        boolean[] flags = {
            draft.retroFilter(),
            draft.damageNumbers(),
            draft.reducedMotion(),
            draft.fullscreen(),
            draft.explorer()
        };
        for (int i = 0; i < toggles.length; i++)
            flags[i] =
                    g.toggle(
                            "toggle." + i,
                            LABEL_X_UI_PX,
                            TOGGLE_Y_UI_PX + i * TOGGLE_STEP_UI_PX,
                            TOGGLE_WIDTH_UI_PX,
                            toggles[i],
                            flags[i]);
        return flags;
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
