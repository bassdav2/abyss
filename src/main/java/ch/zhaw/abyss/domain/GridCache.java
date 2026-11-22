package ch.zhaw.abyss.domain;

/**
 * Hält das räumliche Raster der Gegner aktuell: unbedingter Aufbau zu Schrittbeginn, träger
 * Neuaufbau nach einer Markierung oder bei geänderter Gegnerzahl.
 *
 * <p>Nicht zuständig für die Abfragen des Rasters ({@link EnemyGrid}).
 *
 * <p>Muster: Pure Fabrication (trennt den Zeitpunkt des Neuaufbaus von den Abfragen des Rasters),
 * Mitspieler {@link EnemyGrid}.
 */
final class GridCache {
    /** Tauchgang, dessen Gegnerliste und Raumbreite das Raster bestimmen. */
    private final GameRun run;

    /** Raster der Gegner; dasselbe Exemplar über den ganzen Tauchgang. */
    private final EnemyGrid grid = new EnemyGrid();

    /**
     * Merker «Raster veraltet»: gesetzt beim Erzeugen und am Ende jedes Schritts, gelöscht mit
     * jedem Aufbau.
     */
    private boolean dirty = true;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    GridCache(GameRun run) {
        this.run = run;
    }

    /** Baut das Raster unbedingt neu auf; läuft zu Beginn jedes Schritts vor der Figur. */
    void rebuild() {
        grid.rebuild(run.enemies, run.view().layout().width());
        dirty = false;
    }

    /**
     * Markiert das Raster als veraltet; die nächste Abfrage über {@link #current()} baut neu. Läuft
     * am Ende jedes Schritts.
     */
    void invalidate() {
        dirty = true;
    }

    /**
     * Räumliches Raster der Gegner. Innerhalb eines Schritts gilt der Stand vom Schrittbeginn;
     * ändert sich die Gegnerliste oder wird ausserhalb eines Schritts abgefragt, wird neu gebaut.
     *
     * <p>Neu gebaut wird bei gesetztem Merker oder wenn die Gegnerliste eine andere Länge hat als
     * beim letzten Aufbau. Nach einem Neuaufbau mitten im Schritt enthält das Raster die Lage der
     * in diesem Schritt schon bewegten Gegner.
     *
     * @return aktuelles Raster
     */
    EnemyGrid current() {
        if (dirty || grid.built != run.enemies.size()) {
            grid.rebuild(run.enemies, run.view().layout().width());
            dirty = false;
        }
        return grid;
    }
}
