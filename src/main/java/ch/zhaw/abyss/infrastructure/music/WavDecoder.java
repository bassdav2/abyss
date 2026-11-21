package ch.zhaw.abyss.infrastructure.music;

import java.io.BufferedInputStream;
import java.io.IOException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Liest eine 16-Bit-WAV-Datei aus {@code /audio} und bringt sie auf 44,1 kHz Stereo.
 *
 * <p>Muster: Pure Fabrication (aus {@link SoundBank} gelöst). Zustandslos.
 */
final class WavDecoder {
    /** Einzige unterstützte Bittiefe der Klangdateien. */
    private static final int SAMPLE_BITS = 16;

    /** Kanäle der dekodierten Klänge (Stereo). */
    private static final int STEREO_CHANNELS = 2;

    /** Maske für das niederwertige Byte ohne Vorzeichen. */
    private static final int BYTE_MASK = 0xFF;

    /** Bit je Byte; das höherwertige Byte steht um so viel verschoben. */
    private static final int BYTE_BITS = 8;

    /** Teiler, der einen 16-Bit-Abtastwert auf den Bereich -1 bis 1 bringt. */
    private static final float FULL_SCALE = 32768f;

    private WavDecoder() {}

    /**
     * Liest den Klang {@code /audio/<name>.wav}; Fehler meldet die Methode auf der Konsole.
     *
     * @param name Klangname ohne Endung
     * @return Abtastwerte Stereo verschränkt bei 44,1 kHz, Pegel -1 bis 1, oder {@code null}, wenn
     *     die Datei fehlt oder nicht lesbar ist
     */
    static float[] read(String name) {
        var url = WavDecoder.class.getResource("/audio/" + name + ".wav");
        if (url == null) return null;
        try (var in =
                javax.sound.sampled.AudioSystem.getAudioInputStream(
                        new BufferedInputStream(url.openStream()))) {
            return decode(in);
        } catch (IOException | UnsupportedAudioFileException error) {
            System.err.println("Klang nicht lesbar: " + name + " (" + error.getMessage() + ")");
            return null;
        }
    }

    /**
     * Dekodiert 16-Bit-PCM und bringt es durch Auslassen oder Wiederholen von Abtastwerten auf die
     * Abtastrate des Motors; Mono wird auf beide Kanäle verteilt. Rechnet in {@code float}.
     *
     * @param in offener Datenstrom der Datei
     * @return Abtastwerte Stereo verschränkt, Pegel -1 bis 1
     * @throws IOException bei anderer Bittiefe oder Kodierung und bei Lesefehlern
     */
    private static float[] decode(AudioInputStream in) throws IOException {
        AudioFormat format = in.getFormat();
        if (format.getSampleSizeInBits() != SAMPLE_BITS
                || format.getEncoding() != AudioFormat.Encoding.PCM_SIGNED)
            throw new IOException("nur 16-Bit-PCM wird unterstützt");
        byte[] bytes = in.readAllBytes();
        int channels = format.getChannels();
        boolean big = format.isBigEndian();
        int frames = bytes.length / (2 * channels);
        double step = format.getSampleRate() / Dsp.RATE;
        int length = (int) (frames / step);
        float[] out = new float[length * 2];
        for (int i = 0; i < length; i++) {
            int frame = Math.min(frames - 1, (int) (i * step));
            for (int c = 0; c < STEREO_CHANNELS; c++) {
                int index = (frame * channels + Math.min(c, channels - 1)) * 2;
                int lo = bytes[index + (big ? 1 : 0)] & BYTE_MASK,
                        hi = bytes[index + (big ? 0 : 1)];
                out[i * 2 + c] = (short) (hi << BYTE_BITS | lo) / FULL_SCALE;
            }
        }
        return out;
    }
}
