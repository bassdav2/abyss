package ch.zhaw.abyss.domain;

/**
 * Kernschmelze des Reaktorkerns in der letzten Phase: nach langer Vorwarnung ein Stoss durch den
 * ganzen Raum, vor dem kein Abstand schützt. Der Notschalter kühlt den Kern während der Vorwarnung;
 * sonst hilft nur, im richtigen Moment auszuweichen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorMeltdown implements BossAttack {
    /** Fenster nach Beginn des Ausholens, in dem die Kernschmelze gemeldet wird, in Schritten. */
    private static final double ANNOUNCE_WINDOW_STEPS = 1.5;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Schaden des Stosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BLAST_DAMAGE = 42;

    /** Schaden einer Druckwelle vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SHOCKWAVE_DAMAGE = 16;

    /** Tempo der Druckwellen in Welteinheiten je Sekunde ({@value}). */
    private static final int SHOCKWAVE_SPEED = 520;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 2.4;

    /** Betäubung des Kerns in Sekunden, nachdem der Notschalter ihn gekühlt hat ({@value}). */
    private static final double COOLED_STUN_SECONDS = 4.5;

    @Override
    public double windupSeconds(Enemy enemy) {
        return ReactorBrain.MELTDOWN_TIME;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), run.layout().width(), 0);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        brain.idle(enemy, run, seconds);
        if (enemy.stateTime > ReactorBrain.MELTDOWN_TIME - seconds * ANNOUNCE_WINDOW_STEPS)
            run.emit(
                    new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "MELTDOWN"));
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.PULSE, enemy.x, enemy.centerY(), -run.layout().width(), ""));
        run.combat.hurtPlayer(BLAST_DAMAGE * run.enemyDamage(), enemy.x, enemy, false);
        run.shockwaves(enemy.x, SHOCKWAVE_DAMAGE * run.enemyDamage(), SHOCKWAVE_SPEED);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Kühlt eine laufende Kernschmelze über den Notschalter: der Kern bricht ein und bleibt lange
     * ungepanzert.
     *
     * @param run Tauchgang
     * @return {@code true}, wenn eine Kernschmelze gestoppt wurde
     */
    static boolean cool(GameRun run) {
        for (var enemy : run.enemies)
            if (enemy.alive()
                    && enemy.kind == EnemyKind.REACTOR
                    && enemy.state == Enemy.State.WINDUP
                    && enemy.pattern == ReactorBrain.MELTDOWN) {
                enemy.state = Enemy.State.STUNNED;
                enemy.stateTime = COOLED_STUN_SECONDS;
                enemy.telegraph = null;
                enemy.attacks++;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "VENTED"));
                return true;
            }
        return false;
    }
}
