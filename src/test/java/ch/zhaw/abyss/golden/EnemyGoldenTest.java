package ch.zhaw.abyss.golden;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ch.zhaw.abyss.qa.golden.EnemyGolden;
import ch.zhaw.abyss.qa.golden.GoldenFile;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

/**
 * Hält das Verhalten jeder Gegnerart fest: Jede Art tritt in einem festen Raum gegen den
 * Testspieler an. Die Solldatei enthält je Art und Sekunde die Hashes der Gegner dieser Art und des
 * gesamten Zustands nach jedem Schritt. Die erste abweichende Zeile nennt die Art und die Sekunde,
 * in der sie sich anders verhält als aufgezeichnet.
 */
@Tag("golden")
@Tag("golden-reference")
@ExtendWith(GoldenExtension.class)
class EnemyGoldenTest {
    @Test
    void everyEnemyKindBehavesAsRecordedInItsRoom() {
        var report = EnemyGolden.report();
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, EnemyGolden.FILE, report.lines());
        assertEquals(
                List.of(),
                report.uncovered(),
                "Jede Gegnerart muss in ihrem Raum auftreten und ihr Verhalten ganz durchlaufen");
    }
}
