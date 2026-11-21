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
        int count = Math.max(1, offers.size());
        int w = count >= 4 ? 208 : 236, gap = count >= 4 ? 14 : 22;
        int left = CX - (count * w + (count - 1) * gap) / 2;
        for (int i = 0; i < offers.size(); i++) {
            int bob = (int) Math.round(Math.sin(g.time() * 2 + i * 1.3) * 2);
            fullCard(g, offers.get(i), i, left + i * (w + gap), top + bob, w, 386);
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
        g.text(x + 10, y + 4, presentation.tag(offer), Pal.mix(accent, Pal.WHITE, .2));
        // Symbolschacht
        int cx = x + w / 2;
        f.fill(cx - 40, y + 28, 80, 80, 0xFF03080C);
        f.rect(cx - 40, y + 28, 80, 80, Frame.alpha(accent, .5));
        if (focused) f.addRect(cx - 39, y + 29, 78, 78, accent, .08 + .04 * Math.sin(g.time() * 6));
        g.icon(presentation.icon(offer), cx - 32, y + 36, 4);
        int ty = y + 122;
        ty += g.wrap(x + 12, ty, w - 24, offer.title().toUpperCase(), Gui.TEXT, 2, 2) + 8;
        String effect = offer.effect().replace('\n', ' ');
        // Die Wirkung ist das Wichtigste auf der Karte: gross, wenn sie hineinpasst.
        int scale = g.fit(effect, w - 24, 4);
        ty += g.wrap(x + 12, ty, w - 24, effect, Pal.RUST_6, scale == 2 ? 4 : 5, scale) + 8;
        drawOrigin(g, offer, evolution, x, ty, w);
        if (offer.type() == Offer.Type.ITEM && !evolution) {
            drawItemHints(g, f, p, offer, cx, new CardBounds(x, y, w, h));
        }
        drawActionLine(g, offer, index, enabled, cx, new CardBounds(x, y, w, h));
    }

    private static void drawPrismFrame(Gui g, Frame f, CardBounds b) {
        int x = b.x(), y = b.y(), w = b.width(), h = b.height();
        for (int i = 0; i < 2 * (w + h); i += 2) {
            int px, py;
            if (i < w) {
                px = x + i;
                py = y - 2;
            } else if (i < w + h) {
                px = x + w + 1;
                py = y + i - w;
            } else if (i < 2 * w + h) {
                px = x + w - (i - w - h);
                py = y + h + 1;
            } else {
                px = x - 2;
                py = y + h - (i - 2 * w - h);
            }
            f.fill(px, py, 2, 2, Pal.prism(i / 160.0 - g.time() * .6));
        }
    }

    private static void drawOrigin(Gui g, Offer offer, boolean evolution, int x, int ty, int w) {
        if (evolution)
            g.wrap(
                    x + 12,
                    ty,
                    w - 24,
                    "Aus " + offer.item().base().title() + " + " + offer.item().partner().title(),
                    Pal.MYTHIC,
                    3);
        else if (offer.type() == Offer.Type.ITEM)
            g.wrap(x + 12, ty, w - 24, offer.item().description(), Gui.MUTED, 3);
    }

    private static void drawItemHints(Gui g, Frame f, Player p, Offer offer, int cx, CardBounds b) {
        int x = b.x(), y = b.y(), w = b.width(), h = b.height();
        var completes = Synergy.completedBy(p.items(), offer.item());
        if (!completes.isEmpty()) {
            f.fill(x + 2, y + h - 62, w - 4, 18, 0x60401A60);
            g.center(
                    cx,
                    y + h - 57,
                    "+ SYNERGIE " + completes.getFirst().title().toUpperCase(),
                    Pal.VIOLET_4);
        }
        var next = Item.evolutionOf(offer.item());
        if (next != null && p.stacks(next) == 0)
            g.center(
                    cx,
                    y + h - 76,
                    "→ " + next.title().toUpperCase() + " mit " + next.partner().title(),
                    Frame.alpha(Pal.MYTHIC, .8));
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
                y + h - 30,
                enabled ? action : "NICHT MÖGLICH",
                enabled ? Pal.RUST_6 : Gui.DIM,
                2);
    }

    void compactCard(Gui g, Offer offer, int index, int x, int y, int w, int h) {
        var p = nav.run().player();
        boolean affordable = p.salvage() >= offer.price();
        boolean enabled = presentation.possible(offer) && affordable;
        int accent = OfferPresentation.accent(offer);
        String id = "offer." + index;
        if (g.card(id, x, y, w, h, accent, enabled)) select.accept(index);
        g.text(x + 8, y + 4, presentation.tag(offer), Pal.mix(accent, Pal.WHITE, .2));
        g.icon(presentation.icon(offer), x + 10, y + 26, 3);
        g.wrap(x + 66, y + 28, w - 76, offer.title().toUpperCase(), Gui.TEXT, 3);
        g.wrap(x + 10, y + 80, w - 20, offer.effect().replace('\n', ' '), Pal.RUST_6, 4);
        if (offer.type() == Offer.Type.ITEM) {
            var completes = Synergy.completedBy(p.items(), offer.item());
            if (!completes.isEmpty())
                g.text(
                        x + 10,
                        y + h - 42,
                        "+ SYNERGIE " + completes.getFirst().title().toUpperCase(),
                        Pal.VIOLET_4);
        }
        String price = offer.price() > 0 ? offer.price() + " SCHROTT" : "GRATIS";
        g.text(x + 10, y + h - 22, "[" + (index + 1) + "]", Gui.DIM);
        String label = presentation.possible(offer) ? price : "VOLL";
        g.big(
                x + w - 10 - g.font().width(label, 2),
                y + h - 26,
                label,
                !presentation.possible(offer) ? Gui.DIM : affordable ? Pal.RUST_6 : Pal.RED_4,
                2);
    }
}
