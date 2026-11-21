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
    @Override
    public double windupSeconds(Enemy enemy) {
        return 1.2;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), ReactorBrain.PULSE_RADIUS, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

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
            run.combat.hurtPlayer(16 * run.enemyDamage(), enemy.x, enemy, false);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.6;
    }
}
