package ch.zhaw.abyss.domain;

/**
 * Verhalten der Suchlichtsonde, eines hoch schwebenden Schützen: hält unter der Decke waagrecht
 * Abstand, erfasst die Figur und feuert eine schnelle, aufgefächerte Dreiersalve entlang der
 * Ziellinie.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class SeekerBrain extends Brain {
    /** Flughöhe über dem Boden in Welteinheiten ({@value}). */
    private static final int HOVER_ABOVE_FLOOR = 215;

    /** Tempo des Wippens in Radiant je Sekunde ({@value}). */
    private static final double BOB_RADIANS_PER_SECOND = 1.7;

    /** Ausschlag des Wippens in Welteinheiten ({@value}). */
    private static final int BOB_AMPLITUDE = 18;

    /** Waagrechter Abstand in Welteinheiten, über dem die Sonde aufschliesst ({@value}). */
    private static final int FAR_DISTANCE = 520;

    /**
     * Abstand zur Figur in Welteinheiten, den die Sonde beim Aufschliessen ansteuert ({@value}).
     */
    private static final int STANDOFF_DISTANCE = 420;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Sonde zurückweicht ({@value}). */
    private static final int NEAR_DISTANCE = 260;

    /**
     * Strecke in Welteinheiten, um die das Flugziel beim Zurückweichen hinter ihr liegt ({@value}).
     */
    private static final int RETREAT_STEP = 220;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Sonde ausholt ({@value}). */
    private static final int ATTACK_RANGE = 650;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Höhe der Mündung als Anteil der Gegnerhöhe über dem Fusspunkt ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .55;

    /** Dauer der Salve in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .42;

    /** Restzeit des Angriffs in Sekunden, ab der der zweite Schuss fällig ist ({@value}). */
    private static final double SECOND_SHOT_AT_REMAINING_SECONDS = .3;

    /** Restzeit des Angriffs in Sekunden, ab der der dritte Schuss fällig ist ({@value}). */
    private static final double THIRD_SHOT_AT_REMAINING_SECONDS = .16;

    /** Fällige Schüsse zu Beginn der Salve ({@value}). */
    private static final int ONE_SHOT_DUE = 1;

    /** Fällige Schüsse ab der ersten Restzeitschwelle ({@value}). */
    private static final int TWO_SHOTS_DUE = 2;

    /** Fällige Schüsse ab der zweiten Restzeitschwelle: die ganze Salve ({@value}). */
    private static final int ALL_SHOTS_DUE = 3;

    /** Winkel zwischen zwei Schüssen des Fächers in Radiant ({@value}). */
    private static final double FAN_STEP_RADIANS = .05;

    /** Tempo des Energiegeschosses in Welteinheiten je Sekunde ({@value}). */
    private static final int BOLT_SPEED = 900;

    /** Schaden des Energiegeschosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BOLT_DAMAGE = 7;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .6;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 2.0;

    /**
     * Schwebt wippend unter der Decke und hält waagrecht Abstand: schliesst auf, wenn die Figur
     * fern ist, und weicht zurück, wenn sie zu nah kommt.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double y =
                WorldGeometry.FLOOR
                        - HOVER_ABOVE_FLOOR
                        + Math.sin(run.view().elapsed() * BOB_RADIANS_PER_SECOND + enemy.id)
                                * BOB_AMPLITUDE;
        double distance = Math.abs(Steering.dx(enemy, run));
        double targetX =
                distance > FAR_DISTANCE
                        ? run.player.x - enemy.facing * STANDOFF_DISTANCE
                        : distance < NEAR_DISTANCE
                                ? enemy.x - enemy.facing * RETREAT_STEP
                                : enemy.x;
        Steering.flyTo(enemy, targetX, y, Steering.speed(enemy));
    }

    /** Holt aus, sobald die Figur waagrecht in Schussweite ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Zielstrahl von der Mündung zum Ziel, das beim Ausholen gemerkt wurde. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.aim(
                enemy.x,
                enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE,
                enemy.targetX,
                enemy.targetY);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Feuert alle Schüsse nach, die nach der Restzeit des Angriffs fällig sind, auch mehrere in
     * einem Schritt. Die Schüsse fächern um das gemerkte Ziel; jeder verbraucht eine Kennung.
     */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        int shotsDue =
                enemy.stateTime > SECOND_SHOT_AT_REMAINING_SECONDS
                        ? ONE_SHOT_DUE
                        : enemy.stateTime > THIRD_SHOT_AT_REMAINING_SECONDS
                                ? TWO_SHOTS_DUE
                                : ALL_SHOTS_DUE;
        while (enemy.burst < shotsDue) {
            Strikes.shootAt(
                    enemy,
                    run,
                    (enemy.burst - 1) * FAN_STEP_RADIANS,
                    BOLT_SPEED,
                    BOLT_DAMAGE,
                    enemy.targetX,
                    enemy.targetY);
            enemy.burst++;
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden. */
    @Override
    double cooldown(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }
}
