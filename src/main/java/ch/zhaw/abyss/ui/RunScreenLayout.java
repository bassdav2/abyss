package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.UiMetrics;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Gemeinsame Masse und die Ressourcen-Fusszeile der Bildschirme eines Tauchgangs auf der
 * Oberflächenebene in 960 × 540.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst).
 */
final class RunScreenLayout {
    /** Breite der Oberflächenebene in Oberflächenpixeln: {@value}. */
    static final int W = WorldRenderer.UW;

    /** Höhe der Oberflächenebene in Oberflächenpixeln: {@value}. */
    static final int H = WorldRenderer.UH;

    /** Waagrechte Bildmitte in Oberflächenpixeln: {@value}. */
    static final int CX = W / 2;

    /** Oberkante der Fusszeile mit Ressourcen und Haupttaste. */
    static final int FOOT = H - UiMetrics.FOOTER_HEIGHT_UI_PX;

    /** Abstand der Inhalte vom linken und rechten Bildrand in Oberflächenpixeln: {@value}. */
    static final int MARGIN_UI_PX = UiMetrics.SCREEN_MARGIN_UI_PX;

    /** Fläche der Fusszeile, fast deckend (ARGB). */
    static final int FOOT_BAR = 0xF0070B10;

    /** Trennlinie an der Oberkante der Fusszeile (ARGB). */
    static final int FOOT_EDGE = 0xFF2A3440;

    /** Dicke der Trennlinie an der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    static final int FOOT_EDGE_UI_PX = 2;

    /**
     * Abstand der Haupttaste unten rechts von der Oberkante der Fusszeile in Oberflächenpixeln:
     * {@value}.
     */
    static final int FOOT_BUTTON_TOP_UI_PX = 10;

    /** Breite der Haupttaste unten rechts in Oberflächenpixeln: {@value}. */
    static final int FOOT_BUTTON_WIDTH_UI_PX = 160;

    /** Höhe der Haupttaste unten rechts in Oberflächenpixeln: {@value}. */
    static final int FOOT_BUTTON_HEIGHT_UI_PX = 30;

    /**
     * Abstand einer Textzeile in der Fusszeile von ihrer Oberkante in Oberflächenpixeln: {@value}.
     */
    static final int FOOT_TEXT_TOP_UI_PX = 22;

    /** Sekunden je Minute für die Anzeige der Tauchzeit als Minuten und Sekunden: {@value}. */
    static final int SECONDS_PER_MINUTE = 60;

    /**
     * Abstand des Schrottsymbols von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}.
     */
    private static final int SCRAP_ICON_TOP_UI_PX = 14;

    /** Vergrösserung des Schrottsymbols und der Schrottzahl: {@value}. */
    private static final int SCRAP_SCALE = 2;

    /** Linke Kante der Schrottzahl in Oberflächenpixeln: {@value}. */
    private static final int SCRAP_TEXT_X_UI_PX = 56;

    /** Abstand der Schrottzahl von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int SCRAP_TEXT_TOP_UI_PX = 18;

    /** Linke Kante der Zeile mit Medkits und Leben in Oberflächenpixeln: {@value}. */
    private static final int SUPPLY_TEXT_X_UI_PX = 280;

    private RunScreenLayout() {}

    /**
     * Zeichnet die Ressourcen-Fusszeile mit Schrott, Medkits und Leben.
     *
     * @param g Oberfläche des Bildes
     * @param salvage Schrott
     * @param kits vorhandene Medkits
     * @param maxKits Höchstzahl der Medkits
     * @param health Leben
     * @param max höchstes Leben
     */
    static void footer(Gui g, int salvage, int kits, int maxKits, double health, double max) {
        var f = g.frame();
        f.fill(0, FOOT, W, H - FOOT, FOOT_BAR);
        f.fill(0, FOOT, W, FOOT_EDGE_UI_PX, FOOT_EDGE);
        g.icon(IconArt.misc("scrap"), MARGIN_UI_PX, FOOT + SCRAP_ICON_TOP_UI_PX, SCRAP_SCALE);
        g.big(
                SCRAP_TEXT_X_UI_PX,
                FOOT + SCRAP_TEXT_TOP_UI_PX,
                salvage + " SCHROTT",
                Pal.RUST_6,
                SCRAP_SCALE);
        g.text(
                SUPPLY_TEXT_X_UI_PX,
                FOOT + FOOT_TEXT_TOP_UI_PX,
                "MEDKITS "
                        + kits
                        + "/"
                        + maxKits
                        + "   ·   LEBEN "
                        + Math.round(health)
                        + "/"
                        + Math.round(max),
                Gui.MUTED);
    }
}
