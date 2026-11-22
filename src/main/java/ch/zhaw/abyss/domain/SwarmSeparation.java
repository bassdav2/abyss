package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Schiebt eng stehende Gegner derselben Rasterzelle auseinander, damit sich Horden auffächern statt
 * zu einem Punkt zu verschmelzen.
 *
 * <p>Nicht zuständig für das Raster ({@link EnemyGrid}) und für die Frage, welcher Gegner sich
 * schieben lässt ({@link Enemy#separable()}). Zustandslos: nur statische Bausteine, die die Lage
 * der übergebenen Gegner direkt versetzen, ohne Rücksicht auf Wände.
 *
 * <p>Muster: Pure Fabrication (trennt das Auseinanderschieben der Schwärme von den Abfragen des
 * Rasters), Mitspieler {@link EnemyGrid}, {@link Enemy}.
 */
final class SwarmSeparation {
    /** Kleinste Belegung einer Zelle, bei der es ein Paar zum Trennen gibt ({@value}). */
    private static final int PAIR_SIZE = 2;

    /**
     * Anteil der summierten Breiten zweier Gegner ({@value}); liegen ihre Mittelpunkte waagrecht
     * und senkrecht näher beieinander, stehen sie zu eng.
     */
    private static final double REACH_SHARE = .38;

    /** Höchsttempo des waagrechten Auseinanderschiebens in Welteinheiten je Sekunde ({@value}). */
    private static final int PUSH_PER_SECOND = 220;

    /** Höchsttempo des senkrechten Auseinanderschiebens in Welteinheiten je Sekunde ({@value}). */
    private static final int LIFT_PER_SECOND = 160;

    private SwarmSeparation() {}

    /**
     * Schiebt in jeder Zelle jedes zu eng stehende Paar auseinander. Verglichen werden nur Gegner
     * derselben Zelle, in der Reihenfolge der Zellen und ihrer Einträge. Im laufenden Schritt
     * besiegte Gegner stehen noch im Raster und schieben weiter mit.
     *
     * @param cells Zellen des Rasters mit ihren Gegnern in Eintragsreihenfolge
     * @param seconds Schrittweite in Sekunden
     */
    static void separate(List<List<Enemy>> cells, double seconds) {
        for (var cell : cells) {
            int count = cell.size();
            if (count < PAIR_SIZE) continue;
            // Bitgenau (V4): Indexschleifen halten die Reihenfolge der Paare fest.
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

    /**
     * Schiebt ein Paar auseinander, wenn sich der zweite Gegner schieben lässt, beide fliegen oder
     * beide laufen und ihre Mittelpunkte waagrecht wie senkrecht zu nah beieinander liegen. Jeder
     * weicht um die halbe Überlappung, begrenzt durch das Höchsttempo; fliegende Gegner weichen
     * zusätzlich senkrecht. Bei gleicher Lage entscheidet die Kennung über die Richtung.
     *
     * @param first Gegner mit dem kleineren Index in der Zelle; seine Schiebbarkeit hat der
     *     Aufrufer geprüft
     * @param second Gegner mit dem grösseren Index in der Zelle
     * @param seconds Schrittweite in Sekunden
     */
    private static void separatePair(Enemy first, Enemy second, double seconds) {
        if (!second.separable() || first.flying() != second.flying()) return;
        double dx = second.x - first.x, dy = second.centerY() - first.centerY();
        double reach = (first.width + second.width) * REACH_SHARE;
        if (Math.abs(dx) >= reach || Math.abs(dy) >= reach) return;
        double overlap = reach - Math.abs(dx);
        double push = Math.min(overlap, PUSH_PER_SECOND * seconds) * .5;
        double side = dx == 0 ? (first.id < second.id ? -1 : 1) : Math.signum(dx);
        first.x -= side * push;
        second.x += side * push;
        if (first.flying()) {
            double vertical = Math.min(reach - Math.abs(dy), LIFT_PER_SECOND * seconds) * .5;
            double up = dy == 0 ? (first.id < second.id ? -1 : 1) : Math.signum(dy);
            first.y -= up * vertical;
            second.y += up * vertical;
        }
    }
}
