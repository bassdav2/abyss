package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.SECONDS_PER_MINUTE;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Pause-Bildschirm eines Tauchgangs: Menü zum Weiterspielen und Überblick über den
 * laufenden Tauchgang.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class PauseScreen implements Screen {
    /** Oberkante von Menütafel und Übersichtstafel in Oberflächenpixeln: {@value}. */
    private static final int PANEL_Y_UI_PX = 92;

    /** Höhe von Menütafel und Übersichtstafel in Oberflächenpixeln: {@value}. */
    private static final int PANEL_HEIGHT_UI_PX = 330;

    /** Halbe Breite der Menütafel in Oberflächenpixeln: {@value}. */
    private static final int MENU_HALF_WIDTH_UI_PX = 150;

    /** Breite der Menütafel in Oberflächenpixeln: {@value}. */
    private static final int MENU_WIDTH_UI_PX = 300;

    /** Halbe Breite des Monitors mit dem Schriftzug PAUSE in Oberflächenpixeln: {@value}. */
    private static final int BANNER_HALF_WIDTH_UI_PX = 134;

    /** Oberkante des Monitors mit dem Schriftzug PAUSE in Oberflächenpixeln: {@value}. */
    private static final int BANNER_Y_UI_PX = 108;

    /** Breite des Monitors mit dem Schriftzug PAUSE in Oberflächenpixeln: {@value}. */
    private static final int BANNER_WIDTH_UI_PX = 268;

    /** Höhe des Monitors mit dem Schriftzug PAUSE in Oberflächenpixeln: {@value}. */
    private static final int BANNER_HEIGHT_UI_PX = 62;

    /** Oberkante des Schriftzugs PAUSE in Oberflächenpixeln: {@value}. */
    private static final int TITLE_Y_UI_PX = 118;

    /** Vergrösserung des Schriftzugs PAUSE: {@value}. */
    private static final int TITLE_SCALE = 4;

    /** Oberkante der Unterzeile im Monitor in Oberflächenpixeln: {@value}. */
    private static final int SUBTITLE_Y_UI_PX = 154;

    /** Halbe Breite der Menütasten in Oberflächenpixeln: {@value}. */
    private static final int BUTTON_HALF_WIDTH_UI_PX = 120;

    /** Oberkante der ersten Menütaste in Oberflächenpixeln: {@value}. */
    private static final int FIRST_BUTTON_Y_UI_PX = 186;

    /** Abstand der Oberkanten zweier Menütasten in Oberflächenpixeln: {@value}. */
    private static final int BUTTON_SPACING_UI_PX = 40;

    /** Breite der Menütasten in Oberflächenpixeln: {@value}. */
    private static final int BUTTON_WIDTH_UI_PX = 240;

    /** Höhe der Menütasten in Oberflächenpixeln: {@value}. */
    private static final int BUTTON_HEIGHT_UI_PX = 30;

    /** Oberkante der Taste zum Hauptmenü in Oberflächenpixeln: {@value}. */
    private static final int TITLE_BUTTON_Y_UI_PX = 390;

    /** Höhe der Taste zum Hauptmenü in Oberflächenpixeln: {@value}. */
    private static final int TITLE_BUTTON_HEIGHT_UI_PX = 20;

    /** Abstand der Übersichtstafel von der Bildmitte in Oberflächenpixeln: {@value}. */
    private static final int OVERVIEW_OFFSET_UI_PX = 170;

    /** Breite der Übersichtstafel in Oberflächenpixeln: {@value}. */
    private static final int OVERVIEW_WIDTH_UI_PX = 290;

    /** Abstand der Texte vom linken Rand der Übersichtstafel in Oberflächenpixeln: {@value}. */
    private static final int OVERVIEW_INSET_UI_PX = 16;

    /** Oberkante der Überschrift der Übersichtstafel in Oberflächenpixeln: {@value}. */
    private static final int OVERVIEW_TITLE_Y_UI_PX = 106;

    /** Oberkante der ersten Kennzahl in Oberflächenpixeln: {@value}. */
    private static final int FACT_Y_UI_PX = 130;

    /** Abstand zweier Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int FACT_SPACING_UI_PX = 20;

    /** Rechte Kante der Kennzahlwerte ab dem linken Tafelrand in Oberflächenpixeln: {@value}. */
    private static final int FACT_VALUE_RIGHT_UI_PX = 274;

    /** Oberkante des Bedrohungshinweises in Oberflächenpixeln: {@value}. */
    private static final int THREAT_Y_UI_PX = 340;

    /** Breite des Bedrohungshinweises in Oberflächenpixeln: {@value}. */
    private static final int THREAT_WIDTH_UI_PX = 258;

    /** Höchstzahl Zeilen des Bedrohungshinweises: {@value}. */
    private static final int THREAT_MAX_LINES = 5;

    /** Oberkante der Zeile mit Raum und Seed in Oberflächenpixeln: {@value}. */
    private static final int ROOM_LINE_Y_UI_PX = 460;

    /** Oberkante des Hinweises zum Wiedereinstieg in Oberflächenpixeln: {@value}. */
    private static final int HINT_LINE_Y_UI_PX = 476;

    private final ScreenNavigation navigation;
    private final ScreenServices services;

    /**
     * Erzeugt den Pause-Bildschirm.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    PauseScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
    }

    /**
     * Zeichnet Menü und Übersicht. Der Tauchgang wird einmal am Anfang gelesen, weil «ZUM
     * HAUPTMENÜ» ihn mitten im Bild beendet; die Übersicht zeichnet danach aus dem gelesenen Stand.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var p = run.view().player();
        drawMenu(g);
        // Überblick über den laufenden Tauchgang
        int x = CX + OVERVIEW_OFFSET_UI_PX;
        g.panel(x, PANEL_Y_UI_PX, OVERVIEW_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        g.text(x + OVERVIEW_INSET_UI_PX, OVERVIEW_TITLE_Y_UI_PX, "TAUCHGANG", Pal.TEAL_5);
        drawFacts(g, run, p, x);
        var threat = run.view().room().threat();
        if (threat != Threat.NONE)
            g.wrap(
                    x + OVERVIEW_INSET_UI_PX,
                    THREAT_Y_UI_PX,
                    THREAT_WIDTH_UI_PX,
                    "BEDROHUNG: " + threat.title() + ". Hilft: " + threat.counter(),
                    Pal.RED_4,
                    THREAT_MAX_LINES);
        g.center(
                CX,
                ROOM_LINE_Y_UI_PX,
                String.format(
                        "RAUM %02d/%d  ·  SEED %d",
                        run.view().room().depth() + 1, RoomGenerator.ROOM_COUNT, run.view().seed()),
                Gui.DIM);
        g.center(
                CX,
                HINT_LINE_Y_UI_PX,
                "Beim Verlassen startest du später am letzten Raumeingang.",
                Gui.DIM);
    }

    /**
     * Zeichnet die Menütafel mit fünf Tasten und der Taste zum Hauptmenü; eine ausgelöste Taste
     * wechselt den Bildschirm sofort, das Bild zeichnet trotzdem zu Ende.
     *
     * @param g Oberfläche des Bildes
     */
    private void drawMenu(Gui g) {
        g.panel(CX - MENU_HALF_WIDTH_UI_PX, PANEL_Y_UI_PX, MENU_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        g.screen(
                CX - BANNER_HALF_WIDTH_UI_PX,
                BANNER_Y_UI_PX,
                BANNER_WIDTH_UI_PX,
                BANNER_HEIGHT_UI_PX,
                Tone.TEAL);
        g.bigCenter(CX, TITLE_Y_UI_PX, "PAUSE", Gui.TEXT, TITLE_SCALE);
        g.center(CX, SUBTITLE_Y_UI_PX, "DAS BOOT WARTET.", Pal.TEAL_5);
        String[] labels = {"WEITERSPIELEN", "AUSRÜSTUNG", "BOOTSKARTE", "OPTIONEN", "STEUERUNG"};
        Runnable[] actions = {
            navigation::play,
            navigation::inventory,
            navigation::map,
            () -> navigation.settings(true),
            () -> navigation.help(true)
        };
        for (int i = 0; i < labels.length; i++)
            if (g.button(
                    "pause." + i,
                    CX - BUTTON_HALF_WIDTH_UI_PX,
                    FIRST_BUTTON_Y_UI_PX + i * BUTTON_SPACING_UI_PX,
                    BUTTON_WIDTH_UI_PX,
                    BUTTON_HEIGHT_UI_PX,
                    labels[i],
                    i == 0 ? Tone.AMBER : Tone.STEEL,
                    true)) actions[i].run();
        if (g.button(
                "menu",
                CX - BUTTON_HALF_WIDTH_UI_PX,
                TITLE_BUTTON_Y_UI_PX,
                BUTTON_WIDTH_UI_PX,
                TITLE_BUTTON_HEIGHT_UI_PX,
                "ZUM HAUPTMENÜ",
                Tone.QUIET,
                true)) navigation.title();
        g.prefer("pause.0");
    }

    /**
     * Zeichnet die Kennzahlen des Tauchgangs als Zeilen aus Name und Wert.
     *
     * @param g Oberfläche des Bildes
     * @param run Tauchgang, am Anfang des Bildes gelesen
     * @param p Figur des Tauchgangs
     * @param x linke Kante der Übersichtstafel in Oberflächenpixeln
     */
    private static void drawFacts(Gui g, GameRun run, Player p, int x) {
        String[][] facts = {
            {
                "RAUM",
                String.format("%02d/%d", run.view().room().depth() + 1, RoomGenerator.ROOM_COUNT)
            },
            {"DURCHLAUF", "" + (run.view().cycle() + 1)},
            {"SCHWIERIGKEIT", "" + run.view().pressure()},
            {"ESKALATION", run.view().escalation() > 0 ? "" + run.view().escalation() : "–"},
            {"LEVEL", "" + p.level()},
            {"GEGNER BESIEGT", "" + run.view().kills()},
            {
                "TAUCHZEIT",
                String.format(
                        "%02d:%02d",
                        (int) run.view().elapsed() / SECONDS_PER_MINUTE,
                        (int) run.view().elapsed() % SECONDS_PER_MINUTE)
            },
            {
                "UPGRADES",
                "" + p.build().items().values().stream().mapToInt(Integer::intValue).sum()
            },
            {"SCHROTT", "" + p.supplies().salvage()},
            {"KERNE", "" + p.supplies().cores()}
        };
        for (int i = 0; i < facts.length; i++) {
            g.text(
                    x + OVERVIEW_INSET_UI_PX,
                    FACT_Y_UI_PX + i * FACT_SPACING_UI_PX,
                    facts[i][0],
                    Gui.DIM);
            g.right(
                    x + FACT_VALUE_RIGHT_UI_PX,
                    FACT_Y_UI_PX + i * FACT_SPACING_UI_PX,
                    facts[i][1],
                    Pal.RUST_6);
        }
    }

    /**
     * Dämpft die Musik wie unter der Pause.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return Dämpfung von 0 (keine) bis 1
     */
    @Override
    public double musicDamping(boolean inGameModal) {
        return PAUSE_MUSIC_DAMPING_SHARE;
    }

    /**
     * Liegt immer über der angehaltenen Welt des Tauchgangs.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return {@code true}, wenn der Bildschirm über der angehaltenen Welt liegt
     */
    @Override
    public boolean overPausedRun(boolean inGameModal) {
        return true;
    }

    /**
     * Kehrt ins Spiel zurück.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        context.screens().play();
    }
}
