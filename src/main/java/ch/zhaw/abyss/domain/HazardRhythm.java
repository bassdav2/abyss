package ch.zhaw.abyss.domain;

/**
 * Warn- und Wirkfenster einer Gefahrenart ({@link Hazard.Kind}): pulsierend, liegend oder
 * Einschlag.
 *
 * <p>Muster: Strategie (Enum mit Verhalten, drei Konstanten mit je eigenem Rumpf), Kontext {@link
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

    /** Dampf und Strom: pulsieren dauerhaft im festen Takt, erst ab Startzeit 0. */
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

    /** Sperrfeuer: warnt bis zur Startzeit 0 und wirkt danach kurz. */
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

    private HazardRhythm() {}

    abstract boolean warning(Hazard h);

    abstract boolean active(Hazard h);

    double phase(Hazard h) {
        return h.time();
    }
}
