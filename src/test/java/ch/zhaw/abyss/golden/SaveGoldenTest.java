package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.GoldenFile.Tier;
import ch.zhaw.abyss.qa.golden.SaveGolden;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Golden-Master der Spielstände: Lesen, Schreiben, Rundreise, Übertragung der Formate 1 und 2,
 * Grenzfälle, Sicherungskopien und Fortsetzen. Die Eingaben liegen unter {@code
 * src/test/resources/golden/saves}; gearbeitet wird in einem temporären Verzeichnis. Alle Tests
 * ausser dem letzten gelten auf jeder Plattform.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class SaveGoldenTest {
    @TempDir Path workspace;

    @Test
    void fixedSavesOfAllFormatsAreReadAsRecorded() throws IOException {
        var lines = new SaveGolden(workspace).reading();
        GoldenFile.verify(Tier.PORTABLE, SaveGolden.READ_FILE, lines);
    }

    @Test
    void savesAreWrittenAndSurviveTheRoundTripAsRecorded() throws IOException {
        var lines = new SaveGolden(workspace).writing();
        GoldenFile.verify(Tier.PORTABLE, SaveGolden.WRITE_FILE, lines);
    }

    @Test
    void damagedOutdatedAndUnusualFilesAreHandledAsRecorded() throws IOException {
        var lines = new SaveGolden(workspace).edgeCases();
        GoldenFile.verify(Tier.PORTABLE, SaveGolden.EDGE_FILE, lines);
    }

    @Test
    void backupsAppearExactlyWhenRecorded() throws IOException {
        var lines = new SaveGolden(workspace).backups();
        GoldenFile.verify(Tier.PORTABLE, SaveGolden.BACKUP_FILE, lines);
    }

    @Test
    void theApplicationSavesNewDivesAndProfileChangesAsRecorded() throws IOException {
        var lines = new SaveGolden(workspace).application();
        GoldenFile.verify(Tier.PORTABLE, SaveGolden.SERVICE_FILE, lines);
    }

    @Test
    void resumingAcceptsAndRejectsCheckpointsAsRecorded() throws IOException {
        var lines = new SaveGolden(workspace).resuming();
        GoldenFile.verify(Tier.PORTABLE, SaveGolden.RESUME_FILE, lines);
    }

    @Test
    @Tag("golden-reference")
    void resumedDivesPlayTheirFirstRoomAsRecorded() throws IOException {
        var lines = new SaveGolden(workspace).continuation();
        GoldenFile.verify(Tier.REFERENCE, SaveGolden.CONTINUE_FILE, lines);
    }
}
