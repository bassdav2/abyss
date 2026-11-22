package ch.zhaw.abyss.domain;

/**
 * Schottfall des Schottmeisters: Sieben Schotts krachen nacheinander von der Seite der Figur aus
 * durch die Arena. Eine Lücke bleibt; wer mit der Welle läuft oder durch die Lücke ausweicht,
 * bleibt heil.
 *
 * <p>Die Einschläge entstehen schon bei der Wahl des Musters, nicht erst im Angriff: Ihr Vorlauf
 * läuft während des Ausholens ab.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenBulkheadFall implements BossAttack {
    /** Spalten der Arena, in die je ein Schott fallen kann ({@value}). */
    private static final int COLUMN_COUNT = 7;

    /** Summe der Abstände der Spalten zu beiden Wänden in Welteinheiten ({@value}). */
    private static final int WALL_MARGIN_BOTH_SIDES = 180;

    /** Abstand der ersten Spalte zur linken Wand in Welteinheiten ({@value}). */
    private static final int WALL_MARGIN = 90;

    /** Randspalten, die nie die Lücke sind: die erste und die letzte ({@value}). */
    private static final int EDGE_COLUMN_COUNT = 2;

    /** Lage der Schottmitte in ihrer Spalte als Anteil der Spaltenbreite ({@value}). */
    private static final double COLUMN_CENTER_SHARE = .5;

    /** Breite eines Schotts als Anteil der Spaltenbreite ({@value}). */
    private static final double BULKHEAD_WIDTH_SHARE = .92;

    /** Vorlauf des ersten Schotts in Sekunden ab der Wahl des Musters ({@value}). */
    private static final double FIRST_DELAY_SECONDS = 1.0;

    /** Zusätzlicher Vorlauf je weiterem Platz in der Welle in Sekunden ({@value}). */
    private static final double STAGGER_SECONDS = .26;

    /** Lebenszeit des ersten Einschlags in Sekunden, den Vorlauf mitgezählt ({@value}). */
    private static final double FIRST_LIFETIME_SECONDS = 1.4;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = 1.0;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Radius im Ereignis zu Angriffsbeginn in Welteinheiten ({@value}). */
    private static final int IMPACT_EVENT_RADIUS = 200;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.8;

    /**
     * Setzt die Einschläge der Welle. Die Welle beginnt auf der Raumhälfte, in der die Figur steht,
     * und läuft zur anderen Wand; jeder Platz der Welle fällt um den Versatz später. Zieht genau
     * einen Zufallswert für den Platz der Lücke; die Randplätze der Welle sind nie die Lücke.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        int columns = COLUMN_COUNT;
        double span = (width - WALL_MARGIN_BOTH_SIDES) / columns;
        boolean fromLeft = run.player.x < width / 2;
        int gap = 1 + run.rng.nextInt(columns - EDGE_COLUMN_COUNT);
        for (int i = 0; i < columns; i++) {
            if (i == gap) continue;
            int slot = fromLeft ? i : columns - 1 - i;
            double x = WALL_MARGIN + span * (slot + COLUMN_CENTER_SHARE);
            run.hazards.add(
                    new Hazard(
                            x,
                            span * BULKHEAD_WIDTH_SHARE,
                            Hazard.Kind.BARRAGE,
                            -(FIRST_DELAY_SECONDS + i * STAGGER_SECONDS),
                            FIRST_LIFETIME_SECONDS + i * STAGGER_SECONDS));
        }
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Meldet den Einschlag am Standort des Schottmeisters; die Schotts fallen von selbst. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, IMPACT_EVENT_RADIUS, ""));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
