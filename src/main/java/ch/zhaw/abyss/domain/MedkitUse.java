package ch.zhaw.abyss.domain;

/** Setzt ein Medkit der Figur ein: heilt sie und meldet es. */
final class MedkitUse {
    /**
     * Leben, das ein Medkit heilt. Dieselbe Zahl steht im Text des Ereignisses {@code SUPPLY}
     * («Medkit · +35 Leben»).
     */
    private static final int MEDKIT_HEAL = 35;

    /** Höhe über den Füssen der Figur, in der die Meldung des Medkits erscheint. */
    private static final int MEDKIT_EVENT_HEIGHT = 65;

    /** Nur statische Anwendung; keine Exemplare. */
    private MedkitUse() {}

    /**
     * Setzt ein Medkit ein: heilt die Figur und meldet {@code SUPPLY}. Möglich, solange der Raum
     * läuft oder gesichert ist, die Figur lebt, ein Medkit hat und ihr Leben fehlt.
     *
     * @return {@code true}, wenn Leben fehlte und ein Medkit verbraucht wurde
     */
    static boolean use(GameRun run) {
        var figure = run.player;
        if ((run.phase != GameRun.Phase.RUNNING && run.phase != GameRun.Phase.ROOM_CLEARED)
                || !figure.alive()
                || figure.repairKits <= 0
                || figure.health >= figure.maxHealth) return false;
        figure.repairKits--;
        figure.heal(MEDKIT_HEAL);
        run.emit(
                new GameEvent(
                        GameEvent.Type.SUPPLY,
                        figure.x,
                        figure.y - MEDKIT_EVENT_HEIGHT,
                        MEDKIT_HEAL,
                        "Medkit · +35 Leben"));
        return true;
    }
}
