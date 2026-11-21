package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Fleck auf dem Boden, etwa Brandspur oder Schleim, der langsam verblasst und erst nach, nicht
 * schon bei Ablauf seiner Lebensdauer endet.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class Decal extends TimedEffect {
    final double x, y, width;
    final int color;

    Decal(double x, double y, double width, int color) {
        super(18);
        this.x = x;
        this.y = y;
        this.width = width;
        this.color = color;
    }

    @Override
    boolean expired() {
        return age > duration;
    }

    void draw(Frame frame, int camX, int camY) {
        double fade = Math.max(0, 1 - progress());
        int half = (int) (width / 2);
        for (int i = -half; i <= half; i++) {
            double edge = 1 - Math.abs(i) / (double) Math.max(1, half);
            if ((i * 7 + (int) x) % 3 == 0 && edge < .5) continue;
            frame.pixel(
                    (int) x + i - camX,
                    (int) y + camY,
                    Frame.alpha(color, .55 * fade * edge + .1 * fade));
            if (edge > .4)
                frame.pixel((int) x + i - camX, (int) y + 1 + camY, Frame.alpha(color, .4 * fade));
        }
    }
}
