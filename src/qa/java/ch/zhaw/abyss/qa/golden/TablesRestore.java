package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesRuns.Entry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Grenzen des Fortsetzens für die Solldatei der Datentabellen: welche Raum-Sicherung ein Tauchgang
 * annimmt und welche er als unplausibel zurückweist, je knapp vor und auf der Grenze. Die Prüfung
 * besteht in der Produktion aus rund dreissig Bedingungen in einer Methode; die Läufe erreichen
 * keine davon. Dazu die Grenzen der Schritte zwischen den Räumen: Raumwahl, Annahme ausserhalb
 * eines gesicherten Raums und die Schrittweite der Simulation.
 *
 * <p>Die Zeilen nennen nur «angenommen» oder die Meldung der Ablehnung und die übernommenen Werte
 * der Sicherung; sie gelten auf jeder Plattform.
 */
final class TablesRestore {
    /** Kleinster Abstand, mit dem eine Grenze knapp unter- oder überschritten wird. */
    private static final double EDGE = .001;

    /** Raum der gültigen Vergleichssicherung: früh, mit Wahl zwischen zwei Abzweigen. */
    private static final int ROOM = 2;

    /** Erster Raum ohne Wahl nach dem Heck: der Wächter der ersten Sektion. */
    private static final int FIXED_ROOM = 4;

    /** Erste Werkstatt: ein Raum ohne Kampf, der beim Betreten gesichert ist. */
    private static final int WORKSHOP_ROOM = 5;

    /** Höchste Werte, die das Fortsetzen annimmt: Schrott und Überladungsstufe. */
    private static final int MAX_SALVAGE = 9_999, MAX_LEVEL = 999;

    /** Integrität, Energie und Reparatursets der Mechanikerin ohne Module. */
    private static final double FULL_HEALTH = 100, FULL_ENERGY = 100;

    /** Kapazität an Reparatursets der Mechanikerin ohne Module. */
    private static final int FULL_KITS = 4;

    /** Grösste Schrittweite der Simulation in Sekunden. */
    private static final double LONGEST_STEP = 1.0 / 30;

    private final List<String> lines = new ArrayList<>();

    private TablesRestore() {}

    /**
     * @return Zeilen der Grenzen des Fortsetzens
     */
    static List<String> lines() {
        var restore = new TablesRestore();
        restore.lines.add(TablesText.section("fortsetzen an einem raumeingang"));
        restore.route();
        restore.resources();
        restore.progress();
        restore.items();
        restore.paths();
        restore.adopted();
        restore.cappedExperience();
        restore.lines.add(TablesText.section("schritte zwischen den raeumen"));
        restore.choices();
        restore.outsideClearedRooms();
        restore.stepSizes();
        return restore.lines;
    }

    private static Entry base() {
        return TablesRuns.entry().route(1, 0, 0).room(ROOM, 0);
    }

    /** Schreibt, ob das Fortsetzen eine veränderte Sicherung annimmt. */
    private void check(String label, UnaryOperator<Entry> change) {
        lines.add(
                "Fortsetzen "
                        + label
                        + ": "
                        + TablesText.guarded(
                                () -> {
                                    change.apply(base()).restore();
                                    return "angenommen";
                                }));
    }

    private void route() {
        check("unveraendert", entry -> entry);
        check("zyklus=-1", entry -> entry.route(1, -1, 0));
        check("druckstufe=-1", entry -> entry.route(1, 0, -1));
        check(
                "druckstufe=" + RunSetup.MAX_PRESSURE,
                entry -> entry.route(1, 0, RunSetup.MAX_PRESSURE));
        check(
                "druckstufe=" + (RunSetup.MAX_PRESSURE + 1),
                entry -> entry.route(1, 0, RunSetup.MAX_PRESSURE + 1));
        int last = RoomGenerator.ROOM_COUNT - 1;
        check("raum=-1", entry -> entry.room(-1, 0));
        check("raum=" + last, entry -> entry.room(last, 0));
        check("raum=" + (last + 1), entry -> entry.room(last + 1, 0));
        check("abzweig=-1", entry -> entry.room(ROOM, -1));
        check("abzweig=1", entry -> entry.room(ROOM, 1));
        check("abzweig=2", entry -> entry.room(ROOM, 2));
        check("abzweig=1 in einem raum ohne wahl", entry -> entry.room(FIXED_ROOM, 1));
        lines.add(
                "Fortsetzen ohne sicherung: "
                        + TablesText.guarded(
                                () ->
                                        GameRun.restore(
                                                        null,
                                                        RunSetup.defaultItems(),
                                                        RunSetup.defaultWeapons())
                                                .view()
                                                .phase()
                                                .name()));
    }

    private void resources() {
        check("leben=0", entry -> entry.vitals(0, 0));
        check("leben=" + FULL_HEALTH, entry -> entry.vitals(FULL_HEALTH, 0));
        check("leben knapp darueber", entry -> entry.vitals(FULL_HEALTH + EDGE, 0));
        check("leben ohne zahl", entry -> entry.vitals(Double.NaN, 0));
        check("energie knapp unter 0", entry -> entry.vitals(1, -EDGE));
        check("energie=" + FULL_ENERGY, entry -> entry.vitals(1, FULL_ENERGY));
        check("energie knapp darueber", entry -> entry.vitals(1, FULL_ENERGY + EDGE));
        check("energie unendlich", entry -> entry.vitals(1, Double.POSITIVE_INFINITY));
        check("schrott=-1", entry -> entry.supplies(-1, 0));
        check("schrott=" + MAX_SALVAGE, entry -> entry.supplies(MAX_SALVAGE, 0));
        check("schrott=" + (MAX_SALVAGE + 1), entry -> entry.supplies(MAX_SALVAGE + 1, 0));
        check("sets=-1", entry -> entry.supplies(0, -1));
        check("sets=" + FULL_KITS, entry -> entry.supplies(0, FULL_KITS));
        check("sets=" + (FULL_KITS + 1), entry -> entry.supplies(0, FULL_KITS + 1));
        check("waffenstufe=-1", entry -> entry.weapon(Weapon.WRENCH, -1));
        check(
                "waffenstufe=" + Weapon.MAX_LEVEL,
                entry -> entry.weapon(Weapon.WRENCH, Weapon.MAX_LEVEL));
        check(
                "waffenstufe=" + (Weapon.MAX_LEVEL + 1),
                entry -> entry.weapon(Weapon.WRENCH, Weapon.MAX_LEVEL + 1));
    }

    private void progress() {
        check("abschuesse=-1", entry -> entry.counters(-1, 0, 0));
        check("kerne=-1", entry -> entry.counters(0, -1, 0));
        check("tiefenrausch=-1", entry -> entry.counters(0, 0, -1));
        check("stufe=-1", entry -> entry.level(-1, 0));
        check("stufe=" + MAX_LEVEL, entry -> entry.level(MAX_LEVEL, 0));
        check("stufe=" + (MAX_LEVEL + 1), entry -> entry.level(MAX_LEVEL + 1, 0));
        check("aufstiege=-1", entry -> entry.level(ROOM, -1));
        check("aufstiege gleich stufe", entry -> entry.level(ROOM, ROOM));
        check("aufstiege ueber stufe", entry -> entry.level(ROOM, ROOM + 1));
        check("ueberladung knapp unter 0", entry -> entry.progress(-EDGE, 0));
        check("ueberladung ohne zahl", entry -> entry.progress(Double.NaN, 0));
        check("tauchzeit knapp unter 0", entry -> entry.progress(0, -EDGE));
        check("tauchzeit unendlich", entry -> entry.progress(0, Double.POSITIVE_INFINITY));
        check("opfer knapp unter 0", entry -> entry.sacrifices(-EDGE, 0, false));
        check("opfer ohne zahl", entry -> entry.sacrifices(Double.NaN, 0, false));
        check("zusatzleben knapp unter 0", entry -> entry.sacrifices(0, -EDGE, false));
        check(
                "zusatzleben unendlich",
                entry -> entry.sacrifices(0, Double.POSITIVE_INFINITY, false));
    }

    private void items() {
        int common = Item.SERVO.maxStacks();
        int perBreak = 2;
        check("modulstufe=-1", entry -> entry.item(Item.SERVO, -1));
        check("modulstufe=0", entry -> entry.item(Item.SERVO, 0));
        check("modulstufe an der hoechststufe", entry -> entry.item(Item.SERVO, common));
        check("modulstufe darueber", entry -> entry.item(Item.SERVO, common + 1));
        check(
                "mit grenzbrecher an der erhoehten hoechststufe",
                entry -> entry.item(Item.LIMIT_BREAK, 1).item(Item.SERVO, common + perBreak));
        check(
                "mit grenzbrecher darueber",
                entry -> entry.item(Item.LIMIT_BREAK, 1).item(Item.SERVO, common + perBreak + 1));
        check(
                "mit grenzbrecher legendaeres modul ueber der hoechststufe",
                entry ->
                        entry.item(Item.LIMIT_BREAK, 1)
                                .item(Item.COMPASS, Item.COMPASS.maxStacks() + 1));
        check("fluch doppelt", entry -> entry.item(Item.GLASS_HULL, 2));
    }

    private void paths() {
        check("weg zu kurz", entry -> entry.path(List.of(0, 0)));
        check("weg zu lang", entry -> entry.path(List.of(0, 0, 0, 0)));
        check("weg mit abzweig 2", entry -> entry.path(List.of(0, 2, 0)));
        check("weg mit abzweig -1", entry -> entry.path(List.of(0, -1, 0)));
        check("weg endet auf anderem abzweig", entry -> entry.path(List.of(0, 0, 1)));
        check("weg ueber abzweig 1", entry -> entry.path(List.of(0, 1, 0)));
        check("weg ueber abzweig 1 im heck", entry -> entry.path(List.of(1, 0, 0)));
    }

    /**
     * Was ein fortgesetzter Tauchgang aus der Sicherung übernimmt. Die Werte sind beliebig, aber
     * alle verschieden, damit eine Verwechslung zweier Felder auffällt.
     */
    private void adopted() {
        Entry entry =
                base().room(ROOM, 1)
                        .path(List.of(0, 1, 1))
                        .weapon(Weapon.KNIVES, 3)
                        .item(Item.MEDICAL, 2)
                        .item(Item.TOOLBELT, 1)
                        .vitals(77.5, 33.25)
                        .supplies(123, 3)
                        .level(7, 0)
                        .progress(3.5, 456.5)
                        .counters(89, 4, 2)
                        .sacrifices(12.5, 20, true);
        GameRun run = entry.restore();
        lines.add("Fortsetzen uebernimmt: " + StateDigest.checkpointText(run.view().checkpoint()));
        lines.add("Fortsetzen ergibt: " + TablesRuns.playerText(run));
        lines.add(
                "Fortsetzen ergibt: abschuesse="
                        + run.view().kills()
                        + " tauchzeit="
                        + run.view().elapsed()
                        + " weg="
                        + run.view().route()
                        + " kerne="
                        + run.view().player().supplies().cores()
                        + " notkapsel_verbraucht="
                        + TablesText.yesNo(run.view().player().supplies().reviveUsed())
                        + " tiefenrausch="
                        + run.view().player().supplies().rushStacks()
                        + " ueberladung="
                        + run.view().player().xp()
                        + " ereignisse="
                        + TablesRuns.eventText(run.drainEvents()));
    }

    /** Überladung über dem Bedarf der Stufe wird auf den Bedarf begrenzt. */
    private void cappedExperience() {
        GameRun capped = base().progress(Double.MAX_VALUE, 0).restore();
        lines.add("Fortsetzen begrenzt die ueberladung auf: " + capped.view().player().xp());
    }

    private void choices() {
        GameRun run = TablesRuns.entry().route(1, 0, 0).room(WORKSHOP_ROOM, 0).restore();
        lines.add(
                "Raumwahl nach der werkstatt: wahl="
                        + run.view().nextRooms().size()
                        + " abzweig-1="
                        + TablesText.yesNo(run.chooseNextRoom(-1))
                        + " abzweig2="
                        + TablesText.yesNo(run.chooseNextRoom(2))
                        + " neuer_zyklus="
                        + TablesText.yesNo(run.nextCycle())
                        + " abzweig1="
                        + TablesText.yesNo(run.chooseNextRoom(1))
                        + " danach "
                        + StateDigest.roomText(run.view().room(), run.view().cycle())
                        + " weg="
                        + run.view().route());
        GameRun bridge =
                TablesRuns.entry().route(1, 0, 0).room(RoomGenerator.ROOM_COUNT - 1, 0).restore();
        lines.add("Raumwahl auf der bruecke: wahl=" + bridge.view().nextRooms().size());
    }

    /**
     * Im laufenden Kampf ist nichts anzunehmen; ein Reparaturset wirkt genau, solange eines da ist.
     */
    private void outsideClearedRooms() {
        GameRun run = base().restore();
        lines.add(
                "Im kampf: raumwahl="
                        + TablesText.yesNo(run.chooseNextRoom(0))
                        + " angebot="
                        + TablesText.yesNo(run.take(Offer.service(Offer.Type.HEAL, 0)))
                        + " handel="
                        + TablesText.yesNo(run.acceptDeal(ShrineDeal.GLASS))
                        + " reparatur="
                        + TablesText.yesNo(run.repair())
                        + " aufstieg="
                        + TablesText.yesNo(run.chooseLevelUp(Offer.service(Offer.Type.HEAL, 0)))
                        + " schalter="
                        + TablesText.yesNo(run.useConsole())
                        + " interaktion="
                        + run.view().interaction().name());
        repairKits(run);
    }

    private void repairKits(GameRun run) {
        boolean first = run.useRepairKit();
        String after = TablesRuns.playerText(run);
        lines.add(
                "Im kampf: reparaturset="
                        + TablesText.yesNo(first)
                        + " zweites="
                        + TablesText.yesNo(run.useRepairKit())
                        + " | "
                        + after
                        + " ereignisse="
                        + TablesRuns.eventText(run.drainEvents()));
        GameRun healthy = base().fullHealth().restore();
        lines.add(
                "Im kampf: reparaturset bei voller integritaet="
                        + TablesText.yesNo(healthy.useRepairKit()));
    }

    private void stepSizes() {
        for (double seconds :
                new double[] {0, -EDGE, Double.NaN, LONGEST_STEP, LONGEST_STEP + EDGE}) {
            GameRun run = base().restore();
            lines.add(
                    "Schrittweite "
                            + seconds
                            + ": "
                            + TablesText.guarded(
                                    () -> {
                                        run.update(seconds, InputFrame.NONE);
                                        return "tauchzeit=" + run.view().elapsed();
                                    }));
        }
    }
}
