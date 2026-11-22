package ch.zhaw.abyss.domain;

/**
 * Fischzug der Brutmutter ab dem zweiten Durchlauf: Reihen leuchtender Fische schiessen auf drei
 * Höhen durch die Arena. Eine Höhe bleibt frei; die nächste Reihe kommt von der anderen Seite mit
 * einer anderen Lücke.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSchool implements BossAttack {
    /** Höhen der drei Fischreihen in Welteinheiten: 40, 190 und 340 über dem Boden. */
    private static final double[] ROW_HEIGHTS = {
        WorldGeometry.FLOOR - 40, WorldGeometry.FLOOR - 190, WorldGeometry.FLOOR - 340
    };

    /** Anzahl Höhen, auf denen Fische ziehen können ({@value}). */
    private static final int ROW_COUNT = 3;

    /** Anzahl Höhen, die für die Lücke des zweiten Zugs übrig bleiben ({@value}). */
    private static final int OTHER_ROW_COUNT = 2;

    /** Anzahl Züge je Fischzug; der zweite kommt von der Gegenseite ({@value}). */
    private static final int PASS_COUNT = 2;

    /** Anzahl Fische je Höhe und Zug ({@value}). */
    private static final int FISH_PER_ROW_COUNT = 3;

    /** Abstand des vordersten Fischs hinter dem Raumrand in Welteinheiten ({@value}). */
    private static final int START_MARGIN = 40;

    /** Abstand hintereinander ziehender Fische in Welteinheiten ({@value}). */
    private static final int FISH_SPACING = 70;

    /** Höhenversatz aufeinanderfolgender Fische einer Reihe in Welteinheiten ({@value}). */
    private static final int FISH_STAGGER = 22;

    /** Flugrichtung nach rechts in Radiant, für Fische vom linken Rand ({@value}). */
    private static final int RIGHTWARD_RADIANS = 0;

    /** Tempo der Fische in Welteinheiten je Sekunde ({@value}). */
    private static final int FISH_SPEED = 1150;

    /** Schaden eines Fischs vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int FISH_DAMAGE = 12;

    /** Vorwarnzeit des ersten Zugs in Sekunden ({@value}). */
    private static final double FIRST_PASS_WARNING_SECONDS = 1.1;

    /** Zusätzliche Vorwarnzeit je weiterem Zug in Sekunden ({@value}). */
    private static final double WARNING_SECONDS_PER_PASS = 1.1;

    /** Farbton der Fische als Anteil des Farbkreises ({@value}). */
    private static final double FISH_HUE = .5;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .25;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .8;

    /**
     * Setzt schon bei der Wahl, also vor dem Ausholen, beide Züge als Lanzen mit Vorwarnung. Zieht
     * zuerst zwei Zufallswerte: die freie Höhe des ersten Zugs und, aus den zwei übrigen Höhen, die
     * des zweiten. Der erste Zug kommt von der Seite, die der Figur gegenüberliegt, der zweite von
     * der anderen. Der Boss selbst wird nicht gelesen.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        int first = run.rng.nextInt(ROW_COUNT);
        int second = (first + 1 + run.rng.nextInt(OTHER_ROW_COUNT)) % ROW_COUNT;
        for (int round = 0; round < PASS_COUNT; round++) {
            boolean fromLeft = (round == 0) == (run.player.x > width / 2);
            int gap = round == 0 ? first : second;
            for (int row = 0; row < ROW_COUNT; row++) {
                if (row == gap) continue;
                for (int k = 0; k < FISH_PER_ROW_COUNT; k++)
                    run.lanceLauncher.queue(
                            new Lance(
                                    fromLeft
                                            ? -START_MARGIN - k * FISH_SPACING
                                            : width + START_MARGIN + k * FISH_SPACING,
                                    ROW_HEIGHTS[row] + (k - 1) * FISH_STAGGER,
                                    fromLeft ? RIGHTWARD_RADIANS : Math.PI,
                                    FISH_SPEED,
                                    FISH_DAMAGE * run.scaling.enemyDamage(),
                                    FIRST_PASS_WARNING_SECONDS + round * WARNING_SECONDS_PER_PASS,
                                    Lance.Style.FISH,
                                    FISH_HUE));
            }
        }
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden; die Fische fliegen unabhängig davon nach ihrer Vorwarnzeit. */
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
