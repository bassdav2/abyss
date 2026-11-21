package ch.zhaw.abyss.ui.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Liste einer Effektart mit Höchstzahl: verdrängt beim Hinzufügen den ältesten Effekt und lässt
 * alle gemeinsam altern.
 *
 * <p>Muster: Pure Fabrication (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 *
 * @param <T> Effektart
 */
final class EffectList<T extends TimedEffect> implements Iterable<T> {
    private final List<T> items = new ArrayList<>();
    private final int capacity;

    EffectList(int capacity) {
        this.capacity = capacity;
    }

    void add(T effect) {
        if (items.size() >= capacity) items.removeFirst();
        items.add(effect);
    }

    void clear() {
        items.clear();
    }

    void update(double dt) {
        items.removeIf(
                item -> {
                    item.advance(dt);
                    return item.expired();
                });
    }

    void removeExpired() {
        items.removeIf(TimedEffect::expired);
    }

    @Override
    public Iterator<T> iterator() {
        return items.iterator();
    }
}
