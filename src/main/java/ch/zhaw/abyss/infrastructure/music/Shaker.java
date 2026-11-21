package ch.zhaw.abyss.infrastructure.music;

/**
 * Shaker: hochpassgefiltertes Rauschen mit weichem Einsatz.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class Shaker extends DrumSound {
    private final double tune;
    private final Svf band = new Svf(), high = new Svf();

    Shaker(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        band.reset();
        high.reset();
        band.set(7800 * tune, 1);
        high.set(6000, .7);
    }

    @Override
    double sample(double t) {
        expireAfter(.22);
        band.process(noise());
        high.process(band.band);
        double env = Math.min(1, t / .012) * Math.exp(-t / .045);
        return high.high * env * 1.3;
    }
}
