package ch.zhaw.abyss.domain;

/**
 * Schwebende Wachdrohne: hält Abstand und feuert gezielte Energiegeschosse.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class DroneBrain extends Brain {
    /** Höhe der Figur über dem Boden in Welteinheiten, ab der die Drohne ihr folgt ({@value}). */
    private static final int RAISED_PLAYER_HEIGHT = 60;

    /** Flughöhe über dem Fusspunkt einer erhöht stehenden Figur in Welteinheiten ({@value}). */
    private static final int HOVER_ABOVE_PLAYER = 110;

    /** Flughöhe über dem Boden in Welteinheiten, solange die Figur unten steht ({@value}). */
    private static final int HOVER_ABOVE_FLOOR = 112;

    /** Tempo des Wippens in Radiant je Sekunde ({@value}). */
    private static final double BOB_RADIANS_PER_SECOND = 2.4;

    /** Ausschlag des Wippens in Welteinheiten ({@value}). */
    private static final int BOB_AMPLITUDE = 14;

    /** Waagrechter Abstand in Welteinheiten, über dem die Drohne aufschliesst ({@value}). */
    private static final int FAR_DISTANCE = 470;

    /**
     * Abstand zur Figur in Welteinheiten, den die Drohne beim Aufschliessen ansteuert ({@value}).
     */
    private static final int STANDOFF_DISTANCE = 400;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Drohne zurückweicht ({@value}). */
    private static final int NEAR_DISTANCE = 250;

    /**
     * Strecke in Welteinheiten, um die das Flugziel beim Zurückweichen hinter ihr liegt ({@value}).
     */
    private static final int RETREAT_STEP = 200;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Drohne ausholt ({@value}). */
    private static final int ATTACK_RANGE = 600;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Höhe der Mündung als Anteil der Gegnerhöhe über dem Fusspunkt ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .55;

    /** Winkelversatz des Schusses zur Ziellinie in Radiant ({@value}): genau aufs Ziel. */
    private static final int AIM_OFFSET_RADIANS = 0;

    /** Tempo des Energiegeschosses in Welteinheiten je Sekunde ({@value}). */
    private static final int BOLT_SPEED = 560;

    /** Schaden des Energiegeschosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BOLT_DAMAGE = 9;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .45;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 1.6;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double base =
                run.player.y < GameRun.FLOOR - RAISED_PLAYER_HEIGHT
                        ? run.player.y - HOVER_ABOVE_PLAYER
                        : GameRun.FLOOR - HOVER_ABOVE_FLOOR;
        double y =
                base + Math.sin(run.elapsed() * BOB_RADIANS_PER_SECOND + enemy.id) * BOB_AMPLITUDE;
        double distance = Math.abs(Steering.dx(enemy, run));
        double targetX =
                distance > FAR_DISTANCE
                        ? run.player.x - enemy.facing * STANDOFF_DISTANCE
                        : distance < NEAR_DISTANCE
                                ? enemy.x - enemy.facing * RETREAT_STEP
                                : enemy.x;
        Steering.flyTo(enemy, targetX, y, Steering.speed(enemy));
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE;
    }

    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        Strikes.shootAt(
                enemy,
                run,
                AIM_OFFSET_RADIANS,
                BOLT_SPEED,
                BOLT_DAMAGE,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    @Override
    double cooldown(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }
}
