package ch.zhaw.abyss.domain;

/**
 * Strahlungsimpuls des Reaktorkerns: ein Stoss rund um den Kern, der die Figur innerhalb des
 * Impulsradius trifft. Wer rechtzeitig Abstand gewinnt, bleibt heil.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorPulse implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = 1.2;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Schaden des Impulses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int PULSE_DAMAGE = 16;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreis um den Kern mit dem Impulsradius. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), ReactorBrain.PULSE_RADIUS, 0);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Meldet den Impuls (negativer Radius im Ereignis = feindlich) und trifft die Figur, wenn ihr
     * Mittelpunkt innerhalb des Impulsradius liegt.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.PULSE,
                        enemy.x,
                        enemy.centerY(),
                        -ReactorBrain.PULSE_RADIUS,
                        ""));
        if (Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY())
                < ReactorBrain.PULSE_RADIUS)
            run.combat.hurtPlayer(PULSE_DAMAGE * run.enemyDamage(), enemy.x, enemy, false);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
