package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.ArtGolden;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.GoldenFile.Tier;
import ch.zhaw.abyss.qa.golden.PixelGolden;
import ch.zhaw.abyss.qa.golden.RenderPartsGolden;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Golden-Master der Darstellung ohne ganzen Tauchgang: die Grundoperationen der Pixelebene, alle
 * gemalten Grafiken und die einzeln aufrufbaren Bausteine des Renderers. Die Pixelebene rechnet
 * ohne Winkelfunktionen und gilt auf jeder Plattform; die beiden anderen Tests gehören zur
 * Referenzstufe.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class ArtGoldenTest {
    @Test
    void thePixelLayerDrawsAsRecorded() {
        GoldenFile.verify(Tier.PORTABLE, PixelGolden.FILE, PixelGolden.lines());
    }

    @Test
    @Tag("golden-reference")
    void allPaintedGraphicsLookAsRecorded() {
        GoldenFile.verify(Tier.REFERENCE, ArtGolden.FILE, ArtGolden.lines());
    }

    @Test
    @Tag("golden-reference")
    void theRendererPartsDrawAsRecorded() {
        GoldenFile.verify(Tier.REFERENCE, RenderPartsGolden.FILE, RenderPartsGolden.lines());
    }
}
