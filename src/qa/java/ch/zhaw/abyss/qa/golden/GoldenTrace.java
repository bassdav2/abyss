package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Scenario;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Diagnosehilfe der Golden-Master-Tests: schreibt für einen Raum eines Referenzlaufs je Zug eine
 * Klartextzeile, damit sich zwei Stände des Codes Zug für Zug vergleichen lassen. Meldet {@link
 * CampaignGolden} eine Abweichung in einem Raum, zeigt der Vergleich zweier solcher Dateien den
 * ersten abweichenden Zug und den Teil des Zustands, der zuerst anders ist.
 *
 * <pre>
 * ./gradlew goldenTrace                              listet die Referenzläufe
 * ./gradlew goldenTrace -Prun=zyklen                 schreibt die Raumzeilen eines Laufs
 * ./gradlew goldenTrace -Prun=zyklen -Proom=2.17     schreibt Raum 17 im dritten Zyklus Zug für Zug
 * </pre>
 *
 * <p>Der Raum ist eine Raumnummer im ersten Zyklus ({@code 5}) oder Zyklus und Raumnummer mit Punkt
 * ({@code 2.17}, Zyklus ab 0). Die Dateien entstehen unter {@code build/golden/trace}. Für den
 * Vergleich denselben Befehl auf beiden Ständen ausführen und die Dateien mit {@code diff}
 * nebeneinanderlegen.
 *
 * <p>Aufbau einer Zugzeile: Nummer des Zugs im Raum, Art des Zugs, Hash der Eingabe, Zahl und Hash
 * der Ereignisse, dann Lage der Figur und je Teil des Zustands ein Hash, zuletzt der Zustand des
 * Wächters. Zeilen mit {@code #} am Anfang beschreiben den Raum.
 */
public final class GoldenTrace {
    /** Verzeichnis der Ausgabe relativ zur Projektwurzel. */
    public static final Path DIRECTORY = Path.of("build", "golden", "trace");

    /** Argument, das den Lauf wählt. */
    private static final String RUN_ARGUMENT = "--run=";

    /** Argument, das den Raum wählt. */
    private static final String ROOM_ARGUMENT = "--room=";

    /** Trennt im Argument für den Raum den Zyklus von der Raumnummer. */
    private static final String CYCLE_SEPARATOR = ".";

    /** Kennzeichnet Zeilen, die den Raum beschreiben und keinen Zug. */
    private static final String COMMENT = "# ";

    private GoldenTrace() {}

    /**
     * @param args {@code --run=<Lauf>} und {@code --room=<Raum>}; ohne Lauf erscheint die Liste der
     *     Läufe, ohne Raum entstehen die Raumzeilen des Laufs
     */
    public static void main(String[] args) {
        String run = argument(args, RUN_ARGUMENT);
        String room = argument(args, ROOM_ARGUMENT);
        if (run == null) {
            System.out.println("Referenzläufe (Auswahl mit -Prun=<Lauf>, Raum mit -Proom=<Raum>):");
            for (Scenario scenario : CampaignGolden.scenarios())
                System.out.println("  " + scenario.name() + "  " + scenario.title());
            return;
        }
        Path file = room == null ? writeRun(run) : writeRoom(run, room);
        System.out.println("Geschrieben: " + file);
    }

    private static String argument(String[] args, String prefix) {
        for (String arg : args) if (arg.startsWith(prefix)) return arg.substring(prefix.length());
        return null;
    }

    /**
     * Schreibt die Raumzeilen eines Referenzlaufs, genau wie sie in der Solldatei stehen.
     *
     * @param run Name des Laufs
     * @return geschriebene Datei
     * @throws IllegalArgumentException wenn es den Lauf nicht gibt
     */
    public static Path writeRun(String run) {
        Scenario scenario = CampaignGolden.scenario(run);
        try (var _ = GoldenEnvironment.open()) {
            return write(scenario.name() + ".txt", CampaignGolden.lines(scenario));
        }
    }

    /**
     * Schreibt einen Raum eines Referenzlaufs Zug für Zug.
     *
     * @param run Name des Laufs
     * @param room Raumnummer im ersten Zyklus oder Zyklus und Raumnummer mit Punkt, etwa {@code
     *     2.17}
     * @return geschriebene Datei
     * @throws IllegalArgumentException wenn es den Lauf nicht gibt oder er den Raum nicht erreicht
     */
    public static Path writeRoom(String run, String room) {
        Scenario scenario = CampaignGolden.scenario(run);
        int separator = room.indexOf(CYCLE_SEPARATOR);
        int cycle = separator < 0 ? 0 : Integer.parseInt(room.substring(0, separator));
        int depth = Integer.parseInt(room.substring(separator + 1));
        List<String> lines;
        try (var _ = GoldenEnvironment.open()) {
            lines = roomLines(scenario, cycle, depth);
        }
        String name =
                String.format(
                        Locale.ROOT, "%s-zyklus%d-raum%02d.txt", scenario.name(), cycle, depth);
        return write(name, lines);
    }

    /**
     * Spielt einen Referenzlauf und liefert für einen Raum je Zug eine Zeile. Sprache und
     * Testspieler legt der Aufrufer vorher mit {@link GoldenEnvironment} fest.
     *
     * @param scenario Referenzlauf
     * @param cycle Zyklus ab 0
     * @param depth Raumnummer ab 0
     * @return Zeilen, die den Raum beschreiben, danach eine Zeile je Zug
     * @throws IllegalArgumentException wenn der Lauf den Raum nicht erreicht
     */
    public static List<String> roomLines(Scenario scenario, int cycle, int depth) {
        var tracer = new Tracer(scenario, cycle, depth);
        CampaignGolden.play(scenario, tracer);
        if (tracer.lines.isEmpty())
            throw new IllegalArgumentException(
                    "Der Lauf "
                            + scenario.name()
                            + " erreicht Raum "
                            + depth
                            + " im Zyklus "
                            + cycle
                            + " nicht");
        return tracer.lines;
    }

    private static Path write(String name, List<String> lines) {
        Path file = DIRECTORY.resolve(name);
        try {
            Files.createDirectories(DIRECTORY);
            Files.writeString(file, String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Ausgabe nicht schreibbar: " + file, e);
        }
        return file;
    }

    /** Schreibt die Züge des gewählten Raums mit. */
    private static final class Tracer implements Replay.Observer {
        private final String name;
        private final int cycle;
        private final int depth;
        private final List<String> lines = new ArrayList<>();
        private boolean inRoom;

        Tracer(Scenario scenario, int cycle, int depth) {
            this.name = scenario.name();
            this.cycle = cycle;
            this.depth = depth;
        }

        @Override
        public void roomEntered(GameRun run) {
            inRoom = run.view().cycle() == cycle && run.view().room().depth() == depth;
            if (!inRoom) return;
            lines.add(
                    COMMENT
                            + name
                            + " "
                            + StateDigest.roomText(run.view().room(), run.view().cycle()));
            lines.add(COMMENT + "eingang: " + StateDigest.checkpointText(run.view().checkpoint()));
            for (String line : StateDigest.planText(run.view().room())) lines.add(COMMENT + line);
        }

        @Override
        public void step(GameRun run, Replay.Step step) {
            if (inRoom) lines.add(moveLine(run, step));
        }
    }

    private static String moveLine(GameRun run, Replay.Step step) {
        var input = new Hash64();
        StateDigest.input(input, step.input());
        var events = new Hash64();
        StateDigest.events(events, step.events());
        return String.format(
                Locale.ROOT,
                "zug=%06d %s eingabe=%s ereignisse=%d/%s %s | waechter: %s",
                step.roomIndex(),
                moveLabel(step.move()),
                input.hex(),
                step.events().size(),
                events.hex(),
                StateDigest.traceText(run),
                StateDigest.bossText(run));
    }

    private static String moveLabel(Replay.Move move) {
        return switch (move) {
            case SIMULATE -> "schritt";
            case ADVANCE -> "raumwahl";
            case NEXT_CYCLE -> "zykluswechsel";
        };
    }
}
