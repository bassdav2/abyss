package ch.zhaw.abyss.domain;

/**
 * Bodenwelle des Reaktorkerns: Druckwellen laufen vom Kern aus nach beiden Seiten über den Boden.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorWave implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Abstand der Bodenvorwarnung zu beiden Wänden in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_WALL_MARGIN = 60;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Schaden einer Druckwelle vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SHOCKWAVE_DAMAGE = 16;

    /** Tempo der Druckwellen in Welteinheiten je Sekunde ({@value}). */
    private static final int SHOCKWAVE_SPEED = 440;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.3;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Bodenzone über die ganze Raumbreite, mit Abstand zu beiden Wänden. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.floor(
                TELEGRAPH_WALL_MARGIN,
                WorldGeometry.FLOOR,
                run.view().layout().width() - TELEGRAPH_WALL_MARGIN,
                0);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Schickt je eine Druckwelle nach links und rechts; verbraucht zwei Kennungen. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.projectileSpawner.shockwaves(
                enemy.x, SHOCKWAVE_DAMAGE * run.scaling.enemyDamage(), SHOCKWAVE_SPEED);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
