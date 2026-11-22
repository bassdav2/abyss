package ch.zhaw.abyss.domain;

/**
 * Nimmt Lichtlanzen an, lässt ihre Warnlinien ablaufen und feuert fällige Lanzen als Geschosse ab.
 *
 * <p>Die Liste der wartenden Lanzen bleibt in {@link GameRun}; Raumwechsel und Raumabschluss leeren
 * sie dort.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Lance}, {@link
 * Projectile}.
 */
final class LanceLauncher {
    /** Höchstzahl gleichzeitig wartender Lichtlanzen; weitere werden verworfen. */
    private static final int MAX_LANCES = 400;

    /** Radius des Geschosses einer abgefeuerten Lanze in Welteinheiten. */
    private static final int SHOT_RADIUS = 11;

    /** Lebenszeit des Geschosses einer abgefeuerten Lanze in Sekunden. */
    private static final double SHOT_LIFE_SECONDS = 2.6;

    /** Tauchgang, dessen wartende Lanzen ablaufen und über den die Geschosse entstehen. */
    private final GameRun run;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    LanceLauncher(GameRun run) {
        this.run = run;
    }

    /**
     * Setzt eine Lichtlanze mit Warnlinie. Warten schon {@value #MAX_LANCES} Lanzen, wird sie
     * verworfen.
     *
     * @param lance Lanze
     */
    void queue(Lance lance) {
        if (run.lances.size() < MAX_LANCES) run.lances.add(lance);
    }

    /**
     * Lässt Warnlinien ablaufen und feuert fällige Lanzen ab.
     *
     * <p>Jede fällige Lanze verbraucht über {@link ProjectileSpawner#shoot} eine Kennung, auch wenn
     * das Geschoss wegen der Obergrenze feindlicher Geschosse verworfen wird. Wurde mindestens eine
     * Lanze abgefeuert, meldet {@link GameEvent.Type#SHOT} einmal am Ort der Figur.
     *
     * @param seconds Schrittweite in Sekunden
     */
    void update(double seconds) {
        // Bitgenau (V4): Indexschleife in Listenreihenfolge; sie bestimmt die Folge der Kennungen.
        for (int i = 0; i < run.lances.size(); i++) {
            var lance = run.lances.get(i);
            lance.delay -= seconds;
            if (lance.delay > 0) continue;
            double vx = Math.cos(lance.angle) * lance.speed,
                    vy = Math.sin(lance.angle) * lance.speed;
            var shot =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.LANCE,
                            false,
                            lance.x,
                            lance.y,
                            vx,
                            vy,
                            lance.damage,
                            SHOT_RADIUS,
                            SHOT_LIFE_SECONDS);
            shot.style = lance.style;
            shot.hue = lance.hue;
        }
        if (run.lances.removeIf(lance -> lance.delay <= 0))
            run.emit(GameEvent.at(GameEvent.Type.SHOT, run.player.x, run.player.centerY()));
    }
}
