package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.Map;
import java.util.function.Function;

/**
 * Zwischenspeicher «Schlüssel zu Sprite»: jede Grafik wird einmal gemalt und danach als dieselbe
 * Instanz geliefert.
 *
 * <p>Muster: Pure Fabrication (trennt das Zwischenspeichern der Grafiken von den Zeichnungen in
 * {@link IconArt} und {@link PropArt}).
 *
 * @param <K> Schlüssel einer Grafik
 */
final class SpriteCache<K> {
    /** Bereits gemalte Grafiken je Schlüssel. */
    private final Map<K, Sprite> sprites;

    /**
     * Legt den Zwischenspeicher über einer leeren Abbildung an.
     *
     * @param sprites Abbildung, die die Grafiken aufnimmt
     */
    SpriteCache(Map<K, Sprite> sprites) {
        this.sprites = sprites;
    }

    /**
     * Liefert die Grafik zum Schlüssel; beim ersten Aufruf wird sie gemalt und gespeichert. Die
     * Synchronisierung ist eine Zugabe: unter {@code ui} gibt es keinen zweiten Faden.
     *
     * @param key Schlüssel der Grafik
     * @param painter malt die Grafik zu einem Schlüssel, der noch fehlt
     * @return dieselbe Instanz bei jedem Aufruf mit gleichem Schlüssel
     */
    synchronized Sprite get(K key, Function<? super K, ? extends Sprite> painter) {
        return sprites.computeIfAbsent(key, painter);
    }
}
