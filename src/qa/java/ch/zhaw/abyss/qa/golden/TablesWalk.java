package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.qa.golden.TablesRuns.Entry;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Was die Interaktionstaste auf dem Weg durch einen Raum auslösen würde, für die
 * Belohnungs-Sollwerte. Die Figur läuft von der Tür nach rechts bis zum Ausgang; jede Stelle, an
 * der die Interaktion wechselt, steht in der Zeile. So sind die Zonen um Bergung, Händlerin,
 * Werkbank, Kapelle und Ausgang festgehalten und ebenso, dass eine angenommene Belohnung ihre Zone
 * schliesst.
 */
final class TablesWalk {
    /** Startwert der Räume dieser Tabelle. */
    private static final long SEED = 500;

    /** Sektion, in der die Räume gesucht werden; sie hat alle vier Sonderräume. */
    private static final int SECTOR = 1;

    /** Simulierte Schritte eines Wegs: zehn Sekunden reichen durch jeden Raum ohne Kampf. */
    private static final int WALK_STEPS = 10 * Replay.STEPS_PER_SECOND;

    /** Schrott der Figur: reicht für das erste Angebot jedes Raums und das Schrottopfer. */
    private static final int WALK_SALVAGE = 200;

    /** Raumarten ohne Kampf: Sie sind beim Betreten gesichert. */
    private static final List<RoomPlan.Kind> KINDS =
            List.of(
                    RoomPlan.Kind.WORKSHOP,
                    RoomPlan.Kind.MERCHANT,
                    RoomPlan.Kind.SHRINE,
                    RoomPlan.Kind.CACHE);

    private TablesWalk() {}

    /**
     * @return Zeilen der Wege durch die Räume
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.add(TablesText.section("interaktion auf dem weg durch den raum"));
        var generator = new RoomGenerator(SEED, 0);
        for (RoomPlan.Kind kind : KINDS) {
            RoomPlan plan = TablesRuns.find(generator, SECTOR, kind);
            Entry entry = TablesRuns.entry().route(SEED, 0, 0).room(plan.depth(), plan.branch());
            entry.supplies(WALK_SALVAGE, TablesRuns.STANDARD_KITS);
            lines.add("weg " + kind.name() + " unberuehrt: " + walk(entry.restore()));
            GameRun used = entry.restore();
            String action = use(used);
            lines.add("weg " + kind.name() + " nach " + action + ": " + walk(used));
        }
        lines.add(
                "weg im kampf: "
                        + walk(TablesRuns.entry().route(SEED, 0, 0).fullHealth().restore()));
        return lines;
    }

    /** Nimmt die Belohnung des Raums an: Reparatur, erstes Angebot oder ersten möglichen Handel. */
    private static String use(GameRun run) {
        if (run.repair()) return "reparatur";
        for (ShrineDeal deal : run.view().deals()) if (run.acceptDeal(deal)) return "handel";
        for (Offer offer : run.view().offers()) if (run.take(offer)) return "annahme";
        return "nichts";
    }

    /** Läuft nach rechts und notiert jede Stelle, an der die Interaktion wechselt. */
    private static String walk(GameRun run) {
        InputFrame right = InputFrame.builder().right().build();
        var text = new StringJoiner(" ");
        Interaction last = null;
        for (int step = 0; step <= WALK_STEPS; step++) {
            Interaction now = run.view().interaction();
            if (now != last) text.add(now.name() + "(x=" + run.view().player().x() + ")");
            last = now;
            run.update(Replay.STEP_SECONDS, right);
            run.drainEvents();
        }
        return text
                + " ende(x="
                + run.view().player().x()
                + " phase="
                + run.view().phase().name()
                + ")";
    }
}
