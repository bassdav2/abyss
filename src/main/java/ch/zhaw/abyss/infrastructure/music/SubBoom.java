package ch.zhaw.abyss.infrastructure.music;

/**
 * Langer 808-Bass: tiefer Sinus mit Tonhöhenabfall und Sättigung.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class SubBoom extends DrumSound {
    private final double tune;
    private double phase;

    SubBoom(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
    }

    @Override
    double sample(double t) {
        expireAfter(2.2);
        double f = 41 * tune + 70 * tune * Math.exp(-t / .05);
        phase += f * Dsp.DT;
        return Dsp.soft(Dsp.sin(phase) * Math.exp(-t / .75) * 2.4) * .9;
    }
}
