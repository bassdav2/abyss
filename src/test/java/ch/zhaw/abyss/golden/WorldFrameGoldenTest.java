package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.WorldFrameGolden;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Golden-Master der Weltbilder: Ein ganzer Tauchgang und feste Szenen werden Bild für Bild in der
 * Folge der Spielschleife gezeichnet; die Pixel der Welt und der Oberflächenebene sowie Zeitlupe
 * und Trefferpause der Darstellung müssen bitgenau den Sollwerten entsprechen. Bei einer Abweichung
 * nennt die Meldung die erste abweichende Zeile und den Ort der abgelegten Bilder.
 */
@Tag("golden")
@Tag("golden-reference")
@ExtendWith(GoldenExtension.class)
class WorldFrameGoldenTest {
    @Test
    void theWorldIsDrawnExactlyAsRecorded() {
        WorldFrameGolden.verify();
    }
}
