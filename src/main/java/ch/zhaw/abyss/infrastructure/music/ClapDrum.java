package ch.zhaw.abyss.infrastructure.music;

/**
 * Clap: drei kurz versetzte Rauschstösse und ein Nachhall aus bandgefiltertem Rauschen.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class ClapDrum extends DrumSound {
    private final double tune;
    private final Svf band = new Svf();

    ClapDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        band.reset();
        band.set(1150 * tune, 1.4);
    }

    @Override
    double sample(double t) {
        expireAfter(.55);
        double env = 0;
        for (int k = 0; k < 3; k++) {
            double dt = t - k * .011;
            if (dt >= 0) env += Math.exp(-dt / .0035);
        }
        if (t >= .03) env += .55 * Math.exp(-(t - .03) / .13);
        band.process(noise());
        return band.band * env * 1.8;
    }
}
