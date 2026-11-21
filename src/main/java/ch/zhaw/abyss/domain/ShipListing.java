package ch.zhaw.abyss.domain;

/**
 * Führt den Raumzustand Schlagseite: Takt, Warnung mit herabfallenden Trümmern und Neigung des
 * Bootes.
 *
 * <p>Muster: Information Expert (aus {@link GameRun} gelöst), Mitspieler {@link Hazard}.
 */
final class ShipListing {
    /** Taktlänge der Schlagseite in Sekunden. */
    private static final double LIST_CYCLE = 11;

    /** Sekunde im Takt, ab der das Boot knarzt und warnt. */
    private static final double LIST_WARNING_AT = 7.5;

    /** Sekunde im Takt, ab der das Boot krängt; die Krängung dauert bis zum Taktende. */
    private static final double LIST_TILT_AT = 9;

    private final GameRun run;

    /** Schlagseite: laufende Sekunden seit Raumbeginn; der Takt ergibt sich modulo LIST_CYCLE. */
    private double listClock;

    private int listSide = 1;

    ShipListing(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        listClock = 0;
        listSide = 1;
    }

    /** Schlagseite: Jeden Takt krängt das Boot einmal, vorher knarzt und warnt es. */
    void update(double dt) {
        double before = listClock % LIST_CYCLE;
        listClock += dt;
        double now = listClock % LIST_CYCLE;
        if (before < LIST_WARNING_AT && now >= LIST_WARNING_AT) {
            listSide = -listSide;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            listSide,
                            "LIST_WARN"));
            for (int i = 0; i < 3; i++) {
                double x = 200 + run.rng.nextDouble() * (run.layout().width() - 400);
                run.hazards.add(new Hazard(x, 110, Hazard.Kind.BARRAGE, -1.5, 1.9));
            }
        }
        if (before < LIST_TILT_AT && now >= LIST_TILT_AT)
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            listSide,
                            "LIST"));
    }

    /**
     * @return Neigung des Bootes -1 bis 1 während einer Krängung, sonst 0
     */
    double tilt() {
        if (run.room().condition() != RoomCondition.LIST || run.phase() != GameRun.Phase.RUNNING)
            return 0;
        double now = listClock % LIST_CYCLE;
        if (now >= LIST_TILT_AT)
            return listSide
                    * Math.sin((now - LIST_TILT_AT) / (LIST_CYCLE - LIST_TILT_AT) * Math.PI);
        if (now >= LIST_WARNING_AT) return listSide * .08 * Math.sin(now * 40);
        return 0;
    }
}
