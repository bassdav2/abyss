package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt das Crashbecken: Rauschen mit metallischem Anteil, kurzer Einschwinger, langer Ausklang.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}, {@link
 * MetalOscillators}.
 */
final class CrashCymbal extends DrumSound {
    /** Mitte des Bandpasses in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 6000;

    /** Güte des Bandpasses. */
    private static final double BAND_Q = .6;

    /** Grenzfrequenz des Hochpasses in Hertz, unabhängig von der Stimmung. */
    private static final int HIGHPASS_HZ = 3500;

    /** Güte des Hochpasses. */
    private static final double HIGHPASS_Q = .7;

    /** Ausklingzeit in Sekunden, nach der die Stimme abschaltet. */
    private static final double RING_SECONDS = 3.2;

    /** Pegel des Rauschens im Eingang. */
    private static final double NOISE_LEVEL = .8;

    /** Pegel der Metalloszillatoren im Eingang. */
    private static final double METAL_LEVEL = .4;

    /** Dauer des linearen Einschwingens in Sekunden. */
    private static final double ATTACK_SECONDS = .004;

    /** Zeitkonstante des Ausklangs in Sekunden. */
    private static final double DECAY_SECONDS = .85;

    /** Ausgangsverstärkung. */
    private static final double OUTPUT_GAIN = 1.1;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Band- und Hochpass des Klangs; der Anschlag setzt ihren Zustand zurück. */
    private final Svf band = new Svf(), high = new Svf();

    /** Metallischer Grundklang; seine Phasen laufen über Anschläge hinweg weiter. */
    private final MetalOscillators metal;

    /**
     * Baut das Rezept.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    CrashCymbal(double tune, long seed) {
        super(seed);
        this.tune = tune;
        metal = new MetalOscillators(tune);
    }

    @Override
    void prepare() {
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
        double x = noise() * NOISE_LEVEL + metal.next() * METAL_LEVEL;
        band.process(x);
        high.process(band.low + band.band);
        double attack = Math.min(1, t / ATTACK_SECONDS);
        return high.high * attack * Math.exp(-t / DECAY_SECONDS) * OUTPUT_GAIN;
    }
}
