package ch.zhaw.abyss.infrastructure.music;

/**
 * Industrie-Schlag: FM-Glocke mit unharmonischen Teiltönen und kurzem Rauschanschlag.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class MetalClank extends DrumSound {
    private final double tune;
    private final Svf band = new Svf();
    private double phase, phase2, phase3, phase4;

    MetalClank(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = phase2 = phase3 = phase4 = 0;
        band.reset();
        band.set(1900 * tune, 2.2);
    }

    @Override
    double sample(double t) {
        expireAfter(1.4);
        double f = 268 * tune;
        phase2 += f * 1.414 * Dsp.DT;
        double index = 5.5 * Math.exp(-t / .028) + .6;
        phase += f * Dsp.DT;
        double fm = Dsp.sin(phase + index / (2 * Math.PI) * Dsp.sin(phase2));
        phase3 += f * 2.76 * Dsp.DT;
        phase4 += f * 5.4 * Dsp.DT;
        double partials =
                Dsp.sin(phase3) * Math.exp(-t / .22) * .5
                        + Dsp.sin(phase4) * Math.exp(-t / .12) * .3;
        band.process(noise());
        double hit = band.band * Math.exp(-t / .01) * .8;
        return (fm * Math.exp(-t / .35) * .7 + partials + hit) * .9;
    }
}
