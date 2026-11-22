package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.CampaignPilot;
import ch.zhaw.abyss.qa.golden.DomainBossesEntrance.Kit;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Sollwerte «Wächter»: das Übergangsprotokoll der Zustandsmaschinen aller Wächter. Jeder Wächter
 * wird in Zyklus 0, 1 und 2 aus einem festen Raumeingang heraus vom Testspieler bekämpft. Das
 * Protokoll schreibt eine Klartextzeile, sobald der Wächter Muster, Zustand, Phase, Schrittmarke
 * oder Wut wechselt (Schritt, Zyklus, Raum, Art, Phase, Muster, Zustand, dazu Leben und Position
 * als Bitmuster), und je simulierter Sekunde eine Zeile mit Hashes über den Wächter allein, den
 * gesamten Zustand, die Ereignisse und die Eingaben nach jedem Schritt.
 *
 * <p>Am Ende steht die Abdeckung: welche Muster jeder Wächter in welcher Phase ausgeführt hat.
 * {@link Report#uncovered()} nennt jedes Muster und jeden Pflichtzustand, den kein Szenario
 * erreicht hat; die Liste der Muster ist hier ausgeschrieben, weil die Musternummern nur als Zahl
 * öffentlich sind.
 *
 * <p>Je Wächter und Zyklus gibt es einen Kampf von 60 bis 120 Sekunden, der alle drei Phasen und
 * jedes Muster jeder Phase durchläuft; den Lotsen gibt es nur im ersten Zyklus, die Prismenkaiserin
 * ab dem zweiten. Ergänzungen erreichen, was diese Kämpfe auslassen. Zwei davon gehen über den
 * reinen Testspieler oder die übliche Dauer hinaus: Mit der Regel «Notschalter» läuft die Figur zum
 * Notschalter, sobald der Reaktorkern die Kernschmelze ankündigt, und bedient ihn; nur so wird die
 * gekühlte Kernschmelze erreicht. Das Szenario «raserei» dauert 330 Sekunden, weil die
 * Prismenkaiserin erst nach vier Minuten zu rasen beginnt.
 *
 * <p>Ausser {@link StateDigest} liest diese Klasse vom Wächter nur, was dort fehlt: Schrittmarke,
 * Leben und Position für die Übergangszeile sowie Art, Phase, Muster und Zustand für die Abdeckung.
 */
public final class BossGolden {
    /** Name der Solldatei im Referenzverzeichnis. */
    public static final String FILE = "domain-bosses.txt";

    /** Bezeichnung des Ausschnitts «Wächter allein» in den Sekundenzeilen. */
    private static final String FOCUS = "waechter";

    /** Klartext, wenn kein Wächter lebt oder kein Muster läuft. */
    private static final String NOTHING = "-";

    /** Musternummer der Kernschmelze des Reaktorkerns, wie der Wächter sie öffentlich meldet. */
    private static final int REACTOR_MELTDOWN = 6;

    /** Abstand zum Notschalter in Pixeln, unter dem die Figur stehen bleibt. */
    private static final double CONSOLE_SLACK = 8;

    /** Raumposition des Schottmeisters. */
    private static final int WARDEN_ROOM = 4;

    /** Raumposition des Reaktorkerns. */
    private static final int REACTOR_ROOM = 10;

    /** Raumposition der Brutmutter. */
    private static final int BROOD_ROOM = 16;

    /** Raumposition der Brücke: im ersten Zyklus der Lotse, danach die Prismenkaiserin. */
    private static final int BRIDGE_ROOM = 23;

    /** Zusatzintegrität der gewöhnlichen Szenarien. */
    private static final double STURDY = 600;

    /** Zusatzintegrität für einen langen Kampf mit schwacher Bewaffnung. */
    private static final double TOUGH = 6000;

    /** Zusatzintegrität, mit der die Figur die Raserei der Prismenkaiserin sicher übersteht. */
    private static final double UNDYING = 20000;

    /** Zustände, die jeder Wächter durchlaufen muss. */
    private static final Set<Enemy.State> COMMON_STATES =
            EnumSet.of(
                    Enemy.State.SPAWNING,
                    Enemy.State.APPROACH,
                    Enemy.State.WINDUP,
                    Enemy.State.STRIKE,
                    Enemy.State.RECOVER);

    /**
     * Muster je Wächter in der Reihenfolge ihrer Nummern; der Name steht lesbar in den Zeilen.
     * Jedes hier genannte Muster muss mindestens einmal angekündigt und ausgeführt werden.
     */
    private static final Map<EnemyKind, List<String>> PATTERNS = patterns();

    /** Zustände, die einzelne Wächter über die gemeinsamen hinaus durchlaufen müssen. */
    private static final Map<EnemyKind, Set<Enemy.State>> SPECIAL_STATES = specialStates();

    /** Alle Szenarien in der Reihenfolge der Solldatei. */
    private static final List<Scenario> SCENARIOS = scenarios();

    private BossGolden() {}

    /** Zusatzregel eines Szenarios über den Testspieler hinaus. */
    private enum Rule {
        /** Nur der Testspieler, gespielt über den gemeinsamen Treiber. */
        PILOT("keine"),
        /** Die Figur bedient den Notschalter, sobald eine Kernschmelze angekündigt ist. */
        CONSOLE("notschalter");

        private final String text;

        Rule(String text) {
            this.text = text;
        }
    }

    /**
     * Ein Kampf gegen einen Wächter.
     *
     * @param name fester Name in der Solldatei
     * @param seconds Obergrenze der simulierten Zeit in Sekunden
     * @param entrance Raumeingang mit Ausrüstung
     * @param rule Zusatzregel
     */
    private record Scenario(String name, int seconds, DomainBossesEntrance entrance, Rule rule) {}

    /**
     * Ergebnis aller Szenarien.
     *
     * @param lines Zeilen der Solldatei
     * @param uncovered Muster und Pflichtzustände, die kein Szenario erreicht hat; leer, wenn das
     *     Protokoll jede Zustandsmaschine vollständig durchläuft
     */
    public record Report(List<String> lines, List<String> uncovered) {}

    /**
     * Spielt alle Szenarien und bildet daraus die Zeilen der Solldatei und die Lücken der
     * Abdeckung.
     *
     * @return Zeilen und nicht erreichte Muster
     */
    public static Report report() {
        var lines = new ArrayList<String>();
        var coverage = new Coverage();
        for (Scenario scenario : SCENARIOS) play(scenario, lines, coverage);
        lines.addAll(coverage.lines());
        return new Report(List.copyOf(lines), coverage.uncovered());
    }

    /**
     * Gibt die Zeilen der Solldatei und danach die Lücken der Abdeckung aus, etwa für einen
     * Vergleich zweier Stände von Hand.
     *
     * @param args unbenutzt
     */
    public static void main(String[] args) {
        try (var _ = GoldenEnvironment.open()) {
            var report = report();
            report.lines().forEach(System.out::println);
            report.uncovered().forEach(gap -> System.out.println("NICHT ERREICHT " + gap));
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Szenarien
    // ---------------------------------------------------------------------------------------------

    /**
     * Die Szenarien als Tabelle: Name, Obergrenze in Sekunden, Raumeingang. Je Wächter und Zyklus
     * steht zuerst ein Kampf, der alle drei Phasen und jedes Muster jeder Phase durchläuft; die
     * Ergänzungen mit einem Zusatz im Namen erreichen Zweige, die diese Kämpfe auslassen. Die
     * Obergrenze liegt knapp über dem Ende des Kampfs.
     */
    private static List<Scenario> scenarios() {
        var all = new ArrayList<Scenario>();
        all.addAll(wardenScenarios());
        all.addAll(reactorScenarios());
        all.addAll(broodScenarios());
        all.addAll(captainScenarios());
        all.addAll(empressScenarios());
        return List.copyOf(all);
    }

    /** Schottmeister; in der Ergänzung «gefolge» lebt seine Verstärkung noch beim nächsten Ruf. */
    private static List<Scenario> wardenScenarios() {
        return List.of(
                pilot(
                        "schottmeister-zyklus0",
                        120,
                        room(0, WARDEN_ROOM)
                                .pressure(3)
                                .diver(DiverClass.WELDER, ActiveModule.DRONE)
                                .weapon(Weapon.PLASMA, 4)
                                .kit(Kit.STARTER)
                                .exploring()),
                pilot(
                        "schottmeister-zyklus0-gefolge",
                        120,
                        room(0, WARDEN_ROOM)
                                .pressure(3)
                                .diver(DiverClass.WELDER, ActiveModule.DRONE)
                                .weapon(Weapon.PLASMA, 0)
                                .exploring()),
                pilot(
                        "schottmeister-zyklus1",
                        90,
                        room(1, WARDEN_ROOM)
                                .pressure(5)
                                .diver(DiverClass.TITAN, ActiveModule.OVERDRIVE)
                                .weapon(Weapon.GRAPPLE, 0)
                                .kit(Kit.LIGHT)),
                pilot(
                        "schottmeister-zyklus2",
                        80,
                        room(2, WARDEN_ROOM)
                                .diver(DiverClass.HARPOONER, ActiveModule.PULSE)
                                .weapon(Weapon.TESLA, 4)
                                .kit(Kit.HEAVY)
                                .exploring()));
    }

    /** Reaktorkern; in der Ergänzung «notschalter» kühlt die Figur die Kernschmelze. */
    private static List<Scenario> reactorScenarios() {
        return List.of(
                pilot(
                        "reaktorkern-zyklus0",
                        85,
                        room(0, REACTOR_ROOM)
                                .pressure(5)
                                .diver(DiverClass.TITAN, ActiveModule.TORPEDO)
                                .weapon(Weapon.TORCH_LANCE, 4)),
                new Scenario(
                        "reaktorkern-zyklus0-notschalter",
                        90,
                        room(0, REACTOR_ROOM).kit(Kit.STARTER),
                        Rule.CONSOLE),
                pilot(
                        "reaktorkern-zyklus1",
                        95,
                        room(1, REACTOR_ROOM)
                                .pressure(5)
                                .diver(DiverClass.TITAN, ActiveModule.ARC)
                                .kit(Kit.HEAVY)
                                .exploring()),
                pilot(
                        "reaktorkern-zyklus2",
                        90,
                        room(2, REACTOR_ROOM)
                                .pressure(5)
                                .diver(DiverClass.MECHANIC, ActiveModule.SONAR)
                                .weapon(Weapon.HARPOON, 0)
                                .kit(Kit.FULL)
                                .exploring()));
    }

    /** Brutmutter; in der Ergänzung «gefolge» lebt ihre Brut noch beim nächsten Ruf. */
    private static List<Scenario> broodScenarios() {
        return List.of(
                pilot("brutmutter-zyklus0", 95, room(0, BROOD_ROOM).exploring()),
                pilot(
                        "brutmutter-zyklus0-gefolge",
                        95,
                        room(0, BROOD_ROOM)
                                .pressure(5)
                                .diver(DiverClass.TITAN, ActiveModule.CRYO)
                                .weapon(Weapon.HARPOON, 4)
                                .kit(Kit.STARTER)
                                .exploring()),
                pilot(
                        "brutmutter-zyklus1",
                        95,
                        room(1, BROOD_ROOM)
                                .diver(DiverClass.SPARK, ActiveModule.AEGIS)
                                .weapon(Weapon.GRAPPLE, 4)
                                .kit(Kit.HEAVY)),
                pilot(
                        "brutmutter-zyklus2",
                        90,
                        room(2, BROOD_ROOM)
                                .pressure(3)
                                .diver(DiverClass.TITAN, ActiveModule.OVERDRIVE)
                                .weapon(Weapon.GRAPPLE, 8)
                                .kit(Kit.FULL)));
    }

    /**
     * Lotse; es gibt ihn nur im ersten Zyklus. Die Ergänzungen erreichen die Ankerkette von der
     * anderen Seite, den Enterangriff am Rand des Saals, die Betäubung durch den eigenen Torpedo
     * bei geschlossener Deckung und, mit dem vollen Endgame-Satz, Treffer unmittelbar nach einem
     * Phasenwechsel: Nur dort zeigt sich, ob die Deckung vor oder nach dem Wechsel nachgeführt
     * wird.
     */
    private static List<Scenario> captainScenarios() {
        return List.of(
                pilot(
                        "lotse-zyklus0",
                        120,
                        room(0, BRIDGE_ROOM)
                                .diver(DiverClass.SPARK, ActiveModule.DRONE)
                                .weapon(Weapon.TORCH_LANCE, 4)
                                .exploring()),
                pilot(
                        "lotse-zyklus0-ankerkette",
                        95,
                        room(0, BRIDGE_ROOM)
                                .pressure(5)
                                .diver(DiverClass.TITAN, ActiveModule.CRYO)
                                .weapon(Weapon.WRENCH, 4)
                                .kit(Kit.LIGHT)
                                .health(TOUGH)),
                pilot(
                        "lotse-zyklus0-enterangriff",
                        115,
                        room(0, BRIDGE_ROOM)
                                .pressure(5)
                                .diver(DiverClass.SPARK, ActiveModule.DRONE)
                                .weapon(Weapon.TORCH_LANCE, 0)
                                .kit(Kit.LIGHT)
                                .exploring()),
                pilot(
                        "lotse-zyklus0-torpedo",
                        55,
                        room(0, BRIDGE_ROOM)
                                .diver(DiverClass.SPARK, ActiveModule.TORPEDO)
                                .weapon(Weapon.DRILL, 4)
                                .kit(Kit.LIGHT)
                                .exploring()),
                pilot(
                        "lotse-zyklus0-deckung",
                        50,
                        room(0, BRIDGE_ROOM)
                                .pressure(5)
                                .diver(DiverClass.HARPOONER, ActiveModule.PULSE)
                                .weapon(Weapon.TESLA, 0)
                                .kit(Kit.FULL)));
    }

    /**
     * Prismenkaiserin; es gibt sie ab dem zweiten Zyklus. Die Ergänzung «raserei» dauert länger als
     * die übrigen Kämpfe, weil die Kaiserin erst nach vier Minuten zu rasen beginnt.
     */
    private static List<Scenario> empressScenarios() {
        return List.of(
                pilot(
                        "prismenkaiserin-zyklus1",
                        95,
                        room(1, BRIDGE_ROOM)
                                .pressure(5)
                                .diver(DiverClass.SPARK, ActiveModule.PULSE)
                                .weapon(Weapon.HARPOON, 0)
                                .kit(Kit.FULL)),
                pilot(
                        "prismenkaiserin-zyklus1-raserei",
                        330,
                        room(1, BRIDGE_ROOM)
                                .weapon(Weapon.WRENCH, 8)
                                .kit(Kit.LIGHT)
                                .health(UNDYING)),
                pilot(
                        "prismenkaiserin-zyklus2",
                        90,
                        room(2, BRIDGE_ROOM)
                                .diver(DiverClass.HARPOONER, ActiveModule.SONAR)
                                .weapon(Weapon.SCYTHE, 8)
                                .kit(Kit.FULL)));
    }

    private static Scenario pilot(String name, int seconds, DomainBossesEntrance entrance) {
        return new Scenario(name, seconds, entrance, Rule.PILOT);
    }

    /** Raumeingang ohne Abzweig mit der Zusatzintegrität der gewöhnlichen Szenarien. */
    private static DomainBossesEntrance room(int cycle, int depth) {
        return DomainBossesEntrance.at(cycle, depth, 0).health(STURDY);
    }

    // ---------------------------------------------------------------------------------------------
    // Spielen und Protokollieren
    // ---------------------------------------------------------------------------------------------

    private static void play(Scenario scenario, List<String> lines, Coverage coverage) {
        GameRun run = scenario.entrance().open();
        var protocol = new Protocol(scenario, lines, coverage);
        protocol.add("dauer=" + scenario.seconds() + "s regel=" + scenario.rule().text);
        DomainBossesEntrance.describe(run).forEach(protocol::add);
        if (scenario.rule() == Rule.CONSOLE) playWithConsole(run, scenario.seconds(), protocol);
        else playWithPilot(run, scenario.seconds(), protocol);
    }

    /** Spielt den Raum mit dem Testspieler allein über den gemeinsamen Treiber. */
    private static void playWithPilot(GameRun run, int seconds, Replay.Observer observer) {
        Replay.play(run, Replay.Options.standard().withMaxSeconds(seconds), observer);
    }

    /**
     * Spielt einen Raum Schritt für Schritt wie der gemeinsame Treiber, aber mit der Zusatzregel
     * «Notschalter». Der gemeinsame Treiber lässt Beobachter den Tauchgang nur lesen; deshalb führt
     * dieses eine Szenario die Schritte selbst aus: Eingabe bestimmen, einen Schritt rechnen,
     * Ereignisse genau einmal entnehmen, Beobachter benachrichtigen.
     */
    private static void playWithConsole(GameRun run, int seconds, Replay.Observer observer) {
        int limit = seconds * Replay.STEPS_PER_SECOND;
        int index = 0;
        observer.roomEntered(run);
        while (run.view().phase() == GameRun.Phase.RUNNING && index < limit) {
            InputFrame input = consoleInput(run);
            run.update(Replay.STEP_SECONDS, input);
            var events = run.drainEvents();
            observer.step(run, new Replay.Step(index, index, Replay.Move.SIMULATE, input, events));
            index++;
        }
        observer.roomLeft(run, new Replay.Visit(run.view().room(), run.view().cycle(), index));
    }

    /**
     * Eingabe mit der Regel «Notschalter»: Solange der Reaktorkern die Kernschmelze ankündigt,
     * läuft die Figur zum Notschalter und bedient ihn, sobald er in Reichweite und bereit ist.
     * Sonst entscheidet der Testspieler.
     */
    private static InputFrame consoleInput(GameRun run) {
        Enemy boss = run.view().boss();
        if (boss == null || !meltdownAnnounced(boss)) return CampaignPilot.input(run);
        if (run.view().interaction() == Interaction.CONSOLE && run.useConsole())
            return InputFrame.NONE;
        double distance = consoleX(run) - run.view().player().x();
        if (Math.abs(distance) < CONSOLE_SLACK) return InputFrame.NONE;
        return InputFrame.builder().move(distance > 0 ? 1 : -1).build();
    }

    private static boolean meltdownAnnounced(Enemy boss) {
        return boss.kind() == EnemyKind.REACTOR
                && boss.state() == Enemy.State.WINDUP
                && boss.pattern() == REACTOR_MELTDOWN;
    }

    private static double consoleX(GameRun run) {
        for (var fixture : run.view().fixtures())
            if (fixture.kind() == Fixture.Kind.CONSOLE) return fixture.x();
        throw new IllegalStateException("Der Raum des Szenarios hat keinen Notschalter");
    }

    /**
     * Beobachter eines Szenarios: schreibt Übergangs- und Sekundenzeilen bis zum Raumende. Jede
     * Zeile beginnt mit dem Namen des Szenarios, damit schon die erste abweichende Zeile sagt, in
     * welchem Kampf und an welcher Stelle sich etwas geändert hat.
     */
    private static final class Protocol implements Replay.Observer {
        private final String prefix;
        private final String place;
        private final int cycle;
        private final List<String> lines;
        private final Coverage coverage;
        private final DomainBossesSeconds seconds = new DomainBossesSeconds();
        private String machine = "";
        private String closing;
        private boolean left;

        Protocol(Scenario scenario, List<String> lines, Coverage coverage) {
            var entrance = scenario.entrance();
            this.prefix = "szenario=" + scenario.name() + " ";
            this.place =
                    String.format(
                            Locale.ROOT, "zyklus=%d raum=%02d", entrance.cycle(), entrance.depth());
            this.cycle = entrance.cycle();
            this.lines = lines;
            this.coverage = coverage;
        }

        void add(String text) {
            lines.add(prefix + text);
        }

        @Override
        public void step(GameRun run, Replay.Step step) {
            if (left) return;
            Enemy boss = run.view().boss();
            String now = machineText(run, boss);
            if (!now.equals(machine)) {
                machine = now;
                add(transition(step.roomIndex(), now, boss));
            }
            coverage.see(cycle, boss);
            seconds.focus().add(boss != null);
            if (boss != null) StateDigest.enemy(seconds.focus(), boss);
            seconds.add(run, step);
            if (seconds.complete()) add(seconds.line(FOCUS));
            if (run.view().phase() != GameRun.Phase.RUNNING) closing = StateDigest.endText(run);
        }

        @Override
        public void roomLeft(GameRun run, Replay.Visit visit) {
            if (left) return;
            left = true;
            if (!seconds.empty()) add(seconds.line(FOCUS));
            if (closing == null) closing = StateDigest.endText(run);
            add("abschluss: schritte=" + visit.moves() + " " + closing);
        }

        private String transition(int index, String now, Enemy boss) {
            return String.format(
                    Locale.ROOT, "schritt=%06d %s %s%s", index, place, now, vitals(boss));
        }
    }

    /**
     * Klartext der Zustandsmaschine: Art, Phase, Muster, Zustand und Wut aus der Leseklasse, dazu
     * Schrittmarke und Name des laufenden Musters. Ändert sich dieser Text, schreibt das Protokoll
     * eine Übergangszeile.
     */
    private static String machineText(GameRun run, Enemy boss) {
        if (boss == null) return NOTHING;
        return StateDigest.bossText(run) + " marke=" + boss.step() + " name=" + patternName(boss);
    }

    /** Name des Musters, solange es angekündigt, ausgeführt oder ausgeklungen wird. */
    private static String patternName(Enemy boss) {
        boolean running =
                boss.state() == Enemy.State.WINDUP
                        || boss.state() == Enemy.State.STRIKE
                        || boss.state() == Enemy.State.RECOVER;
        var names = PATTERNS.get(boss.kind());
        if (!running || names == null) return NOTHING;
        int pattern = boss.pattern();
        return pattern >= 0 && pattern < names.size() ? names.get(pattern) : "unbekannt";
    }

    private static String vitals(Enemy boss) {
        if (boss == null) return "";
        return " leben="
                + Hash64.bits(boss.health())
                + " x="
                + Hash64.bits(boss.x())
                + " y="
                + Hash64.bits(boss.y());
    }

    // ---------------------------------------------------------------------------------------------
    // Abdeckung
    // ---------------------------------------------------------------------------------------------

    private static Map<EnemyKind, List<String>> patterns() {
        var names = new EnumMap<EnemyKind, List<String>>(EnemyKind.class);
        names.put(
                EnemyKind.WARDEN,
                words(
                        "Ansturm Stampfer Verstärkung Sprungangriff Finte Ankerwurf Schottfall"
                                + " Nietenring"));
        names.put(
                EnemyKind.REACTOR,
                words(
                        "Fächerfeuer Bodenwelle Strahl Strahlungsimpuls Kernspirale Gitterstrahl"
                                + " Kernschmelze"));
        names.put(
                EnemyKind.BROOD,
                words(
                        "Stoss Säurefontäne Brut Sturzflug Eierregen Tinte Sog Leuchtsporen"
                                + " Fischzug"));
        names.put(
                EnemyKind.CAPTAIN,
                words(
                        "Harpune Ansturm Bodenwelle Drohnen Sperrfeuer Torpedofächer Kreuzfeuer"
                                + " Enterkommando Taktfeuer Ankerkette Zielstrahlen Enterangriff"
                                + " Sonarringe"));
        names.put(
                EnemyKind.EMPRESS,
                words(
                        "Prismenbolzen Lichtlanzen Sonnentanz Lichtsturz Regenbogen Lanzenregen"
                                + " Prismenbrut Sternenbruch Entrückung"));
        return names;
    }

    private static List<String> words(String text) {
        return List.of(text.split(" "));
    }

    private static Map<EnemyKind, Set<Enemy.State>> specialStates() {
        var states = new EnumMap<EnemyKind, Set<Enemy.State>>(EnemyKind.class);
        states.put(EnemyKind.REACTOR, EnumSet.of(Enemy.State.STUNNED));
        states.put(EnemyKind.CAPTAIN, EnumSet.of(Enemy.State.STUNNED, Enemy.State.HIDDEN));
        return states;
    }

    /** Was die Szenarien zusammen von jedem Wächter gesehen haben. */
    private static final class Coverage {
        private final Map<EnemyKind, Seen> kinds = new EnumMap<>(EnemyKind.class);

        void see(int cycle, Enemy boss) {
            if (boss != null)
                kinds.computeIfAbsent(boss.kind(), kind -> new Seen()).see(cycle, boss);
        }

        List<String> lines() {
            var lines = new ArrayList<String>();
            for (var entry : kinds.entrySet()) {
                String kind = "abdeckung art=" + entry.getKey().name();
                Seen seen = entry.getValue();
                for (var table : seen.strikesByTable.entrySet())
                    lines.add(kind + tableText(entry.getKey(), table.getKey(), table.getValue()));
                lines.add(kind + seen.summary());
            }
            return lines;
        }

        private static String tableText(EnemyKind kind, int table, Set<Integer> strikes) {
            var names = new StringJoiner(",");
            for (int pattern : strikes) names.add(pattern + ":" + PATTERNS.get(kind).get(pattern));
            return String.format(
                    Locale.ROOT,
                    " zyklus=%d phase=%d ausgefuehrt=%s",
                    table / Seen.PHASES,
                    table % Seen.PHASES,
                    names);
        }

        List<String> uncovered() {
            var gaps = new ArrayList<String>();
            for (EnemyKind kind : EnemyKind.values()) {
                if (!kind.boss()) continue;
                var names = PATTERNS.get(kind);
                Seen seen = kinds.get(kind);
                if (names == null) gaps.add(kind.name() + ": Wächter ohne ausgeschriebene Muster");
                else if (seen == null) gaps.add(kind.name() + ": in keinem Szenario aufgetreten");
                else seen.gaps(kind, names, gaps);
            }
            return List.copyOf(gaps);
        }
    }

    /** Was die Szenarien von einem Wächter gesehen haben. */
    private static final class Seen {
        /** Zahl der Phasen eines Wächters; bildet den Schlüssel der Mustertabelle. */
        static final int PHASES = 3;

        private final Set<Enemy.State> states = EnumSet.noneOf(Enemy.State.class);
        private final Set<Integer> windups = new TreeSet<>();
        private final Set<Integer> strikes = new TreeSet<>();
        private final Set<Integer> marks = new TreeSet<>();
        private final Map<Integer, Set<Integer>> strikesByTable = new TreeMap<>();
        private boolean enraged;
        private boolean furious;

        void see(int cycle, Enemy boss) {
            states.add(boss.state());
            marks.add(boss.step());
            enraged |= boss.enraged();
            furious |= boss.furious();
            if (boss.state() == Enemy.State.WINDUP) windups.add(boss.pattern());
            if (boss.state() != Enemy.State.STRIKE) return;
            strikes.add(boss.pattern());
            strikesByTable
                    .computeIfAbsent(cycle * PHASES + boss.phase(), table -> new TreeSet<>())
                    .add(boss.pattern());
        }

        String summary() {
            var names = new StringJoiner(",");
            for (Enemy.State state : states) names.add(state.name());
            var steps = new StringJoiner(",");
            for (int mark : marks) steps.add(Integer.toString(mark));
            return " zustaende="
                    + names
                    + " marken="
                    + steps
                    + " gereizt="
                    + (enraged ? "ja" : "nein")
                    + " rasend="
                    + (furious ? "ja" : "nein");
        }

        void gaps(EnemyKind kind, List<String> names, List<String> gaps) {
            for (int pattern = 0; pattern < names.size(); pattern++) {
                String text = kind.name() + ": Muster " + pattern + " (" + names.get(pattern) + ")";
                if (!windups.contains(pattern)) gaps.add(text + " nie angekündigt");
                if (!strikes.contains(pattern)) gaps.add(text + " nie ausgeführt");
            }
            var required = EnumSet.copyOf(COMMON_STATES);
            required.addAll(SPECIAL_STATES.getOrDefault(kind, Set.of()));
            for (Enemy.State state : required)
                if (!states.contains(state))
                    gaps.add(kind.name() + ": Zustand " + state.name() + " nie erreicht");
            if (!enraged) gaps.add(kind.name() + ": nie gereizt");
            if (kind == EnemyKind.EMPRESS && !furious) gaps.add(kind.name() + ": nie rasend");
        }
    }
}
