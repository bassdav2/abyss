package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Malt Beschriftungen als Schablonenschrift direkt in Raumgrafiken.
 *
 * <p>Es gibt ein geteiltes Exemplar ({@link #get()}), das die Pixelschrift einmal lädt.
 * Zustandslos.
 */
final class ArtFont {
    /** Massstab der Schrift: ein Schriftpixel je Bildpixel. */
    private static final int STENCIL_SCALE = 1;

    /** Glyphenzeile ab Oberkante, die als Steg der Schablone ungemalt bleibt. */
    private static final int BRIDGE_ROW = 3;

    /** Geteiltes Exemplar, beim Laden der Klasse mit der Pixelschrift angelegt. */
    private static final ArtFont INSTANCE = new ArtFont(PixelFont.load());

    /** Pixelschrift, deren Glyphen gemalt werden. */
    private final PixelFont font;

    private ArtFont(PixelFont font) {
        this.font = font;
    }

    /**
     * Liefert das geteilte Exemplar.
     *
     * @return immer dieselbe Instanz
     */
    static ArtFont get() {
        return INSTANCE;
    }

    /**
     * Malt Text als Schablonenschrift mit kleinen Stegen, wie aufgesprüht: die vierte Glyphenzeile
     * bleibt ungemalt.
     *
     * @param p Zeichenfläche
     * @param text Text
     * @param x linke Kante in Pixeln
     * @param y Oberkante in Pixeln
     * @param color Farbe als ARGB
     */
    void stencil(Painter p, String text, int x, int y, int color) {
        font.render(
                text,
                x,
                y,
                STENCIL_SCALE,
                (px, py) -> {
                    if ((py - y) != BRIDGE_ROW) p.px(px, py, color);
                });
    }
}
