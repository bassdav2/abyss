package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Färbt Symbole der Bildschirme: Rahmenfarbe je Seltenheit und dunkle Silhouette für Gesperrtes
 * oder noch nicht Gefundenes.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class IconStyle {
    /** Bitversatz des Alphakanals in einem ARGB-Wert. */
    private static final int ALPHA_SHIFT_BITS = 24;

    /** Einheitliche dunkle Füllfarbe einer Silhouette (ARGB). */
    private static final int SILHOUETTE_COLOR = 0xFF1E2A36;

    private IconStyle() {}

    /**
     * Liefert die Rahmenfarbe eines Symbols je Seltenheit.
     *
     * @param rarity Seltenheit des Upgrades
     * @return Rahmenfarbe als ARGB-Wert
     */
    static int rarityColor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> Pal.STEEL_6;
            case RARE -> Pal.TEAL_5;
            case LEGENDARY -> Pal.RUST_6;
            case CURSED -> Pal.VIOLET_4;
            case MYTHIC -> Pal.MYTHIC;
        };
    }

    /**
     * Erzeugt eine Silhouette des Sprites: Jedes nicht ganz durchsichtige Pixel trägt dieselbe
     * dunkle Füllfarbe; Grösse und Ankerpunkt bleiben.
     *
     * @param sprite Vorlage, bleibt unverändert
     * @return neues Sprite mit der Silhouette
     */
    static Sprite silhouette(Sprite sprite) {
        var pixels = sprite.pixels().clone();
        for (int i = 0; i < pixels.length; i++)
            if ((pixels[i] >>> ALPHA_SHIFT_BITS) != 0) pixels[i] = SILHOUETTE_COLOR;
        return new Sprite(
                pixels, sprite.width(), sprite.height(), sprite.anchorX(), sprite.anchorY());
    }
}
