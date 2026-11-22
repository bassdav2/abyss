package ch.zhaw.abyss.domain;

/**
 * Meldet die Ansagen eines Raums: an der Tür beim Betreten (Tür, Raumzustand, Bedrohung, erste
 * Eskalationsstufe) und {@code ROOM_CLEAR} beim Sichern.
 *
 * <p>Nicht zuständig für das Banner der Bedrohung ({@link ThreatRules}) und die Ansage der Wellen
 * ({@link WaveSequence}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link GameEvent}.
 */
final class RoomAnnouncer {
    /**
     * Horizontale Position der Tür, an der die Ansagen eines Raums erscheinen, in Welteinheiten.
     */
    private static final int DOOR_X = 90;

    /**
     * Betrag des Ereignisses {@link GameEvent.Type#THREAT} beim Raumeintritt: ohne Banner. Das
     * Banner meldet {@link ThreatRules} später mit einem eigenen Betrag.
     */
    private static final int THREAT_ENTRY_EVENT_AMOUNT = 0;

    /** Erste Eskalationsstufe; nur sie wird beim Raumeintritt angesagt. */
    private static final int FIRST_ESCALATION = 1;

    /** Laufender Tauchgang; Eingang der Ereignisse und Quelle der Eskalationsstufe. */
    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; liest beim Aufbau nichts aus ihm.
     *
     * @param run laufender Tauchgang
     */
    RoomAnnouncer(GameRun run) {
        this.run = run;
    }

    /**
     * Meldet an der Tür in dieser Reihenfolge: {@code DOOR} immer, {@code CONDITION} bei einem
     * Raumzustand, {@code THREAT} bei einer Bedrohung (noch ohne Banner), {@code ESCALATION}, wenn
     * der Raum die erste Eskalationsstufe trägt und ein Kampfraum ist.
     *
     * @param next Plan des betretenen Raums
     */
    void announce(RoomPlan next) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.DOOR,
                        DOOR_X,
                        WorldGeometry.FLOOR,
                        next.depth(),
                        next.title()));
        if (next.condition() != RoomCondition.NONE)
            run.emit(
                    new GameEvent(
                            GameEvent.Type.CONDITION,
                            DOOR_X,
                            WorldGeometry.FLOOR,
                            GameEvent.NO_AMOUNT,
                            next.condition().name()));
        if (next.threat() != Threat.NONE)
            run.emit(
                    new GameEvent(
                            GameEvent.Type.THREAT,
                            DOOR_X,
                            WorldGeometry.FLOOR,
                            THREAT_ENTRY_EVENT_AMOUNT,
                            next.threat().name()));
        if (run.view().escalation() == FIRST_ESCALATION && next.hostile())
            run.emit(
                    new GameEvent(
                            GameEvent.Type.ESCALATION,
                            DOOR_X,
                            WorldGeometry.FLOOR,
                            FIRST_ESCALATION,
                            "Der Abgrund erwacht"));
    }

    /**
     * Meldet {@code ROOM_CLEAR} mit dem Titel des Raums am Ort der Figur, wenn der gesicherte Raum
     * ein Kampfraum ist. Letzte Anweisung von {@link GameRun#clearRoom}.
     *
     * @param room Plan des gesicherten Raums
     */
    void announceCleared(RoomPlan room) {
        if (room.hostile())
            run.emit(
                    new GameEvent(
                            GameEvent.Type.ROOM_CLEAR,
                            run.player.x,
                            run.player.y,
                            GameEvent.NO_AMOUNT,
                            room.title()));
    }
}
