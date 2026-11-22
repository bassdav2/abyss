package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den Industrie-Schlag: FM-Glocke mit unharmonischen Teiltönen und kurzem Rauschanschlag.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class MetalClank extends DrumSound {
    /** Mitte des Bandpasses für den Rauschanschlag in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 1900;

    /** Güte des Bandpasses. */
    private static final double BAND_Q = 2.2;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = 1.4;

    /** Trägerfrequenz der FM-Glocke in Hertz bei Stimmung 1. */
    private static final int BASE_HZ = 268;

    /** Verhältnis von Modulator zu Träger. */
    private static final double MODULATOR_RATIO = 1.414;

    /** Modulationsindex beim Anschlag über dem Ruhewert. */
    private static final double INDEX_SWEEP = 5.5;

    /** Zeitkonstante des Modulationsindex in Sekunden. */
    private static final double INDEX_DECAY_SECONDS = .028;

    /** Modulationsindex im Ausklang. */
    private static final double INDEX_FLOOR = .6;

    /** Frequenzverhältnis des ersten unharmonischen Teiltons. */
    private static final double FIRST_PARTIAL_RATIO = 2.76;

    /** Frequenzverhältnis des zweiten unharmonischen Teiltons. */
    private static final double SECOND_PARTIAL_RATIO = 5.4;

    /** Zeitkonstante des ersten Teiltons in Sekunden. */
    private static final double FIRST_PARTIAL_DECAY_SECONDS = .22;

    /** Pegel des ersten Teiltons. */
    private static final double FIRST_PARTIAL_LEVEL = .5;

    /** Zeitkonstante des zweiten Teiltons in Sekunden. */
    private static final double SECOND_PARTIAL_DECAY_SECONDS = .12;

    /** Pegel des zweiten Teiltons. */
    private static final double SECOND_PARTIAL_LEVEL = .3;

    /** Zeitkonstante des Rauschanschlags in Sekunden. */
    private static final double HIT_DECAY_SECONDS = .01;

    /** Pegel des Rauschanschlags. */
    private static final double HIT_LEVEL = .8;

    /** Zeitkonstante der FM-Glocke in Sekunden. */
    private static final double BELL_DECAY_SECONDS = .35;

    /** Pegel der FM-Glocke. */
    private static final double BELL_LEVEL = .7;

    /** Ausgangspegel der Summe. */
    private static final double OUTPUT_LEVEL = .9;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Bandpass des Klangs; der Anschlag setzt seinen Zustand zurück. */
    private final Svf band = new Svf();

    /**
     * Phasen von Träger, Modulator und den zwei Teiltönen in Umdrehungen; der Anschlag setzt sie
     * auf 0.
     */
    private double phase, phase2, phase3, phase4;

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    MetalClank(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = phase2 = phase3 = phase4 = 0;
        band.reset();
        band.set(BAND_HZ * tune, BAND_Q);
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        double f = BASE_HZ * tune;
        phase2 += f * MODULATOR_RATIO * Dsp.DT;
        double index = INDEX_SWEEP * Math.exp(-t / INDEX_DECAY_SECONDS) + INDEX_FLOOR;
        phase += f * Dsp.DT;
        double fm = Dsp.sin(phase + index / (2 * Math.PI) * Dsp.sin(phase2));
        phase3 += f * FIRST_PARTIAL_RATIO * Dsp.DT;
        phase4 += f * SECOND_PARTIAL_RATIO * Dsp.DT;
        double partials =
                Dsp.sin(phase3) * Math.exp(-t / FIRST_PARTIAL_DECAY_SECONDS) * FIRST_PARTIAL_LEVEL
                        + Dsp.sin(phase4)
                                * Math.exp(-t / SECOND_PARTIAL_DECAY_SECONDS)
                                * SECOND_PARTIAL_LEVEL;
        band.process(noise());
        double hit = band.band * Math.exp(-t / HIT_DECAY_SECONDS) * HIT_LEVEL;
        return (fm * Math.exp(-t / BELL_DECAY_SECONDS) * BELL_LEVEL + partials + hit)
                * OUTPUT_LEVEL;
    }
}
