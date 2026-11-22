package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.Arrays;

/**
 * Durchläufe über die ganze Leinwand: Kontur, Randlicht, Farbtausch, Löschen und der Abschluss zum
 * Sprite.
 *
 * <p>Muster: Pure Fabrication (trennt die Durchläufe über die ganze Leinwand von den Malbefehlen in
 * {@link Painter}).
 */
final class CanvasPasses {
    /** Schiebeweite des Alphakanals in einer ARGB-Farbe in Bit. */
    private static final int ALPHA_SHIFT = 24;

    /** Breite der Leinwand in Pixeln. */
    private final int width;

    /** Höhe der Leinwand in Pixeln. */
    private final int height;

    /** Farbebene der Leinwand, dasselbe Array wie in {@link Painter}. */
    private final int[] color;

    /** Leuchtebene der Leinwand, dasselbe Array wie in {@link Painter}. */
    private final int[] glow;

    /**
     * Bindet die Durchläufe an eine Leinwand; die Ebenen werden geteilt, nicht kopiert.
     *
     * @param painter Leinwand, deren Ebenen gelesen und geschrieben werden
     */
    CanvasPasses(Painter painter) {
        width = painter.width;
        height = painter.height;
        color = painter.color;
        glow = painter.glow;
    }

    /**
     * Legt eine einpixelige Kontur um alle deckenden Pixel.
     *
     * @param c Konturfarbe
     */
    void outline(int c) {
        var copy = color.clone();
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                if (copy[y * width + x] >>> ALPHA_SHIFT != 0) continue;
                boolean edge =
                        opaque(copy, x - 1, y)
                                || opaque(copy, x + 1, y)
                                || opaque(copy, x, y - 1)
                                || opaque(copy, x, y + 1);
                if (edge) color[y * width + x] = c;
            }
    }

    /**
     * Setzt eine innere Kante in der Farbe {@code c} auf Pixel, die an Transparenz grenzen und eine
     * der angegebenen Richtungen haben. Nützlich für Randlicht.
     *
     * @param c Farbe
     * @param dx Richtung x (-1 links, 1 rechts)
     * @param dy Richtung y (-1 oben, 1 unten)
     */
    void rim(int c, int dx, int dy) {
        var copy = color.clone();
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                int v = copy[y * width + x];
                if (v >>> ALPHA_SHIFT == 0
                        || v == Pal.OUTLINE
                        || glow[y * width + x] != Pal.TRANSPARENT) continue;
                if (!opaque(copy, x + dx, y + dy)) color[y * width + x] = c;
            }
    }

    private boolean opaque(int[] data, int x, int y) {
        return x >= 0
                && y >= 0
                && x < width
                && y < height
                && data[y * width + x] >>> ALPHA_SHIFT != 0;
    }

    /**
     * Ersetzt eine Farbe.
     *
     * @param from alte Farbe
     * @param to neue Farbe
     */
    void replace(int from, int to) {
        for (int i = 0; i < color.length; i++) if (color[i] == from) color[i] = to;
    }

    /**
     * Erzeugt das Sprite samt Leuchtebene.
     *
     * @param anchorX Ankerpunkt
     * @param anchorY Ankerpunkt
     * @return Sprite
     */
    Sprite sprite(int anchorX, int anchorY) {
        var sprite = new Sprite(color.clone(), width, height, anchorX, anchorY);
        boolean any = false;
        for (int value : glow)
            if (value != Pal.TRANSPARENT) {
                any = true;
                break;
            }
        if (any) sprite.withGlow(new Sprite(glow.clone(), width, height, anchorX, anchorY));
        return sprite;
    }

    /** Löscht beide Ebenen. */
    void clear() {
        Arrays.fill(color, Pal.TRANSPARENT);
        Arrays.fill(glow, Pal.TRANSPARENT);
    }
}
