package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Verhalten des Tiefseeaals, eines lauernden Bodengegners: gleitet verborgen unter den Bodengittern
 * zur Figur, schnellt unter ihr heraus und trifft bei Berührung.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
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

    /** Taucht nach dem Auftritt sofort unter; die Zeit folgt nach dem Zustandswechsel. */
    @Override
    void spawned(Enemy enemy, GameRun run) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = FIRST_LURK_SECONDS;
    }

    /** Taucht wieder unter, sobald der Aal nach Erholung oder Betäubung ins Annähern kommt. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = LURK_SECONDS;
    }

    /** Aus dem Annähern holt der Aal nie aus; das Ausholen beginnt in {@link #hidden}. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return false;
    }

    /**
     * Zählt die Zeit im Verborgenen selbst herunter (auch unter null), hält den Aal auf Bodenhöhe
     * und schiebt ihn waagrecht zur Figur. Nach der Mindestzeit beginnt das Ausholen, sobald die
     * Figur nah ist oder die Überzeit abgelaufen ist.
     */
    @Override
    void hidden(Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        enemy.y = WorldGeometry.FLOOR;
        enemy.vx = 0;
        double offsetX = Steering.dx(enemy, run);
        enemy.x += Math.signum(offsetX) * Math.min(Math.abs(offsetX), LURK_SPEED * seconds);
        if (enemy.stateTime <= 0
                && (Math.abs(offsetX) < AMBUSH_RANGE || enemy.stateTime < -LURK_OVERTIME_SECONDS))
            beginWindup(enemy, run);
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Bodenvorwarnung auf Bodenhöhe beidseits des Aals. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.floor(
                enemy.x - TELEGRAPH_HALF_WIDTH,
                WorldGeometry.FLOOR,
                enemy.x + TELEGRAPH_HALF_WIDTH,
                0);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Schnellt nach oben aus dem Boden und meldet {@code SPAWN} auf Bodenhöhe. */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        enemy.vy = -LEAP_SPEED;
        enemy.grounded = false;
        run.emit(GameEvent.at(GameEvent.Type.SPAWN, enemy.x, WorldGeometry.FLOOR));
    }

    /**
     * Treibt im Sprung in Blickrichtung und prüft den einmaligen Kontaktschaden. Ist der Aal nach
     * dem Absprung wieder gelandet, endet der Angriff in diesem Schritt.
     */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * LEAP_DRIFT_SPEED;
        Strikes.contact(enemy, run, CONTACT_DAMAGE);
        if (enemy.grounded && enemy.stateTime < LANDING_ENDS_STRIKE_BELOW_SECONDS)
            enemy.stateTime = 0;
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
