package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt die Snare: zwei Sinusteiltöne als Kessel und gefiltertes Rauschen als Teppich.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class SnareDrum extends DrumSound {
    /** Mitte des Teppich-Bandpasses in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 3200;

    /** Güte des Teppich-Bandpasses. */
    private static final double BAND_Q = .8;

    /** Grenzfrequenz des Teppich-Hochpasses in Hertz, unabhängig von der Stimmung. */
    private static final int HIGHPASS_HZ = 1400;

    /** Güte des Teppich-Hochpasses. */
    private static final double HIGHPASS_Q = .7;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = .45;

    /** Grundton des Kessels in Hertz bei Stimmung 1. */
    private static final int BODY_HZ = 182;

    /** Oberton des Kessels in Hertz bei Stimmung 1. */
    private static final int OVERTONE_HZ = 331;

    /** Pegel des Obertons relativ zum Grundton. */
    private static final double OVERTONE_LEVEL = .55;

    /** Zeitkonstante des Kessels in Sekunden. */
    private static final double BODY_DECAY_SECONDS = .045;

    /** Pegel des Bandpassanteils im Teppich. */
    private static final double BAND_LEVEL = 1.4;

    /** Pegel des Hochpassanteils im Teppich. */
    private static final double HIGH_LEVEL = .6;

    /** Zeitkonstante des Teppichs in Sekunden. */
    private static final double RATTLE_DECAY_SECONDS = .14;

    /** Pegel des Kessels in der Summe. */
    private static final double BODY_LEVEL = .55;

    /** Pegel des Teppichs in der Summe. */
    private static final double RATTLE_LEVEL = .9;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Band- und Hochpass des Klangs; der Anschlag setzt ihren Zustand zurück. */
    private final Svf band = new Svf(), high = new Svf();

    /** Phasen von Grund- und Oberton in Umdrehungen; der Anschlag setzt sie auf 0. */
    private double phase, phase2;

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    SnareDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = phase2 = 0;
        band.reset();
        high.reset();
        band.set(BAND_HZ * tune, BAND_Q);
        high.set(HIGHPASS_HZ, HIGHPASS_Q);
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        phase += BODY_HZ * tune * Dsp.DT;
        phase2 += OVERTONE_HZ * tune * Dsp.DT;
        double body =
                (Dsp.sin(phase) + OVERTONE_LEVEL * Dsp.sin(phase2))
                        * Math.exp(-t / BODY_DECAY_SECONDS);
        double n = noise();
        band.process(n);
        high.process(n);
        double rattle =
                (band.band * BAND_LEVEL + high.high * HIGH_LEVEL)
                        * Math.exp(-t / RATTLE_DECAY_SECONDS);
        return body * BODY_LEVEL + rattle * RATTLE_LEVEL;
    }
}
