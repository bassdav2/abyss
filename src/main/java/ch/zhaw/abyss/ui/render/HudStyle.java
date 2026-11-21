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

    private HudStyle() {}
}
