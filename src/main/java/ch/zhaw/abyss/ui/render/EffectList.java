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
    /** Effekte in Anlegereihenfolge, der älteste zuerst; die Reihenfolge bestimmt das Zeichnen. */
    private final List<T> items = new ArrayList<>();

    /** Höchstzahl gleichzeitig lebender Effekte. */
    private final int capacity;

    /**
     * @param capacity Höchstzahl gleichzeitig lebender Effekte; {@link Integer#MAX_VALUE} heisst
     *     unbegrenzt
     */
    EffectList(int capacity) {
        this.capacity = capacity;
    }

    /**
     * Hängt einen Effekt an; ist die Höchstzahl erreicht, weicht vorher der älteste.
     *
     * @param effect neuer Effekt
     */
    void add(T effect) {
        if (items.size() >= capacity) items.removeFirst();
        items.add(effect);
    }

    /** Entfernt alle Effekte. */
    void clear() {
        items.clear();
    }

    /**
     * Lässt jeden Effekt altern und entfernt ihn im selben Durchgang, sobald er abgelaufen ist.
     *
     * @param dt Sekunden
     */
    void update(double dt) {
        items.removeIf(
                item -> {
                    item.advance(dt);
                    return item.expired();
                });
    }

    /**
     * Entfernt alle abgelaufenen Effekte, ohne sie altern zu lassen; für die Flecken, die vorher in
     * eigener Schleife altern.
     */
    void removeExpired() {
        items.removeIf(TimedEffect::expired);
    }

    /**
     * @return Durchlauf in Anlegereihenfolge, der älteste zuerst
     */
    @Override
    public Iterator<T> iterator() {
        return items.iterator();
    }
}
