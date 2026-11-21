package ch.zhaw.abyss.domain;

/**
 * Bodenwelle des Lotsen: Zwei Druckwellen laufen von ihm aus nach beiden Seiten über den Boden.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainWave implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Abstand der Bodenvorwarnung zu beiden Wänden in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_WALL_MARGIN = 60;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Schaden einer Druckwelle vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SHOCKWAVE_DAMAGE = 17;

    /** Tempo der Druckwellen in Welteinheiten je Sekunde ({@value}). */
    private static final int SHOCKWAVE_SPEED = 500;

    /** Radius des Staubrings im Ereignis {@code SLAM} in Welteinheiten ({@value}). */
    private static final int SLAM_RING_RADIUS = 140;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.4;

    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                TELEGRAPH_WALL_MARGIN,
                GameRun.FLOOR,
                width - TELEGRAPH_WALL_MARGIN,
                0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.shockwaves(enemy.x, SHOCKWAVE_DAMAGE * run.enemyDamage(), SHOCKWAVE_SPEED);
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, SLAM_RING_RADIUS, ""));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
