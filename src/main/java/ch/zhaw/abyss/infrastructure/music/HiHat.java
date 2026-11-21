package ch.zhaw.abyss.infrastructure.music;

/**
 * Hi-Hat nach Art der TR-808: metallische Rechteckoszillatoren und Rauschen, band- und hochpass-
 * gefiltert; geschlossen klingt sie kurz, offen lang aus.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}, {@link
 * MetalOscillators}.
 */
final class HiHat extends DrumSound {
    private final double tune;
    private final boolean closed;
    private final Svf band = new Svf(), high = new Svf();
    private final MetalOscillators metal;

    HiHat(double tune, long seed, boolean closed) {
        super(seed);
        this.tune = tune;
        this.closed = closed;
        metal = new MetalOscillators(tune);
    }

    @Override
    void prepare() {
        band.reset();
        high.reset();
        band.set(9500 * tune, 1.2);
        high.set(7000 * tune, .7);
    }

    @Override
    double sample(double t) {
        double decay = closed ? .032 : .24;
        expireAfter(decay * 6);
        double x = metal.next() * .7 + noise() * .45;
        band.process(x);
        high.process(band.band);
        return high.high * Math.exp(-t / decay) * 1.6;
    }
}
