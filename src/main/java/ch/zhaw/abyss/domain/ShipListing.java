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
        if (now >= LIST_WARNING_AT)
            return listSide * CREAK_TILT_SHARE * Math.sin(now * CREAK_RADIANS_PER_SECOND);
        return 0;
    }
}
