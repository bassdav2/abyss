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

    private final GameRun run;
    private double breach, lastBreachSpawn;

    HullBreach(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        breach = 0;
        lastBreachSpawn = 0;
    }

    /** Hüllenbruch: Gegner strömen im Takt nach, bis das Leck nach 40 Sekunden dicht ist. */
    void update(double dt) {
        double before = breach;
        breach += dt;
        if (breach >= DURATION_SECONDS) {
            for (var e : run.enemies)
                if (e.alive()) {
                    e.escaped = true;
                    run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.y, 0, "FLEE"));
                }
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            0,
                            "SEALED"));
            run.clearRoom();
            return;
        }
        long alive = run.enemies.stream().filter(Enemy::alive).count();
        boolean tick = Math.floor(before / 9) != Math.floor(breach / 9);
        if ((tick || alive == 0 && breach - lastBreachSpawn > 3) && run.hordeRemaining() < 30) {
            run.waves.advanceWrapping();
            lastBreachSpawn = breach;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.REINFORCEMENTS,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            run.waves.wave() + 1,
                            "Durch das Leck dringen Gegner ein"));
            run.waves.spawnCurrentWave();
        }
    }

    /**
     * @return verbleibende Sekunden eines Hüllenbruchs, sonst 0
     */
    double remaining() {
        return run.room().condition() == RoomCondition.BREACH
                        && run.phase() == GameRun.Phase.RUNNING
                ? Math.max(0, DURATION_SECONDS - breach)
                : 0;
    }

    /**
     * @return Wasserstand eines Hüllenbruchs 0 bis 1; nach dem Abdichten wird abgepumpt
     */
    double level() {
        if (run.room().condition() != RoomCondition.BREACH) return 0;
        return run.phase() == GameRun.Phase.RUNNING
                ? Math.min(1, breach / DURATION_SECONDS)
                : Math.max(0, 1 - run.clearTime / 3);
    }
}
