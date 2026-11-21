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
    static final int W = WorldRenderer.UW, H = WorldRenderer.UH, CX = W / 2;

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

    private ScreenChrome() {}

    /** Dunkle Fusszeile über die ganze Breite. */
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
        return g.button("back", 16, FOOT + 10, 140, 24, "← ZURÜCK", Tone.QUIET, true);
    }

    static void back(Navigator nav, boolean inGame) {
        if (inGame) nav.pause();
        else nav.title();
    }
}
