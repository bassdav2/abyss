package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den Clap: drei kurz versetzte Rauschstösse und ein Nachhall aus bandgefiltertem Rauschen.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class ClapDrum extends DrumSound {
    /** Mitte des Bandpasses in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 1150;

    /** Güte des Bandpasses. */
    private static final double BAND_Q = 1.4;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = .55;

    /** Anzahl der versetzten Rauschstösse. */
    private static final int BURST_COUNT = 3;

    /** Abstand zweier Rauschstösse in Sekunden. */
    private static final double BURST_GAP_SECONDS = .011;

    /** Zeitkonstante eines Rauschstosses in Sekunden. */
    private static final double BURST_DECAY_SECONDS = .0035;

    /** Zeitpunkt in Sekunden nach dem Anschlag, ab dem der Nachhall einsetzt. */
    private static final double TAIL_AT_SECONDS = .03;

    /** Pegel des Nachhalls relativ zu einem Rauschstoss. */
    private static final double TAIL_LEVEL = .55;

    /** Zeitkonstante des Nachhalls in Sekunden. */
    private static final double TAIL_DECAY_SECONDS = .13;

    /** Ausgangsverstärkung. */
    private static final double OUTPUT_GAIN = 1.8;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Bandpass des Klangs; der Anschlag setzt seinen Zustand zurück. */
    private final Svf band = new Svf();

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    ClapDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        band.reset();
        band.set(BAND_HZ * tune, BAND_Q);
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        double env = 0;
        for (int k = 0; k < BURST_COUNT; k++) {
            double dt = t - k * BURST_GAP_SECONDS;
            if (dt >= 0) env += Math.exp(-dt / BURST_DECAY_SECONDS);
        }
        if (t >= TAIL_AT_SECONDS)
            env += TAIL_LEVEL * Math.exp(-(t - TAIL_AT_SECONDS) / TAIL_DECAY_SECONDS);
        band.process(noise());
        return band.band * env * OUTPUT_GAIN;
    }
}
