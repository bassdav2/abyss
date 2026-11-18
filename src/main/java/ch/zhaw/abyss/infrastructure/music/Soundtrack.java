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
    private final Map<String, Song> songs;
    private final List<SongPlayer> fading = new ArrayList<>(4);
    private volatile String cue = "title";
    private volatile double intensityTarget = .5, tempoTarget = 1;
    private SongPlayer current;
    private double intensity = -1, tempo = 1;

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
        tempoTarget = Math.max(.5, Math.min(1.5, factor));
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
                current.fade(0, 2.2);
                if (fading.size() >= 3) fading.removeFirst();
                fading.add(current);
            }
            current = new SongPlayer(song, MusicEngine.BLOCK);
            current.fade(1, first ? 0 : 1.4);
        }
        double target = intensityTarget;
        if (intensity < 0) intensity = target;
        double tau = target > intensity ? .5 : 3.5;
        intensity += (target - intensity) * (1 - Math.exp(-seconds / tau));
        tempo += (tempoTarget - tempo) * (1 - Math.exp(-seconds / 1.5));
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
