package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;

/**
 * Kurzlebige Bildwirkung nach Ereignissen: Bildblitz, chromatische Aberration, Trefferpause und
 * Zeitlupe. Reine Präsentation.
 *
 * <p>Muster: Information Expert (hält die Stärken der Wirkungen und lässt sie selbst abklingen),
 * Mitspieler {@link EventEffects} und {@link WorldRenderer}.
 */
final class ScreenFeel {
    /** Abklingen der Stärke des Bildblitzes je Sekunde. */
    private static final double FLASH_DECAY_PER_SECOND = 2.2;

    /** Stärke des Bildblitzes, 0 bis 1; sichtbar gedeckelt bei 0,6, klingt je Sekunde ab. */
    double flash;

    /** Restdauer der chromatischen Aberration in Sekunden, 0 heisst aus. */
    double aberration;

    /** Angeforderte Trefferpause in Sekunden, 0 heisst keine; das Fenster verbraucht sie. */
    double hitStop;

    /** Restdauer der Zeitlupe in Sekunden, 0 heisst aus. */
    double slowMotion;

    /** Zeit bis zum nächsten Nachbild des Spurts in Sekunden; 0 oder weniger heisst fällig. */
    double dashGhost;

    /** Laufende Zeit für schillernde Farben in Sekunden, ab 0 wachsend. */
    double time;

    /** Farbe des Bildblitzes als ARGB. */
    int flashColor = Pal.WHITE;

    /**
     * Lässt die Wirkungen abklingen; die Trefferpause wird vom Fenster verbraucht.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        time += dt;
        flash = Math.max(0, flash - dt * FLASH_DECAY_PER_SECOND);
        aberration = Math.max(0, aberration - dt);
        slowMotion = Math.max(0, slowMotion - dt);
    }

    /** Setzt alle Wirkungen zurück. */
    void clear() {
        flash = 0;
        aberration = 0;
        slowMotion = 0;
        hitStop = 0;
    }
}
