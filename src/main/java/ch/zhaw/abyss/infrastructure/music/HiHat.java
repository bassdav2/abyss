package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt die Hi-Hat nach Art der TR-808: metallische Rechteckoszillatoren und Rauschen, band- und
 * hochpassgefiltert; geschlossen klingt sie kurz, offen lang aus.
 *
 * <p>Muster: Schablonenmethode (konkrete Klasse), Mitspieler {@link DrumSound}, {@link
 * MetalOscillators}.
 */
final class HiHat extends DrumSound {
    /** Mitte des Bandpasses in Hertz bei Stimmung 1. */
    private static final int BAND_HZ = 9500;

    /** Güte des Bandpasses. */
    private static final double BAND_Q = 1.2;

    /** Grenzfrequenz des Hochpasses in Hertz bei Stimmung 1. */
    private static final int HIGHPASS_HZ = 7000;

    /** Güte des Hochpasses. */
    private static final double HIGHPASS_Q = .7;

    /** Zeitkonstante der geschlossenen Hi-Hat in Sekunden. */
    private static final double CLOSED_DECAY_SECONDS = .032;

    /** Zeitkonstante der offenen Hi-Hat in Sekunden. */
    private static final double OPEN_DECAY_SECONDS = .24;

    /** Anzahl Zeitkonstanten, nach denen die Stimme abschaltet. */
    private static final int RING_DECAY_COUNT = 6;

    /** Pegel der Metalloszillatoren im Eingang. */
    private static final double METAL_LEVEL = .7;

    /** Pegel des Rauschens im Eingang. */
    private static final double NOISE_LEVEL = .45;

    /** Ausgangsverstärkung. */
    private static final double OUTPUT_GAIN = 1.6;

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** {@code true} für die geschlossene, {@code false} für die offene Hi-Hat. */
    private final boolean closed;

    /** Band- und Hochpass des Klangs; der Anschlag setzt ihren Zustand zurück. */
    private final Svf band = new Svf(), high = new Svf();

    /** Metallischer Grundklang; seine Phasen laufen über Anschläge hinweg weiter. */
    private final MetalOscillators metal;

    /**
     * Baut eine Hi-Hat.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     * @param closed {@code true} für die geschlossene, {@code false} für die offene Hi-Hat
     */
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
        band.set(BAND_HZ * tune, BAND_Q);
        high.set(HIGHPASS_HZ * tune, HIGHPASS_Q);
    }

    @Override
    double ringSeconds() {
        return (closed ? CLOSED_DECAY_SECONDS : OPEN_DECAY_SECONDS) * RING_DECAY_COUNT;
    }

    @Override
    double sample(double t) {
        double decay = closed ? CLOSED_DECAY_SECONDS : OPEN_DECAY_SECONDS;
        double x = metal.next() * METAL_LEVEL + noise() * NOISE_LEVEL;
        band.process(x);
        high.process(band.band);
        return high.high * Math.exp(-t / decay) * OUTPUT_GAIN;
    }
}
