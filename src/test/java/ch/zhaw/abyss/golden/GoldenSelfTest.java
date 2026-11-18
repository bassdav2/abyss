package ch.zhaw.abyss.golden;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.zhaw.abyss.qa.CampaignPilot;
import ch.zhaw.abyss.qa.golden.GoldenEnvironment;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.GoldenFile.Tier;
import ch.zhaw.abyss.qa.golden.Hash64;
import ch.zhaw.abyss.qa.golden.MathFingerprint;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Selbsttest des Golden-Master-Harness und Vorlage für Golden-Tests: Hash, Ablage mit Vergleich und
 * Aufzeichnung, Plattformwächter und feste Umgebung. Alle Dateien liegen in einem temporären
 * Verzeichnis; die Sollwerte des Projekts werden nicht berührt.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class GoldenSelfTest {
    /** Fingerabdruck einer erfundenen Plattform, für die es nie Sollwerte gibt. */
    private static final String FOREIGN_PLATFORM = "0123456789abcdef";

    private static final List<String> LINES = List.of("eins a=1", "zwei b=2", "drei c=3");

    @TempDir Path directory;

    private GoldenFile store(boolean record, boolean required) {
        return new GoldenFile(
                directory.resolve("soll"),
                directory.resolve("ist"),
                record,
                required,
                FOREIGN_PLATFORM);
    }

    @Test
    void hashOfKnownInputsHasKnownValues() {
        assertEquals("cbf29ce484222325", new Hash64().hex());
        assertEquals("af63bc49fd1c5448", new Hash64().add(1L).hex());
        assertEquals("af63bc49fd1c5448", new Hash64().add(1).hex());
        assertEquals("509c41b1fd1c4bf5", new Hash64().add(-1).hex());
        assertEquals("d02bbd4a075c5dbb", new Hash64().add(1.5).hex());
        assertEquals("e2dc7d1df810aa64", new Hash64().add("Abyss").hex());
        assertEquals("af63bc49fd1c5448", new Hash64().add(true).hex());
        assertEquals("af63bf49fd1c4121", new Hash64().add(false).hex());
        assertEquals("9af1ab8533d2c580", new Hash64().add(new int[] {3, -4, 5}).hex());
        assertEquals("5e0a1569a0001c1a", new Hash64().add(new double[] {.25, -2}).hex());
        assertEquals(0x22cd3bb8014ae476L, new Hash64().add(1).add(2).value());
        assertEquals("000000000000002a", Hash64.hex(42));
        assertEquals("3ff8000000000000", Hash64.bits(1.5));
    }

    @Test
    void hashDependsOnOrderSignOfZeroAndAbsentValues() {
        assertNotEquals(new Hash64().add(1).add(2).hex(), new Hash64().add(2).add(1).hex());
        assertNotEquals(new Hash64().add(0.0).hex(), new Hash64().add(-0.0).hex());
        assertNotEquals(
                new Hash64().add("ab").add("c").hex(), new Hash64().add("a").add("bc").hex());
        assertNotEquals(new Hash64().add((String) null).hex(), new Hash64().add("").hex());
        assertEquals(
                new Hash64().add(Tier.REFERENCE.ordinal()).hex(),
                new Hash64().ordinal(Tier.REFERENCE).hex());
        assertEquals(new Hash64().add("REFERENCE").hex(), new Hash64().name(Tier.REFERENCE).hex());
        assertNotEquals(
                new Hash64().ordinal(null).hex(), new Hash64().ordinal(Tier.PORTABLE).hex());
    }

    @Test
    void recordingWritesTheFileAndTheNextComparisonPasses() throws IOException {
        store(true, false).check(Tier.PORTABLE, "beispiel.txt", LINES);
        Path file = directory.resolve("soll/portable/beispiel.txt");
        assertEquals("eins a=1\nzwei b=2\ndrei c=3\n", Files.readString(file));
        store(false, false).check(Tier.PORTABLE, "beispiel.txt", LINES);
        assertFalse(Files.exists(directory.resolve("ist/portable/beispiel.txt")));
    }

    @Test
    void comparisonReportsTheFirstDifferingLineWithExpectedAndActual() throws IOException {
        store(true, false).check(Tier.PORTABLE, "beispiel.txt", LINES);
        var changed = List.of("eins a=1", "zwei b=7", "drei c=9");
        var error =
                assertThrows(
                        AssertionError.class,
                        () -> store(false, false).check(Tier.PORTABLE, "beispiel.txt", changed));
        assertTrue(error.getMessage().contains("erste Abweichung in Zeile 2"), error.getMessage());
        assertTrue(error.getMessage().contains("Soll: zwei b=2"), error.getMessage());
        assertTrue(error.getMessage().contains("Ist:  zwei b=7"), error.getMessage());
        Path actual = directory.resolve("ist/portable/beispiel.txt");
        assertEquals(changed, Files.readAllLines(actual));
        store(false, false).check(Tier.PORTABLE, "beispiel.txt", LINES);
        assertFalse(Files.exists(actual), "nach bestandenem Vergleich ist die Ist-Datei weg");
    }

    @Test
    void comparisonReportsMissingAndSurplusLines() {
        store(true, false).check(Tier.PORTABLE, "beispiel.txt", LINES);
        var shorter = LINES.subList(0, 2);
        var error =
                assertThrows(
                        AssertionError.class,
                        () -> store(false, false).check(Tier.PORTABLE, "beispiel.txt", shorter));
        assertTrue(error.getMessage().contains("erste Abweichung in Zeile 3"), error.getMessage());
        assertTrue(error.getMessage().contains("Ist:  (Dateiende)"), error.getMessage());
        var longer = List.of("eins a=1", "zwei b=2", "drei c=3", "vier d=4");
        error =
                assertThrows(
                        AssertionError.class,
                        () -> store(false, false).check(Tier.PORTABLE, "beispiel.txt", longer));
        assertTrue(error.getMessage().contains("erste Abweichung in Zeile 4"), error.getMessage());
        assertTrue(error.getMessage().contains("Soll: (Dateiende)"), error.getMessage());
    }

    @Test
    void lineEndingsOfTheStoredFileDoNotMatter() throws IOException {
        Path file = directory.resolve("soll/portable/beispiel.txt");
        Files.createDirectories(file.getParent());
        Files.writeString(file, String.join("\r\n", LINES) + "\r\n", StandardCharsets.UTF_8);
        store(false, false).check(Tier.PORTABLE, "beispiel.txt", LINES);
    }

    @Test
    void aMissingFileFailsAndLeavesTheActualLines() {
        var error =
                assertThrows(
                        AssertionError.class,
                        () -> store(false, false).check(Tier.PORTABLE, "neu.txt", LINES));
        assertTrue(error.getMessage().contains("Solldatei fehlt"), error.getMessage());
        assertTrue(Files.exists(directory.resolve("ist/portable/neu.txt")));
    }

    @Test
    void referenceValuesOfAnUnknownPlatformAbortUnlessRequired() {
        var missing =
                assertThrows(
                        GoldenFile.PlatformMissingException.class,
                        () -> store(false, false).check(Tier.REFERENCE, "bild.txt", LINES));
        assertTrue(missing.getMessage().contains(FOREIGN_PLATFORM), missing.getMessage());
        assertTrue(missing.getMessage().contains("goldenRecord"), missing.getMessage());
        var required =
                assertThrows(
                        AssertionError.class,
                        () -> store(false, true).check(Tier.REFERENCE, "bild.txt", LINES));
        assertTrue(required.getMessage().contains(GoldenFile.REQUIRED_PROPERTY));
    }

    @Test
    void recordingReferenceValuesCreatesThePlatformDirectoryWithItsDescription()
            throws IOException {
        store(true, false).check(Tier.REFERENCE, "bild.txt", LINES);
        Path platform = directory.resolve("soll").resolve(FOREIGN_PLATFORM);
        var description = Files.readAllLines(platform.resolve(GoldenFile.PLATFORM_FILE));
        assertEquals("fingerabdruck=" + FOREIGN_PLATFORM, description.getFirst());
        assertTrue(description.contains("architektur=" + System.getProperty("os.arch")));
        assertTrue(description.stream().anyMatch(line -> line.startsWith("commit=")));
        store(false, true).check(Tier.REFERENCE, "bild.txt", LINES);
        var error =
                assertThrows(
                        AssertionError.class,
                        () -> store(false, false).check(Tier.REFERENCE, "fehlt.txt", LINES));
        assertTrue(error.getMessage().contains("Solldatei fehlt"), error.getMessage());
    }

    @Test
    void linesThatDependOnNamesFromTheCodeAreRejected() {
        var golden = store(true, false);
        for (String line :
                List.of(
                        "RunCheckpoint[seed=1, cycle=0]",
                        "klasse ch.zhaw.abyss.domain.Item",
                        "wert java.lang.Object@1b2c3d4e",
                        "zwei\nZeilen"))
            assertThrows(
                    IllegalArgumentException.class,
                    () -> golden.check(Tier.PORTABLE, "beispiel.txt", List.of(line)),
                    line);
        assertThrows(
                IllegalArgumentException.class,
                () -> golden.check(Tier.PORTABLE, "beispiel.txt", List.of()));
        assertThrows(
                IllegalArgumentException.class,
                () -> golden.check(Tier.PORTABLE, "../draussen.txt", LINES));
        assertFalse(Files.exists(directory.resolve("soll/portable/beispiel.txt")));
    }

    @Test
    void theMathFingerprintIsRepeatableAndListsEveryFunction() {
        String fingerprint = MathFingerprint.current();
        assertTrue(fingerprint.matches("[0-9a-f]{16}"), fingerprint);
        assertEquals(fingerprint, MathFingerprint.compute());
        var detail = MathFingerprint.detail();
        assertEquals(13, detail.size(), "zwölf Funktionen und die Summe");
        assertEquals("gesamt " + fingerprint, detail.getLast());
    }

    @Test
    void theEnvironmentFixesLocaleAndPilotAndRestoresBoth() {
        Locale before = Locale.getDefault();
        boolean pilotBefore = CampaignPilot.autoLevel;
        try {
            Locale.setDefault(Locale.US);
            CampaignPilot.autoLevel = false;
            try (var _ = GoldenEnvironment.open()) {
                assertEquals(GoldenEnvironment.LOCALE, Locale.getDefault());
                assertEquals("1.5", String.format("%.1f", 1.5), "Dezimalpunkt wie in de-CH");
                assertTrue(CampaignPilot.autoLevel);
            }
            assertEquals(Locale.US, Locale.getDefault());
            assertEquals(Locale.US, Locale.getDefault(Locale.Category.FORMAT));
            assertFalse(CampaignPilot.autoLevel);
        } finally {
            Locale.setDefault(before);
            CampaignPilot.autoLevel = pilotBefore;
        }
    }
}
