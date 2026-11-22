package ch.zhaw.abyss.domain;

/**
 * Sperrfeuer des Lotsen: Einschläge von oben, die schon beim Ansagen gesetzt werden. In den ersten
 * beiden Phasen fünf Einschläge um die Figur, in der letzten Phase zwei versetzte Reihen im
 * Schachbrettmuster über die ganze Raumbreite.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBarrage implements BossAttack {
    /** Einschläge beidseits der Figur vor der letzten Phase, dazu einer auf ihr ({@value}). */
    private static final int AIMED_IMPACTS_PER_SIDE = 2;

    /** Abstand zwischen zwei gezielten Einschlägen in Welteinheiten ({@value}). */
    private static final int AIMED_SPACING = 190;

    /** Mindestabstand der gezielten Einschläge zu den Wänden in Welteinheiten ({@value}). */
    private static final int AIMED_WALL_MARGIN = 90;

    /** Breite eines gezielten Einschlags in Welteinheiten ({@value}). */
    private static final int AIMED_IMPACT_WIDTH = 110;

    /** Vorwarnzeit in Sekunden, bevor der früheste Einschlag fällt ({@value}). */
    private static final double WARNING_SECONDS = 1.05;

    /** Verzögerung je Platz Abstand von der Figur in Sekunden ({@value}). */
    private static final double AIMED_DELAY_SECONDS = .08;

    /**
     * Lebenszeit eines Einschlags in Sekunden ab dem Setzen; die zweite Reihe lebt eine Sekunde
     * länger ({@value}).
     */
    private static final double IMPACT_LIFETIME_SECONDS = 1.6;

    /** Mögliche Lagen des Schachbretts in der letzten Phase, Grenze des Zufallszugs ({@value}). */
    private static final int GRID_SHIFT_CHOICE_COUNT = 2;

    /**
     * Versatz von Reihe zu Reihe und zwischen den zwei möglichen Lagen in Welteinheiten ({@value}).
     */
    private static final int GRID_ROW_SHIFT = 160;

    /** Reihen des Schachbretts in der letzten Phase ({@value}). */
    private static final int GRID_ROW_COUNT = 2;

    /**
     * Lage des ersten Einschlags der ersten Reihe in Welteinheiten ab der linken Wand ({@value}).
     */
    private static final int GRID_START_X = 100;

    /**
     * Abstand zur rechten Wand in Welteinheiten, ab dem keine Einschläge mehr fallen ({@value}).
     */
    private static final int GRID_END_MARGIN = 60;

    /** Abstand zwischen zwei Einschlägen einer Reihe in Welteinheiten ({@value}). */
    private static final int GRID_SPACING = 320;

    /** Breite eines Einschlags im Schachbrett in Welteinheiten ({@value}). */
    private static final int GRID_IMPACT_WIDTH = 140;

    /** Verzögerung der zweiten Reihe gegenüber der ersten in Sekunden ({@value}). */
    private static final double GRID_ROW_DELAY_SECONDS = .85;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = 1.0;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /**
     * Setzt die Einschläge schon beim Ansagen. Vor der letzten Phase fallen fünf Einschläge um die
     * Figur, von der Mitte nach aussen verzögert. In der letzten Phase fallen zwei versetzte Reihen
     * im Schachbrettmuster über die Raumbreite: Wer nach der ersten Reihe in deren Einschlagstellen
     * wechselt, steht sicher. Zieht nur in der letzten Phase einen Zufallswert, die Lage des
     * Schachbretts.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        if (enemy.phase < BossBrain.FINAL_PHASE) {
            for (int k = -AIMED_IMPACTS_PER_SIDE; k <= AIMED_IMPACTS_PER_SIDE; k++) {
                double x =
                        WorldGeometry.clamp(
                                run.player.x + k * AIMED_SPACING,
                                AIMED_WALL_MARGIN,
                                width - AIMED_WALL_MARGIN);
                run.hazards.add(
                        new Hazard(
                                x,
                                AIMED_IMPACT_WIDTH,
                                Hazard.Kind.BARRAGE,
                                -WARNING_SECONDS - Math.abs(k) * AIMED_DELAY_SECONDS,
                                IMPACT_LIFETIME_SECONDS));
            }
            return;
        }
        // Bitgenau (V1): Der Zug fällt nur in der letzten Phase.
        double offset = run.rng.nextInt(GRID_SHIFT_CHOICE_COUNT) * GRID_ROW_SHIFT;
        for (int round = 0; round < GRID_ROW_COUNT; round++)
            for (double x = GRID_START_X + offset + round * GRID_ROW_SHIFT;
                    x < width - GRID_END_MARGIN;
                    x += GRID_SPACING)
                run.hazards.add(
                        new Hazard(
                                x,
                                GRID_IMPACT_WIDTH,
                                Hazard.Kind.BARRAGE,
                                -WARNING_SECONDS - round * GRID_ROW_DELAY_SECONDS,
                                IMPACT_LIFETIME_SECONDS + round));
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /**
     * Angriffsdauer in Sekunden; der Angriff selbst tut nichts mehr, die Einschläge fallen von
     * allein.
     */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
