package ch.zhaw.abyss.domain;

/**
 * Sprung des Schottmeisters: Er springt auf die Stelle, an der die Figur beim Ausholen stand, und
 * stampft bei der Landung.
 *
 * <p>Das waagrechte Tempo des Sprungs steht während des Angriffs in {@code homeX}; das Feld hat bei
 * diesem Boss keine andere Bedeutung.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenLeap implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /** Höhe des Mittelpunkts der Kreisvorwarnung über dem Boden in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_HEIGHT_ABOVE_FLOOR = 20;

    /** Längste Angriffsdauer in Sekunden; mit der Landung endet der Angriff früher ({@value}). */
    private static final double STRIKE_SECONDS = 2.5;

    /** Senkrechtes Tempo beim Absprung in Welteinheiten je Sekunde; negativ ist aufwärts. */
    private static final int JUMP_VELOCITY = -1050;

    /** Flugzeit in Sekunden, auf die das waagrechte Tempo zum Ziel ausgelegt ist ({@value}). */
    private static final double FLIGHT_SECONDS = .95;

    /** Obergrenze des waagrechten Tempos im Sprung in Welteinheiten je Sekunde ({@value}). */
    private static final int MAX_HORIZONTAL_SPEED = 700;

    /**
     * Restzeit des Angriffs in Sekunden, unter der Bodenkontakt als Landung zählt ({@value}). Der
     * Abstand zur Angriffsdauer ist die Mindestflugzeit: So zählt der Boden vor dem Abheben nicht.
     */
    private static final double LANDING_BELOW_REMAINING_SECONDS = 2.3;

    /** Schaden einer Druckwelle der Landung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int LANDING_SHOCKWAVE_DAMAGE = 20;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreis am gemerkten Ziel knapp über dem Boden, so gross wie die Reichweite des Stampfers. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE,
                enemy.targetX,
                GameRun.FLOOR - TELEGRAPH_HEIGHT_ABOVE_FLOOR,
                WardenBrain.SLAM_REACH,
                0);
    }

    /** Längste Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Springt ab: senkrechtes Tempo setzen, vom Boden lösen und das waagrechte Tempo zum gemerkten
     * Ziel in {@code homeX} ablegen, begrenzt auf die Obergrenze.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.vy = JUMP_VELOCITY;
        enemy.grounded = false;
        enemy.homeX =
                GameRun.clamp(
                        (enemy.targetX - enemy.x) / FLIGHT_SECONDS,
                        -MAX_HORIZONTAL_SPEED,
                        MAX_HORIZONTAL_SPEED);
    }

    /**
     * Hält das waagrechte Tempo des Sprungs und stampft bei der Landung ({@link WardenBrain#slam},
     * zwei Kennungen); danach endet der Angriff.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.homeX;
        if (enemy.grounded && enemy.stateTime < LANDING_BELOW_REMAINING_SECONDS) {
            WardenBrain.slam(enemy, run, LANDING_SHOCKWAVE_DAMAGE);
            enemy.stateTime = 0;
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
