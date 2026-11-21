package ch.zhaw.abyss.ui.render;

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
}
