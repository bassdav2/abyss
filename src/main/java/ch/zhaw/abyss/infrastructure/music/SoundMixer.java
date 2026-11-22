package ch.zhaw.abyss.infrastructure.music;

/**
 * Mischt die Spielklänge im Audio-Thread mit fester Stimmenzahl und spielt die Atmosphäre als
 * Endlosschleife.
 *
 * <p>Höchstens {@link #PER_SOUND} gleichzeitige Kopien desselben Klangs; Anforderungen kommen über
 * eine begrenzte Warteschlange ({@link SoundQueue}) aus dem Spiel-Thread. Wer mehr anfordert, als
 * gespielt werden kann, verdrängt die ältesten Stimmen oder wird verworfen. So bleiben Kosten und
 * Lautstärke auch bei tausenden Ereignissen pro Sekunde konstant.
 */
final class SoundMixer {
    /**
     * {@code VOICES}: Stimmen des Mischers; {@code PER_SOUND}: höchste Zahl gleichzeitiger Kopien
     * eines Klangs; {@code QUEUE}: Plätze der Warteschlange ({@link SoundQueue#CAPACITY}).
     */
    static final int VOICES = 24, PER_SOUND = 3, QUEUE = SoundQueue.CAPACITY;

    /** Klangnummer einer freien Stimme. */
    private static final int NO_SOUND = -1;

    /** Stimmennummer für «keine gefunden». */
    private static final int NO_VOICE = -1;

    /** Pegel der Atmosphäre, unter dem sie nicht mehr gerechnet wird. */
    private static final double SILENCE_LEVEL = 1e-4;

    private final SoundQueue queue = new SoundQueue();

    /** Je Stimme: Klangnummer ({@link #NO_SOUND} = frei) und Lage im Klang in Abtastwerten. */
    private final int[] sound = new int[VOICES], position = new int[VOICES];

    /** Pegel je Stimme, 0 bis 1. */
    private final float[] gain = new float[VOICES];

    /** Startnummer je Stimme aus {@link #counter}; kleiner heisst älter. */
    private final long[] started = new long[VOICES];

    /** Ziel der Atmosphärenlautstärke aus dem Spiel-Thread, 0 bis 1. */
    private volatile double ambienceTarget;

    /** Aktuelle Atmosphärenlautstärke, gleitet je Block linear zum Ziel. */
    private double ambienceLevel;

    /** Lage in der Atmosphärenschleife in Abtastwerten. */
    private int ambiencePosition;

    /** Zähler der gestarteten Stimmen. */
    private long counter;

    /** Klangbank; {@code null}, solange sie lädt (Anforderungen verfallen dann). */
    private SoundBank bank;

    /** Baut den Mischer mit lauter freien Stimmen. */
    SoundMixer() {
        java.util.Arrays.fill(sound, NO_SOUND);
    }

    /**
     * Setzt die Klangbank, sobald sie geladen ist.
     *
     * @param value geladene Klangbank
     */
    void bank(SoundBank value) {
        bank = value;
    }

    /**
     * Fordert einen Klang an (aus dem Spiel-Thread). Ist die Warteschlange voll, verfällt die
     * Anforderung: ein verspäteter Klang wäre schlimmer als ein fehlender.
     *
     * @param id Klangnummer; negative Nummern werden abgelehnt
     * @param level Pegel 0 bis 1
     * @return {@code true}, wenn die Anforderung angenommen wurde
     */
    boolean trigger(int id, double level) {
        if (id < 0) return false;
        return queue.offer(id, level);
    }

    /**
     * Setzt die Lautstärke der Unterwasser-Atmosphäre (Endlosschleife).
     *
     * @param level Lautstärke 0 bis 1; 0 schaltet sie ab
     */
    void ambience(double level) {
        ambienceTarget = level;
    }

    /**
     * Anzahl wartender Anforderungen. Einstieg für die Tests ({@code MusicEngineTest}, {@code
     * MusicVoiceLines}).
     */
    int pending() {
        return queue.pending();
    }

    /**
     * Zählt die spielenden Stimmen (für Tests).
     *
     * @return Anzahl belegter Stimmen
     */
    int active() {
        int count = 0;
        for (int s : sound) if (s >= 0) count++;
        return count;
    }

    /**
     * Zählt die spielenden Kopien eines Klangs (für Tests).
     *
     * @param id Klangnummer
     * @return Anzahl Stimmen mit diesem Klang
     */
    int active(int id) {
        int count = 0;
        for (int s : sound) if (s == id) count++;
        return count;
    }

    /**
     * Zählt die verworfenen Anforderungen seit dem Start; im Spiel-Thread gezählt, nicht
     * synchronisiert. Einstieg für die Tests ({@code MusicEngineTest}, {@code MusicVoiceLines}).
     *
     * @return Anzahl verworfener Anforderungen
     */
    long dropped() {
        return queue.dropped();
    }

    /**
     * Startet die wartenden Anforderungen und addiert alle Stimmen und die Atmosphäre in die
     * Puffer.
     *
     * @param left linker Kanal, wird aufaddiert
     * @param right rechter Kanal, wird aufaddiert
     * @param n Abtastwerte
     */
    void render(double[] left, double[] right, int n) {
        queue.drainInto(this);
        if (bank == null) return;
        for (int v = 0; v < VOICES; v++) {
            if (sound[v] < 0) continue;
            float[] data = bank.samples(sound[v]);
            if (data == null) {
                sound[v] = NO_SOUND;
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
            if (position[v] >= frames) sound[v] = NO_SOUND;
        }
        ambience(left, right, n);
    }

    /**
     * Addiert die Atmosphäre; der Pegel gleitet über den Block linear zum Ziel.
     *
     * @param left linker Kanal, wird aufaddiert
     * @param right rechter Kanal, wird aufaddiert
     * @param n Abtastwerte
     */
    private void ambience(double[] left, double[] right, int n) {
        float[] data = bank.samples(SoundBank.id("ambience"));
        double target = ambienceTarget;
        if (data == null || data.length == 0 || target <= 0 && ambienceLevel <= SILENCE_LEVEL)
            return;
        int frames = data.length / 2;
        double step = (target - ambienceLevel) / n;
        for (int s = 0; s < n; s++) {
            ambienceLevel += step;
            left[s] += data[ambiencePosition * 2] * ambienceLevel;
            right[s] += data[ambiencePosition * 2 + 1] * ambienceLevel;
            if (++ambiencePosition >= frames) ambiencePosition = 0;
        }
    }

    /**
     * Startet eine Anforderung aus der Warteschlange; ohne Klangbank verfällt sie.
     *
     * @param id Klangnummer
     * @param level Pegel 0 bis 1
     */
    void startQueued(int id, float level) {
        if (bank != null) start(id, level);
    }

    /**
     * Belegt eine Stimme: die älteste Kopie, wenn der Klang schon {@link #PER_SOUND}-mal spielt,
     * sonst die erste freie, sonst die älteste überhaupt.
     *
     * @param id Klangnummer
     * @param level Pegel 0 bis 1
     */
    private void start(int id, float level) {
        int same = 0, oldestSame = NO_VOICE, free = NO_VOICE, oldest = 0;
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
