package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Räumliches Raster über die lebenden Gegner eines Raums. Treffer-, Explosions- und Suchabfragen
 * prüfen nur die Zellen in Reichweite statt aller Gegner; so bleiben auch Schwärme mit mehreren
 * hundert Gegnern pro Simulationsschritt günstig. Abfragen liefern Gegner in Spawn-Reihenfolge,
 * damit Zufallszüge und damit ganze Tauchgänge deterministisch bleiben.
 */
final class EnemyGrid {
    /** Kantenlänge einer Zelle in Welteinheiten. */
    static final double CELL = 160;

    /** Rand in Welteinheiten, um den das Raster links und oben über den Raum hinausreicht. */
    private static final int MARGIN = 200;

    /**
     * Rand beider Seiten zusammen in Welteinheiten ({@value}), um den das Raster breiter und höher
     * ist als der Raum; eigener Wert neben {@link #MARGIN}.
     */
    private static final int MARGIN_BOTH_SIDES = 400;

    /** Wert von {@link #built}, solange das Raster noch nie aufgebaut wurde ({@value}). */
    private static final int NEVER_BUILT = -1;

    private static final Comparator<Enemy> SPAWN_ORDER = Comparator.comparingLong(e -> e.id);
    private List<List<Enemy>> cells = newCells(1);
    private int columns = 1, rows = 1;

    /** Anzahl Gegner in der Liste beim letzten Aufbau. */
    int built = NEVER_BUILT;

    private final List<Enemy> candidates = new ArrayList<>();

    private static List<List<Enemy>> newCells(int count) {
        var result = new ArrayList<List<Enemy>>(count);
        for (int i = 0; i < count; i++) result.add(new ArrayList<>());
        return result;
    }

    /**
     * Baut das Raster neu auf. Unverwundbare und besiegte Gegner werden nicht eingetragen.
     *
     * @param enemies alle Gegner des Raums
     * @param width Raumbreite
     */
    void rebuild(List<Enemy> enemies, double width) {
        built = enemies.size();
        int needColumns = Math.max(1, (int) Math.ceil((width + MARGIN_BOTH_SIDES) / CELL));
        int needRows = (int) Math.ceil((GameRun.HEIGHT + MARGIN_BOTH_SIDES) / CELL);
        if (needColumns != columns || needRows != rows) {
            columns = needColumns;
            rows = needRows;
            cells = newCells(columns * rows);
        } else for (var cell : cells) cell.clear();
        for (var enemy : enemies)
            if (enemy.alive() && !enemy.untargetable())
                cells.get(index(enemy.x, enemy.centerY())).add(enemy);
    }

    private int column(double x) {
        return Math.max(0, Math.min(columns - 1, (int) Math.floor((x + MARGIN) / CELL)));
    }

    private int row(double y) {
        return Math.max(0, Math.min(rows - 1, (int) Math.floor((y + MARGIN) / CELL)));
    }

    private int index(double x, double y) {
        return row(y) * columns + column(x);
    }

    /**
     * Sammelt alle eingetragenen Gegner, deren Mittelpunkt in der Zellumgebung des Rechtecks liegt.
     * Die genaue Trefferprüfung bleibt beim Aufrufer.
     *
     * @param left linke Kante
     * @param top obere Kante
     * @param right rechte Kante
     * @param bottom untere Kante
     * @return neue Liste in Spawn-Reihenfolge
     */
    List<Enemy> query(double left, double top, double right, double bottom) {
        // Gegner sind höchstens ~200 Einheiten breit: eine Zelle Rand reicht für Überlappung.
        int firstColumn = column(left - CELL), lastColumn = column(right + CELL);
        int firstRow = row(top - CELL), lastRow = row(bottom + CELL);
        var result = new ArrayList<Enemy>();
        for (int r = firstRow; r <= lastRow; r++)
            for (int c = firstColumn; c <= lastColumn; c++)
                result.addAll(cells.get(r * columns + c));
        if (result.size() > 1) result.sort(SPAWN_ORDER);
        return result;
    }

    /**
     * @param x Mittelpunkt
     * @param y Mittelpunkt
     * @param radius Suchradius
     * @return Kandidaten im Quadrat um den Kreis
     */
    List<Enemy> around(double x, double y, double radius) {
        return query(x - radius, y - radius, x + radius, y + radius);
    }

    /**
     * Nächster Gegner zum Punkt innerhalb der Reichweite.
     *
     * @param x Punkt
     * @param y Punkt
     * @param range Reichweite
     * @param exclude auszulassender Gegner oder {@code null}
     * @return nächster Gegner oder {@code null}
     */
    Enemy nearest(double x, double y, double range, Enemy exclude) {
        Enemy best = null;
        double bestDistance = range;
        for (var enemy : around(x, y, range)) {
            if (enemy == exclude || !enemy.alive()) continue;
            double distance = Math.hypot(enemy.x - x, enemy.centerY() - y);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = enemy;
            }
        }
        return best;
    }

    /**
     * Die {@code count} nächsten Gegner innerhalb der Reichweite, nach Abstand sortiert.
     *
     * @param x Punkt
     * @param y Punkt
     * @param range Reichweite
     * @param count Höchstzahl
     * @return nächste Gegner
     */
    List<Enemy> nearest(double x, double y, double range, int count) {
        candidates.clear();
        for (var enemy : around(x, y, range))
            if (enemy.alive() && Math.hypot(enemy.x - x, enemy.centerY() - y) <= range)
                candidates.add(enemy);
        var sorted = candidates.toArray(new Enemy[0]);
        Arrays.sort(
                sorted,
                Comparator.comparingDouble((Enemy e) -> Math.hypot(e.x - x, e.centerY() - y))
                        .thenComparingLong(e -> e.id));
        return List.of(sorted).subList(0, Math.min(count, sorted.length));
    }

    /**
     * Leitet weiter an {@link SwarmSeparation#separate}.
     *
     * @param seconds Schrittweite
     */
    void separate(double seconds) {
        SwarmSeparation.separate(cells, seconds);
    }
}
