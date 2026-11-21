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
     * @param seconds Schrittweite
     */
    static void separate(List<List<Enemy>> cells, double seconds) {
        for (var cell : cells) {
            int count = cell.size();
            if (count < 2) continue;
            for (int i = 0; i < count; i++) {
                var first = cell.get(i);
                if (!first.separable()) continue;
                for (int j = i + 1; j < count; j++) {
                    var second = cell.get(j);
                    separatePair(first, second, seconds);
                }
            }
        }
    }

    private static void separatePair(Enemy first, Enemy second, double seconds) {
        if (!second.separable() || first.flying() != second.flying()) return;
        double dx = second.x - first.x, dy = second.centerY() - first.centerY();
        double reach = (first.width + second.width) * .38;
        if (Math.abs(dx) >= reach || Math.abs(dy) >= reach) return;
        double overlap = reach - Math.abs(dx);
        double push = Math.min(overlap, 220 * seconds) * .5;
        double side = dx == 0 ? (first.id < second.id ? -1 : 1) : Math.signum(dx);
        first.x -= side * push;
        second.x += side * push;
        if (first.flying()) {
            double vertical = Math.min(reach - Math.abs(dy), 160 * seconds) * .5;
            double up = dy == 0 ? (first.id < second.id ? -1 : 1) : Math.signum(dy);
            first.y -= up * vertical;
            second.y += up * vertical;
        }
    }
}
