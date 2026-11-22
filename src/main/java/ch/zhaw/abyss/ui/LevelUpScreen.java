package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BAR;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_UI_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Upgrade-Wahl beim Level-Up mitten im Kampf und nimmt die gewählte Karte.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}, Mitspieler {@link OfferCards}.
 */
final class LevelUpScreen implements Screen {
    /** Zahl offener Level-Ups, bei der keine weiteren mehr folgen: {@value}. */
    private static final int SINGLE_PENDING_CHOICE = 1;

    /** Oberkante der Karten in Oberflächenpixeln: {@value}. */
    private static final int CARDS_Y_UI_PX = 76;

    /** Abstand der Levelanzeige von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int LEVEL_TEXT_TOP_UI_PX = 16;

    /** Vergrösserung der Levelanzeige: {@value}. */
    private static final int LEVEL_TEXT_SCALE = 2;

    /** Linke Kante der Statuszeile in der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int STATUS_TEXT_X_UI_PX = 160;

    /** Abstand der Statuszeile von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int STATUS_TEXT_TOP_UI_PX = 20;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private final OfferCards cards;

    /**
     * Erzeugt den Bildschirm für das Level-Up.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    LevelUpScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
        this.cards = new OfferCards(services, this::chooseLevel);
    }

    /**
     * Zeichnet die Upgrade-Karten des Level-Ups und die Statuszeile; das gezeigte Level zählt die
     * noch offenen Level-Ups zurück.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var p = run.view().player();
        int shown = p.level() - run.view().pendingLevelUps() + 1;
        g.header(
                "LEVEL " + shown,
                run.view().pendingLevelUps() > SINGLE_PENDING_CHOICE
                        ? "WÄHLE · NOCH " + (run.view().pendingLevelUps() - 1) + " WEITERE"
                        : "WÄHLE EIN UPGRADE",
                Tone.VIOLET);
        cards.cards(g, run.view().levelOffers(), CARDS_Y_UI_PX);
        g.prefer("offer.0");
        var f = g.frame();
        f.fill(0, FOOT, WIDTH_UI_PX, HEIGHT_UI_PX - FOOT, FOOT_BAR);
        f.fill(0, FOOT, WIDTH_UI_PX, FOOT_EDGE_UI_PX, FOOT_EDGE);
        g.big(
                MARGIN_UI_PX,
                FOOT + LEVEL_TEXT_TOP_UI_PX,
                "LEVEL " + p.level(),
                Pal.VIOLET_4,
                LEVEL_TEXT_SCALE);
        g.text(
                STATUS_TEXT_X_UI_PX,
                FOOT + STATUS_TEXT_TOP_UI_PX,
                "UPGRADES "
                        + p.build().items().values().stream().mapToInt(Integer::intValue).sum()
                        + "   ·   LEBEN "
                        + Math.round(p.health())
                        + "/"
                        + Math.round(p.maxHealth())
                        + "   ·   DIE ZEIT STEHT STILL   ·   ZIFFERN 1–4 WÄHLEN",
                Gui.MUTED);
    }

    /**
     * Nimmt eine Karte des Level-Ups per Index und kehrt ins Spiel zurück, wenn kein Level-Up mehr
     * offen ist.
     *
     * @param index Index in den Angeboten des Level-Ups
     */
    void chooseLevel(int index) {
        var run = services.run();
        var offers = run.view().levelOffers();
        if (index < 0 || index >= offers.size()) return;
        if (services.service().chooseLevelUp(offers.get(index))) {
            if (run.view().pendingLevelUps() == 0) navigation.play();
        } else services.toast("Nicht möglich");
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
     * Öffnet die Pause; die Wahl bleibt offen.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        context.screens().pause();
    }

    /**
     * Nimmt die Karte mit der gewählten Nummer.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (digit >= 0) chooseLevel(digit);
    }
}
