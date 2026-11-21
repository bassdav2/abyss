package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Getöntes, verblassendes Nachbild eines Sprites, etwa beim Ausweichen.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class AfterImage extends TimedEffect {
    final Sprite sprite;
    final int x, y;
    final boolean flip;
    final int color;

    AfterImage(Sprite sprite, int x, int y, boolean flip, int color, double duration) {
        super(duration);
        this.sprite = sprite;
        this.x = x;
        this.y = y;
        this.flip = flip;
        this.color = color;
    }

    void draw(Frame frame, Frame emissive, int camX, int camY) {
        double a = 1 - progress();
        frame.draw(sprite, x - camX, y + camY, flip, color, .75, a * .55);
        emissive.drawAdd(sprite, x - camX, y + camY, flip, a * .12);
    }
}
