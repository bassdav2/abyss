package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;

/**
 * Hält die gemeinsamen Farben und Masse aller Teile des HUD.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Konstantenhalter der HUD-Klassen.
 */
final class HudStyle {
    static final int TEXT = Pal.BONE, MUTED = 0xFF8FA6B2, DIM = 0xFF55646F;
    static final int SHADOW = Pal.OUTLINE;

    /** Abstand der Felder zum Bildrand in Oberflächenpixeln: {@value}. */
    static final int EDGE_MARGIN_UI_PX = 8;

    /** Schriftgrösse für hervorgehobene Zahlen und Zeilen (Faktor der Pixelschrift): {@value}. */
    static final int LARGE_TEXT_SCALE = 2;

    /** Rahmenfarbe einer leeren Markierung (Medkit oder Waffenstufe). */
    static final int EMPTY_PIP = 0xFF3A4450;

    /** Halbdurchsichtige Füllung hinter einer Textzeile in der Bildmitte. */
    static final int TEXT_PLATE_FILL = 0x9005080E;

    private HudStyle() {}
}
