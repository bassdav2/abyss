package ch.zhaw.abyss.domain;

/**
 * Takt einer Anlage, die periodisch warnt und wirkt. Die Zeit im Takt liefert {@link
 * Fixture#phase()}; sie bleibt stets kleiner als die Taktlänge.
 *
 * <p>Nicht vereinheitlicht mit dem Rhythmus der Gefahren ({@link HazardRhythm}): hier rechnet der
 * Takt mit {@code floorMod} in ganzen Millisekunden und verträgt negative Startzeiten.
 *
 * <p>Datentabelle: eine Zeile je Anlagenart mit Takt (Wind, Presse, Laser); verwendet von {@link
 * Fixture.Kind}.
 *
 * @param length Taktlänge in Sekunden
 * @param warningAt Beginn der Warnung im Takt in Sekunden
 * @param activeAt Beginn der Wirkung im Takt in Sekunden, zugleich Ende der Warnung
 * @param activeUntil Ende der Wirkung im Takt in Sekunden
 */
record FixtureCycle(double length, double warningAt, double activeAt, double activeUntil) {
    /** Taktlänge der Presse in Sekunden. */
    private static final double PRESS_CYCLE_LENGTH_SECONDS = 4.4;

    /** Taktlänge des Windes in Sekunden. */
    private static final double FAN_CYCLE_LENGTH_SECONDS = 7;

    /** Taktlänge des Lasers in Sekunden. */
    private static final double LASER_CYCLE_LENGTH_SECONDS = 5;

    /** Beginn der Warnung des Windes im Takt in Sekunden. */
    private static final int FAN_WARNING_AT_SECONDS = 3;

    /** Beginn der Wirkung des Windes im Takt in Sekunden; er wirkt bis zum Taktende. */
    private static final int FAN_ACTIVE_AT_SECONDS = 4;

    /** Beginn der Warnung der Presse im Takt in Sekunden. */
    private static final double PRESS_WARNING_AT_SECONDS = 2.5;

    /** Beginn des Schlags der Presse im Takt in Sekunden. */
    static final double PRESS_STRIKE_AT_SECONDS = 3.3;

    /** Ende des Schlags der Presse im Takt in Sekunden; der Stempel ist dann unten. */
    static final double PRESS_STRIKE_UNTIL_SECONDS = 3.55;

    /** Beginn der Warnung des Lasers im Takt in Sekunden. */
    private static final int LASER_WARNING_AT_SECONDS = 2;

    /** Beginn der Wirkung des Lasers im Takt in Sekunden; er wirkt bis zum Taktende. */
    private static final double LASER_ACTIVE_AT_SECONDS = 2.6;

    /** Millisekunden je Sekunde; der Takt rechnet in ganzen Millisekunden. */
    private static final int MILLISECONDS_PER_SECOND = 1000;

    /** {@link #MILLISECONDS_PER_SECOND} als Gleitkommazahl für die Rückrechnung in Sekunden. */
    private static final double MILLISECONDS_PER_SECOND_D = MILLISECONDS_PER_SECOND;

    /** Takt des Windes: Warnung ab 3 s, Wirkung ab 4 s bis zum Taktende. */
    static final FixtureCycle FAN =
            new FixtureCycle(
                    FAN_CYCLE_LENGTH_SECONDS,
                    FAN_WARNING_AT_SECONDS,
                    FAN_ACTIVE_AT_SECONDS,
                    FAN_CYCLE_LENGTH_SECONDS);

    /** Takt der Presse: Warnung ab 2.5 s, Schlag von 3.3 s bis 3.55 s. */
    static final FixtureCycle PRESS =
            new FixtureCycle(
                    PRESS_CYCLE_LENGTH_SECONDS,
                    PRESS_WARNING_AT_SECONDS,
                    PRESS_STRIKE_AT_SECONDS,
                    PRESS_STRIKE_UNTIL_SECONDS);

    /** Takt des Lasers: Warnung ab 2 s, Wirkung ab 2.6 s bis zum Taktende. */
    static final FixtureCycle LASER =
            new FixtureCycle(
                    LASER_CYCLE_LENGTH_SECONDS,
                    LASER_WARNING_AT_SECONDS,
                    LASER_ACTIVE_AT_SECONDS,
                    LASER_CYCLE_LENGTH_SECONDS);

    /**
     * Rechnet die verstrichene Zeit auf die Zeit im Takt um: abgeschnitten auf ganze Millisekunden,
     * Rest mit {@code floorMod}, auch für negative Startzeiten.
     *
     * @param time verstrichene Zeit seit dem Start in Sekunden, auch negativ
     * @return Zeit im Takt in Sekunden, von 0 bis unter der Taktlänge
     */
    double phase(double time) {
        return Math.floorMod(
                        (long) (time * MILLISECONDS_PER_SECOND),
                        (long) (length * MILLISECONDS_PER_SECOND))
                / MILLISECONDS_PER_SECOND_D;
    }

    /**
     * Prüft, ob eine Zeit im Takt im Warnfenster liegt.
     *
     * @param t Zeit im Takt in Sekunden
     * @return {@code true} im Warnfenster
     */
    boolean warning(double t) {
        return t >= warningAt && t < activeAt;
    }

    /**
     * Prüft, ob eine Zeit im Takt im Wirkfenster liegt.
     *
     * @param t Zeit im Takt in Sekunden
     * @return {@code true} im Wirkfenster
     */
    boolean active(double t) {
        return t >= activeAt && t < activeUntil;
    }
}
