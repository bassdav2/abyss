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
    private IconStyle() {}

    static int rarityColor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> Pal.STEEL_6;
            case RARE -> Pal.TEAL_5;
            case LEGENDARY -> Pal.RUST_6;
            case CURSED -> Pal.VIOLET_4;
            case MYTHIC -> Pal.MYTHIC;
        };
    }

    static Sprite silhouette(Sprite sprite) {
        var pixels = sprite.pixels().clone();
        for (int i = 0; i < pixels.length; i++) if ((pixels[i] >>> 24) != 0) pixels[i] = 0xFF1E2A36;
        return new Sprite(
                pixels, sprite.width(), sprite.height(), sprite.anchorX(), sprite.anchorY());
    }
}
