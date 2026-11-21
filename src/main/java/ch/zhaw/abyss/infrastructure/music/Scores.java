package ch.zhaw.abyss.infrastructure.music;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Die Partituren des Soundtracks. Alle Stücke teilen ein Leitmotiv (das frühere Titelthema
 * D–F–E–C–D–A–G–E über B♭maj7–C–Dm–A7), jede Sektion spielt es in ihrer Tonart und ihrem Stil. Die
 * Schichten (layer) bestimmen, ab welcher Intensität eine Stimme mitspielt: 0 Grundierung, 0.3 Bass
 * und Becken, 0.5 Schlagzeug, 0.75 Melodie, 0.9 volle Wucht.
 */
final class Scores {
    private Scores() {}

    /** Alle Stücke in Spielreihenfolge. */
    static Map<String, Song> all() {
        var songs = new LinkedHashMap<String, Song>();
        for (var song :
                new Song[] {
                    TitleScore.build(),
                    HoldScore.build(),
                    EngineScore.build(),
                    ResearchScore.build(),
                    CommandScore.build(),
                    BossScore.build(),
                    CaptainScore.build(),
                    EmpressScore.build(),
                    AbyssScore.build(),
                    HavenScore.build(),
                    EndingScore.build()
                }) songs.put(song.id, song);
        return songs;
    }
}
