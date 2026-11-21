package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Getöntes, verblassendes Nachbild eines Sprites, etwa beim Ausweichen.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class AfterImage extends TimedEffect {
    /** Stärke der Tönung (0 bis 1). */
    private static final double TINT_AMOUNT = .75;

    /** Deckkraft zu Beginn (0 bis 1); nimmt linear ab. */
    private static final double START_OPACITY = .55;

    /** Stärke des Leuchtens zu Beginn; nimmt linear ab. */
    private static final double START_GLOW = .12;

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
        frame.draw(sprite, x - camX, y + camY, flip, color, TINT_AMOUNT, a * START_OPACITY);
        emissive.drawAdd(sprite, x - camX, y + camY, flip, a * START_GLOW);
    }
}
