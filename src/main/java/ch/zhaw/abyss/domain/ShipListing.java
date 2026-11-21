package ch.zhaw.abyss.domain;

/**
 * Führt den Raumzustand Schlagseite: Takt, Warnung mit herabfallenden Trümmern und Neigung des
 * Bootes.
 *
 * <p>Muster: Information Expert (aus {@link GameRun} gelöst), Mitspieler {@link Hazard}.
 */
final class ShipListing {
    /** Taktlänge der Schlagseite in Sekunden. */
    private static final double PERIOD_SECONDS = 11;

    /** Sekunde im Takt, ab der das Boot knarzt und warnt. */
    private static final double WARNING_AT_SECONDS = 7.5;

    /** Sekunde im Takt, ab der das Boot krängt; die Krängung dauert bis zum Taktende. */
    private static final double TILT_AT_SECONDS = 9;

    /** Trümmer, die mit jeder Warnung von der Decke fallen. */
    private static final int DEBRIS_COUNT = 3;

    /** Mindestabstand der Mitte eines Trümmereinschlags zum linken Raumende in Welteinheiten. */
    private static final int DEBRIS_LEFT_MARGIN = 200;

    /**
     * Breite in Welteinheiten, um die der Streifen der Trümmereinschläge schmaler ist als der Raum.
     */
    private static final int DEBRIS_EXCLUDED_WIDTH = 400;

    /** Breite eines Trümmereinschlags in Welteinheiten. */
    private static final int DEBRIS_IMPACT_WIDTH = 110;

    /** Vorwarnzeit eines Trümmereinschlags in Sekunden. */
    private static final double DEBRIS_WARNING_SECONDS = 1.5;

    /** Lebenszeit eines Trümmereinschlags in Sekunden, die Vorwarnzeit eingerechnet. */
    private static final double DEBRIS_IMPACT_LIFE_SECONDS = 1.9;

    /** Grösste Neigung des Bootes beim Knarzen der Warnung, als Anteil der vollen Krängung. */
    private static final double CREAK_TILT_SHARE = .08;

    /** Kreisfrequenz des Knarzens in Radiant je Sekunde. */
    private static final int CREAK_RADIANS_PER_SECOND = 40;

    private final GameRun run;

    /**
     * Schlagseite: laufende Sekunden seit Raumbeginn; der Takt ergibt sich modulo PERIOD_SECONDS.
     */
    private double clockSeconds;

    private int side = 1;

    ShipListing(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        clockSeconds = 0;
        side = 1;
    }

    /** Schlagseite: Jeden Takt krängt das Boot einmal, vorher knarzt und warnt es. */
    void update(double seconds) {
        double before = clockSeconds % PERIOD_SECONDS;
        clockSeconds += seconds;
        double now = clockSeconds % PERIOD_SECONDS;
        if (before < WARNING_AT_SECONDS && now >= WARNING_AT_SECONDS) {
            side = -side;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            side,
                            "LIST_WARN"));
            for (int i = 0; i < DEBRIS_COUNT; i++) {
                double x =
                        DEBRIS_LEFT_MARGIN
                                + run.rng.nextDouble()
                                        * (run.layout().width() - DEBRIS_EXCLUDED_WIDTH);
                run.hazards.add(
                        new Hazard(
                                x,
                                DEBRIS_IMPACT_WIDTH,
                                Hazard.Kind.BARRAGE,
                                -DEBRIS_WARNING_SECONDS,
                                DEBRIS_IMPACT_LIFE_SECONDS));
            }
        }
        if (before < TILT_AT_SECONDS && now >= TILT_AT_SECONDS)
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            side,
                            "LIST"));
    }

    /**
     * @return Neigung des Bootes -1 bis 1 während einer Krängung, sonst 0
     */
    double tilt() {
        if (run.room().condition() != RoomCondition.LIST || run.phase() != GameRun.Phase.RUNNING)
            return 0;
        double now = clockSeconds % PERIOD_SECONDS;
        if (now >= TILT_AT_SECONDS)
            return side
                    * Math.sin(
                            (now - TILT_AT_SECONDS) / (PERIOD_SECONDS - TILT_AT_SECONDS) * Math.PI);
        if (now >= WARNING_AT_SECONDS)
            return side * CREAK_TILT_SHARE * Math.sin(now * CREAK_RADIANS_PER_SECOND);
        return 0;
    }
}
