package ch.zhaw.abyss.domain;

/**
 * Ansturm des Schottmeisters: Er stürmt in Blickrichtung über den Boden, bis er gegen die Wand
 * prallt, und trifft, wen er dabei erfasst.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenCharge implements BossAttack {
    /** Längste Dauer des Ansturms in Sekunden; an der Wand endet er früher ({@value}). */
    private static final int STRIKE_SECONDS = 3;

    /** Tempo ab dem ersten Phasenwechsel in Welteinheiten je Sekunde ({@value}). */
    private static final int ENRAGED_SPEED = 720;

    /** Radius im Ereignis des Aufpralls an der Wand in Welteinheiten ({@value}). */
    private static final int WALL_IMPACT_RADIUS = 120;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 2.2;

    /** Ausholzeit in Sekunden; dieselbe wie bei der Finte. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WardenBrain.chargeWindupSeconds(enemy);
    }

    /** Bodenlinie vom Standort bis vor die Wand in Blickrichtung. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return WardenBrain.chargeTelegraph(enemy, run);
    }

    /** Längste Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Stürmt in Blickrichtung, in dieser Folge: Tempo setzen, Nahkampftreffer prüfen, dann die
     * Wand. Der Treffer kann sofort auf den Schottmeister zurückwirken; deshalb steht er vor der
     * Wandprüfung. An der Wand meldet er den Aufprall und beendet den Angriff.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.facing * (enemy.enraged ? ENRAGED_SPEED : WardenBrain.CHARGE_SPEED);
        Strikes.melee(
                enemy,
                run,
                WardenBrain.CHARGE_REACH,
                WardenBrain.CHARGE_HEIGHT,
                WardenBrain.CHARGE_DAMAGE);
        if (Steering.atWall(enemy, run)) {
            run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, WALL_IMPACT_RADIUS, ""));
            enemy.stateTime = 0;
        }
    }

    /** Erholungszeit in Sekunden: die lange Blösse nach dem Aufprall. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
