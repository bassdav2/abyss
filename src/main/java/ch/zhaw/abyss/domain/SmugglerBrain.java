package ch.zhaw.abyss.domain;

/**
 * Schmugglerdrohne mit Beute: greift nie an, hält Abstand und entkommt nach {@value #ESCAPE_TIME}
 * Sekunden durch einen Lüftungsschacht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class SmugglerBrain extends Brain {
    static final double ESCAPE_TIME = 15;

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        double away = e.x >= run.player.x ? 1 : -1;
        double min = RoomLayout.WALL + 80, max = run.layout().width() - RoomLayout.WALL - 80;
        if (e.x < min + 60) away = 1;
        if (e.x > max - 60) away = -1;
        double targetX =
                Math.abs(e.x - run.player.x) < 460
                        ? e.x + away * 220
                        : e.x + Math.sin(e.animationTime * 1.3) * 120;
        double y = GameRun.FLOOR - 190 + Math.sin(e.animationTime * 3.1 + e.id) * 40;
        Steering.flyTo(e, GameRun.clamp(targetX, min, max), y, Steering.speed(e));
        e.facing = e.vx >= 0 ? 1 : -1;
        if (e.animationTime > ESCAPE_TIME && !e.escaped) {
            e.escaped = true;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.y, 0, "ESCAPE"));
        }
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return false;
    }

    @Override
    double windupTime(Enemy e) {
        return 1;
    }
}
