package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.golden.GoldenExtension;
import ch.zhaw.abyss.qa.golden.GoldenFile;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;

/**
 * Golden-Master für die Partituren des Soundtracks: Notenschrift, Klangpalette und je Stück Tempo,
 * Länge, Harmoniefolge und die Noten jeder Stimme. Der Test liegt im Paket des Synthesizers, weil
 * Partituren von aussen nicht lesbar sind. Die Partituren hängen nur an Grundrechenarten und gelten
 * auf jeder Plattform.
 *
 * <p>Dazu kommt, nur auf der Referenzplattform, der Klang jedes einzelnen Bausteins des
 * Synthesizers. Er grenzt eine Abweichung im Ton der Stücke auf den tiefsten betroffenen Baustein
 * ein.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class ScoreGoldenTest {
    /** Solldatei mit Notenschrift, Klangpalette und Partituren. */
    private static final String SCORES_FILE = "scores.txt";

    /** Solldatei der Referenzplattform mit den Bausteinen des Synthesizers. */
    private static final String VOICES_FILE = "music-voices.txt";

    @Test
    @Tag("golden-reference")
    void theBuildingBlocksOfTheSynthesizerSoundAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, VOICES_FILE, MusicVoiceLines.lines());
    }

    @Test
    void notationPaletteAndScoresAreAsRecorded() {
        var lines = new ArrayList<String>();
        lines.addAll(MusicNotationLines.lines());
        lines.addAll(MusicScoreLines.lines());
        GoldenFile.verify(GoldenFile.Tier.PORTABLE, SCORES_FILE, lines);
    }
}
