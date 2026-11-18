package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.CueGolden;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.PcmGolden;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Golden-Master für Ton und Musikregie über die öffentliche Schnittstelle: Der Motor ohne
 * Tonausgabe rendert nach festen Plänen, und die Regie wird entlang fester Läufe des Testspielers
 * befragt. Beides hängt an der Mathematikbibliothek und gilt deshalb nur auf der Referenzplattform.
 * Die Partituren prüft der portable Test im Paket des Synthesizers.
 */
@Tag("golden")
@Tag("golden-reference")
@ExtendWith(GoldenExtension.class)
class MusicGoldenTest {
    /** Solldatei mit den Hashes der gerenderten Abtastwerte. */
    private static final String PCM_FILE = "pcm.txt";

    /** Solldatei mit dem Strom der Musikregie. */
    private static final String CUES_FILE = "cues.txt";

    @Test
    void theEngineRendersEverySongAndSoundAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, PCM_FILE, PcmGolden.lines());
    }

    @Test
    void theDirectorAnswersAlongFixedRunsAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, CUES_FILE, CueGolden.lines());
    }
}
