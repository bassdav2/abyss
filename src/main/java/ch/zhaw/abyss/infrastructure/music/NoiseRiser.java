package ch.zhaw.abyss.infrastructure.music;

/**
 * Rauschanstieg über die Notenlänge: ein Bandpass wandert nach oben, der Pegel wächst.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class NoiseRiser extends DrumSound {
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
        band.set(250 * Math.pow(36, progress), 2.2);
        band.process(noise());
        return band.band * progress * progress * 1.5;
    }
}
