package ch.zhaw.abyss.domain;

/**
 * Zielstrahlen des Lotsen: Stahllanzen von der Decke, die alle auf die Stelle zielen, an der die
 * Figur beim Angriffsbeginn steht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBeams implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .5;

    /** Angriffsdauer in Sekunden in der letzten Phase ({@value}). */
    private static final double FINAL_PHASE_STRIKE_SECONDS = 2.1;

    /** Angriffsdauer in Sekunden vor der letzten Phase ({@value}). */
    private static final double STRIKE_SECONDS = 1.6;

    /** Lanzen in der letzten Phase ({@value}). */
    private static final int FINAL_PHASE_LANCE_COUNT = 5;

    /** Lanzen vor der letzten Phase ({@value}). */
    private static final int LANCE_COUNT = 3;

    /** Abstand zwischen den Startpunkten zweier Lanzen in Welteinheiten ({@value}). */
    private static final int ORIGIN_SPACING = 330;

    /** Mindestabstand der Startpunkte zu den Wänden in Welteinheiten ({@value}). */
    private static final int WALL_MARGIN = 60;

    /** Senkrechte Lage der Startpunkte in Welteinheiten ab dem oberen Raumrand ({@value}). */
    private static final int ORIGIN_Y = 90;

    /** Welteinheiten, um die jeder zweite Startpunkt tiefer liegt ({@value}). */
    private static final int ORIGIN_STAGGER = 40;

    /** Tempo der Lanzen in Welteinheiten je Sekunde ({@value}). */
    private static final int LANCE_SPEED = 1800;

    /** Schaden einer Lanze vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int LANCE_DAMAGE = 13;

    /** Vorwarnzeit der ersten Lanze in Sekunden ({@value}). */
    private static final double FIRST_WARNING_SECONDS = 1.0;

    /** Sekunden, um die jede weitere Lanze später fliegt ({@value}). */
    private static final double LANCE_DELAY_SECONDS = .22;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.8;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden; länger in der letzten Phase mit ihren zusätzlichen Lanzen. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return enemy.phase >= BossBrain.FINAL_PHASE ? FINAL_PHASE_STRIKE_SECONDS : STRIKE_SECONDS;
    }

    /**
     * Setzt die Lanzen: Startpunkte in einer Reihe unter der Decke, um die Figur zentriert und
     * abwechselnd höher und tiefer, alle auf die Stelle gerichtet, an der die Figur jetzt steht,
     * jede etwas später als die vorige.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        int count = enemy.phase >= BossBrain.FINAL_PHASE ? FINAL_PHASE_LANCE_COUNT : LANCE_COUNT;
        double targetX = run.player.x, targetY = run.player.centerY();
        for (int i = 0; i < count; i++) {
            double originX =
                    WorldGeometry.clamp(
                            targetX + (i - (count - 1) / 2.0) * ORIGIN_SPACING,
                            WALL_MARGIN,
                            width - WALL_MARGIN);
            double originY = ORIGIN_Y + (i % 2) * ORIGIN_STAGGER;
            double angle = Math.atan2(targetY - originY, targetX - originX);
            run.lanceLauncher.queue(
                    CaptainBrain.steelLance(
                            run,
                            originX,
                            originY,
                            angle,
                            LANCE_SPEED,
                            LANCE_DAMAGE,
                            FIRST_WARNING_SECONDS + i * LANCE_DELAY_SECONDS));
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
