package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Ein Feld des HUD, das sich aus dem Zustand des Tauchgangs auf die Oberflächenebene zeichnet.
 *
 * <p>Muster: Strategie (Strategie), Mitspieler {@link HudRenderer} (Kontext), {@link VitalsPanel},
 * {@link RunInfoPanel}, {@link StatusLine}, {@link LoadoutPanel}, {@link UpgradeGrid}, {@link
 * TutorialHints} und {@link BossBar} (konkrete Strategien).
 */
interface HudElement {
    /**
     * Zeichnet das Feld. Felder mit eigenem Zustand (nachlaufende Lebensanzeige, Zucken der
     * Schrottzahl) halten ihn selbst; gerufen wird einmal je Bild in der Reihenfolge der Liste der
     * Fassade.
     *
     * @param f Ziel auf der Oberflächenebene (960 × 540)
     * @param run laufender Tauchgang, nur gelesen
     * @param time eigene Zeit des HUD in Sekunden, Takt für Blinken und Farbwechsel
     */
    void draw(Frame f, GameRun run, double time);
}
