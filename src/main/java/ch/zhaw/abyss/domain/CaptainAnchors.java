package ch.zhaw.abyss.domain;

/**
 * Ankerkette des Lotsen: Stahllanzen fallen als Welle von der Decke, Säule um Säule. Zwischen zwei
 * Säulen bleibt eine Lücke, und das Ausweichen trägt hindurch. In der letzten Phase kommen zwei
 * Wellen von beiden Seiten. Dieselbe Welle begleitet jeden Phasenwechsel des Lotsen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainAnchors implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /**
     * Angriffsdauer in Sekunden, die beim Angriffsbeginn durch die Dauer der Wellen ersetzt wird
     * ({@value}).
     */
    private static final double STRIKE_SECONDS = .2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 2.2;

    /**
     * Welteinheiten der Raumbreite, die beim Zählen der Säulen frei bleiben: die Randabstände
     * beider Wände zusammen ({@value}).
     */
    private static final int COLUMN_SPAN_MARGIN = 180;

    /** Abstand zwischen zwei Säulen in Welteinheiten ({@value}). */
    private static final int COLUMN_SPACING = 120;

    /** Abstand der ersten Säule der ersten Welle zu ihrer Wand in Welteinheiten ({@value}). */
    private static final int FIRST_WAVE_WALL_MARGIN = 90;

    /**
     * Senkrechte Lage in Welteinheiten ab dem oberen Raumrand, in der die Lanzen starten
     * ({@value}).
     */
    private static final int LANCE_START_Y = 70;

    /** Tempo der Lanzen in Welteinheiten je Sekunde ({@value}). */
    private static final int LANCE_SPEED = 1400;

    /** Schaden einer Lanze vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int LANCE_DAMAGE = 13;

    /** Vorwarnzeit der ersten Säule der ersten Welle in Sekunden ({@value}). */
    private static final double FIRST_WAVE_WARNING_SECONDS = 1.0;

    /** Sekunden, um die jede weitere Säule später fällt ({@value}). */
    private static final double COLUMN_DELAY_SECONDS = .07;

    /** Abstand der ersten Säule der zweiten Welle zu ihrer Wand in Welteinheiten ({@value}). */
    private static final int SECOND_WAVE_WALL_MARGIN = 150;

    /** Vorwarnzeit der ersten Säule der zweiten Welle in Sekunden ({@value}). */
    private static final double SECOND_WAVE_WARNING_SECONDS = 1.6;

    /** Angriffsdauer in Sekunden ohne den Anteil je Säule ({@value}). */
    private static final double STRIKE_BASE_SECONDS = 1.2;

    /** Sekunden, um die die zweite Welle der letzten Phase den Angriff verlängert ({@value}). */
    private static final double SECOND_WAVE_EXTRA_SECONDS = .6;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden; {@link #begin} ersetzt sie durch die Dauer der Wellen. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Lässt die Ankerkette fallen ({@link #drop}) und setzt die Angriffsdauer auf die Dauer der
     * Wellen.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        drop(enemy, run, false);
        enemy.stateTime = anchorTime(enemy, run);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Setzt die Lanzen der Ankerkette: eine Säule je Säulenabstand über die Raumbreite, beginnend
     * an der Wand, die dem Lotsen näher ist, jede Säule etwas später als die vorige. In der letzten
     * Phase folgt etwas später eine zweite Welle von der anderen Wand mit eigenem Randabstand; beim
     * Phasenwechsel bleibt sie aus.
     *
     * @param enemy Lotse; seine Lage bestimmt die Startwand, seine Phase die zweite Welle
     * @param run laufender Tauchgang
     * @param transition {@code true} beim Phasenwechsel: nur die erste Welle
     */
    static void drop(Enemy enemy, GameRun run, boolean transition) {
        double width = run.view().layout().width();
        boolean fromLeft = enemy.x < width / 2;
        int columns = (int) ((width - COLUMN_SPAN_MARGIN) / COLUMN_SPACING) + 1;
        for (int k = 0; k < columns; k++) {
            double x =
                    fromLeft
                            ? FIRST_WAVE_WALL_MARGIN + k * COLUMN_SPACING
                            : width - FIRST_WAVE_WALL_MARGIN - k * COLUMN_SPACING;
            run.lanceLauncher.queue(
                    CaptainBrain.steelLance(
                            run,
                            x,
                            LANCE_START_Y,
                            Math.PI / 2,
                            LANCE_SPEED,
                            LANCE_DAMAGE,
                            FIRST_WAVE_WARNING_SECONDS + k * COLUMN_DELAY_SECONDS));
        }
        if (enemy.phase >= BossBrain.FINAL_PHASE && !transition)
            for (int k = 0; k < columns; k++) {
                double x =
                        fromLeft
                                ? width - SECOND_WAVE_WALL_MARGIN - k * COLUMN_SPACING
                                : SECOND_WAVE_WALL_MARGIN + k * COLUMN_SPACING;
                run.lanceLauncher.queue(
                        CaptainBrain.steelLance(
                                run,
                                x,
                                LANCE_START_Y,
                                Math.PI / 2,
                                LANCE_SPEED,
                                LANCE_DAMAGE,
                                SECOND_WAVE_WARNING_SECONDS + k * COLUMN_DELAY_SECONDS));
            }
    }

    /**
     * Dauer der Wellen in Sekunden: ein Grundwert, je Säule die Verzögerung und in der letzten
     * Phase der Zuschlag für die zweite Welle.
     */
    private static double anchorTime(Enemy enemy, GameRun run) {
        int columns =
                (int) ((run.view().layout().width() - COLUMN_SPAN_MARGIN) / COLUMN_SPACING) + 1;
        return STRIKE_BASE_SECONDS
                + columns * COLUMN_DELAY_SECONDS
                + (enemy.phase >= BossBrain.FINAL_PHASE ? SECOND_WAVE_EXTRA_SECONDS : 0);
    }
}
