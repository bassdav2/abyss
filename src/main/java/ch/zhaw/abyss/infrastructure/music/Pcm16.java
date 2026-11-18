package ch.zhaw.abyss.infrastructure.music;

/**
 * Wandelt Stereo-Abtastwerte in 16-Bit-PCM (vorzeichenbehaftet, Little Endian, verschränkt).
 *
 * <p>Muster: Pure Fabrication (aus {@link AudioOutput} gelöst). Zustandslos.
 */
final class Pcm16 {
    private Pcm16() {}

    static void encode(double[] left, double[] right, byte[] bytes, int n) {
        for (int s = 0, b = 0; s < n; s++) {
            int l = (int) Math.round(left[s] * 32767);
            int r = (int) Math.round(right[s] * 32767);
            bytes[b++] = (byte) l;
            bytes[b++] = (byte) (l >> 8);
            bytes[b++] = (byte) r;
            bytes[b++] = (byte) (r >> 8);
        }
    }
}
