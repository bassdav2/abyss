package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt die Ereignisse des Tauchgangs, bis sie abgeholt werden, und gibt jedes genau einmal
 * heraus.
 *
 * <p>Nicht zuständig für die Wirkung der Ereignisse in Ton und Bild: Niemand meldet sich hier an,
 * die Oberfläche holt die Ereignisse nach ihren Simulationsschritten ab.
 *
 * <p>Muster: Pure Fabrication (trennt das Sammeln der Ereignisse von ihrer Wirkung in Ton und
 * Bild), Mitspieler {@link GameEvent}.
 */
final class EventLog {
    /** Noch nicht abgeholte Ereignisse in der Reihenfolge ihres Entstehens. */
    private final List<GameEvent> events = new ArrayList<>();

    /**
     * Hängt ein Ereignis an.
     *
     * @param event Ereignis; die Reihenfolge der Aufrufe ist die Reihenfolge der Herausgabe
     */
    void add(GameEvent event) {
        events.add(event);
    }

    /**
     * Verwirft alle noch nicht abgeholten Ereignisse, etwa die des Aufbaus beim Wiederherstellen.
     */
    void discardAll() {
        events.clear();
    }

    /**
     * Gibt die gesammelten Ereignisse heraus und leert die Sammlung.
     *
     * @return unveränderliche Kopie in der Reihenfolge des Entstehens; leer, wenn seit dem letzten
     *     Aufruf nichts entstand
     */
    List<GameEvent> drain() {
        var copy = List.copyOf(events);
        events.clear();
        return copy;
    }
}
