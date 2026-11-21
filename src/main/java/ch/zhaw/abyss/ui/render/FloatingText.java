package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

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

    void draw(Frame frame, PixelFont font, int camX, int camY, int scale) {
        double k = progress();
        int y = (int) Math.round((this.y - k * 16 - (k < .15 ? (.15 - k) * 20 : 0) + camY) * scale);
        int x = (int) Math.round((this.x - camX) * scale) - font.width(text, this.scale) / 2;
        int color = k > .7 ? Frame.alpha(this.color, 1 - (k - .7) / .3) : this.color;
        font.drawOutlined(
                frame,
                text,
                x,
                y,
                color,
                Frame.alpha(Pal.OUTLINE, k > .7 ? 1 - (k - .7) / .3 : 1),
                this.scale);
    }
}
