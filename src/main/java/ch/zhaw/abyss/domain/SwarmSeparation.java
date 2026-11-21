package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Schiebt eng stehende Gegner derselben Rasterzelle auseinander, damit sich Horden auffächern.
 *
 * <p>Muster: Pure Fabrication (aus {@link EnemyGrid} gelöst), Mitspieler {@link Enemy}.
 */
final class SwarmSeparation {
    private SwarmSeparation() {}

    /**
     * Stösst eng stehende Schwarmgegner auseinander, damit sich Horden auffächern statt zu einem
     * Punkt zu verschmelzen. Bosse, Geschütze und versteckte Gegner bleiben unberührt.
     *
     * @param cells Zellen des Rasters mit ihren Gegnern in Eintragsreihenfolge
     * @param dt Schrittweite
     */
    static void separate(List<List<Enemy>> cells, double dt) {
        for (var cell : cells) {
            int n = cell.size();
            if (n < 2) continue;
            for (int i = 0; i < n; i++) {
                var a = cell.get(i);
                if (!a.separable()) continue;
                for (int j = i + 1; j < n; j++) {
                    var b = cell.get(j);
                    if (!b.separable() || a.flying() != b.flying()) continue;
                    double dx = b.x - a.x, dy = b.centerY() - a.centerY();
                    double reach = (a.width + b.width) * .38;
                    if (Math.abs(dx) >= reach || Math.abs(dy) >= reach) continue;
                    double overlap = reach - Math.abs(dx);
                    double push = Math.min(overlap, 220 * dt) * .5;
                    double side = dx == 0 ? (a.id < b.id ? -1 : 1) : Math.signum(dx);
                    a.x -= side * push;
                    b.x += side * push;
                    if (a.flying()) {
                        double vertical = Math.min(reach - Math.abs(dy), 160 * dt) * .5;
                        double up = dy == 0 ? (a.id < b.id ? -1 : 1) : Math.signum(dy);
                        a.y -= up * vertical;
                        b.y += up * vertical;
                    }
                }
            }
        }
    }
}
