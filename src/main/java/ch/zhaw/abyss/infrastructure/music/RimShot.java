package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den Rimshot: hoher Sinus und schmalbandiges Rauschen, sehr kurz.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class RimShot extends DrumSound {
    /** Mitte des Bandpasses in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 2600;

    /** Güte des Bandpasses. */
    private static final int BAND_Q = 3;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = .12;

    /** Ton in Hertz bei Stimmung 1. */
    private static final int TONE_HZ = 1720;

    /** Pegel des Tons. */
    private static final double TONE_LEVEL = .5;

    /** Pegel des Rauschens. */
    private static final double NOISE_LEVEL = 1.5;

    /** Zeitkonstante des Ausklangs in Sekunden. */
    private static final double DECAY_SECONDS = .011;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Bandpass des Klangs; der Anschlag setzt seinen Zustand zurück. */
    private final Svf band = new Svf();

    /** Phase des Sinusoszillators in Umdrehungen; der Anschlag setzt sie auf 0. */
    private double phase;

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    RimShot(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
        band.reset();
        band.set(BAND_HZ * tune, BAND_Q);
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        phase += TONE_HZ * tune * Dsp.DT;
        band.process(noise());
        return (Dsp.sin(phase) * TONE_LEVEL + band.band * NOISE_LEVEL)
                * Math.exp(-t / DECAY_SECONDS);
    }
}
