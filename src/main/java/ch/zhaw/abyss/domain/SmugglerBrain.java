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
    void approach(Enemy enemy, GameRun run, double seconds) {
        double away = enemy.x >= run.player.x ? 1 : -1;
        double minX = RoomLayout.WALL + 80, maxX = run.layout().width() - RoomLayout.WALL - 80;
        if (enemy.x < minX + 60) away = 1;
        if (enemy.x > maxX - 60) away = -1;
        double targetX =
                Math.abs(enemy.x - run.player.x) < 460
                        ? enemy.x + away * 220
                        : enemy.x + Math.sin(enemy.animationTime * 1.3) * 120;
        double y = GameRun.FLOOR - 190 + Math.sin(enemy.animationTime * 3.1 + enemy.id) * 40;
        Steering.flyTo(enemy, GameRun.clamp(targetX, minX, maxX), y, Steering.speed(enemy));
        enemy.facing = enemy.vx >= 0 ? 1 : -1;
        if (enemy.animationTime > ESCAPE_TIME && !enemy.escaped) {
            enemy.escaped = true;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "ESCAPE"));
        }
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return false;
    }

    @Override
    double windupTime(Enemy enemy) {
        return 1;
    }
}
