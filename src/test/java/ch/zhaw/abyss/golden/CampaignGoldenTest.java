package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.CampaignGolden;
import ch.zhaw.abyss.qa.golden.GoldenFile;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Golden-Master der Domänensimulation: Der Testspieler spielt die Referenzläufe (Kampagne,
 * Ausrüstungsmatrix, Entfesselungen, Drehbuchläufe, Endgame, Mehrzyklenlauf), und jeder Raum muss
 * Zug für Zug denselben Zustand, dieselben Ereignisse und dieselben Eingaben ergeben wie
 * aufgezeichnet. Die erste abweichende Zeile nennt Lauf und Raum; den ersten abweichenden Zug zeigt
 * {@code ./gradlew goldenTrace -Prun=<Lauf> -Proom=<Raum>}.
 */
@Tag("golden")
@Tag("golden-reference")
@ExtendWith(GoldenExtension.class)
class CampaignGoldenTest {
    @Test
    void theReferenceRunsPlayExactlyAsRecorded() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, CampaignGolden.FILE, CampaignGolden.lines());
    }
}
