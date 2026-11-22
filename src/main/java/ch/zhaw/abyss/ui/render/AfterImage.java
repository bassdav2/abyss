package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Getöntes, verblassendes Nachbild eines Sprites, etwa beim Ausweichen.
 *
 * <p>Muster: Information Expert (zeichnet sich aus Sprite, Anker und Tönung), Mitspieler {@link
 * TimedEffect}.
 */
final class AfterImage extends TimedEffect {
    /** Stärke der Tönung (0 bis 1). */
    private static final double TINT_AMOUNT = .75;

    /** Deckkraft zu Beginn (0 bis 1); nimmt linear ab. */
    private static final double START_OPACITY = .55;

    /** Stärke des Leuchtens zu Beginn; nimmt linear ab. */
    private static final double START_GLOW = .12;

    /** Sprite, das als Nachbild erscheint. */
    final Sprite sprite;

    /** Anker waagrecht in Pixeln der Pixelwelt. */
    final int x;

    /** Anker senkrecht in Pixeln der Pixelwelt. */
    final int y;

    /** Ob das Sprite gespiegelt gezeichnet wird. */
    final boolean flip;

    /** Farbe ARGB der Tönung. */
    final int color;

    /**
     * @param sprite Sprite, nie {@code null}
     * @param x Anker in Pixeln der Pixelwelt
     * @param y Anker in Pixeln der Pixelwelt
     * @param flip gespiegelt
     * @param color Tönung ARGB
     * @param duration Lebensdauer in Sekunden
     */
    AfterImage(Sprite sprite, int x, int y, boolean flip, int color, double duration) {
        super(duration);
        this.sprite = sprite;
        this.x = x;
        this.y = y;
        this.flip = flip;
        this.color = color;
    }

    /**
     * Zeichnet das getönte Sprite mit linear abnehmender Deckkraft und legt ein schwaches, ebenso
     * abnehmendes Leuchten in die Leuchtebene. Zieht keinen Zufall.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln; wird abgezogen
     * @param camY vertikaler Versatz in Pixeln; wird addiert
     */
    void draw(Frame frame, Frame emissive, int camX, int camY) {
        double a = 1 - progress();
        frame.draw(sprite, x - camX, y + camY, flip, color, TINT_AMOUNT, a * START_OPACITY);
        emissive.drawAdd(sprite, x - camX, y + camY, flip, a * START_GLOW);
    }
}
