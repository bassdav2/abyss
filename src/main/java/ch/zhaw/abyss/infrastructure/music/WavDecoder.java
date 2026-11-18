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
    private WavDecoder() {}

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

    private static float[] decode(AudioInputStream in) throws IOException {
        AudioFormat format = in.getFormat();
        if (format.getSampleSizeInBits() != 16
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
            for (int c = 0; c < 2; c++) {
                int index = (frame * channels + Math.min(c, channels - 1)) * 2;
                int lo = bytes[index + (big ? 1 : 0)] & 0xFF, hi = bytes[index + (big ? 0 : 1)];
                out[i * 2 + c] = (short) (hi << 8 | lo) / 32768f;
            }
        }
        return out;
    }
}
