package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;
import static ch.zhaw.abyss.ui.RunScreenLayout.footer;

import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

import java.util.List;

/**
 * Zeichnet die Beute, den Schwarzmarkt und die Werkstatt eines Raums als Angebotskarten und nimmt
 * ein Angebot.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}, Mitspieler {@link OfferCards}.
 */
final class RewardScreen implements Screen {
    /** Höchstzahl der Angebote, die als grosse Karten nebeneinander stehen: {@value}. */
    private static final int MAX_LARGE_CARDS = 4;

    /** Kompakte Karten je Reihe: {@value}. */
    private static final int GRID_COLUMNS = 4;

    /** Breite einer kompakten Karte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_WIDTH_UI_PX = 222;

    /** Höhe einer kompakten Karte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_HEIGHT_UI_PX = 168;

    /** Waagrechter Abstand zweier kompakter Karten in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_GAP_UI_PX = 12;

    /** Oberkante der ersten Reihe kompakter Karten in Oberflächenpixeln: {@value}. */
    private static final int GRID_Y_UI_PX = 72;

    /** Senkrechter Abstand zweier Reihen kompakter Karten in Oberflächenpixeln: {@value}. */
    private static final int GRID_ROW_GAP_UI_PX = 14;

    /** Oberkante der grossen Karten in Oberflächenpixeln: {@value}. */
    private static final int CARDS_Y_UI_PX = 76;

    private final ScreenNavigation navigation;
    private final Navigator services;
    private final OfferCards cards;

    /**
     * Erzeugt den Bildschirm für Beute, Schwarzmarkt und Werkstatt.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters; als {@link
     *     Navigator}, weil die Angebotskarten diesen Typ nehmen
     */
    RewardScreen(ScreenNavigation navigation, Navigator services) {
        this.navigation = navigation;
        this.services = services;
        this.cards = new OfferCards(services, this::choose);
    }

    /**
     * Zeichnet Kopfzeile nach Raumart, die Angebote und die Fusszeile.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var p = run.view().player();
        var kind = run.view().room().kind();
        String kicker, title;
        switch (kind) {
            case MERCHANT -> {
                kicker = "SCHWARZMARKT";
                title = "„ALLES HAT SEINEN PREIS.“";
            }
            case WORKSHOP -> {
                kicker = "WERKSTATT";
                title = run.view().repaired() ? "REPARIERT. VOLLE ENERGIE." : "DURCHATMEN.";
            }
            case ELITE -> {
                kicker = "SELTENE BEUTE";
                title = "MACH DIESEN RUN ZU DEINEM.";
            }
            case BOSS -> {
                kicker = "BOSS-BEUTE";
                title = "DIE BEUTE EINES BOSSES.";
            }
            default -> {
                kicker = "BEUTEKAPSEL";
                title = "WÄHLE EIN UPGRADE.";
            }
        }
        boolean shop = kind == RoomPlan.Kind.MERCHANT || kind == RoomPlan.Kind.WORKSHOP;
        g.header(kicker, title, shop ? Tone.AMBER : Tone.TEAL);
        var offers = run.view().offers();
        drawOffers(g, offers, shop);
        g.prefer("offer.0");
        drawFooter(g, p, offers, shop);
    }

    /**
     * Setzt die Angebote als grosse Karten oder, im Laden und ab fünf Angeboten, als kompaktes
     * Raster.
     *
     * @param g Oberfläche des Bildes
     * @param offers Angebote, einmal am Anfang des Bildes gelesen
     * @param shop ob der Raum ein Händler oder eine Werkstatt ist
     */
    private void drawOffers(Gui g, List<Offer> offers, boolean shop) {
        if (shop || offers.size() > MAX_LARGE_CARDS) {
            int columns = GRID_COLUMNS,
                    w = COMPACT_WIDTH_UI_PX,
                    h = COMPACT_HEIGHT_UI_PX,
                    gap = COMPACT_GAP_UI_PX;
            int left = CX - (columns * w + (columns - 1) * gap) / 2;
            for (int i = 0; i < offers.size(); i++)
                cards.compactCard(
                        g,
                        offers.get(i),
                        i,
                        left + (i % columns) * (w + gap),
                        GRID_Y_UI_PX + (i / columns) * (h + GRID_ROW_GAP_UI_PX),
                        w,
                        h);
        } else cards.cards(g, offers, CARDS_Y_UI_PX);
    }

    /**
     * Zeichnet die Ressourcen-Fusszeile und die Taste zum Gehen.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     * @param offers Angebote, einmal am Anfang des Bildes gelesen
     * @param shop ob der Raum ein Händler oder eine Werkstatt ist
     */
    private void drawFooter(Gui g, Player p, List<Offer> offers, boolean shop) {
        footer(
                g,
                p.supplies().salvage(),
                p.supplies().repairKits(),
                p.build().stats().maxRepairKits(),
                p.health(),
                p.maxHealth());
        String leave = offers.isEmpty() || shop ? "FERTIG  →" : "SPÄTER";
        if (g.button(
                "leave",
                W - MARGIN_UI_PX - FOOT_BUTTON_WIDTH_UI_PX,
                FOOT + FOOT_BUTTON_TOP_UI_PX,
                FOOT_BUTTON_WIDTH_UI_PX,
                FOOT_BUTTON_HEIGHT_UI_PX,
                leave,
                Tone.STEEL,
                true)) navigation.play();
    }

    /**
     * Nimmt ein Angebot per Index, etwa über die Zifferntasten.
     *
     * @param index Index in den aktuellen Angeboten
     */
    void choose(int index) {
        var run = services.run();
        if (index < 0 || index >= run.view().offers().size()) return;
        boolean shop =
                run.view().room().kind() == RoomPlan.Kind.MERCHANT
                        || run.view().room().kind() == RoomPlan.Kind.WORKSHOP;
        if (services.service().take(run.view().offers().get(index))) {
            if (!shop) navigation.play();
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
     * Kehrt ins Spiel zurück.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        context.screens().play();
    }

    /**
     * Nimmt das Angebot mit der gewählten Nummer.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (digit >= 0) choose(digit);
    }
}
