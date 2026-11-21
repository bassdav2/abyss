package ch.zhaw.abyss.domain;

/**
 * Entrückung der Prismenkaiserin nach jedem Phasenwechsel: Sie steigt unangreifbar auf und lässt
 * dann einen geschlossenen Ring aus Prismageschossen los.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressAscend implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return 2.2;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), 180, 0);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        double center = run.layout().width() / 2;
        Steering.flyTo(enemy, center, GameRun.FLOOR - 420 + enemy.height / 2, 700);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 1.2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.veiled = false;
        EmpressBrain.ring(enemy, run, 32, 300, Double.NaN);
        run.emit(new GameEvent(GameEvent.Type.PULSE, enemy.x, enemy.centerY(), -500, ""));
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        brain.idle(enemy, run, seconds);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1;
    }
}
