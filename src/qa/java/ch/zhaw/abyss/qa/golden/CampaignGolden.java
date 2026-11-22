package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Threat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Golden-Master-Ziel «Domänen-Replay»: Der Testspieler spielt feste Referenzläufe, und je Raum
 * entsteht eine Zeile mit dem Hash des Zustands nach jedem einzelnen Zug, dem Hash des
 * Ereignisstroms, dem Hash der Eingaben und Entscheidungen und der Raum-Sicherung am Eingang im
 * Klartext. Welche Läufe gespielt werden, steht in {@link CampaignGoldenRuns}.
 *
 * <p>Aufbau der Solldatei, je Lauf:
 *
 * <ul>
 *   <li>eine Kopfzeile {@code <Lauf> zyklen=… obergrenze=… zusaetze=… | <Beschreibung>};
 *   <li>je Raum eine Zeile {@code <Lauf> zyklus=… raum=… abzweig=… art=… zuege=… zustand=…
 *       ereignisse=… ereigniszahl=… eingaben=… eingang=… hinweise=… | <Raum-Sicherung>};
 *   <li>eine Schlusszeile mit Phase, Abschüssen, Tauchzeit (auch als Bitmuster), Zügen und
 *       Ereignissen des ganzen Laufs.
 * </ul>
 *
 * <p>So liest man eine Abweichung: Die erste abweichende Zeile nennt Lauf und Raum, in dem sich das
 * Verhalten zuerst ändert. Gleicher Hash {@code eingaben} bei anderem Hash {@code zustand} heisst,
 * die Simulation rechnet bei gleichen Eingaben anders. Ein anderer Hash {@code eingaben} bei
 * gleicher Zeile des Vorraums heisst, der Testspieler sieht etwas anderes. Weicht schon {@code
 * eingang} ab, stimmen Raumplan, Startbedingungen oder Raum-Sicherung nicht; weicht nur {@code
 * hinweise} ab, rät die Oberfläche der Figur etwas anderes (Bereitschaft für Bedrohungen,
 * Resonanzen). Den ersten abweichenden Zug zeigt {@link GoldenTrace}.
 *
 * <p>Die Zeilen hängen an der Mathematikbibliothek und gehören deshalb in die Referenzstufe.
 */
public final class CampaignGolden {
    /** Name der Solldatei im Referenzverzeichnis. */
    public static final String FILE = "domain-campaign.txt";

    /** Trennt in einer Zeile die Hashes vom Klartext. */
    private static final String SEPARATOR = " | ";

    /** Klartext für «trifft zu». */
    private static final String YES = "ja";

    /** Klartext für «trifft nicht zu». */
    private static final String NO = "nein";

    /** Klartext für «nichts vorhanden». */
    private static final String NOTHING = "-";

    private CampaignGolden() {}

    /**
     * Zusatz zu einem Referenzlauf: eine Handlung, die der Testspieler von sich aus nie ausführt.
     * Läufe mit Zusätzen spielt {@link CampaignGoldenScript}, Läufe ohne Zusätze der gemeinsame
     * Treiber {@link Replay}.
     */
    public enum Extra {
        /**
         * Die Figur geht im gesicherten Raum zu Fuss zum Ausgang, schlägt, springt und weicht dabei
         * aus; erst dort entscheidet der Testspieler.
         */
        ON_FOOT("zu-fuss"),
        /** Der Abzug bleibt gedrückt: Die Figur greift in jedem Schritt an. */
        TRIGGER("abzug"),
        /** In der Druckkapelle wird ein Handel angenommen, den der Testspieler nie wählt. */
        BARGAIN("handel"),
        /** Aktionen werden auch zur falschen Zeit aufgerufen; der Tauchgang muss sie ablehnen. */
        MISUSE("fehlgriffe");

        private final String label;

        Extra(String label) {
            this.label = label;
        }

        /**
         * @return feste Bezeichnung für die Kopfzeile eines Laufs
         */
        public String label() {
            return label;
        }
    }

    /** Beginn eines Referenzlaufs: ein neuer Tauchgang oder ein fester Raumeingang. */
    @FunctionalInterface
    public interface Start {
        /**
         * @return frischer Tauchgang am Anfang des Laufs; jeder Aufruf liefert einen neuen
         */
        GameRun begin();
    }

    /**
     * Ein Referenzlauf.
     *
     * @param name eindeutiger Name, steht am Anfang jeder Zeile des Laufs und wählt den Lauf in
     *     {@link GoldenTrace}
     * @param title feste Beschreibung für die Kopfzeile
     * @param start Beginn des Laufs
     * @param options Einstellungen des Laufs
     * @param extras Zusätze zum Testspieler, leer für einen reinen Lauf des Testspielers
     */
    public record Scenario(
            String name, String title, Start start, Replay.Options options, Set<Extra> extras) {
        /** Prüft, dass nichts fehlt, und ordnet die Zusätze in der Reihenfolge der Aufzählung. */
        public Scenario {
            if (name == null || name.isBlank() || title == null || start == null || options == null)
                throw new IllegalArgumentException("Unvollständiger Referenzlauf");
            var ordered = EnumSet.noneOf(Extra.class);
            ordered.addAll(extras);
            extras = Collections.unmodifiableSet(ordered);
        }

        /**
         * Reiner Lauf des Testspielers ab einem neuen Tauchgang.
         *
         * @param name eindeutiger Name
         * @param title feste Beschreibung
         * @param setup Startbedingungen
         * @param options Einstellungen des Laufs
         */
        public Scenario(String name, String title, RunSetup setup, Replay.Options options) {
            this(name, title, () -> new GameRun(setup), options, Set.of());
        }
    }

    /**
     * @return alle Referenzläufe in der Reihenfolge der Solldatei
     */
    public static List<Scenario> scenarios() {
        return CampaignGoldenRuns.all();
    }

    /**
     * Sucht einen Referenzlauf.
     *
     * @param name Name des Laufs
     * @return Referenzlauf
     * @throws IllegalArgumentException wenn es keinen Lauf mit diesem Namen gibt
     */
    public static Scenario scenario(String name) {
        for (Scenario scenario : scenarios()) if (scenario.name().equals(name)) return scenario;
        throw new IllegalArgumentException(
                "Unbekannter Referenzlauf: " + name + ". Die Namen listet goldenTrace ohne Lauf.");
    }

    /**
     * Spielt alle Referenzläufe und liefert die Zeilen der Solldatei.
     *
     * @return Zeilen in der Reihenfolge der Läufe
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        for (Scenario scenario : scenarios()) lines.addAll(lines(scenario));
        return lines;
    }

    /**
     * Spielt einen Referenzlauf und liefert seine Zeilen.
     *
     * @param scenario Referenzlauf
     * @return Kopfzeile, eine Zeile je Raum, Schlusszeile
     */
    public static List<String> lines(Scenario scenario) {
        var lines = new ArrayList<String>();
        play(scenario, new Recorder(scenario, lines));
        return lines;
    }

    /**
     * Spielt einen Referenzlauf mit einem eigenen Beobachter, etwa für die schrittweise Fehlersuche
     * oder für weitere Sollwerte entlang derselben Läufe.
     *
     * @param scenario Referenzlauf
     * @param observer Beobachter
     * @return beendeter oder abgebrochener Tauchgang
     */
    public static GameRun play(Scenario scenario, Replay.Observer observer) {
        if (!scenario.extras().isEmpty()) return CampaignGoldenScript.play(scenario, observer);
        GameRun run = scenario.start().begin();
        Replay.play(run, scenario.options(), observer);
        return run;
    }

    /** Schreibt je Lauf die Kopfzeile, je Raum eine Zeile und am Ende die Schlusszeile. */
    private static final class Recorder implements Replay.Observer {
        private final String name;
        private final List<String> lines;
        private Hash64 state;
        private Hash64 events;
        private Hash64 inputs;
        private long eventCount;
        private String entry;

        Recorder(Scenario scenario, List<String> lines) {
            this.name = scenario.name();
            this.lines = lines;
            lines.add(head(scenario));
        }

        @Override
        public void roomEntered(GameRun run) {
            state = new Hash64();
            events = new Hash64();
            inputs = new Hash64();
            eventCount = 0;
            var entryHash = new Hash64();
            StateDigest.roomEntry(entryHash, run);
            var adviceHash = new Hash64();
            advice(adviceHash, run);
            entry =
                    " eingang="
                            + entryHash.hex()
                            + " hinweise="
                            + adviceHash.hex()
                            + SEPARATOR
                            + StateDigest.checkpointText(run.view().checkpoint());
        }

        @Override
        public void step(GameRun run, Replay.Step step) {
            StateDigest.input(inputs, step.input());
            if (step.move() != Replay.Move.SIMULATE) StateDigest.decision(inputs, run);
            StateDigest.events(events, step.events());
            eventCount += step.events().size();
            StateDigest.state(state, run);
        }

        @Override
        public void roomLeft(GameRun run, Replay.Visit visit) {
            lines.add(
                    name
                            + " "
                            + StateDigest.roomText(visit.room(), visit.cycle())
                            + " zuege="
                            + visit.moves()
                            + " zustand="
                            + state.hex()
                            + " ereignisse="
                            + events.hex()
                            + " ereigniszahl="
                            + eventCount
                            + " eingaben="
                            + inputs.hex()
                            + entry);
        }

        @Override
        public void finished(GameRun run, Replay.Summary summary) {
            lines.add(
                    name
                            + " "
                            + StateDigest.endText(run)
                            + " tauchzeit-bits="
                            + Hash64.bits(run.view().elapsed())
                            + " zuege="
                            + summary.moves()
                            + " ereignisse="
                            + summary.events()
                            + " abgebrochen="
                            + (summary.stalled() ? YES : NO));
        }
    }

    /**
     * Mischt ein, was die Oberfläche der Figur am Raumeingang rät: ob sie für jede Bedrohung
     * gerüstet ist, welche Resonanzen aktiv sind und welche jedes weitere Modul vervollständigen
     * würde. Diese Abfragen brauchen die Figur als Argument und fehlen deshalb in der gemeinsamen
     * Leseklasse.
     */
    private static void advice(Hash64 hash, GameRun run) {
        var player = run.view().player();
        for (Threat threat : Threat.values()) hash.add(threat.prepared(player));
        var items = player.build().items();
        var active = Synergy.activeIn(items);
        hash.add(active.size());
        for (Synergy synergy : active) hash.ordinal(synergy);
        for (Item item : Item.values()) {
            var completed = Synergy.completedBy(items, item);
            hash.add(completed.size());
            for (Synergy synergy : completed) hash.ordinal(synergy);
        }
    }

    private static String head(Scenario scenario) {
        var extras = new StringJoiner(",");
        for (Extra extra : scenario.extras()) extras.add(extra.label());
        return scenario.name()
                + " zyklen="
                + scenario.options().cycles()
                + " obergrenze="
                + scenario.options().maxSeconds()
                + " zusaetze="
                + (scenario.extras().isEmpty() ? NOTHING : extras.toString())
                + SEPARATOR
                + scenario.title();
    }
}
