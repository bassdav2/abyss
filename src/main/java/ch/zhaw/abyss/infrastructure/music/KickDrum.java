package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt die Bassdrum: Sinus mit abfallender Tonhöhe und kurzem Rauschklick.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class KickDrum extends DrumSound {
    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = .55;

    /** Grundton in Hertz bei Stimmung 1. */
    private static final int BASE_HZ = 46;

    /** Tonhöhensprung beim Anschlag in Hertz bei Stimmung 1. */
    private static final int SWEEP_HZ = 150;

    /** Zeitkonstante des Tonhöhenabfalls in Sekunden. */
    private static final double SWEEP_SECONDS = .032;

    /** Zeitkonstante des Kessels in Sekunden. */
    private static final double BODY_DECAY_SECONDS = .2;

    /** Zeitkonstante des Rauschklicks in Sekunden. */
    private static final double CLICK_DECAY_SECONDS = .0025;

    /** Pegel des Rauschklicks. */
    private static final double CLICK_LEVEL = .3;

    /** Verstärkung vor der Sättigung. */
    private static final double DRIVE_FACTOR = 1.25;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Phase des Sinusoszillators in Umdrehungen; der Anschlag setzt sie auf 0. */
    private double phase;

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    KickDrum(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        double f = BASE_HZ * tune + SWEEP_HZ * tune * Math.exp(-t / SWEEP_SECONDS);
        phase += f * Dsp.DT;
        double body = Dsp.sin(phase) * Math.exp(-t / BODY_DECAY_SECONDS);
        double click = noise() * Math.exp(-t / CLICK_DECAY_SECONDS) * CLICK_LEVEL;
        return Dsp.soft((body + click) * DRIVE_FACTOR);
    }
}
