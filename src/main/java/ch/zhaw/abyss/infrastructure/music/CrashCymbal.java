package ch.zhaw.abyss.infrastructure.music;

/**
 * Crashbecken: Rauschen mit metallischem Anteil, kurzer Einschwinger, langer Ausklang.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}, {@link
 * MetalOscillators}.
 */
final class CrashCymbal extends DrumSound {
    private final double tune;
    private final Svf band = new Svf(), high = new Svf();
    private final MetalOscillators metal;

    CrashCymbal(double tune, long seed) {
        super(seed);
        this.tune = tune;
        metal = new MetalOscillators(tune);
    }

    @Override
    void prepare() {
        band.reset();
        high.reset();
        band.set(6000 * tune, .6);
        high.set(3500, .7);
    }

    @Override
    double sample(double t) {
        expireAfter(3.2);
        double x = noise() * .8 + metal.next() * .4;
        band.process(x);
        high.process(band.low + band.band);
        double attack = Math.min(1, t / .004);
        return high.high * attack * Math.exp(-t / .85) * 1.1;
    }
}
