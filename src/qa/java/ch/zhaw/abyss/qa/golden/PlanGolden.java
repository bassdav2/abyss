package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sollwerte der Raumerzeugung. Jeder gespeicherte Startwert und jeder Tagestauchgang hängt daran,
 * dass derselbe Startwert dieselben Räume ergibt; ein anderer, in sich stimmiger Erzeuger bestünde
 * alle Strukturtests und zerstörte doch jeden Spielstand.
 *
 * <p>Die Datei hat vier Teile: die feste Raumfolge (welche Position Wächter, Werkstatt oder ohne
 * Wahl ist), die Grenzen der Erzeugung, drei Routen im Volltext und danach je Raum eine Zeile mit
 * dem Hash seines vollständigen Plans. Die Raumerzeugung benutzt nur Grundrechenarten und den
 * Zufallsgenerator; die Sollwerte gelten deshalb auf jeder Plattform.
 */
public final class PlanGolden {
    /** Name der Solldatei in der portablen Stufe. */
    public static final String FILE = "plans.txt";

    /** Zahl der fortlaufenden Startwerte ab 0, deren Räume als Hash festgehalten sind. */
    private static final int SEED_COUNT = 200;

    /**
     * Besondere Startwerte: negative und sehr grosse Werte sowie ein Tagestauchgang (Form
     * JJJJMMTT). Sie prüfen die Rechnung mit Vorzeichen und Überlauf.
     */
    private static final long[] SPECIAL_SEEDS = {
        -1, -7_919, Long.MIN_VALUE, Long.MAX_VALUE, 20_240_229, 104_729L * 104_729L
    };

    /** Zahl der Zyklen ab 0, deren Räume festgehalten sind. */
    private static final int CYCLE_COUNT = 3;

    /** Druckstufen, deren Räume festgehalten sind: die niedrigste und die höchste. */
    private static final int[] PRESSURES = {0, 5};

    /** Routen im Volltext, je {Startwert, Zyklus, Druckstufe}: Grundspiel, Endgame, Höchstdruck. */
    private static final int[][] FULL_TEXT_ROUTES = {{0, 0, 0}, {1, 1, 0}, {2, 2, 5}};

    /**
     * Sektionen, für die Name und Wächter abgefragt werden: eine vor und eine nach den gültigen.
     */
    private static final int FIRST_SECTOR = -1, LAST_SECTOR = RoomGenerator.SECTORS;

    /** Raumpositionen und Abzweige, die geprüft werden: je eine vor und nach den gültigen. */
    private static final int FIRST_DEPTH = -1, LAST_DEPTH = RoomGenerator.ROOM_COUNT;

    /** Abzweige der Grenzprüfung: einer vor und einer nach den gültigen. */
    private static final int FIRST_BRANCH = -1, LAST_BRANCH = 2;

    private PlanGolden() {}

    /**
     * @return alle Zeilen der Solldatei
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.add(TablesText.section("raumfolge"));
        sequence(lines);
        lines.add(TablesText.section("grenzen der erzeugung"));
        limits(lines);
        for (int[] route : FULL_TEXT_ROUTES) fullText(lines, route[0], route[1], route[2]);
        lines.add(TablesText.section("hash je raum"));
        lines.add(
                "# s=Startwert z=Zyklus d=Druckstufe r=Raum.Abzweig, dann Raumart, Raumzustand,"
                        + " Bedrohung und der Hash des ganzen Plans");
        for (int seed = 0; seed < SEED_COUNT; seed++) hashes(lines, seed);
        for (long seed : SPECIAL_SEEDS) hashes(lines, seed);
        return lines;
    }

    /**
     * Volltext aller Räume einer Route für die Fehlersuche: Weicht eine Hash-Zeile ab, zeigt der
     * Vergleich dieser Ausgabe zwischen zwei Ständen des Codes, was sich am Plan geändert hat.
     *
     * @param seed Routen-Seed
     * @param cycle Zyklus
     * @param pressure Druckstufe
     * @return Zeilen wie im Volltext-Teil der Solldatei
     */
    public static List<String> fullText(long seed, int cycle, int pressure) {
        var lines = new ArrayList<String>();
        fullText(lines, seed, cycle, pressure);
        return lines;
    }

    /**
     * Schreibt den Volltext einer Route auf die Standardausgabe.
     *
     * @param args Startwert, Zyklus und Druckstufe; fehlende Werte gelten als 0
     */
    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 0;
        int cycle = args.length > 1 ? Integer.parseInt(args[1]) : 0;
        int pressure = args.length > 2 ? Integer.parseInt(args[2]) : 0;
        fullText(seed, cycle, pressure).forEach(System.out::println);
    }

    private static void sequence(List<String> lines) {
        for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
            lines.add(
                    String.format(
                            Locale.ROOT,
                            "raum=%02d ohne_wahl=%s waechter=%s werkstatt=%s",
                            depth,
                            TablesText.yesNo(RoomGenerator.fixed(depth)),
                            TablesText.yesNo(RoomGenerator.bossDepth(depth)),
                            TablesText.yesNo(RoomGenerator.workshopDepth(depth))));
        for (int sector = FIRST_SECTOR; sector <= LAST_SECTOR; sector++)
            lines.add(
                    "sektion="
                            + sector
                            + " name="
                            + RoomPlan.sectorName(sector)
                            + " waechter="
                            + TablesText.name(RoomGenerator.boss(sector))
                            + " waechter_ab_zweitem_zyklus="
                            + TablesText.name(RoomGenerator.boss(sector, 1)));
    }

    /** Welche Raumpositionen und Abzweige der Erzeuger annimmt und welche er zurückweist. */
    private static void limits(List<String> lines) {
        var generator = new RoomGenerator(0, 0);
        for (int depth = FIRST_DEPTH; depth <= LAST_DEPTH; depth++) {
            int position = depth;
            var text = new StringBuilder(String.format(Locale.ROOT, "raum=%02d", depth));
            text.append(" wahl=")
                    .append(TablesText.guarded(() -> "" + generator.choices(position).size()));
            for (int branch = FIRST_BRANCH; branch <= LAST_BRANCH; branch++) {
                int choice = branch;
                text.append(" abzweig").append(branch).append('=');
                text.append(
                        TablesText.guarded(
                                () -> TablesText.name(generator.room(position, choice).kind())));
            }
            lines.add(text.toString());
        }
    }

    private static void fullText(List<String> lines, long seed, int cycle, int pressure) {
        lines.add(
                TablesText.section(
                        "volltext startwert="
                                + seed
                                + " zyklus="
                                + cycle
                                + " druckstufe="
                                + pressure));
        var generator = new RoomGenerator(seed, cycle, pressure);
        for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
            for (RoomPlan plan : generator.choices(depth)) {
                lines.addAll(StateDigest.planText(plan));
                lines.add(
                        "  anzeige: "
                                + plan.title()
                                + " / "
                                + plan.sectorName()
                                + " / "
                                + plan.typeName());
            }
    }

    private static void hashes(List<String> lines, long seed) {
        for (int cycle = 0; cycle < CYCLE_COUNT; cycle++)
            for (int pressure : PRESSURES) {
                var generator = new RoomGenerator(seed, cycle, pressure);
                for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
                    for (RoomPlan plan : generator.choices(depth))
                        lines.add(hashLine(seed, cycle, pressure, plan));
            }
    }

    private static String hashLine(long seed, int cycle, int pressure, RoomPlan plan) {
        var hash = new Hash64();
        StateDigest.plan(hash, plan);
        return String.format(
                Locale.ROOT,
                "s%d z%d d%d r%02d.%d %s %s %s %s",
                seed,
                cycle,
                pressure,
                plan.depth(),
                plan.branch(),
                TablesText.name(plan.kind()),
                special(plan.condition()),
                special(plan.threat()),
                hash.hex());
    }

    /** Name eines Raumzustands oder einer Bedrohung; der Normalfall ohne Besonderheit ist «-». */
    private static String special(Enum<?> constant) {
        return constant.ordinal() == 0 ? TablesText.NOTHING : constant.name();
    }
}
