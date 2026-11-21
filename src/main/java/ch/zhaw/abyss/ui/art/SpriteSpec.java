package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Leinwandgrösse und Anker einer Grafik: legt die Leinwand an und schliesst die fertige Zeichnung
 * mit Kontur zum Sprite ab.
 *
 * <p>Muster: Pure Fabrication (Rahmen um jede Zeichnung), Mitspieler {@link Painter}.
 *
 * @param width Breite der Leinwand in Pixeln
 * @param height Höhe der Leinwand in Pixeln
 * @param anchorX Anker des Sprites, Spalte in Pixeln
 * @param anchorY Anker des Sprites, Zeile in Pixeln
 */
record SpriteSpec(int width, int height, int anchorX, int anchorY) {
    /**
     * Legt eine leere Leinwand in der Grösse der Grafik an.
     *
     * @return neue, transparente Leinwand
     */
    Painter canvas() {
        return new Painter(width, height);
    }

    /**
     * Schliesst eine fertige Zeichnung ab: legt die Kontur in {@link Pal#OUTLINE} um alle deckenden
     * Pixel und erzeugt das Sprite mit dem Anker.
     *
     * @param painter Leinwand mit der fertigen Zeichnung; die Kontur wird auf ihr gemalt
     * @return Sprite samt Leuchtebene
     */
    Sprite finish(Painter painter) {
        painter.outline(Pal.OUTLINE);
        return painter.sprite(anchorX, anchorY);
    }
}
