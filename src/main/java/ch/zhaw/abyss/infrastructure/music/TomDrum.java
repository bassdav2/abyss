package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt die Tom: Sinus mit leicht fallender Tonhöhe und tiefpassgefiltertem Fellrauschen.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class TomDrum extends DrumSound {
    /** Grenzfrequenz des Fell-Tiefpasses in Hertz, unabhängig von der Stimmung. */
    private static final int SKIN_LOWPASS_HZ = 2400;

    /** Güte des Fell-Tiefpasses. */
    private static final double SKIN_LOWPASS_Q = .7;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = .9;

    /** Grundton in Hertz bei Stimmung 1. */
    private static final int BASE_HZ = 96;

    /** Anteil, um den die Tonhöhe beim Anschlag über dem Grundton liegt. */
    private static final double SWEEP_SHARE = .75;

    /** Zeitkonstante des Tonhöhenabfalls in Sekunden. */
    private static final double SWEEP_SECONDS = .045;

    /** Zeitkonstante des Fellrauschens in Sekunden. */
    private static final double SKIN_DECAY_SECONDS = .02;

    /** Pegel des Fellrauschens. */
    private static final double SKIN_LEVEL = .3;

    /** Zeitkonstante des Kessels in Sekunden. */
    private static final double BODY_DECAY_SECONDS = .26;

    /** Verstärkung vor der Sättigung. */
    private static final double DRIVE_FACTOR = 1.3;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Tiefpass für das Rauschen; der Anschlag setzt seinen Zustand zurück. */
    private final Svf tone = new Svf();

    /** Phase des Sinusoszillators in Umdrehungen; der Anschlag setzt sie auf 0. */
    private double phase;

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    TomDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
        tone.reset();
        tone.set(SKIN_LOWPASS_HZ, SKIN_LOWPASS_Q);
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        double f = BASE_HZ * tune * (1 + SWEEP_SHARE * Math.exp(-t / SWEEP_SECONDS));
        phase += f * Dsp.DT;
        double skin = tone.process(noise()) * Math.exp(-t / SKIN_DECAY_SECONDS) * SKIN_LEVEL;
        return Dsp.soft((Dsp.sin(phase) * Math.exp(-t / BODY_DECAY_SECONDS) + skin) * DRIVE_FACTOR);
    }
}
