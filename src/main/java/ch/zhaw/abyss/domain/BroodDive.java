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
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = 1.1;

    /**
     * Halbe Breite der Sturzzone in Welteinheiten ({@value}): Vorwarnung, Ereignis und Treffer
     * benutzen denselben Wert.
     */
    private static final int IMPACT_RADIUS = 190;

    /** Abstand der Körperoberkante zum oberen Raumrand am Ziel des Aufstiegs ({@value}). */
    private static final int ASCENT_TOP_MARGIN = 40;

    /** Wunschtempo des Aufstiegs in Welteinheiten je Sekunde ({@value}). */
    private static final int ASCENT_SPEED = 520;

    /** Längste Angriffsdauer in Sekunden; der Aufschlag beendet den Angriff früher ({@value}). */
    private static final int STRIKE_SECONDS = 2;

    /** Falltempo des Sturzes in Welteinheiten je Sekunde ({@value}). */
    private static final int DIVE_SPEED = 1500;

    /** Schaden einer Druckwelle vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SHOCKWAVE_DAMAGE = 18;

    /** Tempo der Druckwellen in Welteinheiten je Sekunde ({@value}). */
    private static final int SHOCKWAVE_SPEED = 480;

    /** Schaden des Aufschlags in der Sturzzone vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int IMPACT_DAMAGE = 20;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.8;

    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.COLUMN, enemy.targetX, 0, IMPACT_RADIUS, 0);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(enemy, enemy.targetX, enemy.height + ASCENT_TOP_MARGIN, ASCENT_SPEED);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.x = enemy.targetX;
        enemy.vx = 0;
        enemy.vy = DIVE_SPEED;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vy = DIVE_SPEED;
        if (BroodBrain.touchesFloor(enemy)) {
            enemy.vy = 0;
            run.shockwaves(enemy.x, SHOCKWAVE_DAMAGE * run.enemyDamage(), SHOCKWAVE_SPEED);
            run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, GameRun.FLOOR, IMPACT_RADIUS, ""));
            if (Math.abs(Steering.dx(enemy, run)) < IMPACT_RADIUS)
                run.combat.hurtPlayer(IMPACT_DAMAGE * run.enemyDamage(), enemy.x, enemy, true);
            enemy.stateTime = 0;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    @Override
    public void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        BroodBrain.sinkToFloor(enemy);
    }
}
