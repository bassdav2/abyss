package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Tiefseeaal: lauert unter den Bodengittern und schnellt heraus.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class EelBrain extends Brain {
    /** Mindestzeit im Verborgenen nach dem Auftritt in Sekunden ({@value}). */
    private static final double FIRST_LURK_SECONDS = 1.0;

    /** Mindestzeit im Verborgenen nach jedem Angriff in Sekunden ({@value}). */
    private static final double LURK_SECONDS = 1.2;

    /** Tempo des verborgenen Gleitens in Welteinheiten je Sekunde ({@value}). */
    private static final int LURK_SPEED = 260;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Aal herausschnellt ({@value}). */
    private static final int AMBUSH_RANGE = 90;

    /** Überzeit in Sekunden, nach der der Aal auch ohne nahe Figur herausschnellt ({@value}). */
    private static final double LURK_OVERTIME_SECONDS = 2.5;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Halbe Breite der Bodenvorwarnung um den Aal in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_HALF_WIDTH = 70;

    /** Längste Dauer des Sprungs in Sekunden ({@value}); die Landung beendet ihn früher. */
    private static final int STRIKE_SECONDS = 2;

    /** Absprungtempo nach oben in Welteinheiten je Sekunde ({@value}). */
    private static final int LEAP_SPEED = 990;

    /** Waagrechtes Tempo im Sprung in Welteinheiten je Sekunde ({@value}). */
    private static final int LEAP_DRIFT_SPEED = 210;

    /** Schaden bei Berührung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int CONTACT_DAMAGE = 12;

    /** Restzeit des Angriffs in Sekunden, unter der eine Landung den Sprung beendet ({@value}). */
    private static final double LANDING_ENDS_STRIKE_BELOW_SECONDS = 1.8;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.3;

    @Override
    void spawned(Enemy enemy, GameRun run) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = FIRST_LURK_SECONDS;
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = LURK_SECONDS;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return false;
    }

    @Override
    void hidden(Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        enemy.y = GameRun.FLOOR;
        enemy.vx = 0;
        double offsetX = Steering.dx(enemy, run);
        enemy.x += Math.signum(offsetX) * Math.min(Math.abs(offsetX), LURK_SPEED * seconds);
        if (enemy.stateTime <= 0
                && (Math.abs(offsetX) < AMBUSH_RANGE || enemy.stateTime < -LURK_OVERTIME_SECONDS))
            beginWindup(enemy, run);
    }

    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x - TELEGRAPH_HALF_WIDTH,
                GameRun.FLOOR,
                enemy.x + TELEGRAPH_HALF_WIDTH,
                0);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        enemy.vy = -LEAP_SPEED;
        enemy.grounded = false;
        run.emit(GameEvent.at(GameEvent.Type.SPAWN, enemy.x, GameRun.FLOOR));
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * LEAP_DRIFT_SPEED;
        Strikes.contact(enemy, run, CONTACT_DAMAGE);
        if (enemy.grounded && enemy.stateTime < LANDING_ENDS_STRIKE_BELOW_SECONDS)
            enemy.stateTime = 0;
    }

    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
