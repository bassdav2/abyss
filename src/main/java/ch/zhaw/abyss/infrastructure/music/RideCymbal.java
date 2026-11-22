package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt das Ridebecken: metallischer Klang mit wenig Rauschen und einem leisen Glockenton.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}, {@link
 * MetalOscillators}.
 */
final class RideCymbal extends DrumSound {
    /** Mitte des Bandpasses in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 7200;

    /** Güte des Bandpasses. */
    private static final double BAND_Q = 2.5;

    /** Grenzfrequenz des Hochpasses in Hertz, unabhängig von der Stimmung. */
    private static final int HIGHPASS_HZ = 5200;

    /** Güte des Hochpasses. */
    private static final double HIGHPASS_Q = .7;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = 2.2;

    /** Pegel der Metalloszillatoren im Eingang. */
    private static final double METAL_LEVEL = .8;

    /** Pegel des Rauschens im Eingang. */
    private static final double NOISE_LEVEL = .2;

    /** Glockenton in Hertz bei Stimmung 1. */
    private static final int BELL_HZ = 4100;

    /** Zeitkonstante des Beckens in Sekunden. */
    private static final double DECAY_SECONDS = .45;

    /** Verstärkung des Beckens. */
    private static final double OUTPUT_GAIN = 1.3;

    /** Zeitkonstante des Glockentons in Sekunden. */
    private static final double BELL_DECAY_SECONDS = .3;

    /** Pegel des Glockentons. */
    private static final double BELL_LEVEL = .06;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Band- und Hochpass des Klangs; der Anschlag setzt ihren Zustand zurück. */
    private final Svf band = new Svf(), high = new Svf();

    /** Metallischer Grundklang; seine Phasen laufen über Anschläge hinweg weiter. */
    private final MetalOscillators metal;

    /** Phase des Sinusoszillators in Umdrehungen; der Anschlag setzt sie auf 0. */
    private double phase;

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    RideCymbal(double tune, long seed) {
        super(seed);
        this.tune = tune;
        metal = new MetalOscillators(tune);
    }

    @Override
    void prepare() {
        phase = 0;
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
        double x = metal.next() * METAL_LEVEL + noise() * NOISE_LEVEL;
        band.process(x);
        high.process(band.band);
        phase += BELL_HZ * tune * Dsp.DT;
        return high.high * Math.exp(-t / DECAY_SECONDS) * OUTPUT_GAIN
                + Dsp.sin(phase) * Math.exp(-t / BELL_DECAY_SECONDS) * BELL_LEVEL;
    }
}
