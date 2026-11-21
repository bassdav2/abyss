package ch.zhaw.abyss.infrastructure.music;

/**
 * Tom: Sinus mit leicht fallender Tonhöhe und tiefpassgefiltertem Fellrauschen.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class TomDrum extends DrumSound {
    private final double tune;
    private final Svf tone = new Svf();
    private double phase;

    TomDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
        tone.reset();
        tone.set(2400, .7);
    }

    @Override
    double sample(double t) {
        expireAfter(.9);
        double f = 96 * tune * (1 + .75 * Math.exp(-t / .045));
        phase += f * Dsp.DT;
        double skin = tone.process(noise()) * Math.exp(-t / .02) * .3;
        return Dsp.soft((Dsp.sin(phase) * Math.exp(-t / .26) + skin) * 1.3);
    }
}
