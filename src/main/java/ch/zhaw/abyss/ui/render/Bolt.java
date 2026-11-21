package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Random;

/**
 * Elektrischer Blitz zwischen zwei Punkten, dessen Zickzack bei jedem Zeichnen neu gewürfelt wird.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class Bolt extends TimedEffect {
    final double x1, y1, x2, y2;
    final int color;

    Bolt(double x1, double y1, double x2, double y2, double duration, int color) {
        super(duration);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.color = color;
    }

    void draw(Frame frame, Frame emissive, int camX, int camY, Random random) {
        double t = progress();
        double x = this.x1, y = this.y1;
        int segments = Math.max(3, (int) (Math.hypot(this.x2 - this.x1, this.y2 - this.y1) / 7));
        for (int i = 1; i <= segments; i++) {
            double f = i / (double) segments;
            double nx =
                    this.x1
                            + (this.x2 - this.x1) * f
                            + (i == segments ? 0 : (random.nextDouble() - .5) * 8);
            double ny =
                    this.y1
                            + (this.y2 - this.y1) * f
                            + (i == segments ? 0 : (random.nextDouble() - .5) * 8);
            int x0 = (int) x - camX,
                    y0 = (int) y + camY,
                    x1 = (int) nx - camX,
                    y1 = (int) ny + camY;
            frame.line(x0, y0, x1, y1, Pal.WHITE);
            emissive.lineAdd(x0, y0, x1, y1, color, 1 - t);
            emissive.lineAdd(x0 + 1, y0, x1 + 1, y1, color, .4 * (1 - t));
            x = nx;
            y = ny;
        }
    }
}
