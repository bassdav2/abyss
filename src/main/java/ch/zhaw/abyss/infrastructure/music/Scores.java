package ch.zhaw.abyss.infrastructure.music;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Führt den Katalog der elf Stücke des Soundtracks in fester Spielreihenfolge.
 *
 * <p>Alle Stücke teilen ein Leitmotiv ({@link Motifs#THEME}, das frühere Titelthema D–F–E–C–D–A–G–E
 * über B♭maj7–C–Dm–A7); jede Sektion spielt es in ihrer Tonart und ihrem Stil. Je Stück baut eine
 * eigene Klasse die Partitur, von {@link TitleScore} bis {@link EndingScore}. Die Schichten
 * bestimmen, ab welcher Intensität eine Stimme mitspielt ({@link Layers}).
 *
 * <p>Die Reihenfolge ist Vertrag: {@link MusicEngine#songIds()} gibt sie heraus.
 */
final class Scores {
    private Scores() {}

    /**
     * Baut alle Stücke neu, in Spielreihenfolge.
     *
     * @return Stücke nach ihrer Kennung ({@link SongIds}), in der Reihenfolge des Einfügens
     */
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
