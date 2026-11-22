package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet Symbol und Texte einer Handelskarte des Schreins: Schreinsymbol mit Schimmer, Name,
 * Opfer und Gabe. Rahmen, Kennzeile und Aktionszeile zeichnet {@link ShrineScreen}.
 *
 * <p>Muster: Pure Fabrication, Mitspieler {@link ShrineScreen}.
 */
final class ShrineDealCard {
    /** Halbe Breite des Schreinsymbols in Oberflächenpixeln: {@value}. */
    private static final int ICON_HALF_UI_PX = 32;

    /** Abstand des Schreinsymbols vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int ICON_Y_UI_PX = 32;

    /** Vergrösserung des Schreinsymbols: {@value}. */
    private static final int ICON_SCALE = 4;

    /** Halbe Seitenlänge des Schimmers hinter dem Symbol in Oberflächenpixeln: {@value}. */
    private static final int GLOW_HALF_UI_PX = 36;

    /** Abstand des Schimmers vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int GLOW_Y_UI_PX = 28;

    /** Seitenlänge des Schimmers hinter dem Symbol in Oberflächenpixeln: {@value}. */
    private static final int GLOW_SIZE_UI_PX = 72;

    /** Deckkraft des Schimmers hinter dem Symbol: {@value}. */
    private static final double GLOW_ALPHA = .06;

    /** Abstand des Kartentexts vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int TEXT_Y_UI_PX = 116;

    /** Abstand des Kartentexts vom linken Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int TEXT_X_UI_PX = 12;

    /**
     * Rand links und rechts zusammen, um den der Kartentext schmaler ist als die Karte: {@value}.
     */
    private static final int TEXT_PADDING_UI_PX = 24;

    /** Höchstzahl Zeilen des Handelstitels: {@value}. */
    private static final int TITLE_MAX_LINES = 2;

    /** Vergrösserung des Handelstitels: {@value}. */
    private static final int TITLE_SCALE = 2;

    /** Abstand nach einem Textblock auf der Karte in Oberflächenpixeln: {@value}. */
    private static final int BLOCK_GAP_UI_PX = 12;

    /**
     * Abstand zwischen einer Überschrift «OPFER» oder «GABE» und ihrem Text in Oberflächenpixeln:
     * {@value}.
     */
    private static final int HEADING_GAP_UI_PX = 2;

    /** Höchstzahl Zeilen für Opfer und Gabe: {@value}. */
    private static final int DEAL_TEXT_MAX_LINES = 4;

    private ShrineDealCard() {}

    /**
     * Zeichnet Name, Opfer und Gabe eines Handels untereinander.
     *
     * @param g Oberfläche des Bildes
     * @param deal Handel der Karte
     * @param x linke Kante der Karte in Oberflächenpixeln
     * @param y Oberkante der Karte in Oberflächenpixeln
     * @param w Breite der Karte in Oberflächenpixeln
     */
    static void drawDealTexts(Gui g, ShrineDeal deal, int x, int y, int w) {
        int ty = y + TEXT_Y_UI_PX;
        ty +=
                g.wrap(
                                x + TEXT_X_UI_PX,
                                ty,
                                w - TEXT_PADDING_UI_PX,
                                deal.title().toUpperCase(),
                                Gui.TEXT,
                                TITLE_MAX_LINES,
                                TITLE_SCALE)
                        + BLOCK_GAP_UI_PX;
        g.text(x + TEXT_X_UI_PX, ty, "OPFER", Gui.DIM);
        ty += Gui.LINE + HEADING_GAP_UI_PX;
        ty +=
                g.wrap(
                                x + TEXT_X_UI_PX,
                                ty,
                                w - TEXT_PADDING_UI_PX,
                                deal.cost(),
                                Pal.RED_4,
                                DEAL_TEXT_MAX_LINES)
                        + BLOCK_GAP_UI_PX;
        g.text(x + TEXT_X_UI_PX, ty, "GABE", Gui.DIM);
        ty += Gui.LINE + HEADING_GAP_UI_PX;
        g.wrap(
                x + TEXT_X_UI_PX,
                ty,
                w - TEXT_PADDING_UI_PX,
                deal.reward(),
                Pal.RUST_6,
                DEAL_TEXT_MAX_LINES);
    }

    /**
     * Zeichnet das Schreinsymbol mit violettem Leuchten.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param x linke Kante der Karte in Oberflächenpixeln
     * @param y Oberkante der Karte in Oberflächenpixeln
     * @param w Breite der Karte in Oberflächenpixeln
     */
    static void drawDealIcon(Gui g, Frame f, int x, int y, int w) {
        g.icon(IconArt.misc("shrine"), x + w / 2 - ICON_HALF_UI_PX, y + ICON_Y_UI_PX, ICON_SCALE);
        f.addRect(
                x + w / 2 - GLOW_HALF_UI_PX,
                y + GLOW_Y_UI_PX,
                GLOW_SIZE_UI_PX,
                GLOW_SIZE_UI_PX,
                Pal.VIOLET_3,
                GLOW_ALPHA);
    }
}
