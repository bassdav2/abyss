package ch.zhaw.abyss.domain;

/**
 * Bewegung eines Gegners relativ zur Figur: Tempo, Blickrichtung, Annähern, Abstand halten,
 * Anfliegen und Wandkontakt.
 *
 * <p>Nicht zuständig für Angriffsbausteine. Zustandslos: nur statische Bausteine.
 *
 * <p>Muster: Pure Fabrication (aus {@link Brain} gelöst).
 */
final class Steering {
    private Steering() {}

    static double speed(Enemy enemy) {
        return enemy.kind.speed
                * (enemy.affix == Affix.SWIFT ? 1.4 : 1)
                * (enemy.enraged ? 1.15 : 1);
    }

    static double dx(Enemy enemy, GameRun run) {
        return run.player.x - enemy.x;
    }

    static double dy(Enemy enemy, GameRun run) {
        return run.player.y - enemy.y;
    }

    static void face(Enemy enemy, GameRun run) {
        enemy.facing = run.player.x >= enemy.x ? 1 : -1;
    }

    /** Läuft auf die Figur zu, bis der gewünschte Abstand erreicht ist. */
    static void close(Enemy enemy, GameRun run, double distance) {
        face(enemy, run);
        followDown(enemy, run);
        if (Math.abs(dx(enemy, run)) > distance) enemy.vx = enemy.facing * speed(enemy);
    }

    /** Lässt einen Bodengegner durch den Steg fallen, wenn die Figur deutlich tiefer steht. */
    static void followDown(Enemy enemy, GameRun run) {
        if (!enemy.flying() && enemy.platform != null && enemy.grounded && dy(enemy, run) > 90)
            enemy.dropTime = .3;
    }

    /** Hält einen Abstandskorridor zur Figur. */
    static void keepDistance(Enemy enemy, GameRun run, double min, double max) {
        face(enemy, run);
        followDown(enemy, run);
        double distance = Math.abs(dx(enemy, run));
        if (distance > max) enemy.vx = enemy.facing * speed(enemy);
        else if (distance < min) enemy.vx = -enemy.facing * speed(enemy) * .8;
    }

    /** Fliegt weich auf eine Zielposition zu. */
    static void flyTo(Enemy enemy, double x, double y, double speed) {
        double offsetX = x - enemy.x, offsetY = y - enemy.y;
        double length = Math.max(1, Math.hypot(offsetX, offsetY));
        double scale = Math.min(1, length / 60);
        enemy.vx += (offsetX / length * speed * scale - enemy.vx) * .08;
        enemy.vy += (offsetY / length * speed * scale - enemy.vy) * .08;
    }

    /**
     * @return {@code true}, wenn der Gegner an eine Raumwand stösst
     */
    static boolean atWall(Enemy enemy, GameRun run) {
        double min = RoomLayout.WALL + enemy.width / 2, max = run.layout().width() - min;
        return enemy.x <= min + 2 && enemy.facing < 0 || enemy.x >= max - 2 && enemy.facing > 0;
    }
}
