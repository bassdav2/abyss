package ch.zhaw.abyss.infrastructure.music;

import java.util.List;

/**
 * Alle Spielklänge als Abtastwerte im Speicher (16-Bit-WAV aus {@code /audio}). Jeder Name hat eine
 * feste Nummer, damit der Spiel-Thread Klänge anfordern kann, bevor die Daten geladen sind.
 */
final class SoundBank {
    /** Bekannte Klänge in fester Reihenfolge; die Position ist die Nummer. */
    static final List<String> NAMES =
            List.of(
                    "hit",
                    "hurt",
                    "swing",
                    "dash",
                    "jump",
                    "shot",
                    "down",
                    "click",
                    "upgrade",
                    "clear",
                    "victory",
                    "defeat",
                    "pulse",
                    "warning",
                    "ambience",
                    "crit",
                    "block",
                    "explosion",
                    "zap",
                    "freeze",
                    "spawn",
                    "harpoon",
                    "land",
                    "crate",
                    "pickup",
                    "core",
                    "door",
                    "roar",
                    "curse");

    /** Stereo, verschränkt (links, rechts, links, …); {@code null}, wenn die Datei fehlt. */
    private final float[][] samples = new float[NAMES.size()][];

    private SoundBank() {}

    /**
     * Lädt alle Klänge; fehlende oder defekte Dateien bleiben leer.
     *
     * @return geladene Klangbank
     */
    static SoundBank load() {
        var bank = new SoundBank();
        for (int i = 0; i < NAMES.size(); i++) bank.samples[i] = WavDecoder.read(NAMES.get(i));
        return bank;
    }

    /** Nummer eines Klangs oder -1. */
    static int id(String name) {
        return NAMES.indexOf(name);
    }

    float[] samples(int id) {
        return id >= 0 && id < samples.length ? samples[id] : null;
    }

    int loaded() {
        int count = 0;
        for (float[] data : samples) if (data != null && data.length > 0) count++;
        return count;
    }
}
