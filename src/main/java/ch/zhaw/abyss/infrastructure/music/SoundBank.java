package ch.zhaw.abyss.infrastructure.music;

import java.util.List;

/**
 * Katalog und Speicher aller Spielklänge als Abtastwerte (16-Bit-WAV aus {@code /audio}).
 *
 * <p>Jeder Name hat eine feste Nummer, damit der Spiel-Thread Klänge anfordern kann, bevor die
 * Daten geladen sind.
 *
 * <p>Nicht zuständig für das Lesen der Dateien ({@link WavDecoder}).
 *
 * <p>Muster: Information Expert, Mitspieler {@link WavDecoder}, {@link SoundMixer}.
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

    /**
     * Sucht die Nummer eines Klangs (linear in {@link #NAMES}).
     *
     * @param name Klangname
     * @return Nummer oder -1, wenn der Name unbekannt ist
     */
    static int id(String name) {
        return NAMES.indexOf(name);
    }

    /**
     * Abtastwerte eines Klangs, Stereo verschränkt bei 44,1 kHz.
     *
     * @param id Klangnummer
     * @return Abtastwerte oder {@code null} bei unbekannter Nummer oder fehlender Datei
     */
    float[] samples(int id) {
        return id >= 0 && id < samples.length ? samples[id] : null;
    }

    /**
     * Zählt die Klänge mit Daten.
     *
     * @return Anzahl geladener, nicht leerer Klänge
     */
    int loaded() {
        int count = 0;
        for (float[] data : samples) if (data != null && data.length > 0) count++;
        return count;
    }
}
