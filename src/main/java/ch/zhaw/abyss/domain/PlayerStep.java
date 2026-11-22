package ch.zhaw.abyss.domain;

/**
 * Führt den Schritt der spielenden Figur in fester Folge aus und lässt ihre Zustände ablaufen.
 *
 * <p>Nicht zuständig für die Regeln der Teilschritte: Bewegung ({@link PlayerMotor}), Angriffe und
 * Begleitdrohne ({@link Arsenal}), Medkit ({@link MedkitUse}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link PlayerMotor}, {@link
 * Arsenal}. Zustandslos.
 */
final class PlayerStep {
    /**
     * Tempo in Welteinheiten je Sekunde, über dem die Animationsuhr der Figur im vollen Takt läuft.
     */
    private static final int MOVING_SPEED_THRESHOLD = 1;

    /** Faktor auf den Takt der Animationsuhr, solange die Figur steht (1 = unverändert). */
    private static final double IDLE_ANIMATION_FACTOR = .6;

    /** Nur statische Anwendung; keine Exemplare. */
    private PlayerStep() {}

    /**
     * Lässt die Zustände der Figur ablaufen; ihr Brand zieht Leben nur ab, solange der Raum läuft,
     * und nie unter 0. Gerufen von {@link GameRun#update} vor dem Schritt der Figur.
     *
     * @param run laufender Tauchgang
     * @param seconds Schrittweite in Sekunden
     */
    static void updateStatuses(GameRun run, double seconds) {
        double burn = run.player.statuses.update(seconds);
        if (burn > 0 && run.phase == GameRun.Phase.RUNNING)
            run.player.health = Math.max(0, run.player.health - burn);
    }

    /**
     * Schritt der Figur. Bitgenau (V27), in dieser Folge: Gegner-Raster unbedingt neu aufbauen,
     * Medkit auf Tastendruck, Zeitgeber, Begleitdrohne, Bewegung, Angriffe, dauerhafte Werkzeuge
     * gegen Schwärme (nur solange der Raum läuft), Animationsuhr.
     *
     * @param run laufender Tauchgang
     * @param seconds Schrittweite in Sekunden
     * @param input Eingaben dieses Schritts
     */
    static void update(GameRun run, double seconds, InputFrame input) {
        run.gridCache.rebuild();
        if (input.heal()) run.useRepairKit();
        run.motor.tick(seconds);
        run.arsenal.updateDrone(seconds);
        run.motor.move(seconds, input);
        run.arsenal.update(seconds, input);
        if (run.phase == GameRun.Phase.RUNNING) run.arsenal.updateHordeWeapons(seconds);
        run.player.animationTime +=
                seconds
                        * (Math.abs(run.player.vx) > MOVING_SPEED_THRESHOLD
                                ? 1
                                : IDLE_ANIMATION_FACTOR);
    }
}
