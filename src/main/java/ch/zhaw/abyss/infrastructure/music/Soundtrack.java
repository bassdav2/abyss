package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Führt die Musikspur des Bordaudios: wechselt das Stück mit Überblendung, glättet Intensität und
 * Tempo und rendert den aktuellen und die ausklingenden Abspieler.
 *
 * <p>Zwei Einstiege, weil Wechsel und Glättung auch bei stummer Musik laufen ({@link
 * #update(double)}), das Rendern aber nur bei hörbarer ({@link #render(double[], double[], int)}).
 * Die Ziele schreibt der Spiel-Thread, alles andere lebt im Audio-Thread.
 *
 * <p>Nicht zuständig für Pegel, Filter und Begrenzer der Summe ({@link MasterBus}).
 *
 * <p>Muster: Pure Fabrication (aus {@link MusicEngine} gelöst), Mitspieler {@link SongPlayer}.
 */
final class Soundtrack {
    /** Platz der Liste ausklingender Abspieler (einer mehr als {@link #MAX_FADING_COUNT}). */
    private static final int FADING_CAPACITY = 4;

    /** Höchstzahl gleichzeitig ausklingender Abspieler. */
    private static final int MAX_FADING_COUNT = 3;

    /** Intensität, bis die Regie die erste Anweisung gibt (0 bis 1). */
    private static final double DEFAULT_INTENSITY = .5;

    /** Merker für «Intensität noch nicht gesetzt»; die erste Glättung springt dann aufs Ziel. */
    private static final int UNSET_INTENSITY = -1;

    /** Kleinster erlaubter Tempofaktor. */
    private static final double MIN_TEMPO_FACTOR = .5;

    /** Grösster erlaubter Tempofaktor. */
    private static final double MAX_TEMPO_FACTOR = 1.5;

    /** Ausblenden des alten Stücks beim Wechsel in Sekunden. */
    private static final double FADE_OUT_SECONDS = 2.2;

    /** Einblenden des neuen Stücks beim Wechsel in Sekunden (das erste Stück setzt sofort ein). */
    private static final double FADE_IN_SECONDS = 1.4;

    /** Zeitkonstante, mit der die Intensität steigt, in Sekunden. */
    private static final double INTENSITY_RISE_SECONDS = .5;

    /** Zeitkonstante, mit der die Intensität fällt, in Sekunden. */
    private static final double INTENSITY_FALL_SECONDS = 3.5;

    /** Zeitkonstante der Tempoglättung in Sekunden. */
    private static final double TEMPO_SMOOTHING_SECONDS = 1.5;

    /** Partituren nach Kennung, geteilt mit {@link MusicEngine}. */
    private final Map<String, Song> songs;

    /** Ausklingende Abspieler, älteste zuerst; nur beim Rendern entfernt. */
    private final List<SongPlayer> fading = new ArrayList<>(FADING_CAPACITY);

    private volatile String cue = "title";
    private volatile double intensityTarget = DEFAULT_INTENSITY, tempoTarget = 1;
    private SongPlayer current;

    /**
     * Geglättete Intensität 0 bis 1, {@link #UNSET_INTENSITY} vor dem ersten Block; Tempofaktor.
     */
    private double intensity = UNSET_INTENSITY, tempo = 1;

    /**
     * Baut die Musikspur über eine Partiturentabelle.
     *
     * @param songs Partituren nach Kennung; darf später gefüllt werden
     */
    Soundtrack(Map<String, Song> songs) {
        this.songs = songs;
    }

    /**
     * Wünscht ein Stück (Spiel-Thread).
     *
     * @param id Stückkennung; {@code null} wird ignoriert, unbekannte Kennungen wirken nicht
     */
    void cue(String id) {
        if (id != null) cue = id;
    }

    /**
     * Setzt das Ziel der Intensität (Spiel-Thread).
     *
     * @param value Intensität, wird auf 0 bis 1 begrenzt
     */
    void intensity(double value) {
        intensityTarget = Math.max(0, Math.min(1, value));
    }

    /**
     * Setzt das Ziel des Tempos (Spiel-Thread).
     *
     * @param factor Tempofaktor, wird auf {@link #MIN_TEMPO_FACTOR} bis {@link #MAX_TEMPO_FACTOR}
     *     begrenzt
     */
    void tempo(double factor) {
        tempoTarget = Math.max(MIN_TEMPO_FACTOR, Math.min(MAX_TEMPO_FACTOR, factor));
    }

    /**
     * Meldet das aktuelle Stück.
     *
     * @return Kennung des aktuellen Stücks oder {@code null} vor dem ersten Block
     */
    String playing() {
        var player = current;
        return player == null ? null : player.song.id;
    }

    /**
     * Wechselt bei Bedarf das Stück und glättet Intensität und Tempo; läuft in jedem Block, auch
     * bei stummer Musik. Das alte Stück blendet aus und reiht sich bei den ausklingenden ein.
     *
     * @param seconds Länge des Blocks in Sekunden
     */
    void update(double seconds) {
        String wanted = cue;
        var song = songs.get(wanted);
        if (song != null && (current == null || !current.song.id.equals(wanted))) {
            boolean first = current == null;
            if (current != null) {
                current.fade(0, FADE_OUT_SECONDS);
                if (fading.size() >= MAX_FADING_COUNT) fading.removeFirst();
                fading.add(current);
            }
            current = new SongPlayer(song, MusicEngine.BLOCK);
            current.fade(1, first ? 0 : FADE_IN_SECONDS);
        }
        double target = intensityTarget;
        if (intensity < 0) intensity = target;
        double tau = target > intensity ? INTENSITY_RISE_SECONDS : INTENSITY_FALL_SECONDS;
        intensity += (target - intensity) * (1 - Math.exp(-seconds / tau));
        tempo += (tempoTarget - tempo) * (1 - Math.exp(-seconds / TEMPO_SMOOTHING_SECONDS));
    }

    /**
     * Rendert den aktuellen Abspieler mit dem geglätteten Tempo und alle ausklingenden; stille
     * ausklingende fallen weg. Nur der aktuelle bekommt das Tempo.
     *
     * @param left linker Kanal, wird aufaddiert
     * @param right rechter Kanal, wird aufaddiert
     * @param n Abtastwerte, höchstens {@link MusicEngine#BLOCK}
     */
    void render(double[] left, double[] right, int n) {
        if (current != null) {
            current.tempo = tempo;
            current.render(left, right, n, intensity);
        }
        for (int i = fading.size() - 1; i >= 0; i--) {
            var player = fading.get(i);
            player.render(left, right, n, intensity);
            if (player.silent()) fading.remove(i);
        }
    }
}
