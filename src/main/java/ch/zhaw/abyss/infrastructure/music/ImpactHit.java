package ch.zhaw.abyss.infrastructure.music;

/**
 * Einschlag: tiefer Sinus mit Tonhöhenabfall und tiefpassgefiltertes Grollen.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class ImpactHit extends DrumSound {
    private final double tune;
    private final Svf tone = new Svf();
    private double phase;

    ImpactHit(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
        tone.reset();
        tone.set(380, .7);
    }

    @Override
    double sample(double t) {
        expireAfter(3.0);
        phase += (36 + 30 * Math.exp(-t / .08)) * Dsp.DT;
        double boom = Dsp.sin(phase) * Math.exp(-t / 1.1);
        double rumble = tone.process(noise()) * Math.exp(-t / .35) * 1.4;
        return Dsp.soft((boom + rumble) * 1.8) * .9;
    }
}
