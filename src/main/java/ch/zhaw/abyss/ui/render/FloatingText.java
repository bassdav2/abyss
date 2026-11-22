package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Schwebender Text wie eine Schadenszahl, der aufsteigt und am Ende ausblendet.
 *
 * <p>Muster: Information Expert (zeichnet sich aus Text, Lage, Farbe und Schriftgrösse), Mitspieler
 * {@link TimedEffect}.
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

    /** Angezeigter Text. */
    final String text;

    /** Mitte waagrecht in Pixeln der Pixelwelt. */
    final double x;

    /** Oberkante zu Beginn in Pixeln der Pixelwelt; der Text steigt von hier auf. */
    final double y;

    /** Farbe ARGB der Schrift; der Umriss ist immer {@link Pal#OUTLINE}. */
    final int color;

    /** Vergrösserung der Schrift, ganzzahlig ab 1. */
    final int scale;

    /**
     * @param text angezeigter Text
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Oberkante in Pixeln der Pixelwelt
     * @param duration Lebensdauer in Sekunden
     * @param color Farbe ARGB
     * @param scale Vergrösserung der Schrift
     */
    FloatingText(String text, double x, double y, double duration, int color, int scale) {
        super(duration);
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color;
        this.scale = scale;
    }

    /**
     * Zeichnet den Text umrandet und waagrecht zentriert. Er springt anfangs von unten herein,
     * steigt über die Lebensdauer um {@value #RISE_PX} Pixel auf und blendet ab {@value
     * #FADE_FROM_SHARE} des Fortschritts samt Umriss aus. Zieht keinen Zufall.
     *
     * @param frame Zielebene in vergrösserter Bildschirmauflösung
     * @param font Schrift
     * @param camX Kameraversatz in Pixeln der Pixelwelt; wird abgezogen
     * @param camY vertikaler Versatz in Pixeln der Pixelwelt; wird addiert
     * @param scale Vergrösserung der Zielebene gegenüber der Pixelwelt; nicht die Schriftgrösse
     *     {@link #scale}
     */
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
                        ? Argb.alpha(this.color, 1 - (k - FADE_FROM_SHARE) / FADE_SHARE)
                        : this.color;
        font.drawOutlined(
                frame,
                text,
                x,
                y,
                color,
                Argb.alpha(
                        Pal.OUTLINE,
                        k > FADE_FROM_SHARE ? 1 - (k - FADE_FROM_SHARE) / FADE_SHARE : 1),
                this.scale);
    }
}
