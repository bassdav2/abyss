package ch.zhaw.abyss.domain;

/**
 * Sprung des Schottmeisters: Er springt auf die Stelle, an der die Figur beim Ausholen stand, und
 * stampft bei der Landung.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenLeap implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .6;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.targetX, GameRun.FLOOR - 20, 170, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 2.5;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.vy = -1050;
        enemy.grounded = false;
        enemy.homeX = GameRun.clamp((enemy.targetX - enemy.x) / .95, -700, 700);
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.homeX;
        if (enemy.grounded && enemy.stateTime < 2.3) {
            WardenBrain.slam(enemy, run, 20);
            enemy.stateTime = 0;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.6;
    }
}
