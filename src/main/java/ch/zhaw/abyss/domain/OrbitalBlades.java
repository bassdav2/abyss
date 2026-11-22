package ch.zhaw.abyss.domain;

import java.util.HashMap;
import java.util.Map;

/**
 * Dauerwerkzeug Kreiselmesser: Klingen kreisen um die Figur und treffen Gegner in festem Abstand;
 * mit dem Klingensturm dreht ein zweiter Ring gegenläufig und Klingen lösen sich im Takt.
 *
 * <p>Muster: Information Expert (Trefferliste und Sturmtakt), Mitspieler {@link Combat}.
 */
final class OrbitalBlades {
    /** Grundradius der Bahn vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int BASE_RADIUS = 95;

    /** Zuwachs des Bahnradius je Kreiselmesser in Welteinheiten ({@value}). */
    private static final int RADIUS_PER_BLADE = 10;

    /** Höchstzahl der Kreiselmesser, die den Bahnradius vergrössern ({@value}). */
    private static final int RADIUS_BLADE_CAP_COUNT = 12;

    /** Zusätzliche Kreiselmesser durch den Klingensturm ({@value}). */
    private static final int STORM_BLADE_COUNT = 6;

    /** Umlauffaktor des äusseren Rings, gegenläufig und schneller ({@value}). */
    private static final double OUTER_RING_SPEED_FACTOR = -1.25;

    /** Faktor auf den Bahnradius für den äusseren Ring ({@value}). */
    private static final double OUTER_RING_RADIUS_FACTOR = 1.6;

    /** Stauchung der Bahn in der Senkrechten ({@value}). */
    private static final double VERTICAL_SQUASH_FACTOR = .7;

    /** Trefferreichweite einer Klinge vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int BLADE_REACH = 34;

    /** Zuschlag auf die Reichweite für die Rastersuche in Welteinheiten ({@value}). */
    private static final int GRID_SEARCH_MARGIN = 100;

    /** Einträge je Klinge im Koordinatenfeld, x und y ({@value}). */
    private static final int COORDINATES_PER_BLADE = 2;

    /** Tauchzeit, die für einen noch nie getroffenen Gegner gilt, in Sekunden ({@value}). */
    private static final double NEVER_HIT_AT_SECONDS = -9.0;

    /** Mindestabstand zweier Treffer am selben Gegner in Sekunden ({@value}). */
    private static final double HIT_INTERVAL_SECONDS = .35;

    /** Schaden einer Klinge mit dem Klingensturm ({@value}). */
    private static final int STORM_BLADE_DAMAGE = 36;

    /** Schaden einer Klinge ({@value}). */
    private static final int BLADE_DAMAGE = 12;

    /** Rückstoss einer Klinge in Welteinheiten je Sekunde ({@value}). */
    private static final int BLADE_KNOCKBACK = 140;

    /** Grösse der Trefferliste, ab der sie geleert wird ({@value}). */
    private static final int HIT_MEMORY_LIMIT_COUNT = 2400;

    /** Abstand der Klingenwürfe des Klingensturms in Sekunden ({@value}). */
    private static final double STORM_FLING_INTERVAL_SECONDS = .9;

    /** Schrittweite im Koordinatenfeld beim Klingenwurf: jede zweite Klinge fliegt ({@value}). */
    private static final int FLING_STRIDE = 4;

    /** Tempo einer geworfenen Klinge in Welteinheiten je Sekunde ({@value}). */
    private static final int FLUNG_BLADE_SPEED = 760;

    /** Schaden einer geworfenen Klinge ({@value}). */
    private static final int FLUNG_BLADE_DAMAGE = 20;

    /** Trefferradius einer geworfenen Klinge vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int FLUNG_BLADE_RADIUS = 22;

    /** Lebensdauer einer geworfenen Klinge in Sekunden ({@value}). */
    private static final double FLUNG_BLADE_LIFE_SECONDS = .55;

    /** Gegner, die eine geworfene Klinge durchschlägt ({@value}). */
    private static final int FLUNG_BLADE_PIERCE_COUNT = 4;

    /** Rückstoss einer geworfenen Klinge in Welteinheiten je Sekunde ({@value}). */
    private static final int FLUNG_BLADE_KNOCKBACK = 120;

    /** Umlaufgeschwindigkeit der Kreiselmesser in Radiant pro Sekunde ({@value}). */
    static final double ORBIT_RADIANS_PER_SECOND = 3.4;

    private final GameRun run;

    /** Letzter Treffer der Kreiselmesser je Gegnerkennung, als Tauchzeit in Sekunden. */
    private final Map<Long, Double> orbitHits = new HashMap<>();

    /** Sekunden bis zum nächsten Klingenwurf des Klingensturms; beginnt bei 0. */
    private double stormTime;

    /**
     * Merkt sich den Tauchgang; Figur und Raster werden bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    OrbitalBlades(GameRun run) {
        this.run = run;
    }

    /**
     * Bahnradius der Kreiselmesser: wächst mit ihrer Zahl bis zur Obergrenze und mit dem
     * Flächenfaktor.
     *
     * @param p Figur
     * @return Bahnradius des inneren Rings in Welteinheiten
     */
    static double orbitRadius(Player p) {
        return (BASE_RADIUS + RADIUS_PER_BLADE * Math.min(RADIUS_BLADE_CAP_COUNT, orbitalCount(p)))
                * p.build.stats.area();
    }

    /**
     * Zahl der Kreiselmesser aus Upgrade-Stufen, Talenten und Klingensturm.
     *
     * @param p Figur
     * @return Kreiselmesser aus Upgrades und Talenten, 0 ohne Kreiselmesser
     */
    static int orbitalCount(Player p) {
        return p.build.stacks(Item.ORBITAL)
                + p.build.meta.orbitals()
                + (storm(p) ? STORM_BLADE_COUNT : 0);
    }

    /**
     * Ob der Klingensturm wirkt.
     *
     * @param p Figur
     * @return {@code true} ab einer Stufe des Klingensturms
     */
    private static boolean storm(Player p) {
        return p.build.stacks(Item.STORM_BLADES) > 0;
    }

    /**
     * Positionen der Kreiselmesser als Paare (x, y).
     *
     * @param time Tauchzeit in Sekunden
     * @return Koordinaten in Welteinheiten, je Klinge x und y; leer ohne Kreiselmesser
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
                    time * ORBIT_RADIANS_PER_SECOND * (outer ? OUTER_RING_SPEED_FACTOR : 1)
                            + slot * Math.PI * 2 / Math.max(1, ring);
            double r = radius * (outer ? OUTER_RING_RADIUS_FACTOR : 1);
            result[i * 2] = p.x + Math.cos(angle) * r;
            result[i * 2 + 1] = p.centerY() + Math.sin(angle) * r * VERTICAL_SQUASH_FACTOR;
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
            var blades = orbitals(run.view().elapsed());
            double reach = BLADE_REACH * p.build.stats.area();
            for (int i = 0; i < blades.length; i += COORDINATES_PER_BLADE) {
                double bx = blades[i], by = blades[i + 1];
                for (var e : run.gridCache.current().around(bx, by, reach + GRID_SEARCH_MARGIN)) {
                    if (!e.alive() || e.untargetable()) continue;
                    if (Math.abs(e.x - bx) > reach + e.width / 2
                            || Math.abs(e.centerY() - by) > reach + e.height / 2) continue;
                    double last = orbitHits.getOrDefault(e.id, NEVER_HIT_AT_SECONDS);
                    if (run.view().elapsed() - last < HIT_INTERVAL_SECONDS) continue;
                    orbitHits.put(e.id, run.view().elapsed());
                    run.combat.hitEnemy(
                            e,
                            storm(p) ? STORM_BLADE_DAMAGE : BLADE_DAMAGE,
                            Combat.Source.ORBIT,
                            BLADE_KNOCKBACK,
                            p.x);
                }
            }
            if (orbitHits.size() > HIT_MEMORY_LIMIT_COUNT) orbitHits.clear();
            if (storm(p)) {
                stormTime -= dt;
                if (stormTime <= 0) {
                    stormTime = STORM_FLING_INTERVAL_SECONDS;
                    for (int i = 0; i < blades.length; i += FLING_STRIDE)
                        fling(blades[i], blades[i + 1]);
                }
            }
        }
    }

    /**
     * Klingensturm: eine Kreiselklinge löst sich und fliegt von der Figur weg nach aussen;
     * verbraucht eine Kennung.
     *
     * @param bx x-Lage der Klinge in Welteinheiten
     * @param by y-Lage der Klinge in Welteinheiten
     */
    private void fling(double bx, double by) {
        var p = run.player;
        double angle = Math.atan2(by - p.centerY(), bx - p.x);
        var blade =
                run.projectileSpawner.shoot(
                        Projectile.Kind.BLADE,
                        true,
                        bx,
                        by,
                        Math.cos(angle) * FLUNG_BLADE_SPEED,
                        Math.sin(angle) * FLUNG_BLADE_SPEED,
                        FLUNG_BLADE_DAMAGE,
                        FLUNG_BLADE_RADIUS * p.build.stats.area(),
                        FLUNG_BLADE_LIFE_SECONDS);
        blade.pierce = FLUNG_BLADE_PIERCE_COUNT;
        blade.knockback = FLUNG_BLADE_KNOCKBACK;
    }
}
