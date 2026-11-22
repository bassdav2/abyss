package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.qa.CampaignPilot;
import ch.zhaw.abyss.qa.golden.TablesRuns.Build;
import ch.zhaw.abyss.qa.golden.TablesRuns.Entry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Bergung nach einem Kampf für die Belohnungs-Sollwerte. Die Bergung eines Kampfraums wird erst
 * gewürfelt, wenn der letzte Gegner fällt. Deshalb setzt diese Klasse einen Tauchgang an einem
 * einzelnen Kampfraum mit einer kampfstarken Ausstattung fort und lässt den Testspieler genau
 * diesen Raum spielen. Jede Zeile hängt so nur an einem Raum, nicht am Weg dorthin.
 *
 * <p>Die Zeile nennt neben den Angeboten die Zahl der Schritte und einen Hash über den Zustand vor
 * jedem Schritt. Sind Schritte und Hash gleich, aber die Angebote anders, rechnen die
 * Belohnungsregeln anders; ändert sich der Hash, rechnet schon der Kampf anders.
 */
final class TablesLoot {
    /** Erster Startwert; jede Route benutzt den nächsten. */
    private static final long FIRST_SEED = 300;

    /** Zahl der Routen, aus denen Kampfräume gespielt werden. */
    private static final int ROUTES = 6;

    /** Druckstufen der Routen im Wechsel. */
    private static final int[] PRESSURES = {0, 2};

    /** Obergrenze der simulierten Zeit eines Raums in Sekunden. */
    private static final double ROOM_SECONDS = 180;

    /** Jede wievielte Nummer einen Kompass trägt beziehungsweise eine Entfesselung bereit hat. */
    private static final int VARIANTS = 4, COMPASS_VARIANT = 1, EVOLUTION_VARIANT = 2;

    /** Zahl der Vorräte im Wechsel: der Anfangsvorrat und alle Inhalte. */
    private static final int USED_POOLS = 2;

    /** Werkstattstufen, die die Figur je Sektion mitbringt. */
    private static final int LEVELS_PER_SECTOR = 2;

    private final List<String> lines = new ArrayList<>();
    private int number;

    private TablesLoot() {}

    /**
     * @return Zeilen der Bergungen nach einem Kampf
     */
    static List<String> lines() {
        var loot = new TablesLoot();
        loot.lines.add(TablesText.section("bergung nach dem kampf"));
        for (int route = 0; route < ROUTES; route++) loot.route(route);
        return loot.lines;
    }

    private void route(int route) {
        long seed = FIRST_SEED + route;
        int pressure = PRESSURES[route % PRESSURES.length];
        var generator = new RoomGenerator(seed, 0, pressure);
        for (int sector = 0; sector < RoomGenerator.SECTORS; sector++) {
            room(seed, pressure, TablesRuns.find(generator, sector, RoomPlan.Kind.COMBAT));
            room(seed, pressure, TablesRuns.find(generator, sector, RoomPlan.Kind.ELITE));
            room(seed, pressure, TablesRuns.find(generator, sector, RoomPlan.Kind.BOSS));
            room(seed, pressure, TablesRuns.find(generator, sector, RoomPlan.Kind.BRIDGE));
        }
        room(seed, pressure, special(generator));
    }

    /** Erster Patrouillenraum, dessen Zustand oder Bedrohung eine seltene Bergung verspricht. */
    private static RoomPlan special(RoomGenerator generator) {
        for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
            for (RoomPlan plan : generator.choices(depth))
                if (plan.kind() == RoomPlan.Kind.COMBAT
                        && (plan.condition() == RoomCondition.ALARM
                                || plan.condition() == RoomCondition.BREACH
                                || plan.threat() != Threat.NONE)) return plan;
        return null;
    }

    /** Kampfstarke Ausstattung, mit der der Testspieler jeden Raum des Grundspiels sichert. */
    private static Build fighter(int number) {
        Build build =
                TablesRuns.build()
                        .with(Item.SERVO, 5)
                        .with(Item.PLATING, 4)
                        .with(Item.MEDICAL, 4)
                        .with(Item.OVERCLOCK, 3)
                        .with(Item.LENS, 3)
                        .with(Item.NANITES, 3)
                        .with(Item.ORBITAL, 4)
                        .with(Item.TESLA_FIELD, 3)
                        .with(Item.ARC_COIL, 2)
                        .with(Item.REGEN, 2);
        if (number % VARIANTS == COMPASS_VARIANT) build.with(Item.COMPASS, 1);
        if (number % VARIANTS == EVOLUTION_VARIANT)
            build.with(Item.ORBITAL, Item.ORBITAL.maxStacks()).with(Item.AREA, 1);
        return build;
    }

    private void room(long seed, int pressure, RoomPlan plan) {
        if (plan == null) return;
        int current = number++;
        DiverClass diver = DiverClass.values()[current % DiverClass.values().length];
        var pool = TablesBuilds.poolAt(current % USED_POOLS);
        Entry entry =
                TablesRuns.entry()
                        .route(seed, 0, pressure)
                        .room(plan.depth(), plan.branch())
                        .diver(diver)
                        .items(fighter(current))
                        .pools(pool.items(), pool.weapons())
                        .fullHealth();
        entry.weapon(diver.weapon(), plan.sector() * LEVELS_PER_SECTOR);
        GameRun run = entry.restore();
        String head =
                String.format(Locale.ROOT, "bergung nr=%02d ", current)
                        + entry.text()
                        + " art="
                        + plan.kind().name()
                        + " zustand="
                        + plan.condition().name()
                        + " bedrohung="
                        + plan.threat().name()
                        + " vorrat="
                        + pool.name();
        lines.add(head + " | " + fight(run));
        if (run.view().phase() == GameRun.Phase.ROOM_CLEARED) take(run, current);
    }

    /**
     * Spielt den Raum mit dem Testspieler, bis er gesichert ist oder der Tauchgang endet, wie der
     * gemeinsame Treiber: Eingabe des Testspielers, ein Schritt, Ereignisse einmal entnehmen.
     */
    private static String fight(GameRun run) {
        var states = new Hash64();
        long limit = (long) (ROOM_SECONDS * Replay.STEPS_PER_SECOND);
        long steps = 0;
        while (run.view().phase() == GameRun.Phase.RUNNING && steps < limit) {
            StateDigest.state(states, run);
            run.update(Replay.STEP_SECONDS, CampaignPilot.input(run));
            run.drainEvents();
            steps++;
        }
        String fight = "schritte=" + steps + " kampf=" + states.hex();
        if (run.view().phase() != GameRun.Phase.ROOM_CLEARED)
            return fight + " | keine bergung, phase=" + run.view().phase().name();
        return fight + " | angebote=" + TablesText.offers(run.view().offers());
    }

    /** Nimmt ein Angebot der Bergung; ein zweites darf danach nicht mehr angenommen werden. */
    private void take(GameRun run, int current) {
        List<Offer> offers = List.copyOf(run.view().offers());
        if (offers.isEmpty()) return;
        Offer first = offers.get(current % offers.size());
        Offer second = offers.get((current + 1) % offers.size());
        boolean taken = run.take(first);
        lines.add(
                "  wahl "
                        + TablesText.offer(first)
                        + " -> "
                        + TablesText.yesNo(taken)
                        + " ereignisse="
                        + TablesRuns.eventText(run.drainEvents())
                        + " | zweite wahl -> "
                        + TablesText.yesNo(run.take(second))
                        + " | "
                        + TablesRuns.playerText(run));
    }
}
