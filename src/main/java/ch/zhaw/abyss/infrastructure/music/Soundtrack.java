package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Musikspur des Bordaudios: wechselt das Stück mit Überblendung, glättet Intensität und Tempo und
 * rendert den aktuellen und die ausklingenden Abspieler.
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

    private final Map<String, Song> songs;
    private final List<SongPlayer> fading = new ArrayList<>(FADING_CAPACITY);
    private volatile String cue = "title";
    private volatile double intensityTarget = DEFAULT_INTENSITY, tempoTarget = 1;
    private SongPlayer current;
    private double intensity = UNSET_INTENSITY, tempo = 1;

    Soundtrack(Map<String, Song> songs) {
        this.songs = songs;
    }

    void cue(String id) {
        if (id != null) cue = id;
    }

    void intensity(double value) {
        intensityTarget = Math.max(0, Math.min(1, value));
    }

    void tempo(double factor) {
        tempoTarget = Math.max(MIN_TEMPO_FACTOR, Math.min(MAX_TEMPO_FACTOR, factor));
    }

    String playing() {
        var player = current;
        return player == null ? null : player.song.id;
    }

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
