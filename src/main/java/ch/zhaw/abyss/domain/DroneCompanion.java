package ch.zhaw.abyss.domain;

/**
 * Begleitdrohne der Wartungsdrohne: zählt ihre Dauer und ihren Feuertakt herunter und schiesst auf
 * die nächsten Gegner.
 *
 * <p>Nicht zuständig für das Herbeirufen ({@link DroneEffect}). Dauer und Feuertakt liegen in
 * {@link Player}, weil auch andere Klassen sie lesen und setzen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link DroneEffect}.
 */
final class DroneCompanion {
    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; Figur und Raster werden bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    DroneCompanion(GameRun run) {
        this.run = run;
    }

    /**
     * Lässt die Begleitdrohne auf den nächsten Gegner feuern.
     *
     * @param dt Sekunden
     */
    void update(double dt) {
        var p = run.player;
        if (p.droneTime <= 0) return;
        p.droneTime = Math.max(0, p.droneTime - dt);
        p.droneCooldown -= dt;
        if (p.droneCooldown > 0 || run.phase() != GameRun.Phase.RUNNING) return;
        double originX = p.x - p.facing * 40, originY = p.y - 150;
        var targets = run.grid().nearest(p.x, p.centerY(), 720, 1 + p.stats.extraProjectiles());
        for (var e : targets) {
            double angle = Math.atan2(e.centerY() - originY, e.x - originX);
            run.shoot(
                    Projectile.Kind.DRONE_SHOT,
                    true,
                    originX,
                    originY,
                    Math.cos(angle) * 900,
                    Math.sin(angle) * 900,
                    9,
                    7,
                    1.2);
            p.droneCooldown = .42;
        }
    }
}
