package ch.zhaw.abyss.infrastructure.music;

/**
 * Snare: zwei Sinusteiltöne als Kessel und gefiltertes Rauschen als Teppich.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class SnareDrum extends DrumSound {
    private final double tune;
    private final Svf band = new Svf(), high = new Svf();
    private double phase, phase2;

    SnareDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = phase2 = 0;
        band.reset();
        high.reset();
        band.set(3200 * tune, .8);
        high.set(1400, .7);
    }

    @Override
    double sample(double t) {
        expireAfter(.45);
        phase += 182 * tune * Dsp.DT;
        phase2 += 331 * tune * Dsp.DT;
        double body = (Dsp.sin(phase) + .55 * Dsp.sin(phase2)) * Math.exp(-t / .045);
        double n = noise();
        band.process(n);
        high.process(n);
        double rattle = (band.band * 1.4 + high.high * .6) * Math.exp(-t / .14);
        return body * .55 + rattle * .9;
    }
}
