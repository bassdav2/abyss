package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;

import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.ui.gui.Gui;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * Zeichnet Angebote als Hologramm-Karten: grosse Karten nebeneinander für Beute und Level-Up,
 * kompakte Karten im Raster für Händler und Werkstatt.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), Mitspieler {@link
 * OfferPresentation}, {@link LargeOfferCard} und {@link CompactOfferCard}.
 */
final class OfferCards {
    /** Kartenzahl, mit der die Reihe mindestens gesetzt wird: {@value}. */
    private static final int MIN_CARD_COUNT = 1;

    /** Kartenzahl, ab der die grossen Karten schmaler und enger stehen: {@value}. */
    private static final int MANY_CARDS = 4;

    /** Breite einer grossen Karte ab vier Karten in Oberflächenpixeln: {@value}. */
    private static final int CARD_WIDTH_MANY_UI_PX = 208;

    /** Breite einer grossen Karte bis drei Karten in Oberflächenpixeln: {@value}. */
    private static final int CARD_WIDTH_UI_PX = 236;

    /** Abstand der grossen Karten ab vier Karten in Oberflächenpixeln: {@value}. */
    private static final int CARD_GAP_MANY_UI_PX = 14;

    /** Abstand der grossen Karten bis drei Karten in Oberflächenpixeln: {@value}. */
    private static final int CARD_GAP_UI_PX = 22;

    /** Kreisfrequenz des Schwebens der grossen Karten in Radiant pro Sekunde: {@value}. */
    private static final int BOB_RADIANS_PER_SECOND = 2;

    /** Phasenversatz des Schwebens von Karte zu Karte in Radiant: {@value}. */
    private static final double BOB_PHASE_PER_CARD_RADIANS = 1.3;

    /** Ausschlag des Schwebens nach oben und unten in Oberflächenpixeln: {@value}. */
    private static final int BOB_AMPLITUDE_UI_PX = 2;

    /** Höhe einer grossen Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_HEIGHT_UI_PX = 386;

    /** Abstand der Kennzeile vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    static final int TAG_Y_UI_PX = 4;

    /** Anteil Weiss in der Farbe der Kennzeile: {@value}. */
    static final double TAG_WHITE_SHARE = .2;

    /**
     * Lage und Grösse einer Angebotskarte in Oberflächenpixeln.
     *
     * @param x linke Kante
     * @param y obere Kante
     * @param width Breite
     * @param height Höhe
     */
    record CardBounds(int x, int y, int width, int height) {}

    private final LargeOfferCard large;
    private final CompactOfferCard compact;

    /**
     * Erzeugt beide Kartenarten mit gemeinsamer Darstellung und fester Auswahlaktion.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters; als {@link
     *     Navigator}, weil die Angebotskarten diesen Typ nehmen
     * @param select Aktion einer ausgelösten Karte, erhält den Index des Angebots
     */
    OfferCards(Navigator services, IntConsumer select) {
        var presentation = new OfferPresentation(services);
        this.large = new LargeOfferCard(services, presentation, select);
        this.compact = new CompactOfferCard(services, presentation, select);
    }

    /**
     * Zeichnet grosse Karten nebeneinander, mittig und leicht schwebend.
     *
     * @param g Oberfläche des Bildes
     * @param offers Angebote, einmal vor dem Zeichnen gelesen
     * @param top Oberkante der Karten in Oberflächenpixeln
     */
    void cards(Gui g, List<Offer> offers, int top) {
        int count = Math.max(MIN_CARD_COUNT, offers.size());
        int w = count >= MANY_CARDS ? CARD_WIDTH_MANY_UI_PX : CARD_WIDTH_UI_PX,
                gap = count >= MANY_CARDS ? CARD_GAP_MANY_UI_PX : CARD_GAP_UI_PX;
        int left = CX - (count * w + (count - 1) * gap) / 2;
        for (int i = 0; i < offers.size(); i++) {
            int bob =
                    (int)
                            Math.round(
                                    Math.sin(
                                                    g.time() * BOB_RADIANS_PER_SECOND
                                                            + i * BOB_PHASE_PER_CARD_RADIANS)
                                            * BOB_AMPLITUDE_UI_PX);
            large.fullCard(
                    g, offers.get(i), i, left + i * (w + gap), top + bob, w, CARD_HEIGHT_UI_PX);
        }
    }

    /**
     * Leitet weiter an {@link CompactOfferCard#compactCard(Gui, Offer, int, int, int, int, int)}.
     *
     * @param g Oberfläche des Bildes
     * @param offer Angebot der Karte
     * @param index Index des Angebots
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    void compactCard(Gui g, Offer offer, int index, int x, int y, int w, int h) {
        compact.compactCard(g, offer, index, x, y, w, h);
    }
}
