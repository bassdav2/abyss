package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * Zeichnet Angebote als Hologramm-Karten: grosse Karten nebeneinander für Bergung und
 * Levelaufstieg, kompakte Karten im Raster für Händler und Werkstatt.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), Mitspieler {@link
 * OfferPresentation}.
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

    /** Abstand der Kennzeile vom linken Rand einer grossen Karte in Oberflächenpixeln: {@value}. */
    private static final int TAG_X_UI_PX = 10;

    /** Abstand der Kennzeile vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int TAG_Y_UI_PX = 4;

    /** Anteil Weiss in der Farbe der Kennzeile: {@value}. */
    private static final double TAG_WHITE_SHARE = .2;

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
    private static final int TEXT_X_UI_PX = 12;

    /**
     * Ränder links und rechts der Texte einer grossen Karte zusammen in Oberflächenpixeln:
     * {@value}.
     */
    private static final int TEXT_INSETS_UI_PX = 24;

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

    /** Höchstzahl Zeilen von Herkunft oder Beschreibung: {@value}. */
    private static final int ORIGIN_MAX_LINES = 3;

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

    /** Abstand des Synergiebands vom linken Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int HINT_INSET_UI_PX = 2;

    /** Ränder links und rechts des Synergiebands zusammen in Oberflächenpixeln: {@value}. */
    private static final int HINT_INSETS_UI_PX = 4;

    /** Abstand des Synergiebands vom unteren Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int SYNERGY_BAND_BOTTOM_UI_PX = 62;

    /** Höhe des Synergiebands in Oberflächenpixeln: {@value}. */
    private static final int SYNERGY_BAND_HEIGHT_UI_PX = 18;

    /** Grund des Synergiebands, halb durchsichtig (ARGB). */
    private static final int SYNERGY_BAND = 0x60401A60;

    /** Abstand des Synergietexts vom unteren Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int SYNERGY_TEXT_BOTTOM_UI_PX = 57;

    /** Abstand des Evolutionshinweises vom unteren Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int EVOLUTION_TEXT_BOTTOM_UI_PX = 76;

    /** Deckkraft des Evolutionshinweises: {@value}. */
    private static final double EVOLUTION_HINT_ALPHA = .8;

    /** Abstand der Aktionszeile vom unteren Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int ACTION_BOTTOM_UI_PX = 30;

    /** Vergrösserung der Aktionszeile: {@value}. */
    private static final int ACTION_SCALE = 2;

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

    /**
     * Lage und Grösse einer Angebotskarte in Oberflächenpixeln.
     *
     * @param x linke Kante
     * @param y obere Kante
     * @param width Breite
     * @param height Höhe
     */
    private record CardBounds(int x, int y, int width, int height) {}

    private final Navigator nav;
    private final OfferPresentation presentation;

    /** Aktion einer ausgelösten Karte; erhält den Index des Angebots. */
    private final IntConsumer select;

    OfferCards(Navigator nav, IntConsumer select) {
        this.nav = nav;
        this.select = select;
        this.presentation = new OfferPresentation(nav);
    }

    /** Grosse Karten nebeneinander, mittig und leicht schwebend. */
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
            fullCard(g, offers.get(i), i, left + i * (w + gap), top + bob, w, CARD_HEIGHT_UI_PX);
        }
    }

    private void fullCard(Gui g, Offer offer, int index, int x, int y, int w, int h) {
        var p = nav.run().player();
        boolean enabled = presentation.possible(offer);
        int accent = OfferPresentation.accent(offer);
        String id = "offer." + index;
        if (g.card(id, x, y, w, h, accent, enabled)) select.accept(index);
        boolean focused = g.focused(id);
        var f = g.frame();
        boolean evolution = offer.type() == Offer.Type.ITEM && offer.item().evolution();
        if (evolution)
            // Entfesselung: schillernder Rahmen, der um die Karte läuft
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
                Frame.alpha(accent, SHAFT_EDGE_ALPHA));
        if (focused) drawFocusGlow(g, f, accent, cx, y);
        g.icon(presentation.icon(offer), cx - ICON_HALF_UI_PX, y + ICON_Y_UI_PX, ICON_SCALE);
        int ty = y + TITLE_Y_UI_PX;
        ty = drawTitleAndEffect(g, offer, x, ty, w);
        drawOrigin(g, offer, evolution, x, ty, w);
        if (offer.type() == Offer.Type.ITEM && !evolution) {
            drawItemHints(g, f, p, offer, cx, new CardBounds(x, y, w, h));
        }
        drawActionLine(g, offer, index, enabled, cx, new CardBounds(x, y, w, h));
    }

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

    private static void drawOrigin(Gui g, Offer offer, boolean evolution, int x, int ty, int w) {
        if (evolution)
            g.wrap(
                    x + TEXT_X_UI_PX,
                    ty,
                    w - TEXT_INSETS_UI_PX,
                    "Aus " + offer.item().base().title() + " + " + offer.item().partner().title(),
                    Pal.MYTHIC,
                    ORIGIN_MAX_LINES);
        else if (offer.type() == Offer.Type.ITEM)
            g.wrap(
                    x + TEXT_X_UI_PX,
                    ty,
                    w - TEXT_INSETS_UI_PX,
                    offer.item().description(),
                    Gui.MUTED,
                    ORIGIN_MAX_LINES);
    }

    private static void drawItemHints(Gui g, Frame f, Player p, Offer offer, int cx, CardBounds b) {
        int x = b.x(), y = b.y(), w = b.width(), h = b.height();
        var completes = Synergy.completedBy(p.items(), offer.item());
        if (!completes.isEmpty()) {
            f.fill(
                    x + HINT_INSET_UI_PX,
                    y + h - SYNERGY_BAND_BOTTOM_UI_PX,
                    w - HINT_INSETS_UI_PX,
                    SYNERGY_BAND_HEIGHT_UI_PX,
                    SYNERGY_BAND);
            g.center(
                    cx,
                    y + h - SYNERGY_TEXT_BOTTOM_UI_PX,
                    "+ SYNERGIE " + completes.getFirst().title().toUpperCase(),
                    Pal.VIOLET_4);
        }
        var next = Item.evolutionOf(offer.item());
        if (next != null && p.stacks(next) == 0)
            g.center(
                    cx,
                    y + h - EVOLUTION_TEXT_BOTTOM_UI_PX,
                    "→ " + next.title().toUpperCase() + " mit " + next.partner().title(),
                    Frame.alpha(Pal.MYTHIC, EVOLUTION_HINT_ALPHA));
    }

    private static void drawActionLine(
            Gui g, Offer offer, int index, boolean enabled, int cx, CardBounds b) {
        int y = b.y(), h = b.height();
        String action =
                "["
                        + (index + 1)
                        + "] "
                        + (offer.type() == Offer.Type.WEAPON ? "AUSRÜSTEN" : "NEHMEN");
        g.bigCenter(
                cx,
                y + h - ACTION_BOTTOM_UI_PX,
                enabled ? action : "NICHT MÖGLICH",
                enabled ? Pal.RUST_6 : Gui.DIM,
                ACTION_SCALE);
    }

    void compactCard(Gui g, Offer offer, int index, int x, int y, int w, int h) {
        var p = nav.run().player();
        boolean affordable = p.salvage() >= offer.price();
        boolean enabled = presentation.possible(offer) && affordable;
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

    private static void drawCompactSynergy(Gui g, Player p, Offer offer, CardBounds b) {
        int x = b.x(), y = b.y(), h = b.height();
        if (offer.type() == Offer.Type.ITEM) {
            var completes = Synergy.completedBy(p.items(), offer.item());
            if (!completes.isEmpty())
                g.text(
                        x + COMPACT_TEXT_X_UI_PX,
                        y + h - COMPACT_SYNERGY_BOTTOM_UI_PX,
                        "+ SYNERGIE " + completes.getFirst().title().toUpperCase(),
                        Pal.VIOLET_4);
        }
    }

    private void drawCompactPrice(Gui g, Offer offer, int index, boolean affordable, CardBounds b) {
        int x = b.x(), y = b.y(), w = b.width(), h = b.height();
        String price = offer.price() > 0 ? offer.price() + " SCHROTT" : "GRATIS";
        g.text(
                x + COMPACT_TEXT_X_UI_PX,
                y + h - COMPACT_KEY_BOTTOM_UI_PX,
                "[" + (index + 1) + "]",
                Gui.DIM);
        String label = presentation.possible(offer) ? price : "VOLL";
        g.big(
                x + w - COMPACT_PRICE_RIGHT_UI_PX - g.font().width(label, COMPACT_PRICE_SCALE),
                y + h - COMPACT_PRICE_BOTTOM_UI_PX,
                label,
                !presentation.possible(offer) ? Gui.DIM : affordable ? Pal.RUST_6 : Pal.RED_4,
                COMPACT_PRICE_SCALE);
    }
}
