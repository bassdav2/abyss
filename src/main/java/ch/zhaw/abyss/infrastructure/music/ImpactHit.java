package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den Einschlag: tiefer Sinus mit Tonhöhenabfall und tiefpassgefiltertes Grollen.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}.
 */
final class ImpactHit extends DrumSound {
    /** Grenzfrequenz des Grollen-Tiefpasses in Hertz, unabhängig von der Stimmung. */
    private static final int RUMBLE_LOWPASS_HZ = 380;

    /** Güte des Grollen-Tiefpasses. */
    private static final double RUMBLE_LOWPASS_Q = .7;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = 3.0;

    /** Grundton in Hertz, unabhängig von der Stimmung. */
    private static final int BASE_HZ = 36;

    /** Tonhöhensprung beim Anschlag in Hertz. */
    private static final int SWEEP_HZ = 30;

    /** Zeitkonstante des Tonhöhenabfalls in Sekunden. */
    private static final double SWEEP_SECONDS = .08;

    /** Zeitkonstante des tiefen Sinus in Sekunden. */
    private static final double BOOM_DECAY_SECONDS = 1.1;

    /** Zeitkonstante des Grollens in Sekunden. */
    private static final double RUMBLE_DECAY_SECONDS = .35;

    /** Pegel des Grollens. */
    private static final double RUMBLE_LEVEL = 1.4;

    /** Verstärkung vor der Sättigung. */
    private static final double DRIVE_FACTOR = 1.8;

    /** Ausgangspegel nach der Sättigung. */
    private static final double OUTPUT_LEVEL = .9;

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
    ImpactHit(double tune, long seed) {
        super(seed);
        this.tune = tune;
    }

    @Override
    void prepare() {
        phase = 0;
        tone.reset();
        tone.set(RUMBLE_LOWPASS_HZ, RUMBLE_LOWPASS_Q);
    }

    @Override
    double ringSeconds() {
        return RING_SECONDS;
    }

    @Override
    double sample(double t) {
        phase += (BASE_HZ + SWEEP_HZ * Math.exp(-t / SWEEP_SECONDS)) * Dsp.DT;
        double boom = Dsp.sin(phase) * Math.exp(-t / BOOM_DECAY_SECONDS);
        double rumble = tone.process(noise()) * Math.exp(-t / RUMBLE_DECAY_SECONDS) * RUMBLE_LEVEL;
        return Dsp.soft((boom + rumble) * DRIVE_FACTOR) * OUTPUT_LEVEL;
    }
}
