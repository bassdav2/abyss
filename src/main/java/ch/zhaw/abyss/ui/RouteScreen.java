package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_TEXT_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Routenwahl eines Tauchgangs: Routenleiste über alle Räume und je nächstem Raum eine
 * Karte mit Kamerabild, Bedrohung und Raumzustand; betritt den gewählten Raum.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}, Mitspieler {@link RouteCard}.
 */
final class RouteScreen implements Screen {
    /** Linke Kante des ersten Raumpunkts der Routenleiste in Oberflächenpixeln: {@value}. */
    private static final int BAR_LEFT_UI_PX = 48;

    /** Ränder links und rechts der Routenleiste zusammen in Oberflächenpixeln: {@value}. */
    private static final int BAR_INSETS_UI_PX = 96;

    /** Abstand der Verbindungslinie hinter einem Raumpunkt in Oberflächenpixeln: {@value}. */
    private static final int LINK_GAP_UI_PX = 6;

    /** Oberkante der Verbindungslinien in Oberflächenpixeln: {@value}. */
    private static final int LINK_Y_UI_PX = 75;

    /** Dicke der Verbindungslinien in Oberflächenpixeln: {@value}. */
    private static final int LINK_THICKNESS_UI_PX = 2;

    /** Verbindungslinie zu noch nicht erreichten Räumen (ARGB). */
    private static final int LINK_AHEAD = 0xFF1D2A38;

    /** Raumpunkt eines noch nicht erreichten Raums (ARGB). */
    private static final int DOT_AHEAD = 0xFF2A3440;

    /** Oberkante der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_MARK_Y_UI_PX = 71;

    /** Seitenlänge der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_MARK_UI_PX = 10;

    /** Abstand des Dorns der Bossmarke vom Raumpunkt in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_OFFSET_UI_PX = 3;

    /** Oberkante des Dorns der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_Y_UI_PX = 68;

    /** Breite des Dorns der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_WIDTH_UI_PX = 2;

    /** Höhe des Dorns der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_HEIGHT_UI_PX = 16;

    /** Oberkante eines Raumpunkts in Oberflächenpixeln: {@value}. */
    private static final int DOT_Y_UI_PX = 73;

    /** Seitenlänge eines Raumpunkts in Oberflächenpixeln: {@value}. */
    private static final int DOT_UI_PX = 6;

    /** Halbperioden des Blinkens von Wahlrahmen und Raumzustand je Sekunde: {@value}. */
    static final int BLINK_PER_SECOND = 3;

    /** Abstand des Wahlrahmens links vor dem Raumpunkt in Oberflächenpixeln: {@value}. */
    private static final int CURSOR_OFFSET_UI_PX = 3;

    /** Oberkante des Wahlrahmens in Oberflächenpixeln: {@value}. */
    private static final int CURSOR_Y_UI_PX = 69;

    /** Seitenlänge des Wahlrahmens in Oberflächenpixeln: {@value}. */
    private static final int CURSOR_UI_PX = 14;

    /** Räume je Sektion, für die Kürzel der Routenleiste: {@value}. */
    private static final int SECTOR = RoomGenerator.SECTOR_ROOMS;

    /** Oberkante der Sektionskürzel in Oberflächenpixeln: {@value}. */
    private static final int SECTOR_LABEL_Y_UI_PX = 88;

    /** Zeichen eines Sektionskürzels: {@value}. */
    private static final int SECTOR_LABEL_CHARS = 4;

    /** Breite einer Routenkarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_WIDTH_UI_PX = 440;

    /** Abstand zwischen zwei Routenkarten in Oberflächenpixeln: {@value}. */
    private static final int CARD_GAP_UI_PX = 24;

    /** Oberkante der Routenkarten in Oberflächenpixeln: {@value}. */
    private static final int CARD_Y_UI_PX = 104;

    /** Höhe einer Routenkarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_HEIGHT_UI_PX = 374;

    /**
     * Abstand der Taste zum Bleiben von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}.
     */
    private static final int STAY_BUTTON_TOP_UI_PX = 14;

    /** Breite der Taste zum Bleiben in Oberflächenpixeln: {@value}. */
    private static final int STAY_BUTTON_WIDTH_UI_PX = 240;

    /** Höhe der Taste zum Bleiben in Oberflächenpixeln: {@value}. */
    private static final int STAY_BUTTON_HEIGHT_UI_PX = 24;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private final RouteCard card;

    /**
     * Erzeugt die Routenwahl mit ihrer Routenkarte.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    RouteScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
        this.card = new RouteCard(services, this::chooseRoute);
    }

    /**
     * Zeichnet Routenleiste, je nächstem Raum eine Karte und die Taste zum Bleiben. Der Tauchgang
     * wird einmal am Anfang gelesen.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var f = g.frame();
        g.header("NAVIGATION", "DEIN WEG NACH VORN.", Tone.TEAL);
        drawRouteBar(g, f, run);
        var choices = run.view().nextRooms();
        int w = CARD_WIDTH_UI_PX, gap = CARD_GAP_UI_PX;
        int left = CX - (choices.size() * w + (choices.size() - 1) * gap) / 2;
        for (int i = 0; i < choices.size(); i++)
            card.routeCard(
                    g, choices.get(i), i, left + i * (w + gap), CARD_Y_UI_PX, w, CARD_HEIGHT_UI_PX);
        g.prefer("offer.0");
        if (g.button(
                "stay",
                MARGIN_UI_PX,
                FOOT + STAY_BUTTON_TOP_UI_PX,
                STAY_BUTTON_WIDTH_UI_PX,
                STAY_BUTTON_HEIGHT_UI_PX,
                "← NOCH IM RAUM BLEIBEN",
                Tone.QUIET,
                true)) navigation.play();
        g.right(W - MARGIN_UI_PX, FOOT + FOOT_TEXT_TOP_UI_PX, "[1] / [2] ODER ENTER", Gui.DIM);
    }

    /**
     * Zeichnet die Routenleiste: Verbindungslinien, Raumpunkte, Bossmarken, den blinkenden
     * Wahlrahmen am nächsten Raum und die Sektionskürzel.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param run Tauchgang, am Anfang des Bildes gelesen
     */
    private static void drawRouteBar(Gui g, Frame f, GameRun run) {
        // Routenleiste
        int count = RoomGenerator.ROOM_COUNT;
        int step = (W - BAR_INSETS_UI_PX) / (count - 1);
        for (int i = 0; i < count; i++) {
            int x = BAR_LEFT_UI_PX + i * step;
            boolean passed = i <= run.view().room().depth();
            boolean next = i == run.view().room().depth() + 1;
            boolean boss = RoomGenerator.bossDepth(i);
            if (i < count - 1)
                f.fill(
                        x + LINK_GAP_UI_PX,
                        LINK_Y_UI_PX,
                        step - LINK_GAP_UI_PX,
                        LINK_THICKNESS_UI_PX,
                        i < run.view().room().depth() ? Pal.RUST_3 : LINK_AHEAD);
            int color = next ? Pal.TEAL_5 : passed ? Pal.RUST_6 : boss ? Pal.RED_2 : DOT_AHEAD;
            drawRoomMark(f, x, boss, color);
            if (next && ((int) (g.time() * BLINK_PER_SECOND)) % 2 == 0)
                f.rect(
                        x - CURSOR_OFFSET_UI_PX,
                        CURSOR_Y_UI_PX,
                        CURSOR_UI_PX,
                        CURSOR_UI_PX,
                        Pal.TEAL_5);
            if (i % SECTOR == 0)
                g.text(
                        x,
                        SECTOR_LABEL_Y_UI_PX,
                        RoomPlan.sectorName(i / SECTOR).substring(0, SECTOR_LABEL_CHARS),
                        i / SECTOR == run.view().room().sector() ? Pal.RUST_6 : Gui.DIM);
        }
    }

    /**
     * Zeichnet einen Raumpunkt oder, in einer Bosstiefe, die Bossmarke mit Dorn.
     *
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param x linke Kante des Raumpunkts in Oberflächenpixeln
     * @param boss ob der Raum in einer Bosstiefe liegt
     * @param color Farbe der Marke (ARGB)
     */
    private static void drawRoomMark(Frame f, int x, boolean boss, int color) {
        if (boss) {
            f.fill(x - 1, BOSS_MARK_Y_UI_PX, BOSS_MARK_UI_PX, BOSS_MARK_UI_PX, color);
            f.fill(
                    x + BOSS_SPIKE_OFFSET_UI_PX,
                    BOSS_SPIKE_Y_UI_PX,
                    BOSS_SPIKE_WIDTH_UI_PX,
                    BOSS_SPIKE_HEIGHT_UI_PX,
                    color);
        } else f.fill(x + 1, DOT_Y_UI_PX, DOT_UI_PX, DOT_UI_PX, color);
    }

    /**
     * Betritt einen Raum per Index.
     *
     * @param index Index des nächsten Raums in der Routenwahl
     */
    void chooseRoute(int index) {
        if (services.service().chooseNextRoom(index)) navigation.play();
    }

    /**
     * Dämpft die Musik wie unter den Auswahlbildschirmen.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return Dämpfung von 0 (keine) bis 1
     */
    @Override
    public double musicDamping(boolean inGameModal) {
        return CHOICE_MUSIC_DAMPING_SHARE;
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

    /**
     * Betritt den Raum mit der gewählten Nummer.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (digit >= 0) chooseRoute(digit);
    }
}
