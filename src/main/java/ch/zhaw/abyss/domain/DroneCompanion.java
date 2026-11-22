package ch.zhaw.abyss.domain;

/**
 * Begleitdrohne der Wartungsdrohne: zählt ihre Dauer und ihren Feuertakt herunter und schiesst auf
 * die nächsten Gegner.
 *
 * <p>Nicht zuständig für das Herbeirufen ({@link DroneEffect}). Dauer und Feuertakt liegen in
 * {@link AbilityState}, weil auch andere Klassen sie lesen und setzen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link DroneEffect}.
 */
final class DroneCompanion {
    /** Abstand der Drohne hinter der Figur in Welteinheiten ({@value}). */
    private static final int DRONE_OFFSET_X = 40;

    /** Höhe der Drohne über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int DRONE_HEIGHT = 150;

    /** Zielreichweite um die Figurmitte in Welteinheiten ({@value}). */
    private static final int TARGET_RANGE = 720;

    /** Tempo eines Drohnenschusses in Einheiten pro Sekunde ({@value}). */
    private static final int SHOT_SPEED = 900;

    /** Schaden eines Drohnenschusses ({@value}). */
    private static final int SHOT_DAMAGE = 9;

    /** Trefferradius eines Drohnenschusses in Welteinheiten ({@value}). */
    private static final int SHOT_RADIUS = 7;

    /** Lebensdauer eines Drohnenschusses in Sekunden ({@value}). */
    private static final double SHOT_LIFE_SECONDS = 1.2;

    /** Abklingzeit nach einer Salve in Sekunden ({@value}). */
    private static final double FIRE_INTERVAL_SECONDS = .42;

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
        if (p.abilities.droneTime <= 0) return;
        p.abilities.droneTime = Math.max(0, p.abilities.droneTime - dt);
        p.abilities.droneCooldown -= dt;
        if (p.abilities.droneCooldown > 0 || run.view().phase() != GameRun.Phase.RUNNING) return;
        double originX = p.x - p.facing * DRONE_OFFSET_X, originY = p.y - DRONE_HEIGHT;
        var targets =
                run.gridCache
                        .current()
                        .nearest(
                                p.x,
                                p.centerY(),
                                TARGET_RANGE,
                                1 + p.build.stats.extraProjectiles());
        for (var e : targets) {
            double angle = Math.atan2(e.centerY() - originY, e.x - originX);
            run.projectileSpawner.shoot(
                    Projectile.Kind.DRONE_SHOT,
                    true,
                    originX,
                    originY,
                    Math.cos(angle) * SHOT_SPEED,
                    Math.sin(angle) * SHOT_SPEED,
                    SHOT_DAMAGE,
                    SHOT_RADIUS,
                    SHOT_LIFE_SECONDS);
            p.abilities.droneCooldown = FIRE_INTERVAL_SECONDS;
        }
    }
}
