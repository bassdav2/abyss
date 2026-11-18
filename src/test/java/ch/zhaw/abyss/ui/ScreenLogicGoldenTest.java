package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.golden.GoldenExtension;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.GoldenFile.Tier;
import ch.zhaw.abyss.qa.golden.ScreenWidgets;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Golden-Master für das Verhalten der Oberfläche ohne Bild, gültig auf jeder Plattform: Abläufe in
 * den Menüs (Fokus, Käufe, Seed-Feld, Wahlschalter, Einstellungen) als Klartext der ausgelösten
 * Aufrufe und Zustandsänderungen, die Fokusregeln der Bedienelemente auf einem Probebildschirm und
 * die Übersetzung von Tasten und Maus in Eingaben des Tauchgangs. Hier rechnen nur ganze Zahlen,
 * Vergleiche und Grundrechenarten; die Bilder dazu prüft {@link ScreenGoldenTest}.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class ScreenLogicGoldenTest {
    /** Solldatei: eine Zeile je simulierter Eingabe in den Menüs. */
    private static final String MENUS_FILE = "frames-screens-menus.txt";

    /** Solldatei: eine Zeile je Eingabe auf dem Probebildschirm der Bedienelemente. */
    private static final String WIDGETS_FILE = "frames-screens-widgets.txt";

    /** Solldatei: eine Zeile je belegter Taste und je Schritt der Tasten- und Mausfolgen. */
    private static final String INPUT_FILE = "frames-screens-input.txt";

    @Test
    void menuInputLeadsToTheRecordedCallsAndStateChanges() {
        GoldenFile.verify(Tier.PORTABLE, MENUS_FILE, ScreenScripts.menus(false));
    }

    @Test
    void widgetsFollowTheRecordedFocusAndValueRules() {
        GoldenFile.verify(Tier.PORTABLE, WIDGETS_FILE, ScreenWidgets.lines(false));
    }

    @Test
    void keysAndMouseBecomeTheRecordedDiveInput() {
        GoldenFile.verify(Tier.PORTABLE, INPUT_FILE, ScreenKeyboard.lines());
    }
}
