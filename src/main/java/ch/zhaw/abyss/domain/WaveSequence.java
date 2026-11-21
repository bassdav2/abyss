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
    /** Wert der Wartezeit, solange keine nächste Welle angesagt ist. */
    private static final int NOT_ANNOUNCED = -1;

    /** Wartezeit in Sekunden von der Ansage der Verstärkung bis zu ihrem Erscheinen. */
    private static final double REINFORCEMENT_DELAY_SECONDS = 1.8;

    /**
     * Abstand von der laufenden Wellennummer (ab 0) zur Nummer der angesagten Welle (ab 1), wie sie
     * das Ereignis {@link GameEvent.Type#REINFORCEMENTS} als Betrag trägt.
     */
    private static final int ANNOUNCED_WAVE_NUMBER_OFFSET = 2;

    private final GameRun run;
    private int wave;
    private double waveDelay = NOT_ANNOUNCED;

    WaveSequence(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        wave = 0;
        waveDelay = NOT_ANNOUNCED;
    }

    void update(double seconds) {
        if (run.phase() != GameRun.Phase.RUNNING || !run.player.alive()) return;
        if (run.room().condition() == RoomCondition.BREACH) {
            run.hullBreach.update(seconds);
            return;
        }
        if (run.hordeRemaining() > 0 || run.enemies.stream().anyMatch(Enemy::alive)) return;
        if (wave + 1 < run.room().waveCount()) {
            if (waveDelay < 0) {
                waveDelay = REINFORCEMENT_DELAY_SECONDS;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.REINFORCEMENTS,
                                run.player.x,
                                WorldGeometry.FLOOR,
                                wave + ANNOUNCED_WAVE_NUMBER_OFFSET,
                                "Weitere Patrouille nähert sich"));
            } else {
                waveDelay -= seconds;
                if (waveDelay <= 0) {
                    wave++;
                    spawnCurrentWave();
                    waveDelay = NOT_ANNOUNCED;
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
