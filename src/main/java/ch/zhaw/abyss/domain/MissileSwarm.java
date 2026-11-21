package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Raketenschwarm: feuert im Takt einen Fächer zielsuchender Minitorpedos.
 *
 * <p>Der Takt ist ein Feld von {@link Player}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link Arsenal}.
 */
final class MissileSwarm {
    private final GameRun run;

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
        if (p.stacks(Item.MISSILE_SWARM) > 0) {
            p.missileTime -= dt;
            if (p.missileTime <= 0) {
                p.missileTime = 1.2;
                launch(p);
            }
        }
    }

    /** Raketenschwarm: zielsuchende Minitorpedos fächern über der Figur auf. */
    private void launch(Player p) {
        int count = 6 + p.stats.extraProjectiles();
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + (i - (count - 1) / 2.0) * .32;
            var missile =
                    run.shoot(
                            Projectile.Kind.MISSILE,
                            true,
                            p.x,
                            p.y - 90,
                            Math.cos(angle) * 520,
                            Math.sin(angle) * 520,
                            26,
                            9,
                            2.4);
            missile.homing = true;
            missile.steerStart = .15;
            missile.explosionRadius = 90 * p.stats.area();
        }
        run.emit(GameEvent.at(GameEvent.Type.TORPEDO, p.x, p.y - 90));
    }
}
