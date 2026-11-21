package ch.zhaw.abyss.ui.render;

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
}
