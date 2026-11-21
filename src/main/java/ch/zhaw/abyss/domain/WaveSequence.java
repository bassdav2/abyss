package ch.zhaw.abyss.domain;

/**
 * Startet die Wellen des Raumplans der Reihe nach, sagt Verstärkung an und sichert den Raum nach
 * der letzten Welle.
 *
 * <p>Ist mit dem gemeinsamen Wächter (Tauchgang läuft, Figur lebt) auch der Einstieg für den
 * Hüllenbruch, der die Wellenfolge ersetzt.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link EnemySpawner} und
 * {@link HordeSpawner}.
 */
final class WaveSequence {
    private final GameRun run;
    private int wave;
    private double waveDelay = -1;

    WaveSequence(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        wave = 0;
        waveDelay = -1;
    }

    void update(double dt) {
        if (run.phase() != GameRun.Phase.RUNNING || !run.player.alive()) return;
        if (run.room().condition() == RoomCondition.BREACH) {
            run.hullBreach.update(dt);
            return;
        }
        if (run.hordeRemaining() > 0 || run.enemies.stream().anyMatch(Enemy::alive)) return;
        if (wave + 1 < run.room().waveCount()) {
            if (waveDelay < 0) {
                waveDelay = 1.8;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.REINFORCEMENTS,
                                run.player.x,
                                WorldGeometry.FLOOR,
                                wave + 2,
                                "Weitere Patrouille nähert sich"));
            } else {
                waveDelay -= dt;
                if (waveDelay <= 0) {
                    wave++;
                    spawnCurrentWave();
                    waveDelay = -1;
                }
            }
        } else run.clearRoom();
    }

    void spawnCurrentWave() {
        run.spawner.spawnWave(wave);
        if (wave < run.room().hordes().size()) run.hordes.queue(run.room().hordes().get(wave));
    }

    void advanceWrapping() {
        wave = (wave + 1) % run.room().waveCount();
    }

    /**
     * @return aktuelle Welle ab 0
     */
    int wave() {
        return wave;
    }

    /**
     * @return verbleibende Zeit bis zur nächsten Welle oder -1
     */
    double waveDelay() {
        return waveDelay;
    }
}
