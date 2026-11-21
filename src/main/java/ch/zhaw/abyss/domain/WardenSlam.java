package ch.zhaw.abyss.domain;

/**
 * Stampfer des Schottmeisters: ein Schlag auf den Boden, der die Figur in der Nähe trifft und
 * Druckwellen nach beiden Seiten schickt. Nach einem Ankertreffer holt er dafür viel kürzer aus.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenSlam implements BossAttack {
    /** Ausholzeit in Sekunden für den Stampfer aus der Rotation ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Ausholzeit in Sekunden für den Stampfer, den ein Ankertreffer erzwungen hat ({@value}). */
    private static final double FORCED_WINDUP_SECONDS = .35;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Schaden einer Druckwelle vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SHOCKWAVE_DAMAGE = 17;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.5;

    /** Ausholzeit in Sekunden; viel kürzer, wenn ein Ankertreffer den Stampfer erzwungen hat. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.aux > WardenBrain.FROM_ROTATION ? FORCED_WINDUP_SECONDS : WINDUP_SECONDS;
    }

    /** Bodenzone über die ganze Raumbreite. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return WardenBrain.slamTelegraph(run);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Stampft einmal ({@link WardenBrain#slam}); verbraucht zwei Kennungen. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        WardenBrain.slam(enemy, run, SHOCKWAVE_DAMAGE);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
