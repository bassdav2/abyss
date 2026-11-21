package ch.zhaw.abyss.domain;

/**
 * Hält das räumliche Raster der Gegner aktuell: unbedingter Aufbau zu Schrittbeginn, träger
 * Neuaufbau nach einer Markierung oder bei geänderter Gegnerzahl.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link EnemyGrid}.
 */
final class GridCache {
    private final GameRun run;
    private final EnemyGrid grid = new EnemyGrid();
    private boolean gridDirty = true;

    GridCache(GameRun run) {
        this.run = run;
    }

    void rebuild() {
        grid.rebuild(run.enemies, run.layout().width());
        gridDirty = false;
    }

    void invalidate() {
        gridDirty = true;
    }

    /**
     * Räumliches Raster der Gegner. Innerhalb eines Schritts gilt der Stand vom Schrittbeginn;
     * ändert sich die Gegnerliste oder wird ausserhalb eines Schritts abgefragt, wird neu gebaut.
     *
     * @return aktuelles Raster
     */
    EnemyGrid current() {
        if (gridDirty || grid.built != run.enemies.size()) {
            grid.rebuild(run.enemies, run.layout().width());
            gridDirty = false;
        }
        return grid;
    }
}
