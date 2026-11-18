package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt die Ereignisse eines Simulationsschritts und gibt sie genau einmal heraus.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link GameEvent}.
 */
final class EventLog {
    private final List<GameEvent> events = new ArrayList<>();

    void add(GameEvent event) {
        events.add(event);
    }

    void discardAll() {
        events.clear();
    }

    List<GameEvent> drain() {
        var copy = List.copyOf(events);
        events.clear();
        return copy;
    }
}
