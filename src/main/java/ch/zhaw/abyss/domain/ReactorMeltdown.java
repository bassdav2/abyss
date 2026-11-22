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
    /** Dauer der Vorwarnung einer Kernschmelze in Sekunden ({@value}). */
    private static final double WARNING_SECONDS = 4.2;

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

    /** Ausholzeit in Sekunden: die lange Vorwarnung, in der der Notschalter wirkt. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WARNING_SECONDS;
    }

    /** Kreis um den Kern, so gross wie der Raum breit ist. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.circle(enemy.x, enemy.centerY(), run.view().layout().width());
    }

    /**
     * Ruht wie jedes Muster und meldet die Kernschmelze genau einmal: im ersten Schritt des
     * Ausholens, nicht schon bei der Wahl. Das Fenster von anderthalb Schrittweiten trifft nur
     * diesen Schritt.
     */
    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        brain.idle(enemy, run, seconds);
        if (enemy.stateTime > WARNING_SECONDS - seconds * ANNOUNCE_WINDOW_STEPS)
            run.emit(
                    new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "MELTDOWN"));
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Meldet den Stoss (negativer Radius im Ereignis = feindlich), trifft die Figur ohne
     * Ortsprüfung und schickt danach Druckwellen nach beiden Seiten; verbraucht zwei Kennungen.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.PULSE,
                        enemy.x,
                        enemy.centerY(),
                        -run.view().layout().width(),
                        ""));
        run.combat.hurtPlayer(BLAST_DAMAGE * run.scaling.enemyDamage(), enemy.x, enemy, false);
        run.projectileSpawner.shockwaves(
                enemy.x, SHOCKWAVE_DAMAGE * run.scaling.enemyDamage(), SHOCKWAVE_SPEED);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Kühlt eine laufende Kernschmelze über den Notschalter: Der erste lebende Reaktorkern, der
     * gerade zur Kernschmelze ausholt, wird betäubt und bleibt so lange ungepanzert. Der Platz der
     * Kernschmelze in der Rotation gilt als verbraucht: Der Angriffszähler steigt hier von Hand,
     * weil kein Angriff abgeschlossen wird.
     *
     * @param run laufender Tauchgang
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
