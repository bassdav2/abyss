package ch.zhaw.abyss.infrastructure.music;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Begrenzte Warteschlange der Klanganforderungen zwischen Spiel-Thread (schreibt) und Audio-Thread
 * (entnimmt), als Ringpuffer ohne Sperren.
 *
 * <p>Muster: Pure Fabrication (aus {@link SoundMixer} gelöst), Mitspieler {@link SoundMixer}.
 */
final class SoundQueue {
    static final int CAPACITY = 128;

    private final int[] queueIds = new int[CAPACITY];
    private final float[] queueGains = new float[CAPACITY];
    private final AtomicLong head = new AtomicLong(), tail = new AtomicLong();
    private long dropped;

    boolean offer(int id, double level) {
        long t = tail.get();
        if (t - head.get() >= CAPACITY) {
            dropped++;
            return false;
        }
        int slot = (int) (t % CAPACITY);
        queueIds[slot] = id;
        queueGains[slot] = (float) level;
        tail.lazySet(t + 1);
        return true;
    }

    int pending() {
        return (int) (tail.get() - head.get());
    }

    long dropped() {
        return dropped;
    }

    void drainInto(SoundMixer mixer) {
        for (long h = head.get(), t = tail.get(); h < t; h++) {
            int slot = (int) (h % CAPACITY);
            mixer.startQueued(queueIds[slot], queueGains[slot]);
            head.lazySet(h + 1);
        }
    }
}
