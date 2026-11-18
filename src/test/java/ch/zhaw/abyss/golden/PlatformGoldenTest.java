package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.MathFingerprint;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Hält fest, wie die Mathematikbibliothek der Referenzplattform rechnet: je Funktion ein Hash über
 * einen festen Strom von Argumenten. Der Test ist zugleich das kleinste Beispiel eines
 * plattformgebundenen Golden-Tests. Auf einer Plattform ohne eigene Sollwerte wird er übersprungen;
 * wer dort aufzeichnet, sieht im Vergleich der beiden Dateien, welche Funktion anders rechnet.
 */
@Tag("golden")
@Tag("golden-reference")
@ExtendWith(GoldenExtension.class)
class PlatformGoldenTest {
    /** Solldatei im Referenzverzeichnis. */
    private static final String FILE = "math.txt";

    @Test
    void theMathLibraryComputesLikeTheReferencePlatform() {
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, FILE, MathFingerprint.detail());
    }
}
