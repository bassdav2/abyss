package ch.zhaw.abyss.ui.render;

/**
 * Schwebender Text wie eine Schadenszahl, der aufsteigt und am Ende ausblendet.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class FloatingText extends TimedEffect {
    final String text;
    final double x, y;
    final int color, scale;

    FloatingText(String text, double x, double y, double duration, int color, int scale) {
        super(duration);
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color;
        this.scale = scale;
    }
}
