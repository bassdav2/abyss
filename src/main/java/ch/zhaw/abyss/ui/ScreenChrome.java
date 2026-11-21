package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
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
    static final int FOOT = H - 50;

    private ScreenChrome() {}

    /** Dunkle Fusszeile über die ganze Breite. */
    static void foot(Gui g) {
        var f = g.frame();
        f.fill(0, FOOT - 4, W, H - FOOT + 4, 0xE0070B10);
        f.fill(0, FOOT - 4, W, 2, 0xFF2A3440);
    }

    static void cores(Gui g, int cores) {
        String label = "♦ " + cores + " KERNE";
        g.big(W - 16 - g.font().width(label, 2), 28, label, Pal.TEAL_5, 2);
    }

    static void back(Navigator nav, boolean inGame) {
        if (inGame) nav.pause();
        else nav.title();
    }
}
