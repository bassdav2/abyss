package ch.zhaw.abyss.domain;

/**
 * Führt den Raumzustand Hüllenbruch: zählt die Zeit bis zum Abdichten, lässt bis dahin Wellen
 * nachströmen und kennt den Wasserstand.
 *
 * <p>Muster: Information Expert (Laufzeit des Hüllenbruchs und Zeitpunkt der letzten Welle),
 * Mitspieler {@link WaveSequence}.
 */
final class HullBreach {
    /** Dauer eines Hüllenbruchs in Sekunden. */
    static final double DURATION_SECONDS = 40;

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

    /** Tauchgang, dessen Raum, Phase, Figur und Gegnerliste der Hüllenbruch liest und ändert. */
    private final GameRun run;

    /**
     * Sekunden seit Beginn des Hüllenbruchs und Zeitpunkt der letzten nachgeströmten Welle auf
     * derselben Uhr; beide zählen nur im Raumzustand Hüllenbruch.
     */
    private double elapsedSeconds, lastWaveAtSeconds;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    HullBreach(GameRun run) {
        this.run = run;
    }

    /** Stellt die Uhr des Hüllenbruchs für den neu betretenen Raum auf 0. */
    void enterRoom() {
        elapsedSeconds = 0;
        lastWaveAtSeconds = 0;
    }

    /**
     * Zählt die Zeit des Hüllenbruchs und lässt Wellen nachströmen, bis das Leck nach {@value
     * #DURATION_SECONDS} Sekunden dicht ist.
     *
     * <p>Eine Welle strömt nach, wenn eine Taktgrenze von {@value #WAVE_INTERVAL_SECONDS} Sekunden
     * überschritten ist oder der Raum seit mehr als {@value #EMPTY_ROOM_WAVE_DELAY_SECONDS}
     * Sekunden nach der letzten Welle leer steht, und nur solange weniger als {@value
     * #PENDING_SWARM_LIMIT} Schwarmgegner ausstehen. Der Aufrufer ({@link WaveSequence#update})
     * stellt sicher, dass der Tauchgang läuft und die Figur lebt.
     *
     * @param seconds Schrittweite in Sekunden
     */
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
                && run.view().hordeRemaining() < PENDING_SWARM_LIMIT) sendNextWave();
    }

    /**
     * Dichtet das Leck ab: Jeder lebende Gegner flieht und meldet {@link GameEvent.Type#MACHINE}
     * mit dem Text «FLEE», danach folgt einmal «SEALED», dann wird der Raum gesichert.
     */
    private void seal() {
        for (var enemy : run.enemies)
            if (enemy.alive()) {
                enemy.escaped = true;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.MACHINE,
                                enemy.x,
                                enemy.y,
                                GameEvent.NO_AMOUNT,
                                "FLEE"));
            }
        run.emit(
                new GameEvent(
                        GameEvent.Type.MACHINE,
                        run.player.x,
                        WorldGeometry.FLOOR,
                        GameEvent.NO_AMOUNT,
                        "SEALED"));
        run.clearRoom();
    }

    /**
     * Schaltet die Wellenfolge im Kreis weiter, merkt den Zeitpunkt, meldet {@link
     * GameEvent.Type#REINFORCEMENTS} mit der Wellennummer ab 1 und lässt die Welle erscheinen.
     */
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
     * Liefert die Zeit bis zum Abdichten.
     *
     * @return verbleibende Sekunden eines laufenden Hüllenbruchs, sonst 0
     */
    double remaining() {
        return run.view().room().condition() == RoomCondition.BREACH
                        && run.view().phase() == GameRun.Phase.RUNNING
                ? Math.max(0, DURATION_SECONDS - elapsedSeconds)
                : 0;
    }

    /**
     * Liefert den Wasserstand: Er steigt über die Dauer des Hüllenbruchs und fällt ausserhalb der
     * laufenden Phase mit der Zeit seit dem Sichern des Raums in {@value #DRAIN_SECONDS} Sekunden
     * auf 0.
     *
     * @return Wasserstand eines Hüllenbruchs 0 bis 1, in anderen Räumen 0
     */
    double level() {
        if (run.view().room().condition() != RoomCondition.BREACH) return 0;
        return run.view().phase() == GameRun.Phase.RUNNING
                ? Math.min(1, elapsedSeconds / DURATION_SECONDS)
                : Math.max(0, 1 - run.clearTime / DRAIN_SECONDS);
    }
}
