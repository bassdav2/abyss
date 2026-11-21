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
        if (enemy.stateTime > ReactorBrain.MELTDOWN_TIME - seconds * 1.5)
            run.emit(
                    new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "MELTDOWN"));
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.PULSE, enemy.x, enemy.centerY(), -run.layout().width(), ""));
        run.combat.hurtPlayer(42 * run.enemyDamage(), enemy.x, enemy, false);
        run.shockwaves(enemy.x, 16 * run.enemyDamage(), 520);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 2.4;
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
                enemy.stateTime = 4.5;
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
