package ch.zhaw.abyss.golden;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ch.zhaw.abyss.qa.golden.EnumGolden;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.PlanGolden;
import ch.zhaw.abyss.qa.golden.RewardGolden;
import ch.zhaw.abyss.qa.golden.ScalingGolden;
import ch.zhaw.abyss.qa.golden.StatGolden;
import ch.zhaw.abyss.qa.golden.TablesContent;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Golden-Master der Tabellen: Raumpläne, Datentabellen der Aufzählungen und der Inhaltskatalog
 * gelten auf jeder Plattform; abgeleitete Kampfwerte, Skalierung und Belohnungen hängen an der
 * Mathematikbibliothek und laufen nur mit den Sollwerten der Referenzplattform.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class TablesGoldenTest {
    /** Quelltext der Produktion relativ zur Projektwurzel. */
    private static final Path PRODUCTION_SOURCES = Path.of("src", "main", "java");

    /** Deklaration einer Aufzählung in einer Quelltextzeile, nicht in einem Kommentar. */
    private static final Pattern ENUM_DECLARATION =
            Pattern.compile("^\\s*(?:(?:public|protected|private|static)\\s+)*enum\\s+(\\w+)");

    @Test
    void theRoomGeneratorBuildsTheRecordedPlans() {
        GoldenFile.verify(GoldenFile.Tier.PORTABLE, PlanGolden.FILE, PlanGolden.lines());
    }

    @Test
    void theDataTablesOfAllEnumsAreAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.PORTABLE, EnumGolden.FILE, EnumGolden.lines());
    }

    @Test
    void everyEnumOfTheProductionHasATableOrIsKnownToBeUnreachable() throws IOException {
        List<String> declared = declaredEnums();
        assertEquals(
                declared.size(),
                EnumGolden.enumTableCount() + EnumGolden.UNREACHABLE_ENUMS,
                "Die Liste der Aufzählungen im Harness passt nicht mehr zum Quelltext. Neue"
                        + " Aufzählung in die Tabellen aufnehmen oder als nicht erreichbar"
                        + " zählen. Im Quelltext deklariert: "
                        + declared);
    }

    @Test
    void theContentCatalogMatchesTheDocument() {
        TablesContent.verify();
    }

    @Test
    @Tag("golden-reference")
    void theStatSheetsAreAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, StatGolden.FILE, StatGolden.lines());
    }

    @Test
    @Tag("golden-reference")
    void theScalingFormulasAreAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, ScalingGolden.FILE, ScalingGolden.lines());
    }

    @Test
    @Tag("golden-reference")
    void theRolledRewardsAreAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, RewardGolden.FILE, RewardGolden.lines());
    }

    /**
     * @return jede Aufzählung, die der Quelltext der Produktion deklariert, als «Datei: Name»
     */
    private static List<String> declaredEnums() throws IOException {
        var declared = new ArrayList<String>();
        List<Path> files;
        try (var paths = Files.walk(PRODUCTION_SOURCES)) {
            files = paths.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
        for (Path file : files)
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                var matcher = ENUM_DECLARATION.matcher(line);
                if (matcher.find()) declared.add(file.getFileName() + ": " + matcher.group(1));
            }
        return declared;
    }
}
