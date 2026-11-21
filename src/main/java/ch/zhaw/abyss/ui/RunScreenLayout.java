package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Gemeinsame Masse und die Ressourcen-Fusszeile der Bildschirme eines Tauchgangs auf der
 * Oberflächenebene in 960 × 540.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst).
 */
final class RunScreenLayout {
    static final int W = WorldRenderer.UW, H = WorldRenderer.UH, CX = W / 2;

    /** Oberkante der Fusszeile mit Ressourcen und Haupttaste. */
    static final int FOOT = H - 50;

    private RunScreenLayout() {}

    static void footer(Gui g, int salvage, int kits, int maxKits, double health, double max) {
        var f = g.frame();
        f.fill(0, FOOT, W, H - FOOT, 0xF0070B10);
        f.fill(0, FOOT, W, 2, 0xFF2A3440);
        g.icon(IconArt.misc("scrap"), 16, FOOT + 14, 2);
        g.big(56, FOOT + 18, salvage + " SCHROTT", Pal.RUST_6, 2);
        g.text(
                280,
                FOOT + 22,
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
