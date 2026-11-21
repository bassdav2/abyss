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
    /** Längste Angriffsdauer in Sekunden; an der Wand endet der Rücksturm früher ({@value}). */
    private static final double STRIKE_SECONDS = 3.4;

    /** Dauer des ersten Ansturms in Sekunden, nach der er bremst ({@value}). */
    private static final double ADVANCE_SECONDS = .55;

    /** Dauer des Stillstands in Sekunden, nach der er sich umdreht ({@value}). */
    private static final double BRAKE_SECONDS = .3;

    /** Tempo des Rücksturms in Welteinheiten je Sekunde ({@value}). */
    private static final int RETURN_SPEED = 880;

    /** Schaden des Rücksturms vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int RETURN_DAMAGE = 22;

    /** Radius im Ereignis des Aufpralls an der Wand in Welteinheiten ({@value}). */
    private static final int WALL_IMPACT_RADIUS = 140;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 2.4;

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
        return STRIKE_SECONDS;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        if (enemy.step == WardenBrain.UNMARKED) {
            enemy.vx = enemy.facing * WardenBrain.CHARGE_SPEED;
            Strikes.melee(
                    enemy,
                    run,
                    WardenBrain.CHARGE_REACH,
                    WardenBrain.CHARGE_HEIGHT,
                    WardenBrain.CHARGE_DAMAGE);
            if (enemy.clock > ADVANCE_SECONDS || Steering.atWall(enemy, run)) {
                enemy.step = WardenBrain.FEINT_BRAKING;
                enemy.clock = 0;
                enemy.vx = 0;
                run.emit(GameEvent.at(GameEvent.Type.TELEGRAPH, enemy.x, enemy.y - enemy.height));
            }
        } else if (enemy.step == WardenBrain.FEINT_BRAKING) {
            enemy.vx = 0;
            if (enemy.clock > BRAKE_SECONDS) {
                Steering.face(enemy, run);
                enemy.step = WardenBrain.FEINT_RETURNING;
                enemy.strikeHit = false;
            }
        } else {
            enemy.vx = enemy.facing * RETURN_SPEED;
            Strikes.melee(
                    enemy, run, WardenBrain.CHARGE_REACH, WardenBrain.CHARGE_HEIGHT, RETURN_DAMAGE);
            if (Steering.atWall(enemy, run)) {
                run.emit(
                        new GameEvent(
                                GameEvent.Type.SLAM, enemy.x, enemy.y, WALL_IMPACT_RADIUS, ""));
                enemy.stateTime = 0;
            }
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
