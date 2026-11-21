package ch.zhaw.abyss.infrastructure.music;

/**
 * Bassdrum: Sinus mit abfallender Tonhöhe und kurzem Rauschklick.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class KickDrum extends DrumSound {
    private final double tune;
    private double phase;

    KickDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
    }

    @Override
    double sample(double t) {
        expireAfter(.55);
        double f = 46 * tune + 150 * tune * Math.exp(-t / .032);
        phase += f * Dsp.DT;
        double body = Dsp.sin(phase) * Math.exp(-t / .2);
        double click = noise() * Math.exp(-t / .0025) * .3;
        return Dsp.soft((body + click) * 1.25);
    }
}
