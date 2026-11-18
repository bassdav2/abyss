package ch.zhaw.abyss.golden;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.qa.golden.CampaignGolden;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Extra;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Scenario;
import ch.zhaw.abyss.qa.golden.GoldenTrace;
import ch.zhaw.abyss.qa.golden.Replay;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Selbsttest des Golden-Ziels «Domänen-Replay»: Der Katalog ist eindeutig, die Zeilen sind
 * wiederholbar, der Treiber für Läufe mit Zusätzen spielt ohne wirksamen Zusatz wie der gemeinsame
 * Treiber, und die schrittweise Ausgabe passt zu den Raumzeilen. Der Test vergleicht Läufe
 * untereinander und braucht keine Sollwerte; er gilt deshalb auf jeder Plattform.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class CampaignGoldenSelfTest {
    /** Startwert der Vergleichsläufe, wie der erste Lauf der Kampagnentests. */
    private static final long SEED = 7_919;

    /** Simulierte Sekunden der kurzen Läufe; reicht für die ersten Räume. */
    private static final double SHORT_RUN_SECONDS = 20;

    /** Kennzeichen einer Raumzeile mit Druckkapelle. */
    private static final String SHRINE_ROOM = "art=SHRINE";

    /** Anfang der Angabe der Züge in einer Raumzeile. */
    private static final String MOVES_FIELD = " zuege=";

    private static Scenario shortRun(String name, Set<Extra> extras) {
        var setup = RunSetup.standard(SEED, DiverClass.MECHANIC);
        var options = Replay.Options.standard().withMaxSeconds(SHORT_RUN_SECONDS);
        return new Scenario(name, "Selbsttest", () -> new GameRun(setup), options, extras);
    }

    private static List<String> rooms(Scenario scenario) {
        var lines = CampaignGolden.lines(scenario);
        return lines.subList(1, lines.size());
    }

    @Test
    void everyReferenceRunHasAUniqueName() {
        var names = new HashSet<String>();
        for (Scenario scenario : CampaignGolden.scenarios()) {
            assertTrue(names.add(scenario.name()), "doppelter Name: " + scenario.name());
            assertEquals(scenario.name(), CampaignGolden.scenario(scenario.name()).name());
        }
        assertThrows(IllegalArgumentException.class, () -> CampaignGolden.scenario("unbekannt"));
    }

    @Test
    void theLinesOfARunAreRepeatable() {
        var scenario = shortRun("lauf", EnumSet.allOf(Extra.class));
        assertEquals(CampaignGolden.lines(scenario), CampaignGolden.lines(scenario));
    }

    @Test
    void withoutAnEffectiveExtraTheScriptedDriverPlaysLikeTheReplay() {
        var replayed = rooms(shortRun("lauf", Set.of()));
        var scripted = rooms(shortRun("lauf", EnumSet.of(Extra.BARGAIN, Extra.MISUSE)));
        assertFalse(
                replayed.stream().anyMatch(line -> line.contains(SHRINE_ROOM)),
                "ohne Druckkapelle bleibt der Handel wirkungslos");
        assertEquals(replayed, scripted);
    }

    @Test
    void walkingToTheExitAddsMovesInClearedRooms() {
        var replayed = rooms(shortRun("lauf", Set.of()));
        var onFoot = rooms(shortRun("lauf", EnumSet.of(Extra.ON_FOOT)));
        assertTrue(moves(onFoot.getFirst()) > moves(replayed.getFirst()), onFoot.getFirst());
    }

    @Test
    void theTraceOfARoomHasOneLinePerMove() {
        var scenario = shortRun("lauf", Set.of());
        var trace = GoldenTrace.roomLines(scenario, 0, 0);
        long traced = trace.stream().filter(line -> line.startsWith("zug=")).count();
        assertEquals(moves(rooms(scenario).getFirst()), traced);
        assertThrows(
                IllegalArgumentException.class,
                () -> GoldenTrace.roomLines(scenario, 1, 0),
                "der kurze Lauf erreicht den zweiten Zyklus nicht");
    }

    private static long moves(String roomLine) {
        int start = roomLine.indexOf(MOVES_FIELD) + MOVES_FIELD.length();
        return Long.parseLong(roomLine.substring(start, roomLine.indexOf(' ', start)));
    }
}
