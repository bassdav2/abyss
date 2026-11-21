package ch.zhaw.abyss.domain;

/**
 * Lässt die Warnlinien der Lichtlanzen ablaufen und feuert fällige Lanzen als Geschosse ab.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Lance}.
 */
final class LanceLauncher {
    /** Höchstzahl gleichzeitig wartender Lichtlanzen; weitere werden verworfen. */
    private static final int MAX_LANCES = 400;

    /** Radius des Geschosses einer abgefeuerten Lanze in Welteinheiten. */
    private static final int SHOT_RADIUS = 11;

    /** Lebenszeit des Geschosses einer abgefeuerten Lanze in Sekunden. */
    private static final double SHOT_LIFE_SECONDS = 2.6;

    private final GameRun run;

    LanceLauncher(GameRun run) {
        this.run = run;
    }

    /**
     * Setzt eine Lichtlanze mit Warnlinie.
     *
     * @param lance Lanze
     */
    void queue(Lance lance) {
        if (run.lances.size() < MAX_LANCES) run.lances.add(lance);
    }

    /** Lässt Warnlinien ablaufen und feuert fällige Lanzen ab. */
    void update(double dt) {
        for (int i = 0; i < run.lances.size(); i++) {
            var l = run.lances.get(i);
            l.delay -= dt;
            if (l.delay > 0) continue;
            double vx = Math.cos(l.angle) * l.speed, vy = Math.sin(l.angle) * l.speed;
            var shot =
                    run.shoot(
                            Projectile.Kind.LANCE,
                            false,
                            l.x,
                            l.y,
                            vx,
                            vy,
                            l.damage,
                            SHOT_RADIUS,
                            SHOT_LIFE_SECONDS);
            shot.style = l.style;
            shot.hue = l.hue;
        }
        if (run.lances.removeIf(l -> l.delay <= 0))
            run.emit(GameEvent.at(GameEvent.Type.SHOT, run.player.x, run.player.centerY()));
    }
}
