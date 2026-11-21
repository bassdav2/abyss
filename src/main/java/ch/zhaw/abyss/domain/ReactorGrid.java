package ch.zhaw.abyss.domain;

/**
 * Gitterstrahl des Reaktorkerns: zwei Reihen senkrechter Strahlen schiessen nacheinander von der
 * Decke. Die zweite Reihe trifft genau die Lücken der ersten.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorGrid implements BossAttack {
    /** Anzahl möglicher Startlagen des Gitters, aus denen je Angriff eine gezogen wird. */
    private static final int START_POSITION_COUNT = 2;

    /** Abstand zwischen zwei Startlagen des Gitters in Welteinheiten ({@value}). */
    private static final int START_SHIFT = 150;

    /** Reihen je Gitterstrahl ({@value}). */
    private static final int ROW_COUNT = 2;

    /** Lage der ersten Lanze ab der linken Raumkante in Welteinheiten ({@value}). */
    private static final int FIRST_LANCE_X = 120;

    /** Versatz der zweiten Reihe in Welteinheiten: der halbe Lanzenabstand ({@value}). */
    private static final int ROW_SHIFT = 150;

    /** Abstand, den die Lanzen zur rechten Raumkante halten, in Welteinheiten ({@value}). */
    private static final int RIGHT_MARGIN = 80;

    /** Abstand zweier Lanzen einer Reihe in Welteinheiten ({@value}). */
    private static final int LANCE_SPACING = 300;

    /** Starthöhe der Lanzen in Welteinheiten; negativ heisst oberhalb der Decke ({@value}). */
    private static final int LANCE_START_Y = -20;

    /** Tempo der Lanzen in Welteinheiten je Sekunde ({@value}). */
    private static final int LANCE_SPEED = 1900;

    /** Schaden einer Lanze vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int LANCE_DAMAGE = 15;

    /** Vorwarnzeit der ersten Reihe in Sekunden ({@value}). */
    private static final double FIRST_ROW_WARNING_SECONDS = 1.0;

    /** Zusätzliche Vorwarnzeit der zweiten Reihe in Sekunden ({@value}). */
    private static final double ROW_DELAY_SECONDS = .8;

    /** Farbton der Lanzen auf dem Farbkreis, 0 bis 1 ({@value}). */
    private static final double LANCE_HUE = .33;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.4;

    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double offset = run.rng.nextInt(START_POSITION_COUNT) * START_SHIFT;
        for (int round = 0; round < ROW_COUNT; round++)
            for (double x = FIRST_LANCE_X + offset + round * ROW_SHIFT;
                    x < width - RIGHT_MARGIN;
                    x += LANCE_SPACING)
                run.lance(
                        new Lance(
                                x,
                                LANCE_START_Y,
                                Math.PI / 2,
                                LANCE_SPEED,
                                LANCE_DAMAGE * run.enemyDamage(),
                                FIRST_ROW_WARNING_SECONDS + round * ROW_DELAY_SECONDS,
                                Lance.Style.CORE,
                                LANCE_HUE));
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
