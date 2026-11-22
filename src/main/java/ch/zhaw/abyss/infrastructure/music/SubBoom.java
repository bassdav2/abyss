package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den langen 808-Bass: tiefer Sinus mit Tonhöhenabfall und Sättigung.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class SubBoom extends DrumSound {
    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = 2.2;

    /** Grundton in Hertz bei Stimmung 1. */
    private static final int BASE_HZ = 41;

    /** Tonhöhensprung beim Anschlag in Hertz bei Stimmung 1. */
    private static final int SWEEP_HZ = 70;

    /** Zeitkonstante des Tonhöhenabfalls in Sekunden. */
    private static final double SWEEP_SECONDS = .05;

    /** Zeitkonstante des Ausklangs in Sekunden. */
    private static final double DECAY_SECONDS = .75;

    /** Verstärkung vor der Sättigung. */
    private static final double DRIVE_FACTOR = 2.4;

    /** Ausgangspegel nach der Sättigung. */
    private static final double OUTPUT_LEVEL = .9;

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
    SubBoom(double tune, long seed) {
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
        return Dsp.soft(Dsp.sin(phase) * Math.exp(-t / DECAY_SECONDS) * DRIVE_FACTOR)
                * OUTPUT_LEVEL;
    }
}
