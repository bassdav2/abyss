package ch.zhaw.abyss.infrastructure.music;

/**
 * Rauschanstieg über die Notenlänge: ein Bandpass wandert nach oben, der Pegel wächst.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class NoiseRiser extends DrumSound {
    /** Mitte des Bandpasses am Anfang in Hertz. */
    private static final int START_HZ = 250;

    /** Verhältnis der Bandmitte am Ende zur Bandmitte am Anfang. */
    private static final int SWEEP_RATIO = 36;

    /** Güte des Bandpasses. */
    private static final double BAND_Q = 2.2;

    /** Ausgangsverstärkung. */
    private static final double OUTPUT_GAIN = 1.5;

    private final double tune;
    private final Svf band = new Svf();

    NoiseRiser(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        band.reset();
    }

    @Override
    double sample(double t) {
        expireAfter(length());
        double progress = Math.min(1, t / length());
        band.set(START_HZ * Math.pow(SWEEP_RATIO, progress), BAND_Q);
        band.process(noise());
        return band.band * progress * progress * OUTPUT_GAIN;
    }
}
