package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Flächen der Oberfläche: Schottplatte, eingelassener Monitor und Kopfzeile.
 *
 * <p>Zeichnungsdaten: Fasen- und Rahmenversätze von 1 bis 3 Pixeln bleiben Literale; Farben, Masse,
 * Schleifengrenzen und Perioden sind benannt.
 *
 * <p>Teil des Teilsystems hinter der Fassade {@link Gui}; Kennung und Titel der Kopfzeile zeichnet
 * {@link GuiText}.
 */
final class GuiSurfaces {
    /** Fläche der Schottplatte, fast deckend (ARGB). */
    private static final int PLATE_FACE = 0xF40D141B;

    /** Linke Fasenkante der Schottplatte im Halbschatten (ARGB). */
    private static final int PLATE_EDGE_LEFT = 0xFF232D38;

    /** Untere und rechte Schattenkante der Schottplatte (ARGB). */
    private static final int PLATE_EDGE_DARK = 0xFF05080C;

    /** Abstand der Nieten von der linken und oberen Plattenkante in Oberflächenpixeln: {@value}. */
    private static final int RIVET_INSET_UI_PX = 3;

    /**
     * Abstand der Nieten von der rechten und unteren Plattenkante, gemessen bis zur linken oberen
     * Ecke der Niete, in Oberflächenpixeln: {@value}.
     */
    private static final int RIVET_FAR_INSET_UI_PX = 5;

    /** Glanzpunkt oben links auf einer Niete (ARGB). */
    private static final int RIVET_HIGHLIGHT = 0xFF6E7A85;

    /** Dunkles Glas des eingelassenen Monitors, fast deckend (ARGB). */
    private static final int MONITOR_GLASS = 0xF6040A0E;

    /** Untere und rechte Lichtkante des eingelassenen Monitors (ARGB). */
    private static final int MONITOR_EDGE_LIGHT = 0xFF26323C;

    /** Deckkraft der Zeilen des Monitorrasters in der Leuchtfarbe: {@value}. */
    private static final double MONITOR_SCANLINE_ALPHA = .05;

    /** Abstand zweier Rasterzeilen im Monitor in Oberflächenpixeln: {@value}. */
    private static final int SCANLINE_SPACING_UI_PX = 2;

    /** Dicke der Trennlinie unter der Kopfzeile in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_THICKNESS_UI_PX = 2;

    /** Breite des Warnstreifens am linken Rand der Kopfzeile in Oberflächenpixeln: {@value}. */
    private static final int HAZARD_STRIPE_WIDTH_UI_PX = 24;

    /** Breite eines schrägen Bandes im Warnstreifen in Oberflächenpixeln: {@value}. */
    private static final int HAZARD_BAND_UI_PX = 6;

    /** Farbe der dunklen Bänder im Warnstreifen (ARGB). */
    private static final int HAZARD_STRIPE = 0xFF3A2A10;

    /** Linke Kante von Kennung und Titel in der Kopfzeile in Oberflächenpixeln: {@value}. */
    private static final int HEADER_TEXT_X_UI_PX = 38;

    /** Oberkante der Kennung in der Kopfzeile in Oberflächenpixeln: {@value}. */
    private static final int KICKER_Y_UI_PX = 9;

    /** Abstand zwischen Kennung und Zierlinie in Oberflächenpixeln: {@value}. */
    private static final int KICKER_RULE_GAP_UI_PX = 6;

    /** Höhe der Zierlinie neben der Kennung in Oberflächenpixeln: {@value}. */
    private static final int KICKER_RULE_Y_UI_PX = 12;

    /** Länge der Zierlinie neben der Kennung in Oberflächenpixeln: {@value}. */
    private static final int KICKER_RULE_LENGTH_UI_PX = 60;

    /** Deckkraft der Zierlinie neben der Kennung: {@value}. */
    private static final double KICKER_RULE_ALPHA = .5;

    /** Oberkante des Titels in der Kopfzeile in Oberflächenpixeln: {@value}. */
    private static final int TITLE_Y_UI_PX = 24;

    /** Schriftgrösse des Titels in der Kopfzeile: {@value}. */
    private static final int TITLE_SCALE = 2;

    private final Gui gui;
    private final GuiText guiText;

    /**
     * Erzeugt den Flächenzeichner.
     *
     * @param gui Oberfläche, deren aktuelles Zielbild beschrieben wird
     * @param guiText Textzeichner für Kennung und Titel der Kopfzeile
     */
    GuiSurfaces(Gui gui, GuiText guiText) {
        this.gui = gui;
        this.guiText = guiText;
    }

    private Frame f() {
        return gui.frame();
    }

    /**
     * Zeichnet eine Schottplatte mit Fase und vier Nieten.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    void panel(int x, int y, int w, int h) {
        f().fill(x, y, w, h, PLATE_FACE);
        f().rect(x, y, w, h, Pal.OUTLINE);
        f().fill(x + 1, y + 1, w - 2, 1, GuiColors.PLATE_EDGE_LIGHT);
        f().fill(x + 1, y + 2, 1, h - 3, PLATE_EDGE_LEFT);
        f().fill(x + 1, y + h - 2, w - 2, 1, PLATE_EDGE_DARK);
        f().fill(x + w - 2, y + 2, 1, h - 3, PLATE_EDGE_DARK);
        rivet(x + RIVET_INSET_UI_PX, y + RIVET_INSET_UI_PX);
        rivet(x + w - RIVET_FAR_INSET_UI_PX, y + RIVET_INSET_UI_PX);
        rivet(x + RIVET_INSET_UI_PX, y + h - RIVET_FAR_INSET_UI_PX);
        rivet(x + w - RIVET_FAR_INSET_UI_PX, y + h - RIVET_FAR_INSET_UI_PX);
    }

    /**
     * Zeichnet eine Niete aus vier Pixeln mit Glanzpunkt oben links.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     */
    private void rivet(int x, int y) {
        f().pixel(x, y, RIVET_HIGHLIGHT);
        f().pixel(x + 1, y, GuiColors.STEEL_LIGHT);
        f().pixel(x, y + 1, GuiColors.STEEL_LIGHT);
        f().pixel(x + 1, y + 1, GuiColors.STEEL_SHADE);
    }

    /**
     * Zeichnet einen eingelassenen Monitor mit Zeilenraster in der Leuchtfarbe.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @param tone Farbfamilie des Rasters
     */
    void screen(int x, int y, int w, int h, Gui.Tone tone) {
        f().fill(x, y, w, h, MONITOR_GLASS);
        f().fill(x, y, w, 1, GuiColors.OPAQUE_BLACK);
        f().fill(x, y, 1, h, GuiColors.OPAQUE_BLACK);
        f().fill(x, y + h - 1, w, 1, MONITOR_EDGE_LIGHT);
        f().fill(x + w - 1, y, 1, h, MONITOR_EDGE_LIGHT);
        for (int yy = y + 2; yy < y + h - 1; yy += SCANLINE_SPACING_UI_PX)
            f().fill(x + 1, yy, w - 2, 1, Argb.alpha(tone.glow, MONITOR_SCANLINE_ALPHA));
    }

    /**
     * Zeichnet die Kopfzeile über die ganze Bildbreite mit Warnstreifen, Kennung, Zierlinie und
     * Titel.
     *
     * @param kicker kleine Kennung über dem Titel
     * @param title Titel in doppelter Grösse
     * @param tone Farbfamilie von Kennung und Zierlinie
     */
    void header(String kicker, String title, Gui.Tone tone) {
        f().fill(0, 0, f().width(), Gui.HEADER, GuiColors.HEADER_BACKGROUND);
        f().fill(0, Gui.HEADER, f().width(), DIVIDER_THICKNESS_UI_PX, GuiColors.DIVIDER);
        f().fill(0, Gui.HEADER + DIVIDER_THICKNESS_UI_PX, f().width(), 1, GuiColors.OPAQUE_BLACK);
        for (int x = 0; x < HAZARD_STRIPE_WIDTH_UI_PX; x++)
            for (int y = 0; y < Gui.HEADER; y++)
                if (((x + y) / HAZARD_BAND_UI_PX) % 2 == 0) f().pixel(x, y, HAZARD_STRIPE);
        guiText.text(HEADER_TEXT_X_UI_PX, KICKER_Y_UI_PX, kicker, tone.glow);
        f().fill(
                        HEADER_TEXT_X_UI_PX + guiText.width(kicker) + KICKER_RULE_GAP_UI_PX,
                        KICKER_RULE_Y_UI_PX,
                        KICKER_RULE_LENGTH_UI_PX,
                        1,
                        Argb.alpha(tone.glow, KICKER_RULE_ALPHA));
        guiText.big(HEADER_TEXT_X_UI_PX, TITLE_Y_UI_PX, title, Gui.TEXT, TITLE_SCALE);
    }
}
