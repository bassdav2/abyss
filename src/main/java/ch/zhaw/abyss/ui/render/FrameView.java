package ch.zhaw.abyss.ui.render;

/**
 * Bündelt, was alle Zeichenschritte eines Bildes gemeinsam lesen: Kameraversatz, Uhr des Renderers
 * und die ruhige Darstellung. Entsteht einmal je Aufruf von {@link WorldRenderer#render}.
 *
 * <p>Nicht zuständig für die Uhr der Kamera ({@link Camera}); sie läuft getrennt weiter.
 *
 * <p>Muster: Pure Fabrication (Parameterobjekt, aus {@link WorldRenderer} gelöst).
 *
 * @param camX linke Bildkante in Pixeln der Pixelwelt
 * @param camY senkrechter Versatz durch Kamerawackeln in Pixeln; 0 bei ruhiger Darstellung
 * @param time Uhr des Renderers in Sekunden; läuft auch bei ruhiger Darstellung
 * @param calm ruhige Darstellung ({@code Settings.reducedMotion()})
 */
record FrameView(int camX, int camY, double time, boolean calm) {
    /**
     * Uhr für Bewegungen, die bei ruhiger Darstellung stillstehen.
     *
     * @return 0 bei ruhiger Darstellung, sonst {@link #time()} in Sekunden
     */
    double motionTime() {
        return calm ? 0 : time;
    }
}
