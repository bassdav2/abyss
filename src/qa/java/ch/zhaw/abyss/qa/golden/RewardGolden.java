package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesMeta.Field;
import ch.zhaw.abyss.qa.golden.TablesRuns.Entry;
import ch.zhaw.abyss.qa.golden.TablesRuns.Perks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sollwerte der Belohnungen: welche Angebote ein Raum würfelt und was ihre Annahme bewirkt. Erfasst
 * sind Schwarzmarkt, Werkstatt, Druckkapelle, Versorgung, Levelaufstiege, die Startvorteile der
 * Laufbahn und die Bergung nach einem Kampf.
 *
 * <p>Räume ohne Kampf öffnen ihre Belohnung beim Betreten. Dafür wird ein Tauchgang an dem Raum
 * fortgesetzt ({@link TablesRuns}); die Zeilen hängen dann nur an Raumerzeugung, Zufallsgenerator
 * und Belohnungsregeln, nicht am Kampf. Dasselbe gilt für Levelaufstiege: Ein Raumeingang mit
 * offenen Aufstiegen würfelt die Karten sofort. Die Bergung nach einem Kampf entsteht erst, wenn
 * der Raum gesichert ist; diese Räume spielt der Testspieler ({@link TablesLoot}). Wo im Raum die
 * Interaktionstaste welche Belohnung öffnet, zeigt {@link TablesWalk}.
 *
 * <p>Zustände wechseln mit der laufenden Nummer: Startwert, Zyklus, Druckstufe, Sektion, Klasse,
 * Ausstattung ({@link TablesBuilds}) und freigeschalteter Vorrat.
 */
public final class RewardGolden {
    /** Name der Solldatei in der Referenzstufe. */
    public static final String FILE = "rewards.txt";

    /** Erster Startwert; jede laufende Nummer benutzt den nächsten. */
    private static final long FIRST_SEED = 100;

    /**
     * Zyklen im Wechsel; das Grundspiel kommt am häufigsten vor. Die Länge ist teilerfremd zur Zahl
     * der Ausstattungen, Klassen und Druckstufen, damit jede Kombination vorkommt.
     */
    private static final int[] CYCLES = {0, 1, 0, 2, 0, 1, 0};

    /** Druckstufen im Wechsel; sie verteuern den Schwarzmarkt. */
    private static final int[] PRESSURES = {0, 2, 5};

    /** Zahl der Schwarzmärkte, Werkstätten, Druckkapellen und Versorgungsräume. */
    private static final int MERCHANTS = 32, WORKSHOPS = 16, SHRINES = 24, CACHES = 8;

    /** Zahl der Raumeingänge mit offenen Levelaufstiegen. */
    private static final int LEVEL_UPS = 60;

    /** Zahl der Tauchgänge mit Startvorteilen der Laufbahn. */
    private static final int CAREER_STARTS = 12;

    /** Schrott am Schwarzmarkt im Wechsel: reicht für wenige bis alle Angebote. */
    private static final int[] MERCHANT_SALVAGE = {60, 100, 140, 400};

    /** Schrott in der Werkstatt: genug für mehrere Waffenstufen. */
    private static final int WORKSHOP_SALVAGE = 400;

    /** Werkstattstufen im Wechsel: neu, mittel, eine unter der höchsten, die höchste. */
    private static final int[] WORKSHOP_LEVELS = {0, 3, Weapon.MAX_LEVEL - 1, Weapon.MAX_LEVEL};

    /** Schrott in der Kapelle im Wechsel: knapp unter und auf dem Preis des Schrottopfers. */
    private static final int[] SHRINE_SALVAGE = {0, 39, 40, 200};

    /** Reparatursets in der Kapelle im Wechsel: keines, eines, die übliche Kapazität. */
    private static final int[] SHRINE_KITS = {0, 1, 3};

    /** Obergrenze der Wahlen je Szenario; schützt vor einer Endlosschleife. */
    private static final int MAX_CHOICES = 12;

    /** Überladungsstufen und offene Aufstiege der Levelaufstiege im Wechsel. */
    private static final int LEVEL_SPAN = 11, FIRST_LEVEL = 4, PENDING_SPAN = 4;

    /** Jeder wievielte Raumeingang mit Aufstiegen eine zusätzliche Karte der Laufbahn erhält. */
    private static final int EXTRA_CARD_PERIOD = 3;

    /**
     * Perioden der Startvorteile: seltene Module 0 bis 3, Aufstiege 0 bis 2, Waffenstufe 0 bis 10.
     */
    private static final int START_RARE_SPAN = 4, START_LEVEL_SPAN = 3, START_WEAPON_SPAN = 11;

    private final List<String> lines = new ArrayList<>();

    private RewardGolden() {}

    /**
     * @return alle Zeilen der Solldatei
     */
    public static List<String> lines() {
        var golden = new RewardGolden();
        golden.merchants();
        golden.workshops();
        golden.shrines();
        golden.caches();
        golden.levelUps();
        golden.careerStarts();
        golden.lines.addAll(TablesWalk.lines());
        golden.lines.addAll(TablesLoot.lines());
        return golden.lines;
    }

    /** Raumeingang der laufenden Nummer: Startwert, Zyklus, Druckstufe, Klasse, Ausstattung. */
    private static Entry entry(int number) {
        var build = TablesBuilds.build(number);
        var pool = TablesBuilds.pool(number);
        return TablesRuns.entry()
                .route(
                        FIRST_SEED + number,
                        CYCLES[number % CYCLES.length],
                        PRESSURES[number % PRESSURES.length])
                .diver(diver(number))
                .items(build.items())
                .pools(pool.items(), pool.weapons());
    }

    private static DiverClass diver(int number) {
        return DiverClass.values()[number % DiverClass.values().length];
    }

    /** Legt den Raum eines Eingangs auf den ersten Raum der Art ab der Sektion der Nummer. */
    private static boolean place(Entry entry, int number, RoomPlan.Kind kind) {
        var generator =
                new RoomGenerator(
                        FIRST_SEED + number,
                        CYCLES[number % CYCLES.length],
                        PRESSURES[number % PRESSURES.length]);
        for (int offset = 0; offset < RoomGenerator.SECTORS; offset++) {
            int sector = (number + offset) % RoomGenerator.SECTORS;
            RoomPlan plan = TablesRuns.find(generator, sector, kind);
            if (plan == null) continue;
            entry.room(plan.depth(), plan.branch());
            return true;
        }
        return false;
    }

    private static String head(String label, int number, Entry entry) {
        return String.format(Locale.ROOT, "%s nr=%02d ", label, number)
                + entry.text()
                + " ausstattung="
                + TablesBuilds.build(number).name()
                + " vorrat="
                + TablesBuilds.pool(number).name();
    }

    /** Kurzer Stand nach einer Annahme: Ergebnis, Vorräte und die ausgelösten Ereignisse. */
    private static String outcome(GameRun run, boolean accepted) {
        var player = run.view().player();
        return TablesText.yesNo(accepted)
                + " schrott="
                + player.supplies().salvage()
                + " sets="
                + player.supplies().repairKits()
                + " leben="
                + player.health()
                + "/"
                + player.maxHealth()
                + " energie="
                + player.supplies().energy()
                + " waffenstufe="
                + player.build().weaponLevel()
                + " ereignisse="
                + TablesRuns.eventText(run.drainEvents());
    }

    private void close(GameRun run) {
        lines.add("  am ende: " + TablesRuns.playerText(run));
        lines.add(
                "  am ende: angebote="
                        + TablesText.offers(run.view().offers())
                        + " bergung_offen="
                        + TablesText.yesNo(run.view().rewardAvailable())
                        + " interaktion="
                        + run.view().interaction().name());
    }

    private void takeAll(GameRun run) {
        for (Offer offer : List.copyOf(run.view().offers()))
            lines.add("  kauf " + TablesText.offer(offer) + " -> " + outcome(run, run.take(offer)));
    }

    private void merchants() {
        lines.add(TablesText.section("schwarzmarkt"));
        for (int number = 0; number < MERCHANTS; number++) {
            Entry entry = entry(number);
            if (!place(entry, number, RoomPlan.Kind.MERCHANT)) continue;
            entry.supplies(MERCHANT_SALVAGE[number % MERCHANT_SALVAGE.length], 1);
            GameRun run = entry.restore();
            lines.add(
                    head("schwarzmarkt", number, entry)
                            + " | angebote="
                            + TablesText.offers(run.view().offers()));
            takeAll(run);
            takeAll(run);
            close(run);
        }
    }

    private void workshops() {
        lines.add(TablesText.section("werkstatt"));
        for (int number = 0; number < WORKSHOPS; number++) {
            Entry entry = entry(number);
            if (!place(entry, number, RoomPlan.Kind.WORKSHOP)) continue;
            int level = WORKSHOP_LEVELS[number % WORKSHOP_LEVELS.length];
            entry.weapon(diver(number).weapon(), level).supplies(WORKSHOP_SALVAGE, 1);
            GameRun run = entry.restore();
            lines.add(
                    head("werkstatt", number, entry)
                            + " | angebote="
                            + TablesText.offers(run.view().offers()));
            lines.add("  reparatur -> " + outcome(run, run.repair()));
            lines.add("  reparatur erneut -> " + outcome(run, run.repair()));
            takeAll(run);
            upgrades(run);
            close(run);
        }
    }

    /** Kauft Waffenstufen, solange die Werkstatt eine anbietet und der Schrott reicht. */
    private void upgrades(GameRun run) {
        for (int round = 0; round < MAX_CHOICES; round++) {
            Offer upgrade = null;
            for (Offer offer : run.view().offers())
                if (offer.type() == Offer.Type.WEAPON_UPGRADE) upgrade = offer;
            if (upgrade == null) return;
            boolean taken = run.take(upgrade);
            lines.add("  kauf " + TablesText.offer(upgrade) + " -> " + outcome(run, taken));
            if (!taken) return;
        }
    }

    private void shrines() {
        lines.add(TablesText.section("druckkapelle"));
        for (int number = 0; number < SHRINES; number++) {
            Entry entry = entry(number);
            if (!place(entry, number, RoomPlan.Kind.SHRINE)) continue;
            entry.supplies(
                    SHRINE_SALVAGE[number % SHRINE_SALVAGE.length],
                    SHRINE_KITS[number % SHRINE_KITS.length]);
            var deals = entry.restore().view().deals();
            lines.add(head("kapelle", number, entry) + " | handel=" + TablesText.names(deals));
            for (ShrineDeal deal : deals) deal(entry, deal, deals);
            for (ShrineDeal deal : ShrineDeal.values())
                if (!deals.contains(deal)) {
                    GameRun run = entry.restore();
                    lines.add(
                            "  nicht angeboten "
                                    + deal.name()
                                    + " -> "
                                    + outcome(run, run.acceptDeal(deal)));
                    break;
                }
        }
    }

    /** Nimmt einen Handel an einem frischen Raumeingang an und versucht danach einen zweiten. */
    private void deal(Entry entry, ShrineDeal deal, List<ShrineDeal> deals) {
        GameRun run = entry.restore();
        lines.add("  handel " + deal.name() + " -> " + outcome(run, run.acceptDeal(deal)));
        ShrineDeal next = deals.get((deals.indexOf(deal) + 1) % deals.size());
        lines.add(
                "    danach "
                        + next.name()
                        + " -> "
                        + TablesText.yesNo(run.acceptDeal(next))
                        + " | "
                        + TablesRuns.playerText(run)
                        + " interaktion="
                        + run.view().interaction().name());
    }

    private void caches() {
        lines.add(TablesText.section("versorgung"));
        for (int number = 0; number < CACHES; number++) {
            Entry entry = entry(number);
            if (!place(entry, number, RoomPlan.Kind.CACHE)) continue;
            GameRun run = entry.restore();
            lines.add(
                    head("versorgung", number, entry)
                            + " | angebote="
                            + TablesText.offers(run.view().offers()));
            List<Offer> offers = List.copyOf(run.view().offers());
            takeAll(run);
            for (Offer offer : offers) lines.add("  erneut -> " + outcome(run, run.take(offer)));
            close(run);
        }
    }

    private void levelUps() {
        lines.add(TablesText.section("levelaufstieg"));
        for (int number = 0; number < LEVEL_UPS; number++) {
            int level = FIRST_LEVEL + number % LEVEL_SPAN;
            Entry entry = entry(number).level(level, 1 + number % PENDING_SPAN);
            entry.room(number % RoomGenerator.ROOM_COUNT, 0);
            if (number % EXTRA_CARD_PERIOD == 1)
                entry.meta(new TablesMeta().with(Field.CHOICES, 1).build());
            GameRun run = entry.restore();
            lines.add(
                    head("aufstieg", number, entry)
                            + " stufe="
                            + level
                            + " | karten="
                            + TablesText.offers(run.view().levelOffers()));
            choose(run, number);
            lines.add("  am ende: " + TablesRuns.playerText(run));
        }
    }

    /** Wählt je offenem Aufstieg eine Karte; die Stelle der Karte wandert mit der Nummer. */
    private void choose(GameRun run, int number) {
        for (int round = 0; round < MAX_CHOICES && run.view().pendingLevelUps() > 0; round++) {
            var offers = run.view().levelOffers();
            if (offers.isEmpty()) return;
            Offer offer = offers.get((number + round) % offers.size());
            boolean chosen = run.chooseLevelUp(offer);
            lines.add(
                    "  wahl "
                            + TablesText.offer(offer)
                            + " -> "
                            + outcome(run, chosen)
                            + " | naechste karten="
                            + TablesText.offers(run.view().levelOffers()));
            if (!chosen) return;
        }
    }

    private void careerStarts() {
        lines.add(TablesText.section("startvorteile der laufbahn"));
        for (int number = 0; number < CAREER_STARTS; number++) {
            var meta = startMeta(number);
            DiverClass diver = diver(number);
            int pressure = PRESSURES[number % PRESSURES.length];
            long seed = FIRST_SEED + number;
            var setup =
                    TablesRuns.setup(
                            seed,
                            diver,
                            diver.weapon(),
                            diver.module(),
                            false,
                            pressure,
                            Perks.NONE);
            var run = new GameRun(setup.withMeta(meta));
            lines.add(
                    String.format(Locale.ROOT, "start nr=%02d klasse=%s", number, diver.name())
                            + " verstaerkung: "
                            + TablesMeta.text(meta)
                            + " | "
                            + TablesRuns.playerText(run)
                            + " | karten="
                            + TablesText.offers(run.view().levelOffers()));
            run.drainEvents();
            choose(run, number);
            lines.add("  gesichert: " + StateDigest.checkpointText(run.view().checkpoint()));
        }
    }

    /** Startvorteile der laufenden Nummer: jede Grösse wechselt mit eigener Periode. */
    private static MetaBonus startMeta(int number) {
        return new TablesMeta()
                .with(Field.START_RARE, number % START_RARE_SPAN)
                .with(Field.START_LEVEL, number % START_LEVEL_SPAN)
                .with(Field.START_WEAPON, number % START_WEAPON_SPAN)
                .with(Field.KITS, number % 2)
                .with(Field.CHOICES, number % 2)
                .build();
    }
}
