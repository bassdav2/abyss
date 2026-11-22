package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den Shaker: hochpassgefiltertes Rauschen mit weichem Einsatz.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class Shaker extends DrumSound {
    /** Mitte des Bandpasses in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 7800;

    /** Güte des Bandpasses. */
    private static final int BAND_Q = 1;

    /** Grenzfrequenz des Hochpasses in Hertz, unabhängig von der Stimmung. */
    private static final int HIGHPASS_HZ = 6000;

    /** Güte des Hochpasses. */
    private static final double HIGHPASS_Q = .7;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = .22;

    /** Dauer des linearen Einsatzes in Sekunden. */
    private static final double ATTACK_SECONDS = .012;

    /** Zeitkonstante des Ausklangs in Sekunden. */
    private static final double DECAY_SECONDS = .045;

    /** Ausgangsverstärkung. */
    private static final double OUTPUT_GAIN = 1.3;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Band- und Hochpass des Klangs; der Anschlag setzt ihren Zustand zurück. */
    private final Svf band = new Svf(), high = new Svf();

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    Shaker(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        band.reset();
        high.reset();
        band.set(BAND_HZ * tune, BAND_Q);
        high.set(HIGHPASS_HZ, HIGHPASS_Q);
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        band.process(noise());
        high.process(band.band);
        double env = Math.min(1, t / ATTACK_SECONDS) * Math.exp(-t / DECAY_SECONDS);
        return high.high * env * OUTPUT_GAIN;
    }
}
