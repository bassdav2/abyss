package ch.zhaw.abyss.domain;

/**
 * Führt den Raumzustand Hüllenbruch: zählt die Zeit bis zum Abdichten, lässt bis dahin Wellen
 * nachströmen und kennt den Wasserstand.
 *
 * <p>Muster: Information Expert (aus {@link GameRun} gelöst), Mitspieler {@link WaveSequence}.
 */
final class HullBreach {
    /** Dauer eines Hüllenbruchs in Sekunden. */
    static final double DURATION_SECONDS = 40;

    /** Betrag der Ereignisse, die keinen Zahlenwert tragen. */
    private static final int NO_EVENT_AMOUNT = 0;

    /** Abstand in Sekunden, in dem während des Hüllenbruchs eine weitere Welle eindringt. */
    private static final int WAVE_INTERVAL_SECONDS = 9;

    /**
     * Sekunden seit dem letzten Nachschub, nach denen in einen leeren Raum sofort die nächste Welle
     * eindringt.
     */
    private static final int EMPTY_ROOM_WAVE_DELAY_SECONDS = 3;

    /** Ausstehende Schwarmgegner, ab denen keine weitere Welle eindringt. */
    private static final int PENDING_SWARM_LIMIT = 30;

    /** Dauer in Sekunden, in der das Wasser nach dem Abdichten abgepumpt wird. */
    private static final int DRAIN_SECONDS = 3;

    private final GameRun run;
    private double elapsedSeconds, lastWaveAtSeconds;

    HullBreach(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        elapsedSeconds = 0;
        lastWaveAtSeconds = 0;
    }

    /** Hüllenbruch: Gegner strömen im Takt nach, bis das Leck nach 40 Sekunden dicht ist. */
    void update(double seconds) {
        double before = elapsedSeconds;
        elapsedSeconds += seconds;
        if (elapsedSeconds >= DURATION_SECONDS) {
            seal();
            return;
        }
        long alive = run.enemies.stream().filter(Enemy::alive).count();
        boolean intervalPassed =
                Math.floor(before / WAVE_INTERVAL_SECONDS)
                        != Math.floor(elapsedSeconds / WAVE_INTERVAL_SECONDS);
        if ((intervalPassed
                        || alive == 0
                                && elapsedSeconds - lastWaveAtSeconds
                                        > EMPTY_ROOM_WAVE_DELAY_SECONDS)
                && run.hordeRemaining() < PENDING_SWARM_LIMIT) sendNextWave();
    }

    private void seal() {
        for (var enemy : run.enemies)
            if (enemy.alive()) {
                enemy.escaped = true;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.MACHINE, enemy.x, enemy.y, NO_EVENT_AMOUNT, "FLEE"));
            }
        run.emit(
                new GameEvent(
                        GameEvent.Type.MACHINE,
                        run.player.x,
                        WorldGeometry.FLOOR,
                        NO_EVENT_AMOUNT,
                        "SEALED"));
        run.clearRoom();
    }

    private void sendNextWave() {
        run.waves.advanceWrapping();
        lastWaveAtSeconds = elapsedSeconds;
        run.emit(
                new GameEvent(
                        GameEvent.Type.REINFORCEMENTS,
                        run.player.x,
                        WorldGeometry.FLOOR,
                        run.waves.wave() + 1,
                        "Durch das Leck dringen Gegner ein"));
        run.waves.spawnCurrentWave();
    }

    /**
     * @return verbleibende Sekunden eines Hüllenbruchs, sonst 0
     */
    double remaining() {
        return run.room().condition() == RoomCondition.BREACH
                        && run.phase() == GameRun.Phase.RUNNING
                ? Math.max(0, DURATION_SECONDS - elapsedSeconds)
                : 0;
    }

    /**
     * @return Wasserstand eines Hüllenbruchs 0 bis 1; nach dem Abdichten wird abgepumpt
     */
    double level() {
        if (run.room().condition() != RoomCondition.BREACH) return 0;
        return run.phase() == GameRun.Phase.RUNNING
                ? Math.min(1, elapsedSeconds / DURATION_SECONDS)
                : Math.max(0, 1 - run.clearTime / DRAIN_SECONDS);
    }
}
