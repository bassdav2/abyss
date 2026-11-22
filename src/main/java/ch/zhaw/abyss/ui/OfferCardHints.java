package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.LargeOfferCard.TEXT_INSETS_UI_PX;
import static ch.zhaw.abyss.ui.LargeOfferCard.TEXT_X_UI_PX;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.OfferCards.CardBounds;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den unteren Teil einer grossen Angebotskarte: Herkunft einer Evolution oder Beschreibung
 * eines Upgrades, Synergiehinweis, Hinweis auf die nächste Evolution und die Aktionszeile mit
 * Zifferntaste.
 *
 * <p>Muster: Pure Fabrication (aus {@link LargeOfferCard} gelöst).
 *
 * <p>Zustandslos.
 */
final class OfferCardHints {
    /** Höchstzahl Zeilen von Herkunft oder Beschreibung: {@value}. */
    private static final int ORIGIN_MAX_LINES = 3;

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

    private OfferCardHints() {}

    /**
     * Zeichnet die Herkunft einer Evolution oder die Beschreibung eines Upgrades.
     *
     * @param g Oberfläche des Bildes
     * @param offer Angebot der Karte
     * @param evolution ob das Angebot eine Evolution ist
     * @param x linke Kante der Karte in Oberflächenpixeln
     * @param ty Oberkante des Texts in Oberflächenpixeln
     * @param w Breite der Karte in Oberflächenpixeln
     */
    static void drawOrigin(Gui g, Offer offer, boolean evolution, int x, int ty, int w) {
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

    /**
     * Zeichnet den Synergiehinweis und den Hinweis auf die nächste Evolution.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param p Figur des Tauchgangs
     * @param offer Angebot der Karte
     * @param cx waagrechte Kartenmitte in Oberflächenpixeln
     * @param b Lage und Grösse der Karte
     */
    static void drawItemHints(Gui g, Frame f, Player p, Offer offer, int cx, CardBounds b) {
        int x = b.x(), y = b.y(), w = b.width(), h = b.height();
        var completes = Synergy.completedBy(p.build().items(), offer.item());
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
        if (next != null && p.build().stacks(next) == 0)
            g.center(
                    cx,
                    y + h - EVOLUTION_TEXT_BOTTOM_UI_PX,
                    "→ " + next.title().toUpperCase() + " mit " + next.partner().title(),
                    Argb.alpha(Pal.MYTHIC, EVOLUTION_HINT_ALPHA));
    }

    /**
     * Zeichnet die Aktionszeile mit Zifferntaste oder den Hinweis, dass das Angebot nicht möglich
     * ist.
     *
     * @param g Oberfläche des Bildes
     * @param offer Angebot der Karte
     * @param index Index des Angebots
     * @param enabled ob das Angebot vor dem Auslösen möglich war
     * @param cx waagrechte Kartenmitte in Oberflächenpixeln
     * @param b Lage und Grösse der Karte
     */
    static void drawActionLine(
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
}
