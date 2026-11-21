package ch.zhaw.abyss.domain;

/**
 * Finte des Schottmeisters: Er stürmt los wie beim Ansturm, bremst nach der halben Strecke, dreht
 * sich zur Figur und stürmt schneller zurück. Wer zu früh ausweicht, läuft in den zweiten Ansturm.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenFeint implements BossAttack {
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
        return 3.4;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        if (enemy.step == 0) {
            enemy.vx = enemy.facing * 640;
            Strikes.melee(enemy, run, 90, 150, 20);
            if (enemy.clock > .55 || Steering.atWall(enemy, run)) {
                enemy.step = 3;
                enemy.clock = 0;
                enemy.vx = 0;
                run.emit(GameEvent.at(GameEvent.Type.TELEGRAPH, enemy.x, enemy.y - enemy.height));
            }
        } else if (enemy.step == 3) {
            enemy.vx = 0;
            if (enemy.clock > .3) {
                Steering.face(enemy, run);
                enemy.step = 4;
                enemy.strikeHit = false;
            }
        } else {
            enemy.vx = enemy.facing * 880;
            Strikes.melee(enemy, run, 90, 150, 22);
            if (Steering.atWall(enemy, run)) {
                run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 140, ""));
                enemy.stateTime = 0;
            }
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 2.4;
    }
}
