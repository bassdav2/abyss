package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.DomainBossesEntrance.Kit;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Sollwerte «Gegnerarten»: jede Gegnerart einzeln in einem festen Raum. Für jede Konstante der
 * Aufzählung der Gegnerarten gibt es einen Raumeingang, in dessen Raum die Art auftritt. Der
 * Testspieler kämpft dort mit einer schwachen, aber zähen Figur, damit die Gegner lange genug
 * leben, um ihr Verhalten mehrfach ganz zu durchlaufen: annähern, ausholen, angreifen, erholen.
 *
 * <p>Je simulierter Sekunde entsteht eine Zeile mit der Zahl der lebenden Gegner der Art und Hashes
 * über die Gegner dieser Art allein, den gesamten Zustand, die Ereignisse und die Eingaben nach
 * jedem Schritt. Die Abschlusszeile nennt, wie viele Gegner der Art aufgetreten sind und welche
 * Zustände sie durchlaufen haben. {@link Report#uncovered()} meldet jede Art, die in ihrem Raum
 * nicht auftritt oder einen Pflichtzustand nicht erreicht.
 *
 * <p>Ausser {@link StateDigest} liest diese Klasse von den Gegnern nur Art, Kennung, Zustand und ob
 * sie leben, um die Gegner einer Art herauszugreifen.
 */
public final class EnemyGolden {
    /** Name der Solldatei im Referenzverzeichnis. */
    public static final String FILE = "domain-enemies.txt";

    /** Bezeichnung des Ausschnitts «Gegner dieser Art allein» in den Sekundenzeilen. */
    private static final String FOCUS = "gegner";

    /** Simulierte Sekunden je Gegnerart. */
    private static final int SECONDS = 30;

    /** Zusatzintegrität der Figur: genug, um jeden Raum die volle Zeit zu überstehen. */
    private static final double BONUS_HEALTH = 4000;

    /**
     * Druckstufe, unter der derselbe Startwert andere Räume erzeugt. Zwei davon ergänzen die Räume
     * ohne Druckstufe: einer mit Brutnestern schon im ersten Zyklus (ohne Eskalation brüten sie
     * langsamer und nur Rostmilben) und einer mit einem flinken Schrottläufer in der ersten Welle.
     */
    private static final int OTHER_PRESSURE = 1;

    /** Zustände eines vollen Angriffszyklus; die meisten Arten müssen sie alle durchlaufen. */
    private static final Set<Enemy.State> ATTACK_CYCLE =
            EnumSet.of(
                    Enemy.State.SPAWNING,
                    Enemy.State.APPROACH,
                    Enemy.State.WINDUP,
                    Enemy.State.STRIKE,
                    Enemy.State.RECOVER);

    private EnemyGolden() {}

    /**
     * Ergebnis aller Gegnerarten.
     *
     * @param lines Zeilen der Solldatei
     * @param uncovered Arten, die in ihrem Raum fehlen oder einen Pflichtzustand nicht erreichen;
     *     leer, wenn jede Art ihr Verhalten ganz durchläuft
     */
    public record Report(List<String> lines, List<String> uncovered) {}

    /**
     * Spielt für jede Gegnerart ihren Raum und bildet daraus die Zeilen der Solldatei und die
     * Lücken der Abdeckung.
     *
     * @return Zeilen und nicht erreichte Zustände
     */
    public static Report report() {
        var lines = new ArrayList<String>();
        var gaps = new ArrayList<String>();
        for (EnemyKind kind : EnemyKind.values()) play(kind, lines, gaps);
        return new Report(List.copyOf(lines), List.copyOf(gaps));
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
    // Räume und Pflichtzustände je Gegnerart
    // ---------------------------------------------------------------------------------------------

    /**
     * Feste Räume je Gegnerart, meist einer. Die Liste ist ausgeschrieben; kommt eine Art hinzu,
     * übersetzt diese Klasse erst wieder, wenn die Art hier einen Raum hat.
     */
    private static List<DomainBossesEntrance> entrances(EnemyKind kind) {
        return switch (kind) {
            case SCUTTLER -> List.of(room(0, 8, 0), room(1, 7, 0).pressure(OTHER_PRESSURE));
            case DRONE -> List.of(room(0, 1, 0));
            case SENTINEL -> List.of(room(0, 2, 0));
            case BOMBER -> List.of(room(0, 3, 0));
            case WELDER -> List.of(room(0, 6, 0));
            case TURRET -> List.of(room(0, 7, 1));
            case MINELAYER -> List.of(room(0, 9, 0));
            case JELLY -> List.of(room(0, 12, 0));
            case EEL -> List.of(room(0, 13, 0));
            case SHIELDBEARER -> List.of(room(0, 19, 0));
            case ENFORCER -> List.of(room(0, 20, 1));
            case SEEKER -> List.of(room(0, 18, 0));
            case SMUGGLER -> List.of(room(0, 7, 0));
            case MITE -> List.of(room(0, 20, 0));
            case GLOWFISH -> List.of(room(0, 13, 0));
            case NANODRONE -> List.of(room(0, 21, 0));
            case SPITTER -> List.of(room(0, 15, 0));
            case FUSE -> List.of(room(0, 20, 1));
            case PRISM -> List.of(room(0, 18, 0));
            case LANCER -> List.of(room(0, 12, 1));
            case CRAB -> List.of(room(0, 14, 0));
            case HIVE -> List.of(room(1, 18, 0), room(0, 8, 0).pressure(OTHER_PRESSURE));
            case EGG, BROOD -> List.of(room(0, 16, 0));
            case WARDEN -> List.of(room(0, 4, 0));
            case REACTOR -> List.of(room(0, 10, 0));
            case CAPTAIN -> List.of(room(0, 23, 0));
            case EMPRESS -> List.of(room(1, 23, 0));
        };
    }

    /** Raumeingang mit der schwachen, zähen Figur aller Gegnerarten. */
    private static DomainBossesEntrance room(int cycle, int depth, int branch) {
        return DomainBossesEntrance.at(cycle, depth, branch)
                .weapon(Weapon.PLASMA, 0)
                .kit(Kit.BARE)
                .health(BONUS_HEALTH);
    }

    /**
     * Zustände, die eine Art in ihrem Raum durchlaufen muss. Die meisten Arten durchlaufen den
     * vollen Angriffszyklus; die Ausnahmen greifen nie an, sprengen sich beim Angriff selbst oder
     * lauern verborgen.
     */
    private static Set<Enemy.State> required(EnemyKind kind) {
        return switch (kind) {
            case SMUGGLER -> EnumSet.of(Enemy.State.SPAWNING, Enemy.State.APPROACH);
            case EGG -> EnumSet.of(Enemy.State.SPAWNING);
            case BOMBER, FUSE ->
                    EnumSet.of(Enemy.State.SPAWNING, Enemy.State.APPROACH, Enemy.State.WINDUP);
            case EEL ->
                    EnumSet.of(
                            Enemy.State.HIDDEN,
                            Enemy.State.WINDUP,
                            Enemy.State.STRIKE,
                            Enemy.State.RECOVER);
            default -> ATTACK_CYCLE;
        };
    }

    // ---------------------------------------------------------------------------------------------
    // Spielen und Protokollieren
    // ---------------------------------------------------------------------------------------------

    private static void play(EnemyKind kind, List<String> lines, List<String> gaps) {
        var states = EnumSet.noneOf(Enemy.State.class);
        int seen = 0;
        int scene = 0;
        for (DomainBossesEntrance entrance : entrances(kind)) {
            GameRun run = entrance.open();
            var protocol = new Protocol(kind, ++scene, lines);
            protocol.add("ordnung=" + kind.ordinal() + " dauer=" + SECONDS + "s");
            DomainBossesEntrance.describe(run).forEach(protocol::add);
            Replay.play(run, Replay.Options.standard().withMaxSeconds(SECONDS), protocol);
            states.addAll(protocol.states);
            seen += protocol.seen.size();
        }
        if (seen == 0) gaps.add(kind.name() + ": tritt in ihrem Raum nicht auf");
        for (Enemy.State state : required(kind))
            if (!states.contains(state))
                gaps.add(kind.name() + ": Zustand " + state.name() + " nie erreicht");
    }

    /**
     * Beobachter einer Gegnerart: schreibt Sekundenzeilen bis zum Raumende. Jede Zeile beginnt mit
     * Art und Szene, damit schon die erste abweichende Zeile sagt, welche Art betroffen ist.
     */
    private static final class Protocol implements Replay.Observer {
        private final EnemyKind kind;
        private final String prefix;
        private final List<String> lines;
        private final DomainBossesSeconds seconds = new DomainBossesSeconds();
        private final Set<Long> seen = new HashSet<>();
        private final Set<Enemy.State> states = EnumSet.noneOf(Enemy.State.class);
        private int alive;
        private String closing;
        private boolean left;

        Protocol(EnemyKind kind, int scene, List<String> lines) {
            this.kind = kind;
            this.prefix = "gegnerart=" + kind.name() + " szene=" + scene + " ";
            this.lines = lines;
        }

        void add(String text) {
            lines.add(prefix + text);
        }

        @Override
        public void step(GameRun run, Replay.Step step) {
            if (left) return;
            alive = focus(run);
            seconds.add(run, step);
            if (seconds.complete()) add(secondLine());
            if (run.view().phase() != GameRun.Phase.RUNNING) closing = StateDigest.endText(run);
        }

        /**
         * Mischt die Gegner der Art in der Reihenfolge des Tauchgangs in den Ausschnitt.
         *
         * @return lebende Gegner der Art nach diesem Schritt
         */
        private int focus(GameRun run) {
            int living = 0;
            for (Enemy enemy : run.view().enemies()) {
                if (enemy.kind() != kind) continue;
                StateDigest.enemy(seconds.focus(), enemy);
                seen.add(enemy.id());
                states.add(enemy.state());
                if (enemy.alive()) living++;
            }
            seconds.focus().add(living);
            return living;
        }

        private String secondLine() {
            return seconds.line("lebend=" + alive + " " + FOCUS);
        }

        @Override
        public void roomLeft(GameRun run, Replay.Visit visit) {
            if (left) return;
            left = true;
            if (!seconds.empty()) add(secondLine());
            if (closing == null) closing = StateDigest.endText(run);
            add(
                    "abschluss: schritte="
                            + visit.moves()
                            + " "
                            + closing
                            + " aufgetreten="
                            + seen.size()
                            + " zustaende="
                            + stateNames());
        }

        private String stateNames() {
            var names = new StringJoiner(",");
            for (Enemy.State state : states) names.add(state.name());
            return names.length() == 0 ? "-" : names.toString();
        }
    }
}
