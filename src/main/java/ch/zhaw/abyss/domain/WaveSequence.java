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

    /** Tauchgang, dessen Phase, Raum, Figur und Gegnerliste den Ablauf bestimmen. */
    private final GameRun run;

    /** Nummer der laufenden Welle im Raumplan ab 0. */
    private int wave;

    /**
     * Sekunden bis zur angesagten nächsten Welle; {@value #NOT_ANNOUNCED}, solange keine angesagt
     * ist.
     */
    private double waveDelay = NOT_ANNOUNCED;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    WaveSequence(GameRun run) {
        this.run = run;
    }

    /** Stellt für den neu betretenen Raum auf die erste Welle ohne Ansage zurück. */
    void enterRoom() {
        wave = 0;
        waveDelay = NOT_ANNOUNCED;
    }

    /**
     * Führt die Wellenfolge eines laufenden Raums einen Schritt weiter.
     *
     * <p>Läuft der Tauchgang nicht oder ist die Figur besiegt, geschieht nichts. Im Hüllenbruch
     * übernimmt {@link HullBreach}. Sonst wartet die Folge, bis kein Schwarm mehr aussteht und kein
     * Gegner mehr lebt. Dann sagt sie die nächste Welle mit {@link GameEvent.Type#REINFORCEMENTS}
     * an, zählt in den folgenden Schritten die Wartezeit herunter und lässt die Welle erscheinen;
     * nach der letzten Welle sichert sie den Raum.
     *
     * @param seconds Schrittweite in Sekunden
     */
    void update(double seconds) {
        if (run.view().phase() != GameRun.Phase.RUNNING || !run.player.alive()) return;
        if (run.view().room().condition() == RoomCondition.BREACH) {
            run.hullBreach.update(seconds);
            return;
        }
        if (run.view().hordeRemaining() > 0 || run.enemies.stream().anyMatch(Enemy::alive)) return;
        if (wave + 1 < run.view().room().waveCount()) {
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

    /**
     * Lässt die laufende Welle erscheinen und reiht danach ihre Schwärme ein, falls der Raumplan
     * für diese Welle welche nennt. Verbraucht Kennungen im {@link EnemySpawner}.
     */
    void spawnCurrentWave() {
        run.spawner.spawnWave(wave);
        if (wave < run.view().room().hordes().size())
            run.hordes.queue(run.view().room().hordes().get(wave));
    }

    /**
     * Schaltet zur nächsten Welle des Raumplans und beginnt nach der letzten wieder bei der ersten;
     * so lässt der Hüllenbruch die Wellen im Kreis nachströmen.
     */
    void advanceWrapping() {
        wave = (wave + 1) % run.view().room().waveCount();
    }

    /**
     * Liefert die Nummer der laufenden Welle.
     *
     * @return aktuelle Welle ab 0
     */
    int wave() {
        return wave;
    }

    /**
     * Liefert die Wartezeit bis zur angesagten Welle.
     *
     * @return verbleibende Sekunden bis zur nächsten Welle oder {@value #NOT_ANNOUNCED}, solange
     *     keine angesagt ist
     */
    double waveDelay() {
        return waveDelay;
    }
}
