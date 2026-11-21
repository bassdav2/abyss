package ch.zhaw.abyss.infrastructure.music;

/**
 * Wandelt Stereo-Abtastwerte in 16-Bit-PCM (vorzeichenbehaftet, Little Endian, verschränkt).
 *
 * <p>Muster: Pure Fabrication (aus {@link AudioOutput} gelöst). Zustandslos.
 */
final class Pcm16 {
    /** Grösster Betrag eines 16-Bit-Abtastwerts; Pegel 1 wird zu {@value}. */
    private static final int FULL_SCALE = 32767;

    /** Bit je Byte; das höherwertige Byte steht um so viel verschoben. */
    private static final int BYTE_BITS = 8;

    private Pcm16() {}

    /**
     * Wandelt n Stereo-Abtastwerte; Werte ausserhalb von -1 bis 1 laufen über (keine Kappung).
     *
     * @param left linker Kanal, Pegel -1 bis 1
     * @param right rechter Kanal, Pegel -1 bis 1
     * @param bytes Ziel, mindestens {@code 4 * n} Bytes, wird überschrieben
     * @param n Anzahl Abtastwerte je Kanal
     */
    static void encode(double[] left, double[] right, byte[] bytes, int n) {
        for (int s = 0, b = 0; s < n; s++) {
            int l = (int) Math.round(left[s] * FULL_SCALE);
            int r = (int) Math.round(right[s] * FULL_SCALE);
            bytes[b++] = (byte) l;
            bytes[b++] = (byte) (l >> BYTE_BITS);
            bytes[b++] = (byte) r;
            bytes[b++] = (byte) (r >> BYTE_BITS);
        }
    }
}
