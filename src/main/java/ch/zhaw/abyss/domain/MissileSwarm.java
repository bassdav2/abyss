package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Raketenschwarm: feuert im Takt einen Fächer zielsuchender Minitorpedos.
 *
 * <p>Muster: Information Expert (Salventakt; aus {@link Arsenal} gelöst), Mitspieler {@link
 * Arsenal}.
 */
final class MissileSwarm {
    /** Abstand der Salven in Sekunden ({@value}). */
    private static final double LAUNCH_INTERVAL_SECONDS = 1.2;

    /** Minitorpedos je Salve ohne Zusatzgeschosse ({@value}). */
    private static final int MISSILE_BASE_COUNT = 6;

    /** Winkel zwischen benachbarten Minitorpedos in Radiant ({@value}). */
    private static final double FAN_STEP_RADIANS = .32;

    /** Höhe des Abschusspunkts über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int LAUNCH_HEIGHT = 90;

    /** Tempo eines Minitorpedos in Einheiten pro Sekunde ({@value}). */
    private static final int MISSILE_SPEED = 520;

    /** Schaden eines Minitorpedos ({@value}). */
    private static final int MISSILE_DAMAGE = 26;

    /** Trefferradius eines Minitorpedos in Welteinheiten ({@value}). */
    private static final int MISSILE_RADIUS = 9;

    /** Lebensdauer eines Minitorpedos in Sekunden ({@value}). */
    private static final double MISSILE_LIFE_SECONDS = 2.4;

    /** Flugzeit bis zum Beginn der Zielsuche in Sekunden ({@value}). */
    private static final double STEER_START_SECONDS = .15;

    /** Explosionsradius vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int EXPLOSION_RADIUS = 90;

    /** Höhe des Ereignisankers über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_HEIGHT = 90;

    private final GameRun run;

    /** Sekunden bis zur nächsten Salve; beginnt bei 0, die erste Salve fällt also sofort. */
    private double missileTime;

    /**
     * Merkt sich den Tauchgang; die Figur wird bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    MissileSwarm(GameRun run) {
        this.run = run;
    }

    /**
     * Zählt den Takt herunter und feuert bei Ablauf; läuft nur mit dem Upgrade.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var p = run.player;
        if (p.build.stacks(Item.MISSILE_SWARM) > 0) {
            missileTime -= dt;
            if (missileTime <= 0) {
                missileTime = LAUNCH_INTERVAL_SECONDS;
                launch(p);
            }
        }
    }

    /** Raketenschwarm: zielsuchende Minitorpedos fächern über der Figur auf. */
    private void launch(Player p) {
        int count = MISSILE_BASE_COUNT + p.build.stats.extraProjectiles();
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + (i - (count - 1) / 2.0) * FAN_STEP_RADIANS;
            var missile =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.MISSILE,
                            true,
                            p.x,
                            p.y - LAUNCH_HEIGHT,
                            Math.cos(angle) * MISSILE_SPEED,
                            Math.sin(angle) * MISSILE_SPEED,
                            MISSILE_DAMAGE,
                            MISSILE_RADIUS,
                            MISSILE_LIFE_SECONDS);
            missile.homing = true;
            missile.steerStart = STEER_START_SECONDS;
            missile.explosionRadius = EXPLOSION_RADIUS * p.build.stats.area();
        }
        run.emit(GameEvent.at(GameEvent.Type.TORPEDO, p.x, p.y - EVENT_HEIGHT));
    }
}
