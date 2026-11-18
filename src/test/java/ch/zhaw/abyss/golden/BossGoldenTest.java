package ch.zhaw.abyss.golden;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ch.zhaw.abyss.qa.golden.BossGolden;
import ch.zhaw.abyss.qa.golden.GoldenFile;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

/**
 * Hält die Zustandsmaschinen der Wächter fest: Jeder Wächter kämpft in Zyklus 0, 1 und 2 aus einem
 * festen Raumeingang gegen den Testspieler. Die Solldatei enthält jeden Wechsel von Muster,
 * Zustand, Phase, Schrittmarke und Wut als Klartextzeile und je Sekunde die Hashes des Zustands
 * nach jedem Schritt. Die erste abweichende Zeile nennt Szenario und Schritt, in dem sich ein
 * Wächter anders verhält als aufgezeichnet.
 */
@Tag("golden")
@Tag("golden-reference")
@ExtendWith(GoldenExtension.class)
class BossGoldenTest {
    @Test
    void everyGuardianFollowsItsRecordedTransitions() {
        var report = BossGolden.report();
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, BossGolden.FILE, report.lines());
        assertEquals(
                List.of(),
                report.uncovered(),
                "Jedes Muster und jeder Pflichtzustand jedes Wächters braucht ein Szenario");
    }
}
