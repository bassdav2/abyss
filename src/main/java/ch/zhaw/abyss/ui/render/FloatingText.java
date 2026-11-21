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
    /** Höchstzahl gleichzeitig lebender Texte; der älteste weicht dem neuen. */
    static final int MAX_COUNT = 41;

    /** Aufstieg über die ganze Lebensdauer in Pixeln der Pixelwelt. */
    private static final int RISE_PX = 16;

    /** Fortschritt (0 bis 1), bis zu dem der Text von unten hereinspringt. */
    private static final double POP_UNTIL_SHARE = .15;

    /** Sprungweite in Pixeln je Anteil Fortschritt vor dem Ende des Hereinspringens. */
    private static final int POP_PX_PER_SHARE = 20;

    /** Fortschritt (0 bis 1), ab dem der Text ausblendet. */
    private static final double FADE_FROM_SHARE = .7;

    /** Anteil der Lebensdauer, über den der Text ausblendet. */
    private static final double FADE_SHARE = .3;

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
        int y =
                (int)
                        Math.round(
                                (this.y
                                                - k * RISE_PX
                                                - (k < POP_UNTIL_SHARE
                                                        ? (POP_UNTIL_SHARE - k) * POP_PX_PER_SHARE
                                                        : 0)
                                                + camY)
                                        * scale);
        int x = (int) Math.round((this.x - camX) * scale) - font.width(text, this.scale) / 2;
        int color =
                k > FADE_FROM_SHARE
                        ? Frame.alpha(this.color, 1 - (k - FADE_FROM_SHARE) / FADE_SHARE)
                        : this.color;
        font.drawOutlined(
                frame,
                text,
                x,
                y,
                color,
                Frame.alpha(
                        Pal.OUTLINE,
                        k > FADE_FROM_SHARE ? 1 - (k - FADE_FROM_SHARE) / FADE_SHARE : 1),
                this.scale);
    }
}
