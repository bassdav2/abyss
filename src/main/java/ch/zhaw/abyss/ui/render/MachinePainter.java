package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Zeichnet die Raumtechnik: Förderbänder, Dampfdüsen, Turbinenwind, Hydraulikpressen, Lasergitter
 * und Notschalter. Liest nur den Zustand der {@link Fixture}s.
 */
final class MachinePainter {
    private final FixturePainters fixtures;

    MachinePainter(Frame frame, Frame emissive) {
        this.fixtures = new FixturePainters(frame, emissive);
    }

    /**
     * Leitet weiter an {@link FixturePainters#drawBack}.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     * @param time Uhr des Durchlaufs in Sekunden
     */
    void drawBack(GameRun run, int camX, int camY, double time) {
        fixtures.drawBack(run, camX, camY, time);
    }

    /**
     * Leitet weiter an {@link FixturePainters#drawFront}.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     * @param time Uhr des Durchlaufs in Sekunden
     */
    void drawFront(GameRun run, int camX, int camY, double time) {
        fixtures.drawFront(run, camX, camY, time);
    }

    /**
     * Leitet weiter an {@link FixturePainters#light}.
     *
     * @param run laufender Tauchgang
     * @param lights Lichtkarte des Bildes
     * @param camX linke Bildkante in Pixeln
     */
    void light(GameRun run, LightMap lights, int camX) {
        fixtures.light(run, lights, camX);
    }

    /**
     * Leitet weiter an {@link FixturePainters#particles}.
     *
     * @param run laufender Tauchgang
     * @param fx Effekte, in die die Partikel gehen
     * @param dt Schrittweite in Sekunden
     */
    void particles(GameRun run, Effects fx, double dt) {
        fixtures.particles(run, fx, dt);
    }
}
