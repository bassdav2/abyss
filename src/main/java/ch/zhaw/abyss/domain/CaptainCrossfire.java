package ch.zhaw.abyss.domain;

/**
 * Kreuzfeuer des Lotsen: Stahllanzen von beiden Wänden, die schon beim Ansagen gesetzt werden. Die
 * erste Salve fliegt auf der Höhe der Figur, die zweite kurz danach in Sprunghöhe.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainCrossfire implements BossAttack {
    /** Höhe über dem Boden in Welteinheiten, unter der die erste Salve nie fliegt ({@value}). */
    private static final int FIRST_VOLLEY_MIN_HEIGHT = 60;

    /** Höhe der zweiten Salve über dem Boden in Welteinheiten ({@value}). */
    private static final int SECOND_VOLLEY_HEIGHT = 210;

    /** Wände, von denen die Lanzen starten, in dieser Folge: -1 die linke, 1 die rechte. */
    private static final int[] WALL_SIDES = {-1, 1};

    /** Abstand der Lanzen zur Wand, von der sie starten, in Welteinheiten ({@value}). */
    private static final int WALL_MARGIN = 30;

    /** Tempo der Lanzen in Welteinheiten je Sekunde ({@value}). */
    private static final int LANCE_SPEED = 1500;

    /** Schaden einer Lanze vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int LANCE_DAMAGE = 14;

    /** Vorwarnzeit der ersten Salve in Sekunden ({@value}). */
    private static final double FIRST_VOLLEY_WARNING_SECONDS = 1.0;

    /** Vorwarnzeit der zweiten Salve in Sekunden ({@value}). */
    private static final double SECOND_VOLLEY_WARNING_SECONDS = 1.9;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /**
     * Setzt schon beim Ansagen von jeder Wand zwei Stahllanzen: die erste auf der Höhe der
     * Figurmitte, aber nie tiefer als die Mindesthöhe über dem Boden, die zweite später in
     * Sprunghöhe.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        double low = Math.min(WorldGeometry.FLOOR - FIRST_VOLLEY_MIN_HEIGHT, run.player.centerY());
        double high = WorldGeometry.FLOOR - SECOND_VOLLEY_HEIGHT;
        for (int side : WALL_SIDES) {
            double x = side < 0 ? WALL_MARGIN : width - WALL_MARGIN;
            double angle = side < 0 ? CaptainBrain.LANCE_RIGHTWARD_RADIANS : Math.PI;
            run.lanceLauncher.queue(
                    CaptainBrain.steelLance(
                            run,
                            x,
                            low,
                            angle,
                            LANCE_SPEED,
                            LANCE_DAMAGE,
                            FIRST_VOLLEY_WARNING_SECONDS));
            run.lanceLauncher.queue(
                    CaptainBrain.steelLance(
                            run,
                            x,
                            high,
                            angle,
                            LANCE_SPEED,
                            LANCE_DAMAGE,
                            SECOND_VOLLEY_WARNING_SECONDS));
        }
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /**
     * Angriffsdauer in Sekunden; der Angriff selbst tut nichts mehr, die Lanzen fliegen von allein.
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
