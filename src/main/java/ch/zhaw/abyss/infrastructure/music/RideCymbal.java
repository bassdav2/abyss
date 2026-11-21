package ch.zhaw.abyss.infrastructure.music;

/**
 * Ridebecken: metallischer Klang mit wenig Rauschen und einem leisen Glockenton.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}, {@link
 * MetalOscillators}.
 */
final class RideCymbal extends DrumSound {
    private final double tune;
    private final Svf band = new Svf(), high = new Svf();
    private final MetalOscillators metal;
    private double phase;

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
        band.set(7200 * tune, 2.5);
        high.set(5200, .7);
    }

    @Override
    double sample(double t) {
        expireAfter(2.2);
        double x = metal.next() * .8 + noise() * .2;
        band.process(x);
        high.process(band.band);
        phase += 4100 * tune * Dsp.DT;
        return high.high * Math.exp(-t / .45) * 1.3 + Dsp.sin(phase) * Math.exp(-t / .3) * .06;
    }
}
