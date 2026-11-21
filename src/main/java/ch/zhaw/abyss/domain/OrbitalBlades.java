package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Kreiselmesser: Klingen kreisen um die Figur und treffen Gegner in festem Abstand;
 * mit dem Klingensturm dreht ein zweiter Ring gegenläufig und Klingen lösen sich im Takt.
 *
 * <p>Trefferliste und Sturmtakt sind Felder von {@link Player}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link Combat}.
 */
final class OrbitalBlades {
    /** Umlaufgeschwindigkeit der Kreiselmesser in Radiant pro Sekunde. */
    static final double ORBIT_SPEED = 3.4;

    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; Figur und Raster werden bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    OrbitalBlades(GameRun run) {
        this.run = run;
    }

    /**
     * @param p Figur
     * @return Bahnradius der Kreiselmesser
     */
    static double orbitRadius(Player p) {
        return (95 + 10 * Math.min(12, orbitalCount(p))) * p.stats.area();
    }

    /**
     * @param p Figur
     * @return Kreiselmesser aus Modulen und Laufbahn
     */
    static int orbitalCount(Player p) {
        return p.stacks(Item.ORBITAL) + p.meta.orbitals() + (storm(p) ? 6 : 0);
    }

    private static boolean storm(Player p) {
        return p.stacks(Item.STORM_BLADES) > 0;
    }

    /**
     * Positionen der Kreiselmesser als Paare (x, y).
     *
     * @param time Tauchzeit
     * @return Koordinaten, leer ohne Kreiselmesser
     */
    double[] orbitals(double time) {
        var p = run.player;
        int count = orbitalCount(p);
        var result = new double[count * 2];
        double radius = orbitRadius(p);
        // Klingensturm: ein zweiter, weiterer Ring dreht gegenläufig.
        int inner = storm(p) ? (count + 1) / 2 : count;
        for (int i = 0; i < count; i++) {
            boolean outer = i >= inner;
            int ring = outer ? count - inner : inner;
            int slot = outer ? i - inner : i;
            double angle =
                    time * ORBIT_SPEED * (outer ? -1.25 : 1)
                            + slot * Math.PI * 2 / Math.max(1, ring);
            double r = radius * (outer ? 1.6 : 1);
            result[i * 2] = p.x + Math.cos(angle) * r;
            result[i * 2 + 1] = p.centerY() + Math.sin(angle) * r * .7;
        }
        return result;
    }

    /**
     * Trifft Gegner an den Klingen, jeden höchstens einmal je Trefferabstand, und lässt mit dem
     * Klingensturm im Takt Klingen davonfliegen; läuft nur mit Kreiselmessern.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var p = run.player;
        int orbitals = orbitalCount(p);
        if (orbitals > 0) {
            var blades = orbitals(run.elapsed());
            double reach = 34 * p.stats.area();
            for (int i = 0; i < blades.length; i += 2) {
                double bx = blades[i], by = blades[i + 1];
                for (var e : run.grid().around(bx, by, reach + 100)) {
                    if (!e.alive() || e.untargetable()) continue;
                    if (Math.abs(e.x - bx) > reach + e.width / 2
                            || Math.abs(e.centerY() - by) > reach + e.height / 2) continue;
                    double last = p.orbitHits.getOrDefault(e.id, -9.0);
                    if (run.elapsed() - last < .35) continue;
                    p.orbitHits.put(e.id, run.elapsed());
                    run.combat.hitEnemy(e, storm(p) ? 36 : 12, Combat.Source.ORBIT, 140, p.x);
                }
            }
            if (p.orbitHits.size() > 2400) p.orbitHits.clear();
            if (storm(p)) {
                p.stormTime -= dt;
                if (p.stormTime <= 0) {
                    p.stormTime = .9;
                    for (int i = 0; i < blades.length; i += 4) fling(blades[i], blades[i + 1]);
                }
            }
        }
    }

    /** Klingensturm: eine Kreiselklinge löst sich und fliegt nach aussen. */
    private void fling(double bx, double by) {
        var p = run.player;
        double angle = Math.atan2(by - p.centerY(), bx - p.x);
        var blade =
                run.shoot(
                        Projectile.Kind.BLADE,
                        true,
                        bx,
                        by,
                        Math.cos(angle) * 760,
                        Math.sin(angle) * 760,
                        20,
                        22 * p.stats.area(),
                        .55);
        blade.pierce = 4;
        blade.knockback = 120;
    }
}
