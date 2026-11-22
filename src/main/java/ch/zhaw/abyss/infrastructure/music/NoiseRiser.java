package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den Rauschanstieg über die Notenlänge: ein Bandpass wandert nach oben, der Pegel wächst.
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
    NoiseRiser(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        band.reset();
    }

    @Override
    double ringSeconds() {
        return length();
    }

    @Override
    double sample(double t) {
        double progress = Math.min(1, t / length());
        band.set(START_HZ * Math.pow(SWEEP_RATIO, progress), BAND_Q);
        band.process(noise());
        return band.band * progress * progress * OUTPUT_GAIN;
    }
}
