package ch.zhaw.abyss.domain;

/**
 * Lichtlanzen der Prismenkaiserin: zehn Reihen waagrechter Lanzen von einer Seite, drei benachbarte
 * Reihen bleiben frei. Jede weitere Welle kommt von der anderen Seite mit verschobener Lücke. In
 * der ersten Phase liegt die Lücke abwechselnd am Boden und eine Reihe darüber; ab der mittleren
 * Phase kommt eine Welle dazu, und die Lücke wandert zufällig.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressLanceRows implements BossAttack {
    /** Anzahl der Wellen ab der mittleren Phase ({@value}). */
    private static final int LATER_WAVE_COUNT = 3;

    /** Anzahl der Wellen in der ersten Phase ({@value}). */
    private static final int OPENING_WAVE_COUNT = 2;

    /** Unterste freie Reihe, wenn die Lücke am Boden liegt ({@value}). */
    private static final int FLOOR_GAP_ROW = 0;

    /** Unterste freie Reihe, wenn die Lücke eine Reihe über dem Boden beginnt ({@value}). */
    private static final int RAISED_GAP_ROW = 1;

    /**
     * Anzahl der Lagen, aus denen die Lücke der ersten Welle ab der mittleren Phase gezogen wird.
     */
    private static final int FIRST_GAP_CHOICE_COUNT = 3;

    /** Anzahl der Lanzenreihen übereinander ({@value}). */
    private static final int ROW_COUNT = 10;

    /** Anzahl der Lanzenreihen als Teiler für den Farbton ({@value}). */
    private static final double ROW_COUNT_D = ROW_COUNT;

    /** Anzahl benachbarter Reihen, die als Lücke frei bleiben ({@value}). */
    private static final int GAP_ROW_COUNT = 3;

    /** Höhe der untersten Reihe über dem Boden in Welteinheiten ({@value}). */
    private static final int LOWEST_ROW_HEIGHT = 25;

    /** Abstand zweier Reihen in Welteinheiten ({@value}). */
    private static final int ROW_SPACING = 55;

    /** Abstand des Startpunkts einer Lanze ausserhalb des Raumrands in Welteinheiten ({@value}). */
    private static final int START_OUTSIDE_ROOM = 30;

    /** Flugrichtung einer Lanze von links nach rechts in Radiant ({@value}). */
    private static final int RIGHTWARD_RADIANS = 0;

    /** Flugrichtung einer Lanze von rechts nach links in Radiant ({@value}). */
    private static final double LEFTWARD_RADIANS = Math.PI;

    /** Tempo der Lanzen in Welteinheiten je Sekunde ({@value}). */
    private static final int LANCE_SPEED = 1700;

    /** Schaden einer Lanze vor Schadensfaktor und Raserei ({@value}). */
    private static final int LANCE_DAMAGE = 13;

    /** Vorwarnzeit der ersten Welle in Sekunden ({@value}). */
    private static final double FIRST_WAVE_WARNING_SECONDS = 1.0;

    /** Zusätzliche Vorwarnzeit je weiterer Welle in Sekunden ({@value}). */
    private static final double WAVE_DELAY_SECONDS = .95;

    /** Anzahl der Schrittweiten, aus denen die Verschiebung der Lücke gezogen wird ({@value}). */
    private static final int GAP_SHIFT_CHOICE_COUNT = 2;

    /** Anzahl der Lagen der Lücke ab der mittleren Phase; danach beginnt sie wieder am Boden. */
    private static final int GAP_POSITION_COUNT = 4;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .5;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /**
     * Setzt schon bei der Wahl alle Wellen als Lanzen mit eigener Warnlinie; das Muster zeigt
     * deshalb keine weitere Vorwarnung. Die erste Welle kommt von der Seite, die der Figur
     * gegenüberliegt, jede weitere von der anderen Seite und später. Zufallszüge fallen nur ab der
     * mittleren Phase: einer für die Lage der ersten Lücke und nach jeder Welle, auch nach der
     * letzten, einer für die Verschiebung der Lücke.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        int waves = enemy.phase >= BossBrain.MIDDLE_PHASE ? LATER_WAVE_COUNT : OPENING_WAVE_COUNT;
        int gap =
                enemy.phase == BossBrain.OPENING_PHASE
                        ? FLOOR_GAP_ROW
                        : run.rng.nextInt(FIRST_GAP_CHOICE_COUNT);
        boolean fromLeft = run.player.x > width / 2;
        for (int wave = 0; wave < waves; wave++) {
            for (int row = 0; row < ROW_COUNT; row++) {
                if (row >= gap && row < gap + GAP_ROW_COUNT) continue;
                double y = WorldGeometry.FLOOR - LOWEST_ROW_HEIGHT - row * ROW_SPACING;
                run.lanceLauncher.queue(
                        new Lance(
                                fromLeft ? -START_OUTSIDE_ROOM : width + START_OUTSIDE_ROOM,
                                y,
                                fromLeft ? RIGHTWARD_RADIANS : LEFTWARD_RADIANS,
                                LANCE_SPEED,
                                LANCE_DAMAGE * EmpressBrain.power(enemy, run),
                                FIRST_WAVE_WARNING_SECONDS + wave * WAVE_DELAY_SECONDS,
                                Lance.Style.PRISM,
                                row / ROW_COUNT_D));
            }
            fromLeft = !fromLeft;
            // Bitgenau (V1): Der Zug für die Verschiebung fällt auch nach der letzten Welle.
            gap =
                    enemy.phase == BossBrain.OPENING_PHASE
                            ? (gap == FLOOR_GAP_ROW ? RAISED_GAP_ROW : FLOOR_GAP_ROW)
                            : (gap + 1 + run.rng.nextInt(GAP_SHIFT_CHOICE_COUNT))
                                    % GAP_POSITION_COUNT;
        }
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden; die Lanzen fliegen unabhängig davon nach ihrer Vorwarnzeit. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Schwebt im Ruheverhalten der Kaiserin. */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        brain.idle(enemy, run, seconds);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
