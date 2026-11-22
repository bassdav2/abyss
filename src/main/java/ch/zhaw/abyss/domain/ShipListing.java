package ch.zhaw.abyss.domain;

/**
 * Führt den Raumzustand Schlagseite: Takt, Warnung mit herabfallenden Trümmern und Neigung des
 * Bootes.
 *
 * <p>Muster: Information Expert (Takt und Neigungsseite der Schlagseite), Mitspieler {@link
 * Hazard}.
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

    /** Tauchgang, dessen Raum, Phase, Figur, Zufallsstrom und Gefahren die Schlagseite nutzt. */
    private final GameRun run;

    /**
     * Sekunden der Schlagseite seit Raumbeginn; zählt nur im laufenden Raum mit diesem Zustand. Der
     * Takt ergibt sich modulo {@link #PERIOD_SECONDS}.
     */
    private double clockSeconds;

    /** Seite der nächsten oder laufenden Krängung: 1 oder -1; wechselt mit jeder Warnung. */
    private int side = 1;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    ShipListing(GameRun run) {
        this.run = run;
    }

    /** Stellt Uhr und Seite der Schlagseite für den neu betretenen Raum zurück. */
    void enterRoom() {
        clockSeconds = 0;
        side = 1;
    }

    /**
     * Zählt die Uhr der Schlagseite: Jeden Takt krängt das Boot einmal, vorher knarzt und warnt es.
     *
     * <p>Beim Überschreiten der Warnzeit wechselt die Seite, {@link GameEvent.Type#MACHINE} meldet
     * «LIST_WARN» und {@value #DEBRIS_COUNT} Trümmer fallen (je ein Zufallszug für die Position).
     * Beim Überschreiten der Krängzeit meldet {@link GameEvent.Type#MACHINE} «LIST». Der Betrag
     * beider Ereignisse ist die Seite. Der Aufrufer ruft nur im laufenden Raum mit Schlagseite.
     *
     * @param seconds Schrittweite in Sekunden
     */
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
                                        * (run.view().layout().width() - DEBRIS_EXCLUDED_WIDTH);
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
     * Liefert die Neigung des Bootes: während der Krängung ein Sinusbogen zur laufenden Seite,
     * während der Warnung ein schwaches Knarzen, sonst 0.
     *
     * @return Neigung -1 bis 1; 0 ausserhalb eines laufenden Raums mit Schlagseite
     */
    double tilt() {
        if (run.view().room().condition() != RoomCondition.LIST
                || run.view().phase() != GameRun.Phase.RUNNING) return 0;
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
