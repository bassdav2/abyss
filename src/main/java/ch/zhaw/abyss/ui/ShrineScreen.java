package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;
import static ch.zhaw.abyss.ui.RunScreenLayout.footer;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Schrein eines Tauchgangs mit seinen Handelskarten und nimmt einen Handel an.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class ShrineScreen implements Screen {
    /** Breite einer Handelskarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_WIDTH_UI_PX = 264;

    /** Abstand zwischen zwei Handelskarten in Oberflächenpixeln: {@value}. */
    private static final int CARD_GAP_UI_PX = 24;

    /** Oberkante der Handelskarten in Ruhelage in Oberflächenpixeln: {@value}. */
    private static final int CARD_Y_UI_PX = 80;

    /** Kreisfrequenz des Schwebens der Handelskarten in Radiant pro Sekunde: {@value}. */
    private static final double BOB_RADIANS_PER_SECOND = 1.6;

    /**
     * Ausschlag des Schwebens der Handelskarten nach oben und unten in Oberflächenpixeln: {@value}.
     */
    private static final int BOB_AMPLITUDE_UI_PX = 2;

    /** Höhe einer Handelskarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_HEIGHT_UI_PX = 372;

    /** Abstand der Kennzeile vom linken Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int LABEL_X_UI_PX = 10;

    /** Abstand der Kennzeile vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int LABEL_Y_UI_PX = 4;

    /** Abstand der Aktionszeile vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int ACTION_Y_UI_PX = 340;

    /** Vergrösserung der Aktionszeile: {@value}. */
    private static final int ACTION_SCALE = 2;

    private final ScreenNavigation navigation;
    private final ScreenServices services;

    /**
     * Erzeugt den Schrein.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    ShrineScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
    }

    /**
     * Zeichnet die Handelskarten des Schreins und die Ressourcen-Fusszeile. Der Tauchgang wird
     * einmal am Anfang gelesen.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var f = g.frame();
        g.header("SCHREIN", "EIN OPFER, EIN HANDEL.", Tone.VIOLET);
        var deals = run.view().deals();
        int w = CARD_WIDTH_UI_PX, gap = CARD_GAP_UI_PX;
        int left = CX - (deals.size() * w + (deals.size() - 1) * gap) / 2;
        for (int i = 0; i < deals.size(); i++) {
            var deal = deals.get(i);
            int x = left + i * (w + gap),
                    y =
                            CARD_Y_UI_PX
                                    + (int)
                                            Math.round(
                                                    Math.sin(g.time() * BOB_RADIANS_PER_SECOND + i)
                                                            * BOB_AMPLITUDE_UI_PX);
            if (g.card(
                    "offer." + i,
                    x,
                    y,
                    w,
                    CARD_HEIGHT_UI_PX,
                    Pal.VIOLET_4,
                    !run.view().dealTaken())) acceptDeal(i);
            g.text(x + LABEL_X_UI_PX, y + LABEL_Y_UI_PX, "HANDEL " + (i + 1), Pal.VIOLET_5);
            ShrineDealCard.drawDealIcon(g, f, x, y, w);
            ShrineDealCard.drawDealTexts(g, deal, x, y, w);
            g.bigCenter(
                    x + w / 2,
                    y + ACTION_Y_UI_PX,
                    "[" + (i + 1) + "] ANNEHMEN",
                    Pal.VIOLET_4,
                    ACTION_SCALE);
        }
        g.prefer("offer.0");
        drawFooter(g, run);
    }

    /**
     * Zeichnet die Ressourcen-Fusszeile und die Taste zum Gehen.
     *
     * @param g Oberfläche des Bildes
     * @param run Tauchgang, am Anfang des Bildes gelesen
     */
    private void drawFooter(Gui g, GameRun run) {
        var p = run.view().player();
        footer(
                g,
                p.supplies().salvage(),
                p.supplies().repairKits(),
                p.build().stats().maxRepairKits(),
                p.health(),
                p.maxHealth());
        if (g.button(
                "leave",
                W - MARGIN_UI_PX - FOOT_BUTTON_WIDTH_UI_PX,
                FOOT + FOOT_BUTTON_TOP_UI_PX,
                FOOT_BUTTON_WIDTH_UI_PX,
                FOOT_BUTTON_HEIGHT_UI_PX,
                "GEHEN",
                Tone.STEEL,
                true)) navigation.play();
    }

    /**
     * Nimmt einen Kapellenhandel per Index an.
     *
     * @param index Index des Handels in der Auslage des Schreins
     */
    void acceptDeal(int index) {
        var run = services.run();
        if (index < 0 || index >= run.view().deals().size()) return;
        if (services.service().acceptDeal(run.view().deals().get(index))) navigation.play();
        else services.toast("Dafür fehlt dir etwas");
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
     * Nimmt den Handel mit der gewählten Nummer an.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (digit >= 0) acceptDeal(digit);
    }
}
