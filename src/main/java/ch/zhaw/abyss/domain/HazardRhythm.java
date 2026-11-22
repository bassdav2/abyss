package ch.zhaw.abyss.domain;

/**
 * Warn- und Wirkfenster einer Gefahrenart ({@link Hazard.Kind}): pulsierend, liegend oder
 * Einschlag.
 *
 * <p>Nicht vereinheitlicht mit dem Takt der Anlagen ({@link Fixture}): hier rechnet der Rest {@code
 * %} auf der Gleitkommazeit, dort {@code floorMod} in ganzen Millisekunden; die Fenstergrenzen
 * fielen sonst anders.
 *
 * <p>Abstrakte Klasse mit genau drei Konstanten; weitere Exemplare gibt es nicht (privater
 * Konstruktor).
 *
 * <p>Muster: Strategie (konkrete Strategien als Konstanten mit je eigenem Rumpf), Kontext {@link
 * Hazard}. Zustandslos.
 */
abstract class HazardRhythm {
    /** Taktlänge pulsierender Gefahren in Sekunden. */
    private static final double PULSE_PERIOD_SECONDS = 6.5;

    /**
     * Ende der Warnung im Takt einer pulsierenden Gefahr in Sekunden, zugleich Beginn der Wirkung.
     */
    private static final double PULSE_WARNING_UNTIL_SECONDS = 1.15;

    /** Ende der Wirkung im Takt einer pulsierenden Gefahr in Sekunden. */
    private static final double PULSE_ACTIVE_UNTIL_SECONDS = 2.6;

    /** Wirkdauer eines Einschlags ab Startzeit 0 in Sekunden. */
    private static final double IMPACT_ACTIVE_SECONDS = .3;

    /**
     * Dampf und Strom: pulsieren dauerhaft im festen Takt, erst ab Startzeit 0; im Takt zuerst
     * Warnung, dann Wirkung, dann Ruhe.
     */
    static final HazardRhythm PULSING =
            new HazardRhythm() {
                @Override
                boolean warning(Hazard h) {
                    return h.time() >= 0
                            && h.time() % PULSE_PERIOD_SECONDS < PULSE_WARNING_UNTIL_SECONDS;
                }

                @Override
                boolean active(Hazard h) {
                    return h.time() >= 0
                            && h.time() % PULSE_PERIOD_SECONDS >= PULSE_WARNING_UNTIL_SECONDS
                            && h.time() % PULSE_PERIOD_SECONDS < PULSE_ACTIVE_UNTIL_SECONDS;
                }

                @Override
                double phase(Hazard h) {
                    return Math.max(0, h.time() % PULSE_PERIOD_SECONDS);
                }
            };

    /** Feuer und Säure: wirken, solange sie leben, und warnen nie. */
    static final HazardRhythm LINGERING =
            new HazardRhythm() {
                @Override
                boolean warning(Hazard h) {
                    return false;
                }

                @Override
                boolean active(Hazard h) {
                    return h.life() > 0;
                }
            };

    /**
     * Sperrfeuer: warnt bis zur Startzeit 0 und wirkt danach kurz; läuft die Lebenszeit vorher ab,
     * wirkt der Einschlag kürzer oder gar nicht.
     */
    static final HazardRhythm IMPACT =
            new HazardRhythm() {
                @Override
                boolean warning(Hazard h) {
                    return h.time() < 0;
                }

                @Override
                boolean active(Hazard h) {
                    return h.time() >= 0 && h.time() < IMPACT_ACTIVE_SECONDS;
                }
            };

    /** Nur die drei Konstanten dieser Klasse. */
    private HazardRhythm() {}

    /**
     * Meldet, ob die Gefahr in diesem Rhythmus gerade sichtbar warnt.
     *
     * @param h Gefahr; ihre Zeit wird je Verwendung gelesen
     * @return {@code true}, während die Gefahr sichtbar warnt, aber noch nicht schadet
     */
    abstract boolean warning(Hazard h);

    /**
     * Meldet, ob die Gefahr in diesem Rhythmus gerade Schaden verursacht.
     *
     * @param h Gefahr; Zeit und Lebenszeit werden je Verwendung gelesen
     * @return {@code true}, während die Gefahr Schaden verursacht
     */
    abstract boolean active(Hazard h);

    /**
     * Liefert die Zeit im aktuellen Takt; der Grundfall ohne Takt ist die Zeit seit dem Start.
     *
     * @param h Gefahr
     * @return Zeit im aktuellen Takt in Sekunden, für nicht pulsierende Gefahren die verstrichene
     *     Zeit seit dem Start (negativ während der Verzögerung)
     */
    double phase(Hazard h) {
        return h.time();
    }
}
