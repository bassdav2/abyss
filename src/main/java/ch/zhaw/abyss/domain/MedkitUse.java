package ch.zhaw.abyss.domain;

/**
 * Setzt ein Medkit der Figur ein: prüft die Bedingungen, heilt und meldet {@code SUPPLY}.
 *
 * <p>Nicht zuständig für den Vorrat an Medkits; den führt {@link Supplies}.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Player}. Zustandslos.
 */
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
     * Setzt ein Medkit ein: verbraucht es, heilt die Figur um {@value #MEDKIT_HEAL} Leben und
     * meldet {@code SUPPLY}. Möglich, solange der Raum läuft oder gesichert ist, die Figur lebt,
     * ein Medkit hat und ihr Leben fehlt. Gerufen von {@link GameRun#useRepairKit()}.
     *
     * @param run Tauchgang, dessen Figur das Medkit einsetzt
     * @return {@code true}, wenn Leben fehlte und ein Medkit verbraucht wurde
     */
    static boolean use(GameRun run) {
        var figure = run.player;
        if ((run.phase != GameRun.Phase.RUNNING && run.phase != GameRun.Phase.ROOM_CLEARED)
                || !figure.alive()
                || figure.supplies.repairKits <= 0
                || figure.health >= figure.maxHealth) return false;
        figure.supplies.repairKits--;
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
