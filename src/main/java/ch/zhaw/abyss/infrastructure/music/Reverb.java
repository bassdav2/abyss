package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt Hall aus einem Feedback-Delay-Netz mit acht Leitungen und Hadamard-Mischung:
 * Vorverzögerung, vier Diffusoren, frequenzabhängige Dämpfung pro Leitung. Klingt wie ein grosser
 * Stahlraum.
 *
 * <p>Die Leitungsnummern 0 bis 7 in {@link #process} sind die Indizes des Hadamard-Schmetterlings
 * (drei Stufen aus Summe und Differenz) und bleiben deshalb als Zahlen stehen.
 *
 * <p>Muster: Pure Fabrication, Mitspieler {@link SongPlayer}.
 */
final class Reverb {
    /** Länge je Verzögerungsleitung in Abtastwerten bei Raumgrösse 1 (44,1 kHz). */
    private static final int[] LENGTHS = {1557, 1617, 1491, 1422, 1277, 1356, 1188, 1116};

    /** Länge je Allpass-Diffusor in Abtastwerten bei Raumgrösse 1 (44,1 kHz). */
    private static final int[] DIFFUSERS = {556, 441, 341, 225};

    /** Kleiner Versatz gegen denormale Zahlen im Dämpfungszustand. */
    private static final double ANTI_DENORMAL = 1e-20;

    /** Anzahl der Verzögerungsleitungen; gleich der Länge von {@link #LENGTHS}. */
    private static final int LINE_COUNT = 8;

    /** Basis der Pegelrechnung in Zehnerpotenzen. */
    private static final int DECADE = 10;

    /** Abfall in Zehnerpotenzen während der Nachhallzeit (-60 dB). */
    private static final double RT60_DECADES = -3.0;

    /** Kürzeste Nachhallzeit in Sekunden. */
    private static final double MIN_SECONDS = .2;

    /** Kleinste Raumgrösse, mit der die Diffusoren rechnen. */
    private static final double MIN_DIFFUSER_SIZE = .6;

    /** Vorverzögerung in Sekunden. */
    private static final double PREDELAY_SECONDS = .022;

    /** Grenzfrequenz der Dämpfung bei Helligkeit 0 in Hertz. */
    private static final int DARK_CUTOFF_HZ = 1800;

    /** Zuwachs der Dämpfungsgrenzfrequenz bis Helligkeit 1 in Hertz. */
    private static final int BRIGHT_RANGE_HZ = 9000;

    /** Rückkopplung der Allpass-Diffusoren. */
    private static final double DIFFUSION = .5;

    /** Pegel des Halls im Ausgang. */
    private static final double WET_GAIN = .3;

    /** Ringpuffer der Verzögerungsleitungen. */
    private final float[][] lines = new float[LINE_COUNT][];

    /** Lese- und Schreibposition je Leitung. */
    private final int[] positions = new int[LINE_COUNT];

    /** Rückkopplungsfaktor je Leitung und Zustand ihres Dämpfungstiefpasses. */
    private final double[] feedback = new double[LINE_COUNT], damped = new double[LINE_COUNT];

    /** Ringpuffer der Allpass-Diffusoren. */
    private final float[][] diffusers = new float[DIFFUSERS.length][];

    /** Position je Diffusor. */
    private final int[] diffuserPositions = new int[DIFFUSERS.length];

    /** Ringpuffer der Vorverzögerung. */
    private final float[] predelay;

    /** Koeffizient des Dämpfungstiefpasses je Abtastwert. */
    private final double damping;

    /** Position in der Vorverzögerung. */
    private int predelayPosition;

    /**
     * Baut den Hall mit leeren Leitungen.
     *
     * @param size Raumgrösse 0.5 bis 2
     * @param seconds Nachhallzeit (RT60) in Sekunden
     * @param brightness 0 dunkel bis 1 hell
     */
    Reverb(double size, double seconds, double brightness) {
        for (int i = 0; i < LINE_COUNT; i++) {
            int length = (int) Math.round(LENGTHS[i] * size);
            lines[i] = new float[length];
            feedback[i] =
                    Math.pow(
                            DECADE,
                            RT60_DECADES * length / (Dsp.RATE * Math.max(MIN_SECONDS, seconds)));
        }
        for (int i = 0; i < DIFFUSERS.length; i++)
            diffusers[i] =
                    new float[(int) Math.round(DIFFUSERS[i] * Math.max(MIN_DIFFUSER_SIZE, size))];
        predelay = new float[(int) (Dsp.RATE * PREDELAY_SECONDS)];
        double cutoff = DARK_CUTOFF_HZ + BRIGHT_RANGE_HZ * brightness;
        damping = 1 - Math.exp(-2 * Math.PI * cutoff / Dsp.RATE);
    }

    /**
     * Liest die Sendepuffer und addiert den Hall in die Ausgänge.
     *
     * @param inL linker Sendepuffer
     * @param inR rechter Sendepuffer
     * @param outL linker Ausgang
     * @param outR rechter Ausgang
     * @param n Abtastwerte
     */
    void process(double[] inL, double[] inR, double[] outL, double[] outR, int n) {
        final double scale = 1 / Math.sqrt(LINE_COUNT);
        for (int s = 0; s < n; s++) {
            double input = (inL[s] + inR[s]) * .5;
            float delayed = predelay[predelayPosition];
            predelay[predelayPosition] = (float) input;
            predelayPosition = (predelayPosition + 1) % predelay.length;
            double x = delayed;
            for (int d = 0; d < diffusers.length; d++) {
                float[] buffer = diffusers[d];
                int position = diffuserPositions[d];
                double stored = buffer[position];
                double v = x + stored * DIFFUSION;
                buffer[position] = (float) v;
                x = stored - v * DIFFUSION;
                diffuserPositions[d] = (position + 1) % buffer.length;
            }
            double a0 = tap(0), a1 = tap(1), a2 = tap(2), a3 = tap(3);
            double a4 = tap(4), a5 = tap(5), a6 = tap(6), a7 = tap(7);
            double b0 = a0 + a1, b1 = a0 - a1, b2 = a2 + a3, b3 = a2 - a3;
            double b4 = a4 + a5, b5 = a4 - a5, b6 = a6 + a7, b7 = a6 - a7;
            double c0 = b0 + b2, c2 = b0 - b2, c1 = b1 + b3, c3 = b1 - b3;
            double c4 = b4 + b6, c6 = b4 - b6, c5 = b5 + b7, c7 = b5 - b7;
            write(0, (c0 + c4) * scale + x);
            write(1, (c1 + c5) * scale - x);
            write(2, (c2 + c6) * scale + x);
            write(3, (c3 + c7) * scale - x);
            write(4, (c0 - c4) * scale + x);
            write(5, (c1 - c5) * scale - x);
            write(6, (c2 - c6) * scale + x);
            write(7, (c3 - c7) * scale - x);
            outL[s] += (a0 - a2 + a4 - a6) * WET_GAIN;
            outR[s] += (a1 - a3 + a5 - a7) * WET_GAIN;
        }
    }

    /**
     * Liest eine Leitung, dämpft sie und wendet die Rückkopplung an.
     *
     * @param i Leitungsnummer
     * @return gedämpfter, abgeschwächter Wert
     */
    private double tap(int i) {
        double raw = lines[i][positions[i]];
        damped[i] += damping * (raw - damped[i]) + ANTI_DENORMAL;
        return damped[i] * feedback[i];
    }

    /**
     * Schreibt in eine Leitung und rückt ihre Position vor.
     *
     * @param i Leitungsnummer
     * @param value Wert
     */
    private void write(int i, double value) {
        lines[i][positions[i]] = (float) value;
        positions[i] = (positions[i] + 1) % lines[i].length;
    }
}
