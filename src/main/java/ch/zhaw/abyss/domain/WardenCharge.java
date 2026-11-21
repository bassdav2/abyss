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
    @Override
    public double windupSeconds(Enemy enemy) {
        return WardenBrain.chargeWindupSeconds(enemy);
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return WardenBrain.chargeTelegraph(enemy, run);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 3;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.facing * (enemy.enraged ? 720 : 640);
        Strikes.melee(enemy, run, 90, 150, 20);
        if (Steering.atWall(enemy, run)) {
            run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 120, ""));
            enemy.stateTime = 0;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 2.2;
    }
}
