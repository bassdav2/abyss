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
    /** Bit je Abtastwert und Kanal auf dem Ausgabegerät. */
    private static final int SAMPLE_BITS = 16;

    /** Kanäle auf dem Ausgabegerät (Stereo). */
    private static final int CHANNELS = 2;

    /** Bytes je Stereo-Abtastwert (zwei Kanäle zu 16 Bit). */
    private static final int BYTES_PER_FRAME = 4;

    /** Puffer des Ausgabegeräts in Blöcken. */
    private static final int LINE_BUFFER_BLOCKS = 12;

    /** Pausen vor einem neuen Versuch nach einem Geräteausfall. */
    private static final int RETRY_PAUSE_COUNT = 20;

    /** Länge einer Pause vor dem neuen Versuch in Millisekunden. */
    private static final int RETRY_PAUSE_MILLIS = 100;

    /** Wartezeit auf das Ende des Threads beim Schliessen in Millisekunden. */
    private static final int JOIN_MILLIS = 400;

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
        var format = new AudioFormat(Dsp.RATE, SAMPLE_BITS, CHANNELS, true, false);
        byte[] bytes = new byte[MusicEngine.BLOCK * BYTES_PER_FRAME];
        boolean reported = false;
        while (running) {
            SourceDataLine line = null;
            try {
                line = javax.sound.sampled.AudioSystem.getSourceDataLine(format);
                line.open(format, MusicEngine.BLOCK * BYTES_PER_FRAME * LINE_BUFFER_BLOCKS);
                line.start();
                ready = true;
                System.out.println("ABYSS_MUSIC_READY Tonausgabe offen");
                while (running) {
                    nextBlock.run();
                    Pcm16.encode(left, right, bytes, MusicEngine.BLOCK);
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
            for (int wait = 0; wait < RETRY_PAUSE_COUNT && running; wait++)
                try {
                    Thread.sleep(RETRY_PAUSE_MILLIS);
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
                thread.join(JOIN_MILLIS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
    }
}
