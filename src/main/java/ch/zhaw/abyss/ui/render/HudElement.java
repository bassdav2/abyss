package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Ein Feld des HUD, das sich aus dem Zustand des Tauchgangs auf die Oberflächenebene zeichnet.
 *
 * <p>Muster: Strategie (Schnittstelle), Kontext {@link HudRenderer}.
 */
interface HudElement {
    void draw(Frame f, GameRun run, double time);
}
