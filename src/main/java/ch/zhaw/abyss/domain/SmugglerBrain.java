package ch.zhaw.abyss.domain;

/**
 * Verhalten der Schmugglerdrohne, eines fliehenden Fliegers mit Beute: greift nie an, weicht der
 * Figur innerhalb der Wände aus und entkommt nach {@value #ESCAPE_AT_SECONDS} Sekunden durch einen
 * Lüftungsschacht.
 *
 * <p>Ihre Beute ist ein Kern ({@link #carriesCore}); wird sie abgefangen, zählt der Tauchgang sie
 * ({@link #defeated}).
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class SmugglerBrain extends Brain {
    /** Zeit in Sekunden, nach der die Drohne entkommt, gemessen an ihrer Animationszeit. */
    static final double ESCAPE_AT_SECONDS = 15;

    /** Abstand in Welteinheiten, den die Drohne zu beiden Wänden hält ({@value}). */
    private static final int WALL_MARGIN = 80;

    /** Breite des Randstreifens in Welteinheiten, in dem die Drohne zur Mitte dreht ({@value}). */
    private static final int TURN_MARGIN = 60;

    /**
     * Waagrechter Abstand in Welteinheiten, unter dem die Drohne vor der Figur flieht ({@value}).
     */
    private static final int FLEE_DISTANCE = 460;

    /** Strecke in Welteinheiten, um die das Flugziel beim Fliehen vor ihr liegt ({@value}). */
    private static final int FLEE_STEP = 220;

    /** Tempo des Pendelns ohne Verfolger in Radiant je Sekunde Animationszeit ({@value}). */
    private static final double DRIFT_RADIANS_PER_SECOND = 1.3;

    /** Ausschlag des Pendelns ohne Verfolger in Welteinheiten ({@value}). */
    private static final int DRIFT_AMPLITUDE = 120;

    /** Flughöhe über dem Boden in Welteinheiten ({@value}). */
    private static final int HOVER_ABOVE_FLOOR = 190;

    /** Tempo des Wippens in Radiant je Sekunde Animationszeit ({@value}). */
    private static final double BOB_RADIANS_PER_SECOND = 3.1;

    /** Ausschlag des Wippens in Welteinheiten ({@value}). */
    private static final int BOB_AMPLITUDE = 40;

    /** Ausholzeit in Sekunden ({@value}); ohne Wirkung, weil die Drohne nie ausholt. */
    private static final int UNUSED_WINDUP_SECONDS = 1;

    /**
     * Flieht waagrecht vor der nahen Figur, pendelt sonst, und dreht am Rand zur Raummitte. Nach
     * Ablauf der Fluchtzeit markiert sich die Drohne einmal als entkommen und meldet {@code
     * MACHINE} mit dem Text {@code ESCAPE}.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        double away = enemy.x >= run.player.x ? 1 : -1;
        double minX = RoomLayout.WALL + WALL_MARGIN,
                maxX = run.view().layout().width() - RoomLayout.WALL - WALL_MARGIN;
        if (enemy.x < minX + TURN_MARGIN) away = 1;
        if (enemy.x > maxX - TURN_MARGIN) away = -1;
        double targetX =
                Math.abs(enemy.x - run.player.x) < FLEE_DISTANCE
                        ? enemy.x + away * FLEE_STEP
                        : enemy.x
                                + Math.sin(enemy.animationTime * DRIFT_RADIANS_PER_SECOND)
                                        * DRIFT_AMPLITUDE;
        double y =
                WorldGeometry.FLOOR
                        - HOVER_ABOVE_FLOOR
                        + Math.sin(enemy.animationTime * BOB_RADIANS_PER_SECOND + enemy.id)
                                * BOB_AMPLITUDE;
        Steering.flyTo(enemy, WorldGeometry.clamp(targetX, minX, maxX), y, Steering.speed(enemy));
        enemy.facing = enemy.vx >= 0 ? 1 : -1;
        if (enemy.animationTime > ESCAPE_AT_SECONDS && !enemy.escaped) {
            enemy.escaped = true;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "ESCAPE"));
        }
    }

    /** Die Drohne holt nie aus. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return false;
    }

    /** Ausholzeit in Sekunden; nie gebraucht, weil {@link #ready} nie zustimmt. */
    @Override
    double windupTime(Enemy enemy) {
        return UNUSED_WINDUP_SECONDS;
    }

    /** Die Beute der Drohne ist ein Kern: Sie lässt ihn beim Abschuss immer fallen. */
    @Override
    public boolean carriesCore() {
        return true;
    }

    /**
     * Zählt die abgefangene Drohne im Tauchgang und meldet {@code MACHINE} mit dem Text {@code
     * CAUGHT}.
     */
    @Override
    public void defeated(Enemy enemy, GameRun run) {
        run.smugglersCaught++;
        run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "CAUGHT"));
    }
}
