package ch.zhaw.abyss.infrastructure.music;

/**
 * Stellt die gemeinsamen Grundbausteine der Klangerzeugung bereit: Abtastrate, Sinustabelle,
 * Antialiasing.
 *
 * <p>Nicht zuständig für den Zustand des Rauschens; den hält {@link Noise}.
 */
final class Dsp {
    /** Abtastrate in Hertz; bleibt {@code int}, weil Aufrufer mit ihr in {@code float} teilen. */
    static final int RATE = 44100;

    /** Dauer eines Abtastwerts in Sekunden. */
    static final double DT = 1.0 / RATE;

    /**
     * Steuerblock in Abtastwerten: Filter, Hüllkurven der Filter und Sequenzer laufen in diesem
     * Takt.
     */
    static final int CONTROL = 32;

    /** Stützstellen der Sinustabelle je Umdrehung. */
    private static final int TABLE = 4096;

    /** Sinustabelle über eine Umdrehung mit einer Stützstelle mehr für die Interpolation. */
    private static final float[] SINE = new float[TABLE + 1];

    /** Kammerton A4 in Hertz. */
    private static final int A4_HZ = 440;

    /** MIDI-Tonhöhe des Kammertons A4. */
    private static final int A4_MIDI = 69;

    /** Halbtöne je Oktave, wie sie die Notenschrift festlegt. */
    private static final int SEMITONES_PER_OCTAVE = PitchNames.SEMITONES_PER_OCTAVE;

    /** Frequenzverhältnis einer Oktave. */
    private static final int OCTAVE_RATIO = 2;

    /** Betrag, ab dem die Sättigung voll auf ±1 begrenzt. */
    private static final int SATURATION_LIMIT = 3;

    /** Konstante der rationalen tanh-Näherung {@code x (27 + x²) / (27 + 9 x²)}. */
    private static final int TANH_CONSTANT = 27;

    /** Faktor vor {@code x²} im Nenner der tanh-Näherung. */
    private static final int TANH_DENOMINATOR_FACTOR = 9;

    /** Erste Linksverschiebung des Xorshift-Generators. */
    private static final int XORSHIFT_FIRST = 13;

    /** Rechtsverschiebung des Xorshift-Generators. */
    private static final int XORSHIFT_SECOND = 7;

    /** Zweite Linksverschiebung des Xorshift-Generators. */
    private static final int XORSHIFT_THIRD = 17;

    /** Verworfene niedrige Bits des Zustands; es bleiben 53 Bits. */
    private static final int NOISE_DROPPED_BITS = 11;

    /** Skala von 53 Bits auf das Intervall [0, 2). */
    private static final double NOISE_SCALE = 0x1.0p-52;

    static {
        for (int i = 0; i <= TABLE; i++) SINE[i] = (float) Math.sin(2 * Math.PI * i / TABLE);
    }

    private Dsp() {}

    /**
     * Sinus über eine Phase in Umdrehungen (beliebiger Wert, auch negativ), linear aus der Tabelle
     * interpoliert.
     *
     * @param phase Phase in Umdrehungen
     * @return Sinuswert in [-1, 1]
     */
    static double sin(double phase) {
        double p = (phase - Math.floor(phase)) * TABLE;
        int i = (int) p;
        return SINE[i] + (SINE[i + 1] - SINE[i]) * (p - i);
    }

    /**
     * Rechnet eine MIDI-Tonhöhe in Hertz um (69 = A4 = 440 Hz).
     *
     * @param midi MIDI-Tonhöhe, auch gebrochen
     * @return Frequenz in Hertz
     */
    static double freq(double midi) {
        return A4_HZ * Math.pow(OCTAVE_RATIO, (midi - A4_MIDI) / SEMITONES_PER_OCTAVE);
    }

    /**
     * PolyBLEP-Korrektur an einer Sprungstelle.
     *
     * @param t Phase in Umdrehungen von 0 bis 1
     * @param dt Phasenschritt je Abtastwert in Umdrehungen
     * @return Korrektur, 0 abseits der Sprungstelle
     */
    static double blep(double t, double dt) {
        if (t < dt) {
            t /= dt;
            return t + t - t * t - 1;
        }
        if (t > 1 - dt) {
            t = (t - 1) / dt;
            return t * t + t + t + 1;
        }
        return 0;
    }

    /**
     * Weiche Sättigung (rationale tanh-Näherung), begrenzt auf ±1.
     *
     * @param x Eingang
     * @return gesättigter Wert in [-1, 1]
     */
    static double soft(double x) {
        if (x > SATURATION_LIMIT) return 1;
        if (x < -SATURATION_LIMIT) return -1;
        double x2 = x * x;
        return x * (TANH_CONSTANT + x2) / (TANH_CONSTANT + TANH_DENOMINATOR_FACTOR * x2);
    }

    /**
     * Koeffizient eines Einpolfilters für eine Zeitkonstante bei einer Zahl von Abtastwerten.
     *
     * @param seconds Zeitkonstante in Sekunden; 0 oder weniger heisst sofort
     * @param samples Abtastwerte, über die geglättet wird
     * @return Anteil von 0 bis 1, um den sich der Wert dem Ziel nähert
     */
    static double smoothing(double seconds, int samples) {
        return seconds <= 0 ? 1 : 1 - Math.exp(-samples * DT / seconds);
    }

    /**
     * Ein Schritt des deterministischen Xorshift-Generators; den Zustand hält der Aufrufer, in den
     * Stimmen {@link Noise}.
     *
     * @param seed bisheriger Zustand, nie 0
     * @return nächster Zustand
     */
    static long next(long seed) {
        seed ^= seed << XORSHIFT_FIRST;
        seed ^= seed >>> XORSHIFT_SECOND;
        seed ^= seed << XORSHIFT_THIRD;
        return seed;
    }

    /**
     * Rauschwert aus einem Zustand von {@link #next(long)}.
     *
     * @param seed Zustand
     * @return Rauschwert in [-1, 1)
     */
    static double noise(long seed) {
        return (seed >>> NOISE_DROPPED_BITS) * NOISE_SCALE - 1;
    }
}
