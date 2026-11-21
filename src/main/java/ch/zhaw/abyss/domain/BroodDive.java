package ch.zhaw.abyss.domain;

/**
 * Sturz der Brutmutter: fliegt beim Ausholen über den Punkt, an dem die Figur stand, stürzt
 * senkrecht herab und schlägt mit Druckwellen nach beiden Seiten auf dem Boden auf. Wer beim
 * Aufschlag in der Sturzzone steht, wird getroffen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodDive implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return 1.1;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.COLUMN, enemy.targetX, 0, 190, 0);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(enemy, enemy.targetX, enemy.height + 40, 520);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.x = enemy.targetX;
        enemy.vx = 0;
        enemy.vy = 1500;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vy = 1500;
        if (BroodBrain.touchesFloor(enemy)) {
            enemy.vy = 0;
            run.shockwaves(enemy.x, 18 * run.enemyDamage(), 480);
            run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, GameRun.FLOOR, 190, ""));
            if (Math.abs(Steering.dx(enemy, run)) < 190)
                run.combat.hurtPlayer(20 * run.enemyDamage(), enemy.x, enemy, true);
            enemy.stateTime = 0;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.8;
    }

    @Override
    public void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        BroodBrain.sinkToFloor(enemy);
    }
}
