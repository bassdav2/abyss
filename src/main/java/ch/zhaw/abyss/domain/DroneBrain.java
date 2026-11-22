package ch.zhaw.abyss.domain;

/**
 * Verhalten der Wachdrohne, eines schwebenden Schützen: hält waagrecht Abstand, wippt auf ihrer
 * Flughöhe und feuert ein gezieltes Energiegeschoss.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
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

    /**
     * Schwebt wippend auf Flughöhe und hält waagrecht Abstand: schliesst auf, wenn die Figur fern
     * ist, und weicht zurück, wenn sie zu nah kommt.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double base =
                run.player.y < WorldGeometry.FLOOR - RAISED_PLAYER_HEIGHT
                        ? run.player.y - HOVER_ABOVE_PLAYER
                        : WorldGeometry.FLOOR - HOVER_ABOVE_FLOOR;
        double y =
                base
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

    /** Feuert ein Energiegeschoss auf das gemerkte Ziel; verbraucht eine Kennung. */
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
