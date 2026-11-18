package ch.zhaw.abyss.infrastructure.music;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.SourceDataLine;

/**
 * Tonausgabe des Bordaudios: ein eigener Thread schreibt Block für Block auf das Ausgabegerät und
 * öffnet es nach einem Ausfall erneut.
 *
 * <p>Muster: Pure Fabrication (aus {@link MusicEngine} gelöst).
 */
final class AudioOutput {
    private volatile boolean running, ready;
    private Thread thread;

    void start(Runnable task) {
        running = true;
        thread = new Thread(task, "abyss-music");
        thread.setDaemon(true);
        thread.setPriority(Thread.MAX_PRIORITY);
        thread.start();
    }

    void stop() {
        running = false;
    }

    boolean ready() {
        return ready;
    }

    void run(Runnable nextBlock, double[] left, double[] right) {
        var format = new AudioFormat(Dsp.RATE, 16, 2, true, false);
        byte[] bytes = new byte[MusicEngine.BLOCK * 4];
        boolean reported = false;
        while (running) {
            SourceDataLine line = null;
            try {
                line = javax.sound.sampled.AudioSystem.getSourceDataLine(format);
                line.open(format, MusicEngine.BLOCK * 4 * 12);
                line.start();
                ready = true;
                System.out.println("ABYSS_MUSIC_READY Tonausgabe offen");
                while (running) {
                    nextBlock.run();
                    for (int s = 0, b = 0; s < MusicEngine.BLOCK; s++) {
                        int l = (int) Math.round(left[s] * 32767);
                        int r = (int) Math.round(right[s] * 32767);
                        bytes[b++] = (byte) l;
                        bytes[b++] = (byte) (l >> 8);
                        bytes[b++] = (byte) r;
                        bytes[b++] = (byte) (r >> 8);
                    }
                    line.write(bytes, 0, bytes.length);
                }
            } catch (Exception | LinkageError error) {
                if (!reported) System.err.println("Tonausgabe unterbrochen: " + error.getMessage());
                reported = true;
            } finally {
                ready = false;
                if (line != null) {
                    line.stop();
                    line.close();
                }
            }
            // Ausgabegerät weg (etwa Kopfhörer gezogen): nach einer Pause neu versuchen.
            for (int wait = 0; wait < 20 && running; wait++)
                try {
                    Thread.sleep(100);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    running = false;
                }
        }
    }

    void close() {
        running = false;
        if (thread != null)
            try {
                thread.join(400);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
    }
}
