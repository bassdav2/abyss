package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiColors;
import ch.zhaw.abyss.ui.gui.UiMetrics;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Zeichnet den gemeinsamen Rahmen der Menü-Bildschirme: Bildmasse, Fusszeile, Kernanzeige und den
 * Rückweg der Zurück-Taste.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class ScreenChrome {
    /** Breite der Oberflächenebene in Oberflächenpixeln: {@value}. */
    static final int W = WorldRenderer.UW;

    /** Höhe der Oberflächenebene in Oberflächenpixeln: {@value}. */
    static final int H = WorldRenderer.UH;

    /** Waagrechte Bildmitte der Oberflächenebene in Oberflächenpixeln: {@value}. */
    static final int CX = W / 2;

    /** Oberkante der Fusszeile mit Zurück- und Haupttaste. */
    static final int FOOT = H - UiMetrics.FOOTER_HEIGHT_UI_PX;

    /** Wie weit der Balken der Fusszeile über ihre Oberkante hinausragt, in Oberflächenpixeln. */
    private static final int FOOTER_OVERHANG_UI_PX = 4;

    /** Hintergrund des Fusszeilenbalkens, leicht durchscheinend (ARGB). */
    private static final int FOOTER_BACKGROUND = 0xE0070B10;

    /** Dicke der Trennlinie am oberen Rand der Fusszeile in Oberflächenpixeln. */
    private static final int FOOTER_DIVIDER_THICKNESS_UI_PX = 2;

    /** Oberkante der Kernanzeige oben rechts in Oberflächenpixeln. */
    private static final int CORES_Y_UI_PX = 28;

    /** Vergrösserung der Pixelschrift in der Kernanzeige. */
    private static final int CORES_TEXT_SCALE = 2;

    /** Breite der Haupttaste unten rechts in der Fusszeile in Oberflächenpixeln. */
    static final int PRIMARY_BUTTON_WIDTH_UI_PX = 200;

    /** Höhe der Haupttaste unten rechts in der Fusszeile in Oberflächenpixeln. */
    static final int PRIMARY_BUTTON_HEIGHT_UI_PX = 38;

    /** Abstand der Haupttaste von der Oberkante der Fusszeile in Oberflächenpixeln. */
    static final int PRIMARY_BUTTON_OFFSET_Y_UI_PX = 2;

    /** Abstand der Zurück-Taste von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int BACK_BUTTON_OFFSET_Y_UI_PX = 10;

    /** Breite der Zurück-Taste in Oberflächenpixeln: {@value}. */
    private static final int BACK_BUTTON_WIDTH_UI_PX = 140;

    /** Höhe der Zurück-Taste in Oberflächenpixeln: {@value}. */
    private static final int BACK_BUTTON_HEIGHT_UI_PX = 24;

    /** Oberkante des Detailfelds unter Raster, Karten und Knoten in Oberflächenpixeln: {@value}. */
    static final int DETAIL_Y_UI_PX = 376;

    /** Höhe des Detailfelds in Oberflächenpixeln: {@value}. */
    static final int DETAIL_HEIGHT_UI_PX = 106;

    /**
     * Vergrösserung der grossen Pixelschrift für Namen und Werte in Karten und Detailfeldern:
     * {@value}.
     */
    static final int BIG_TEXT_SCALE = 2;

    /** Vergrösserung der Symbole und Figuren in Karten, Listen und Spinden: {@value}. */
    static final int ICON_SCALE = 2;

    private ScreenChrome() {}

    /**
     * Zeichnet die dunkle Fusszeile über die ganze Breite.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    static void foot(Gui g) {
        var f = g.frame();
        f.fill(
                0,
                FOOT - FOOTER_OVERHANG_UI_PX,
                W,
                H - FOOT + FOOTER_OVERHANG_UI_PX,
                FOOTER_BACKGROUND);
        f.fill(
                0,
                FOOT - FOOTER_OVERHANG_UI_PX,
                W,
                FOOTER_DIVIDER_THICKNESS_UI_PX,
                GuiColors.DIVIDER);
    }

    /**
     * Zeichnet die Kernanzeige oben rechts, rechtsbündig am Bildrand.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param cores Kontostand der Kerne
     */
    static void cores(Gui g, int cores) {
        String label = "♦ " + cores + " KERNE";
        g.big(
                W - UiMetrics.SCREEN_MARGIN_UI_PX - g.font().width(label, CORES_TEXT_SCALE),
                CORES_Y_UI_PX,
                label,
                Pal.TEAL_5,
                CORES_TEXT_SCALE);
    }

    /**
     * Zeichnet die Zurück-Taste unten links in der Fusszeile.
     *
     * @param g Oberfläche des laufenden Bildes
     * @return {@code true} im Bild, in dem die Taste ausgelöst wurde
     */
    static boolean backButton(Gui g) {
        return g.button(
                "back",
                UiMetrics.SCREEN_MARGIN_UI_PX,
                FOOT + BACK_BUTTON_OFFSET_Y_UI_PX,
                BACK_BUTTON_WIDTH_UI_PX,
                BACK_BUTTON_HEIGHT_UI_PX,
                "← ZURÜCK",
                Tone.QUIET,
                true);
    }

    /**
     * Führt den Rückweg eines Bildschirms aus, der auch aus der Pause erreichbar ist: zurück in die
     * Pause, sonst zum Titel.
     *
     * @param nav Navigation zwischen den Bildschirmen, Zugang zum Spieldienst und zu Meldungen
     * @param inGame {@code true}, wenn der Bildschirm aus der Pause geöffnet wurde
     */
    static void back(Navigator nav, boolean inGame) {
        if (inGame) nav.pause();
        else nav.title();
    }
}
