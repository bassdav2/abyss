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

    static double speed(Enemy e) {
        return e.kind.speed * (e.affix == Affix.SWIFT ? 1.4 : 1) * (e.enraged ? 1.15 : 1);
    }

    static double dx(Enemy e, GameRun run) {
        return run.player.x - e.x;
    }

    static double dy(Enemy e, GameRun run) {
        return run.player.y - e.y;
    }

    static void face(Enemy e, GameRun run) {
        e.facing = run.player.x >= e.x ? 1 : -1;
    }

    /** Läuft auf die Figur zu, bis der gewünschte Abstand erreicht ist. */
    static void close(Enemy e, GameRun run, double distance) {
        face(e, run);
        followDown(e, run);
        if (Math.abs(dx(e, run)) > distance) e.vx = e.facing * speed(e);
    }

    /** Lässt einen Bodengegner durch den Steg fallen, wenn die Figur deutlich tiefer steht. */
    static void followDown(Enemy e, GameRun run) {
        if (!e.flying() && e.platform != null && e.grounded && dy(e, run) > 90) e.dropTime = .3;
    }

    /** Hält einen Abstandskorridor zur Figur. */
    static void keepDistance(Enemy e, GameRun run, double min, double max) {
        face(e, run);
        followDown(e, run);
        double d = Math.abs(dx(e, run));
        if (d > max) e.vx = e.facing * speed(e);
        else if (d < min) e.vx = -e.facing * speed(e) * .8;
    }

    /** Fliegt weich auf eine Zielposition zu. */
    static void flyTo(Enemy e, double x, double y, double speed) {
        double ddx = x - e.x, ddy = y - e.y;
        double length = Math.max(1, Math.hypot(ddx, ddy));
        double scale = Math.min(1, length / 60);
        e.vx += (ddx / length * speed * scale - e.vx) * .08;
        e.vy += (ddy / length * speed * scale - e.vy) * .08;
    }

    /**
     * @return {@code true}, wenn der Gegner an eine Raumwand stösst
     */
    static boolean atWall(Enemy e, GameRun run) {
        double min = RoomLayout.WALL + e.width / 2, max = run.layout().width() - min;
        return e.x <= min + 2 && e.facing < 0 || e.x >= max - 2 && e.facing > 0;
    }
}
