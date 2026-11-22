package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.OfferCards.TAG_WHITE_SHARE;
import static ch.zhaw.abyss.ui.OfferCards.TAG_Y_UI_PX;

import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.ui.OfferCards.CardBounds;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.function.IntConsumer;

/**
 * Zeichnet eine grosse Angebotskarte für Beute und Level-Up: Kennzeile, Symbolschacht mit
 * Fokusleuchten, Name, Wirkung so gross wie möglich, Herkunft, Hinweise und Aktionszeile; bei einer
 * Evolution dazu den schillernden Prismenrahmen.
 *
 * <p>Muster: Pure Fabrication (aus {@link OfferCards} gelöst).
 */
final class LargeOfferCard {
    /** Abstand der Kennzeile vom linken Rand einer grossen Karte in Oberflächenpixeln: {@value}. */
    private static final int TAG_X_UI_PX = 10;

    /** Halbe Seitenlänge des Symbolschachts in Oberflächenpixeln: {@value}. */
    private static final int SHAFT_HALF_UI_PX = 40;

    /** Abstand des Symbolschachts vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int SHAFT_Y_UI_PX = 28;

    /** Seitenlänge des Symbolschachts in Oberflächenpixeln: {@value}. */
    private static final int SHAFT_UI_PX = 80;

    /** Grund des Symbolschachts (ARGB). */
    private static final int SHAFT_FILL = 0xFF03080C;

    /** Deckkraft des Rahmens um den Symbolschacht: {@value}. */
    private static final double SHAFT_EDGE_ALPHA = .5;

    /**
     * Halbe Seitenlänge des Leuchtens im Schacht der fokussierten Karte in Oberflächenpixeln:
     * {@value}.
     */
    private static final int FOCUS_GLOW_HALF_UI_PX = 39;

    /** Abstand des Leuchtens im Schacht vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int FOCUS_GLOW_Y_UI_PX = 29;

    /** Seitenlänge des Leuchtens im Schacht in Oberflächenpixeln: {@value}. */
    private static final int FOCUS_GLOW_UI_PX = 78;

    /** Mittlere Deckkraft des Leuchtens im Schacht: {@value}. */
    private static final double FOCUS_GLOW_ALPHA = .08;

    /** Ausschlag der Deckkraft des Leuchtens im Schacht: {@value}. */
    private static final double FOCUS_PULSE_ALPHA = .04;

    /** Kreisfrequenz des Pulsierens im Schacht in Radiant pro Sekunde: {@value}. */
    private static final int FOCUS_PULSE_RADIANS_PER_SECOND = 6;

    /** Halbe Breite des grossen Symbols in Oberflächenpixeln: {@value}. */
    private static final int ICON_HALF_UI_PX = 32;

    /** Abstand des grossen Symbols vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int ICON_Y_UI_PX = 36;

    /** Vergrösserung des grossen Symbols: {@value}. */
    private static final int ICON_SCALE = 4;

    /** Abstand des Titels vom oberen Rand einer grossen Karte in Oberflächenpixeln: {@value}. */
    private static final int TITLE_Y_UI_PX = 122;

    /** Abstand der Texte vom linken Rand einer grossen Karte in Oberflächenpixeln: {@value}. */
    static final int TEXT_X_UI_PX = 12;

    /**
     * Ränder links und rechts der Texte einer grossen Karte zusammen in Oberflächenpixeln:
     * {@value}.
     */
    static final int TEXT_INSETS_UI_PX = 24;

    /** Höchstzahl Zeilen des Titels einer grossen Karte: {@value}. */
    private static final int TITLE_MAX_LINES = 2;

    /** Vergrösserung des Titels einer grossen Karte: {@value}. */
    private static final int TITLE_SCALE = 2;

    /** Abstand nach Titel und Wirkung in Oberflächenpixeln: {@value}. */
    private static final int BLOCK_GAP_UI_PX = 8;

    /** Grösste Vergrösserung, in der die Wirkung gesetzt wird: {@value}. */
    private static final int EFFECT_MAX_SCALE = 4;

    /** Vergrösserung der Wirkung, bei der sie höchstens vier Zeilen bekommt: {@value}. */
    private static final int EFFECT_DOUBLE_SCALE = 2;

    /** Höchstzahl Zeilen der Wirkung in doppelter Grösse: {@value}. */
    private static final int EFFECT_DOUBLE_MAX_LINES = 4;

    /** Höchstzahl Zeilen der Wirkung in jeder anderen Grösse: {@value}. */
    private static final int EFFECT_MAX_LINES = 5;

    /**
     * Abstand zweier Punkte des Prismenrahmens entlang des Umfangs in Oberflächenpixeln: {@value}.
     */
    private static final int PRISM_STEP_UI_PX = 2;

    /**
     * Abstand des Prismenrahmens ausserhalb der Karte oben und links in Oberflächenpixeln:
     * {@value}.
     */
    private static final int PRISM_OFFSET_UI_PX = 2;

    /** Seitenlänge eines Punkts des Prismenrahmens in Oberflächenpixeln: {@value}. */
    private static final int PRISM_DOT_UI_PX = 2;

    /**
     * Umfangslänge, über die der Prismenrahmen einmal alle Farben durchläuft in Oberflächenpixeln:
     * {@value}.
     */
    private static final double PRISM_HUE_SPAN_UI_PX = 160.0;

    /** Wanderung der Farben des Prismenrahmens in Farbumläufen pro Sekunde: {@value}. */
    private static final double PRISM_HUE_PER_SECOND = .6;

    private final ScreenServices services;
    private final OfferPresentation presentation;

    /** Aktion einer ausgelösten Karte; erhält den Index des Angebots. */
    private final IntConsumer select;

    /**
     * Erzeugt eine grosse Karte mit fester Auswahlaktion.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     * @param presentation Darstellung der Angebote, mit der kompakten Karte geteilt
     * @param select Aktion einer ausgelösten Karte, erhält den Index des Angebots
     */
    LargeOfferCard(ScreenServices services, OfferPresentation presentation, IntConsumer select) {
        this.services = services;
        this.presentation = presentation;
        this.select = select;
    }

    /**
     * Zeichnet eine grosse Karte. Ob das Angebot möglich ist, wird vor dem Auslösen bestimmt,
     * Kennzeile, Symbol und Hinweise danach.
     *
     * @param g Oberfläche des Bildes
     * @param offer Angebot der Karte
     * @param index Index des Angebots
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    void fullCard(Gui g, Offer offer, int index, int x, int y, int w, int h) {
        var p = services.run().view().player();
        // Bitgenau (V32): Die Regel liest die Figur je Abfrage neu, nicht aus p.
        boolean enabled = offer.possibleFor(services.run().view().player());
        int accent = OfferPresentation.accent(offer);
        String id = "offer." + index;
        if (g.card(id, x, y, w, h, accent, enabled)) select.accept(index);
        boolean focused = g.focused(id);
        var f = g.frame();
        boolean evolution = offer.type() == Offer.Type.ITEM && offer.item().evolution();
        if (evolution)
            // Evolution: schillernder Rahmen, der um die Karte läuft
            drawPrismFrame(g, f, new CardBounds(x, y, w, h));
        g.text(
                x + TAG_X_UI_PX,
                y + TAG_Y_UI_PX,
                presentation.tag(offer),
                Pal.mix(accent, Pal.WHITE, TAG_WHITE_SHARE));
        // Symbolschacht
        int cx = x + w / 2;
        f.fill(cx - SHAFT_HALF_UI_PX, y + SHAFT_Y_UI_PX, SHAFT_UI_PX, SHAFT_UI_PX, SHAFT_FILL);
        f.rect(
                cx - SHAFT_HALF_UI_PX,
                y + SHAFT_Y_UI_PX,
                SHAFT_UI_PX,
                SHAFT_UI_PX,
                Argb.alpha(accent, SHAFT_EDGE_ALPHA));
        if (focused) drawFocusGlow(g, f, accent, cx, y);
        g.icon(presentation.icon(offer), cx - ICON_HALF_UI_PX, y + ICON_Y_UI_PX, ICON_SCALE);
        int ty = y + TITLE_Y_UI_PX;
        ty = drawTitleAndEffect(g, offer, x, ty, w);
        OfferCardHints.drawOrigin(g, offer, evolution, x, ty, w);
        if (offer.type() == Offer.Type.ITEM && !evolution) {
            OfferCardHints.drawItemHints(g, f, p, offer, cx, new CardBounds(x, y, w, h));
        }
        OfferCardHints.drawActionLine(g, offer, index, enabled, cx, new CardBounds(x, y, w, h));
    }

    /**
     * Zeichnet Name und Wirkung untereinander; die Wirkung so gross, wie sie in die Karte passt.
     *
     * @param g Oberfläche des Bildes
     * @param offer Angebot der Karte
     * @param x linke Kante der Karte in Oberflächenpixeln
     * @param ty Oberkante des Namens in Oberflächenpixeln
     * @param w Breite der Karte in Oberflächenpixeln
     * @return Oberkante unter der Wirkung in Oberflächenpixeln
     */
    private static int drawTitleAndEffect(Gui g, Offer offer, int x, int ty, int w) {
        ty +=
                g.wrap(
                                x + TEXT_X_UI_PX,
                                ty,
                                w - TEXT_INSETS_UI_PX,
                                offer.title().toUpperCase(),
                                Gui.TEXT,
                                TITLE_MAX_LINES,
                                TITLE_SCALE)
                        + BLOCK_GAP_UI_PX;
        String effect = offer.effect().replace('\n', ' ');
        // Die Wirkung ist das Wichtigste auf der Karte: gross, wenn sie hineinpasst.
        int scale = g.fit(effect, w - TEXT_INSETS_UI_PX, EFFECT_MAX_SCALE);
        ty +=
                g.wrap(
                                x + TEXT_X_UI_PX,
                                ty,
                                w - TEXT_INSETS_UI_PX,
                                effect,
                                Pal.RUST_6,
                                scale == EFFECT_DOUBLE_SCALE
                                        ? EFFECT_DOUBLE_MAX_LINES
                                        : EFFECT_MAX_LINES,
                                scale)
                        + BLOCK_GAP_UI_PX;
        return ty;
    }

    /**
     * Zeichnet das pulsierende Leuchten im Symbolschacht einer fokussierten Karte.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param accent Akzentfarbe der Karte (ARGB)
     * @param cx waagrechte Kartenmitte in Oberflächenpixeln
     * @param y Oberkante der Karte in Oberflächenpixeln
     */
    private static void drawFocusGlow(Gui g, Frame f, int accent, int cx, int y) {
        f.addRect(
                cx - FOCUS_GLOW_HALF_UI_PX,
                y + FOCUS_GLOW_Y_UI_PX,
                FOCUS_GLOW_UI_PX,
                FOCUS_GLOW_UI_PX,
                accent,
                FOCUS_GLOW_ALPHA
                        + FOCUS_PULSE_ALPHA * Math.sin(g.time() * FOCUS_PULSE_RADIANS_PER_SECOND));
    }

    /**
     * Zeichnet den schillernden Rahmen einer Evolution, der um die Karte läuft.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param b Lage und Grösse der Karte
     */
    private static void drawPrismFrame(Gui g, Frame f, CardBounds b) {
        int x = b.x(), y = b.y(), w = b.width(), h = b.height();
        for (int i = 0; i < 2 * (w + h); i += PRISM_STEP_UI_PX) {
            int px, py;
            if (i < w) {
                px = x + i;
                py = y - PRISM_OFFSET_UI_PX;
            } else if (i < w + h) {
                px = x + w + 1;
                py = y + i - w;
            } else if (i < 2 * w + h) {
                px = x + w - (i - w - h);
                py = y + h + 1;
            } else {
                px = x - PRISM_OFFSET_UI_PX;
                py = y + h - (i - 2 * w - h);
            }
            f.fill(
                    px,
                    py,
                    PRISM_DOT_UI_PX,
                    PRISM_DOT_UI_PX,
                    Pal.prism(i / PRISM_HUE_SPAN_UI_PX - g.time() * PRISM_HUE_PER_SECOND));
        }
    }
}
