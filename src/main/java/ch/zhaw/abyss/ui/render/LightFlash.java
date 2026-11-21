package ch.zhaw.abyss.ui.render;

/**
 * Kurzes Blitzlicht, das nur in der Lichtkarte erscheint und quadratisch abklingt.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class LightFlash extends TimedEffect {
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
}
