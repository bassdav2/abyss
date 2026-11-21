package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.Map;
import java.util.function.Function;

/**
 * Zwischenspeicher «Schlüssel zu Sprite»: jede Grafik wird einmal gemalt und danach als dieselbe
 * Instanz geliefert.
 *
 * <p>Muster: Pure Fabrication (aus {@link IconArt} und {@link PropArt} gelöst).
 *
 * @param <K> Schlüssel einer Grafik
 */
final class SpriteCache<K> {
    private final Map<K, Sprite> sprites;

    SpriteCache(Map<K, Sprite> sprites) {
        this.sprites = sprites;
    }

    synchronized Sprite get(K key, Function<? super K, ? extends Sprite> painter) {
        return sprites.computeIfAbsent(key, painter);
    }
}
