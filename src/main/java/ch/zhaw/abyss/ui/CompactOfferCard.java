package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.OfferCards.TAG_WHITE_SHARE;
import static ch.zhaw.abyss.ui.OfferCards.TAG_Y_UI_PX;

import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.OfferCards.CardBounds;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;

import java.util.function.IntConsumer;

/**
 * Zeichnet eine kompakte Angebotskarte mit Preis für Händler und Werkstatt: Kennzeile, Symbol,
 * Name, Wirkung, Synergiehinweis, Zifferntaste und Preis. Ob das Angebot möglich und bezahlbar ist,
 * wird vor dem Auslösen bestimmt.
 *
 * <p>Muster: Pure Fabrication (aus {@link OfferCards} gelöst).
 */
final class CompactOfferCard {
    /**
     * Abstand der Kennzeile vom linken Rand einer kompakten Karte in Oberflächenpixeln: {@value}.
     */
    private static final int COMPACT_TAG_X_UI_PX = 8;

    /**
     * Abstand von Symbol, Wirkung und Fusszeilen vom linken Rand einer kompakten Karte in
     * Oberflächenpixeln: {@value}.
     */
    private static final int COMPACT_TEXT_X_UI_PX = 10;

    /** Abstand des Symbols vom oberen Rand einer kompakten Karte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_ICON_Y_UI_PX = 26;

    /** Vergrösserung des Symbols einer kompakten Karte: {@value}. */
    private static final int COMPACT_ICON_SCALE = 3;

    /** Abstand des Titels vom linken Rand einer kompakten Karte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_TITLE_X_UI_PX = 66;

    /** Abstand des Titels vom oberen Rand einer kompakten Karte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_TITLE_Y_UI_PX = 28;

    /** Um so viel ist der Titel schmaler als die kompakte Karte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_TITLE_INSETS_UI_PX = 76;

    /** Höchstzahl Zeilen des Titels einer kompakten Karte: {@value}. */
    private static final int COMPACT_TITLE_MAX_LINES = 3;

    /** Abstand der Wirkung vom oberen Rand einer kompakten Karte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_EFFECT_Y_UI_PX = 80;

    /**
     * Ränder links und rechts der Wirkung einer kompakten Karte zusammen in Oberflächenpixeln:
     * {@value}.
     */
    private static final int COMPACT_TEXT_INSETS_UI_PX = 20;

    /** Höchstzahl Zeilen der Wirkung einer kompakten Karte: {@value}. */
    private static final int COMPACT_EFFECT_MAX_LINES = 4;

    /**
     * Abstand des Synergiehinweises vom unteren Rand einer kompakten Karte in Oberflächenpixeln:
     * {@value}.
     */
    private static final int COMPACT_SYNERGY_BOTTOM_UI_PX = 42;

    /**
     * Abstand der Zifferntaste vom unteren Rand einer kompakten Karte in Oberflächenpixeln:
     * {@value}.
     */
    private static final int COMPACT_KEY_BOTTOM_UI_PX = 22;

    /**
     * Abstand des Preises vom rechten Rand einer kompakten Karte in Oberflächenpixeln: {@value}.
     */
    private static final int COMPACT_PRICE_RIGHT_UI_PX = 10;

    /**
     * Abstand des Preises vom unteren Rand einer kompakten Karte in Oberflächenpixeln: {@value}.
     */
    private static final int COMPACT_PRICE_BOTTOM_UI_PX = 26;

    /** Vergrösserung des Preises: {@value}. */
    private static final int COMPACT_PRICE_SCALE = 2;

    private final ScreenServices services;
    private final OfferPresentation presentation;

    /** Aktion einer ausgelösten Karte; erhält den Index des Angebots. */
    private final IntConsumer select;

    /**
     * Erzeugt eine kompakte Karte mit fester Auswahlaktion.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     * @param presentation Darstellung der Angebote, mit der grossen Karte geteilt
     * @param select Aktion einer ausgelösten Karte, erhält den Index des Angebots
     */
    CompactOfferCard(ScreenServices services, OfferPresentation presentation, IntConsumer select) {
        this.services = services;
        this.presentation = presentation;
        this.select = select;
    }

    /**
     * Zeichnet eine kompakte Karte mit Preis für Händler und Werkstatt. Ob das Angebot möglich und
     * bezahlbar ist, wird vor dem Auslösen bestimmt.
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
        var p = services.run().view().player();
        boolean affordable = p.supplies().salvage() >= offer.price();
        // Bitgenau (V32): Die Regel liest die Figur je Abfrage neu, nicht aus p.
        boolean enabled = offer.possibleFor(services.run().view().player()) && affordable;
        int accent = OfferPresentation.accent(offer);
        String id = "offer." + index;
        if (g.card(id, x, y, w, h, accent, enabled)) select.accept(index);
        g.text(
                x + COMPACT_TAG_X_UI_PX,
                y + TAG_Y_UI_PX,
                presentation.tag(offer),
                Pal.mix(accent, Pal.WHITE, TAG_WHITE_SHARE));
        g.icon(
                presentation.icon(offer),
                x + COMPACT_TEXT_X_UI_PX,
                y + COMPACT_ICON_Y_UI_PX,
                COMPACT_ICON_SCALE);
        g.wrap(
                x + COMPACT_TITLE_X_UI_PX,
                y + COMPACT_TITLE_Y_UI_PX,
                w - COMPACT_TITLE_INSETS_UI_PX,
                offer.title().toUpperCase(),
                Gui.TEXT,
                COMPACT_TITLE_MAX_LINES);
        g.wrap(
                x + COMPACT_TEXT_X_UI_PX,
                y + COMPACT_EFFECT_Y_UI_PX,
                w - COMPACT_TEXT_INSETS_UI_PX,
                offer.effect().replace('\n', ' '),
                Pal.RUST_6,
                COMPACT_EFFECT_MAX_LINES);
        drawCompactSynergy(g, p, offer, new CardBounds(x, y, w, h));
        drawCompactPrice(g, offer, index, affordable, new CardBounds(x, y, w, h));
    }

    /**
     * Zeichnet den Synergiehinweis, falls das Upgrade eine Synergie vervollständigt.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     * @param offer Angebot der Karte
     * @param b Lage und Grösse der Karte
     */
    private static void drawCompactSynergy(Gui g, Player p, Offer offer, CardBounds b) {
        int x = b.x(), y = b.y(), h = b.height();
        if (offer.type() == Offer.Type.ITEM) {
            var completes = Synergy.completedBy(p.build().items(), offer.item());
            if (!completes.isEmpty())
                g.text(
                        x + COMPACT_TEXT_X_UI_PX,
                        y + h - COMPACT_SYNERGY_BOTTOM_UI_PX,
                        "+ SYNERGIE " + completes.getFirst().title().toUpperCase(),
                        Pal.VIOLET_4);
        }
    }

    /**
     * Zeichnet Zifferntaste und Preis; ein nicht mögliches Angebot zeigt VOLL, ein zu teures den
     * Preis in Rot.
     *
     * @param g Oberfläche des Bildes
     * @param offer Angebot der Karte
     * @param index Index des Angebots
     * @param affordable ob der Schrott vor dem Auslösen reichte
     * @param b Lage und Grösse der Karte
     */
    private void drawCompactPrice(Gui g, Offer offer, int index, boolean affordable, CardBounds b) {
        int x = b.x(), y = b.y(), w = b.width(), h = b.height();
        String price = offer.price() > 0 ? offer.price() + " SCHROTT" : "GRATIS";
        g.text(
                x + COMPACT_TEXT_X_UI_PX,
                y + h - COMPACT_KEY_BOTTOM_UI_PX,
                "[" + (index + 1) + "]",
                Gui.DIM);
        String label = offer.possibleFor(services.run().view().player()) ? price : "VOLL";
        g.big(
                x + w - COMPACT_PRICE_RIGHT_UI_PX - g.font().width(label, COMPACT_PRICE_SCALE),
                y + h - COMPACT_PRICE_BOTTOM_UI_PX,
                label,
                !offer.possibleFor(services.run().view().player())
                        ? Gui.DIM
                        : affordable ? Pal.RUST_6 : Pal.RED_4,
                COMPACT_PRICE_SCALE);
    }
}
