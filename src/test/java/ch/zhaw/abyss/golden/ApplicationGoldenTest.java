package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.ApplicationGolden;
import ch.zhaw.abyss.qa.golden.ApplicationOutcomes;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.ProgressionGolden;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Golden-Master-Tests der Anwendungsschicht: Tauchgänge über den Controller, die Verbuchung
 * konstruierter Ergebnisse und die Tabellen von Laufbahn und Freischaltungen. Die Tabellen brauchen
 * weder Tauchgang noch Mathematikfunktionen und gelten auf jeder Plattform; die beiden anderen
 * Sollwerte simulieren Räume und sind an die Referenzplattform gebunden.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class ApplicationGoldenTest {
    /** Solldatei der Tabellen von Laufbahn und Freischaltungen (portabel). */
    private static final String PROGRESSION_FILE = "progression.txt";

    /** Solldatei der Tauchgänge über den Controller (Referenzplattform). */
    private static final String APPLICATION_FILE = "application.txt";

    /** Solldatei der Verbuchung konstruierter Ergebnisse (Referenzplattform). */
    private static final String OUTCOMES_FILE = "application-outcomes.txt";

    @Test
    void careerAndUnlockTablesStayTheSame() {
        GoldenFile.verify(GoldenFile.Tier.PORTABLE, PROGRESSION_FILE, ProgressionGolden.tables());
    }

    @Test
    @Tag("golden-reference")
    void divesThroughTheControllerStayTheSame() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, APPLICATION_FILE, ApplicationGolden.dives());
    }

    @Test
    @Tag("golden-reference")
    void constructedOutcomesAreAccountedTheSame() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, OUTCOMES_FILE, ApplicationOutcomes.lines());
    }
}
