package ch.zhaw.abyss.ui.render;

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
}
