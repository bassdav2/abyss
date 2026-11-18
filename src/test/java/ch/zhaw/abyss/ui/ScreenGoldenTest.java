package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.golden.GoldenExtension;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.GoldenFile.Tier;
import ch.zhaw.abyss.qa.golden.ScreenWidgets;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;

/**
 * Golden-Master der Bordsystem-Bildschirme auf der Referenzplattform: Bilder jedes
 * Bildschirmzustands, Abläufe mit simulierten Eingaben samt Bild und der Probebildschirm der
 * Bedienelemente. Die Bilder hängen an der Mathematikbibliothek (Titelszene, Welt des Tauchgangs,
 * pulsierende Rahmen), deshalb gehören diese Sollwerte zur Referenzstufe. Was davon ohne Bild
 * prüfbar ist, prüft {@link ScreenLogicGoldenTest} auf jeder Plattform.
 *
 * <p>Der Test liegt im Paket der Bildschirme, weil deren Schnittstelle zum Hauptfenster paketintern
 * ist.
 */
@Tag("golden")
@Tag("golden-reference")
@ExtendWith(GoldenExtension.class)
class ScreenGoldenTest {
    /** Solldatei: eine Zeile je Bildschirmzustand mit den Hashes von 30 Bildern. */
    private static final String FRAMES_FILE = "frames-screens.txt";

    /** Solldatei: eine Zeile je simulierter Eingabe mit Aufrufen, Zustandsänderung und Bild. */
    private static final String ACTIONS_FILE = "frames-screens-actions.txt";

    /** Solldatei: eine Zeile je Eingabe auf dem Probebildschirm der Bedienelemente, mit Bild. */
    private static final String WIDGETS_FILE = "frames-screens-widgets.txt";

    @Test
    void everyScreenStateDrawsTheRecordedFrames() {
        GoldenFile.verify(Tier.REFERENCE, FRAMES_FILE, ScreenCatalog.lines());
    }

    @Test
    void simulatedInputLeadsToTheRecordedCallsStateChangesAndFrames() {
        var lines = new ArrayList<>(ScreenScripts.menus(true));
        lines.addAll(ScreenScripts.dive());
        GoldenFile.verify(Tier.REFERENCE, ACTIONS_FILE, lines);
    }

    @Test
    void widgetsDrawTheRecordedFramesForEveryInput() {
        GoldenFile.verify(Tier.REFERENCE, WIDGETS_FILE, ScreenWidgets.lines(true));
    }
}
