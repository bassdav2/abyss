package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Ring, der sich vom Start- zum Endradius ausdehnt und dabei verblasst.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class Ring extends TimedEffect {
    final double x, y, r0, r1;
    final int color;

    Ring(double x, double y, double r0, double r1, double duration, int color) {
        super(duration);
        this.x = x;
        this.y = y;
        this.r0 = r0;
        this.r1 = r1;
        this.color = color;
    }

    void draw(Frame frame, Frame emissive, int camX, int camY) {
        double t = progress();
        double radius = r0 + (r1 - r0) * (1 - (1 - t) * (1 - t));
        int cx = (int) Math.round(x) - camX, cy = (int) Math.round(y) + camY;
        int color = this.color;
        frame.circle(cx, cy, (int) radius, Frame.alpha(color, 1 - t));
        if (t < .6) frame.circle(cx, cy, (int) radius - 1, Frame.alpha(color, .5 * (1 - t)));
        ringGlow(emissive, cx, cy, (int) radius, 1 - t);
    }

    private void ringGlow(Frame emissive, int cx, int cy, int r, double intensity) {
        int steps = Math.max(12, r * 4);
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps;
            emissive.add(
                    (int) Math.round(cx + Math.cos(a) * r),
                    (int) Math.round(cy + Math.sin(a) * r),
                    color,
                    intensity * .7);
        }
    }
}
