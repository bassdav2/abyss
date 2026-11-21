package ch.zhaw.abyss.infrastructure.music;

/**
 * Rimshot: hoher Sinus und schmalbandiges Rauschen, sehr kurz.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class RimShot extends DrumSound {
    private final double tune;
    private final Svf band = new Svf();
    private double phase;

    RimShot(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
        band.reset();
        band.set(2600 * tune, 3);
    }

    @Override
    double sample(double t) {
        expireAfter(.12);
        phase += 1720 * tune * Dsp.DT;
        band.process(noise());
        return (Dsp.sin(phase) * .5 + band.band * 1.5) * Math.exp(-t / .011);
    }
}
