package ch.zhaw.abyss.infrastructure.music;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Begrenzte Warteschlange der Klanganforderungen zwischen Spiel-Thread (schreibt) und Audio-Thread
 * (entnimmt), als Ringpuffer ohne Sperren.
 *
 * <p>Muster: Pure Fabrication (aus {@link SoundMixer} gelöst), Mitspieler {@link SoundMixer}.
 */
final class SoundQueue {
    /** Plätze der Warteschlange; mehr wartende Anforderungen werden verworfen. */
    static final int CAPACITY = 128;

    /** Klangnummer und Pegel je Platz, Platz ist die Folgenummer modulo {@link #CAPACITY}. */
    private final int[] queueIds = new int[CAPACITY];

    private final float[] queueGains = new float[CAPACITY];

    /**
     * Folgenummer der nächsten Entnahme ({@code head}) und des nächsten Eintrags ({@code tail}).
     */
    private final AtomicLong head = new AtomicLong(), tail = new AtomicLong();

    /** Verworfene Anforderungen; nur der Spiel-Thread zählt, nicht synchronisiert. */
    private long dropped;

    /**
     * Reiht eine Anforderung ein (Spiel-Thread). Die Felder des Platzes stehen vor dem
     * Weiterschalten von {@code tail}, damit der Audio-Thread nur fertige Einträge sieht.
     *
     * @param id Klangnummer
     * @param level Pegel 0 bis 1, gespeichert als {@code float}
     * @return {@code false}, wenn die Warteschlange voll war und die Anforderung verfällt
     */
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

    /**
     * Zählt die wartenden Anforderungen.
     *
     * @return Anzahl wartender Anforderungen
     */
    int pending() {
        return (int) (tail.get() - head.get());
    }

    /**
     * Zählt die verworfenen Anforderungen seit dem Start.
     *
     * @return Anzahl verworfener Anforderungen
     */
    long dropped() {
        return dropped;
    }

    /**
     * Übergibt alle bis jetzt eingereihten Anforderungen in Folge an den Mischer (Audio-Thread).
     *
     * @param mixer Empfänger; startet oder verwirft jede Anforderung
     */
    void drainInto(SoundMixer mixer) {
        for (long h = head.get(), t = tail.get(); h < t; h++) {
            int slot = (int) (h % CAPACITY);
            mixer.startQueued(queueIds[slot], queueGains[slot]);
            head.lazySet(h + 1);
        }
    }
}
