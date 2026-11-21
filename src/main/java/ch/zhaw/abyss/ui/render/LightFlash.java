package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Kurzes Blitzlicht, das nur in der Lichtkarte erscheint und quadratisch abklingt.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class LightFlash extends TimedEffect {
    /** Höchstzahl gleichzeitig lebender Blitzlichter; das älteste weicht dem neuen. */
    static final int MAX_COUNT = 40;

    final double x, y, radius;
    final int color;
    final double intensity;

    LightFlash(double x, double y, double radius, int color, double intensity, double duration) {
        super(duration);
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.color = color;
        this.intensity = intensity;
    }

    void light(LightMap lights, int camX) {
        double t = progress();
        lights.point(x - camX, y, radius, color, intensity * (1 - t) * (1 - t));
    }
}
