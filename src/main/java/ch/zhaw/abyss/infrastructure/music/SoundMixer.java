package ch.zhaw.abyss.infrastructure.music;

/**
 * Effektmischer im Audio-Thread: feste Zahl an Stimmen, höchstens drei gleichzeitige Kopien
 * desselben Klangs, eine begrenzte Warteschlange zwischen Spiel- und Audio-Thread. Wer mehr
 * anfordert, als gespielt werden kann, verdrängt die ältesten Stimmen oder wird verworfen. So
 * bleiben Kosten und Lautstärke auch bei tausenden Ereignissen pro Sekunde konstant.
 */
final class SoundMixer {
    static final int VOICES = 24, PER_SOUND = 3, QUEUE = SoundQueue.CAPACITY;

    private final SoundQueue queue = new SoundQueue();
    private final int[] sound = new int[VOICES], position = new int[VOICES];
    private final float[] gain = new float[VOICES];
    private final long[] started = new long[VOICES];
    private volatile double ambienceTarget;
    private double ambienceLevel;
    private int ambiencePosition;
    private long counter;
    private SoundBank bank;

    SoundMixer() {
        java.util.Arrays.fill(sound, -1);
    }

    void bank(SoundBank value) {
        bank = value;
    }

    /**
     * Fordert einen Klang an (aus dem Spiel-Thread). Ist die Warteschlange voll, verfällt die
     * Anforderung: ein verspäteter Klang wäre schlimmer als ein fehlender.
     *
     * @return {@code true}, wenn die Anforderung angenommen wurde
     */
    boolean trigger(int id, double level) {
        if (id < 0) return false;
        return queue.offer(id, level);
    }

    /** Lautstärke der Unterwasser-Atmosphäre (Endlosschleife), 0 schaltet sie ab. */
    void ambience(double level) {
        ambienceTarget = level;
    }

    /** Wartende Anforderungen (für Tests). */
    int pending() {
        return queue.pending();
    }

    /** Spielende Stimmen (für Tests). */
    int active() {
        int count = 0;
        for (int s : sound) if (s >= 0) count++;
        return count;
    }

    /** Spielende Kopien eines Klangs (für Tests). */
    int active(int id) {
        int count = 0;
        for (int s : sound) if (s == id) count++;
        return count;
    }

    /** Verworfene Anforderungen seit dem Start. */
    long dropped() {
        return queue.dropped();
    }

    /** Addiert alle Stimmen in die Puffer. */
    void render(double[] left, double[] right, int n) {
        queue.drainInto(this);
        if (bank == null) return;
        for (int v = 0; v < VOICES; v++) {
            if (sound[v] < 0) continue;
            float[] data = bank.samples(sound[v]);
            if (data == null) {
                sound[v] = -1;
                continue;
            }
            int frames = data.length / 2, p = position[v];
            int count = Math.min(n, frames - p);
            float g = gain[v];
            for (int s = 0; s < count; s++) {
                left[s] += data[(p + s) * 2] * g;
                right[s] += data[(p + s) * 2 + 1] * g;
            }
            position[v] = p + count;
            if (position[v] >= frames) sound[v] = -1;
        }
        ambience(left, right, n);
    }

    private void ambience(double[] left, double[] right, int n) {
        float[] data = bank.samples(SoundBank.id("ambience"));
        double target = ambienceTarget;
        if (data == null || data.length == 0 || target <= 0 && ambienceLevel <= 1e-4) return;
        int frames = data.length / 2;
        double step = (target - ambienceLevel) / n;
        for (int s = 0; s < n; s++) {
            ambienceLevel += step;
            left[s] += data[ambiencePosition * 2] * ambienceLevel;
            right[s] += data[ambiencePosition * 2 + 1] * ambienceLevel;
            if (++ambiencePosition >= frames) ambiencePosition = 0;
        }
    }

    void startQueued(int id, float level) {
        if (bank != null) start(id, level);
    }

    private void start(int id, float level) {
        int same = 0, oldestSame = -1, free = -1, oldest = 0;
        for (int v = 0; v < VOICES; v++) {
            if (sound[v] < 0) {
                if (free < 0) free = v;
                continue;
            }
            if (sound[v] == id) {
                same++;
                if (oldestSame < 0 || started[v] < started[oldestSame]) oldestSame = v;
            }
            if (started[v] < started[oldest] || sound[oldest] < 0) oldest = v;
        }
        int voice = same >= PER_SOUND ? oldestSame : free >= 0 ? free : oldest;
        sound[voice] = id;
        position[voice] = 0;
        gain[voice] = level;
        started[voice] = counter++;
    }
}
