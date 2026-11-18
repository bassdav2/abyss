package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.SaveGoldenText.SEPARATOR;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.infrastructure.FileGameRepository;
import ch.zhaw.abyss.qa.golden.SaveGoldenStore.Loaded;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Golden-Master-Ziel «Spielstände»: hält fest, wie das Spiel Profil und Raum-Sicherung liest,
 * schreibt, aus älteren Formaten überträgt, bei beschädigten Dateien reagiert und einen Tauchgang
 * fortsetzt. Eingaben sind die festen Dateien unter {@code src/test/resources/golden/saves}; je
 * Format 1, 2 und 3 gibt es ein Profil und eine Raum-Sicherung, die jeden Schlüssel des Formats mit
 * einem Wert ungleich der Vorgabe enthalten.
 *
 * <p>Jede Methode liefert die Zeilen einer Solldatei. Sechs Dateien gelten auf jeder Plattform; die
 * Fortsetzung mit einem simulierten Raum hängt an der Mathematikbibliothek und gehört in die
 * Referenzstufe.
 *
 * <p>In den Zeilen der geschriebenen Dateien stehen die Schlüssel des Dateiformats. Sie sind kein
 * Name aus dem Code, sondern die Schnittstelle zu vorhandenen Spielständen, und dürfen sich nicht
 * ändern.
 */
public final class SaveGolden {
    /** Solldatei: gelesene feste Spielstände im kanonischen Klartext, portabel. */
    public static final String READ_FILE = "saves-read.txt";

    /** Solldatei: geschriebener Dateitext ohne Kommentarzeilen und Rundreise, portabel. */
    public static final String WRITE_FILE = "saves-write.txt";

    /** Solldatei: Grenzfälle der Dateien und des Speicherorts, portabel. */
    public static final String EDGE_FILE = "saves-edge.txt";

    /** Solldatei: Sicherungskopien und Inhalt des Speicherverzeichnisses, portabel. */
    public static final String BACKUP_FILE = "saves-backup.txt";

    /**
     * Solldatei: was die Anwendung bei neuen Tauchgängen und Profiländerungen speichert, portabel.
     */
    public static final String SERVICE_FILE = "saves-service.txt";

    /** Solldatei: Annahme und Ablehnung von Raum-Sicherungen beim Fortsetzen, portabel. */
    public static final String RESUME_FILE = "saves-resume.txt";

    /** Solldatei: fortgesetzte Tauchgänge mit einem simulierten Raum, Referenzstufe. */
    public static final String CONTINUE_FILE = "saves-continue.txt";

    /** Kleinste Raum-Sicherung, die das Spiel liest: Format und Startwert. */
    private static final String MINIMAL_CHECKPOINT = "version=3\nseed=1\n";

    /** Bezeichnung der kleinsten Raum-Sicherung in den Sollzeilen. */
    private static final String MINIMAL_LABEL = "sicherung-nur-pflichtangaben";

    /** Trenner zwischen Schlüssel und Wert in den Spielstand-Dateien. */
    private static final String ASSIGN = "=";

    /**
     * Eine feste Eingabedatei.
     *
     * @param label Bezeichnung in den Sollzeilen
     * @param file Dateiname unter {@code golden/saves}
     */
    private record Fixture(String label, String file) {}

    /** Feste Profile: Format 3, Format 2, Format 2 des Werkzeugs, Format 1. */
    private static final List<Fixture> PROFILES =
            List.of(
                    new Fixture("profil-format3", SaveGoldenCases.PROFILE_V3),
                    new Fixture("profil-format2", SaveGoldenCases.PROFILE_V2),
                    new Fixture("profil-format2-werkzeug", SaveGoldenCases.PROFILE_TOOL),
                    new Fixture("profil-format1", SaveGoldenCases.PROFILE_V1));

    /** Feste Raum-Sicherungen in derselben Reihenfolge wie die Profile. */
    private static final List<Fixture> CHECKPOINTS =
            List.of(
                    new Fixture("sicherung-format3", SaveGoldenCases.CHECKPOINT_V3),
                    new Fixture("sicherung-format2", SaveGoldenCases.CHECKPOINT_V2),
                    new Fixture("sicherung-format2-werkzeug", SaveGoldenCases.CHECKPOINT_TOOL),
                    new Fixture("sicherung-format1", SaveGoldenCases.CHECKPOINT_V1));

    private final SaveGoldenStore store;

    /**
     * @param workspace leeres Verzeichnis für die Arbeitsdateien; der Aufrufer entfernt es wieder
     */
    public SaveGolden(Path workspace) {
        this.store = new SaveGoldenStore(workspace);
    }

    /**
     * Liest jede feste Eingabedatei und gibt den Inhalt im kanonischen Klartext aus. Für die
     * Formate 1 und 2 ist das zugleich das Ergebnis der Übertragung ins Format 3. Zum Profil
     * gehört, was es einem Tauchgang mitgibt: Vorräte und Verstärkungen.
     *
     * @return Zeilen der Solldatei {@link #READ_FILE}
     * @throws IOException wenn eine Eingabedatei fehlt
     */
    public List<String> reading() throws IOException {
        var lines = new ArrayList<String>();
        for (Fixture fixture : PROFILES) {
            String prefix = "lesen " + fixture.label() + SEPARATOR;
            var loaded = load(SaveGoldenKind.PROFILE, fixture);
            if (loaded.failed()) {
                lines.add(prefix + loaded.failure());
                continue;
            }
            Profile profile = loaded.value();
            for (String group : SaveGoldenText.profile(profile)) lines.add(prefix + group);
            lines.add(prefix + SaveGoldenText.supplies(profile));
            lines.add(prefix + SaveGoldenText.bonuses(profile));
        }
        for (Fixture fixture : CHECKPOINTS) {
            var loaded = load(SaveGoldenKind.CHECKPOINT, fixture);
            String text = SaveGoldenStore.describe(SaveGoldenKind.CHECKPOINT, loaded);
            lines.add("lesen " + fixture.label() + SEPARATOR + text);
        }
        return lines;
    }

    /**
     * Speichert jeden gelesenen Spielstand neu und gibt den Dateitext ohne Kommentarzeilen aus,
     * dazu die Rundreise: Das erneut Gelesene ist derselbe Datensatz, das erneut Geschriebene
     * derselbe Text. Dazu kommen ein neues Profil und die kleinste Raum-Sicherung, die nur
     * Vorgabewerte enthalten.
     *
     * @return Zeilen der Solldatei {@link #WRITE_FILE}
     * @throws IOException wenn eine Datei nicht gelesen oder geschrieben werden kann
     */
    public List<String> writing() throws IOException {
        var lines = new ArrayList<String>();
        var profile = rewritten(lines, SaveGoldenKind.PROFILE, PROFILES);
        var fresh = written(lines, SaveGoldenKind.PROFILE, "profil-neu", Profile.fresh(), null);
        lines.add(coverage(PROFILES.getFirst().label(), profile, fresh));
        var checkpoint = rewritten(lines, SaveGoldenKind.CHECKPOINT, CHECKPOINTS);
        var minimal =
                rewritten(
                        lines, SaveGoldenKind.CHECKPOINT, MINIMAL_LABEL, MINIMAL_CHECKPOINT, null);
        lines.add(coverage(CHECKPOINTS.getFirst().label(), checkpoint, minimal));
        return lines;
    }

    /**
     * Liest und schreibt jede feste Eingabedatei einer Art.
     *
     * @return geschriebene Einträge der ersten Eingabedatei, der des Formats 3
     */
    private <T> List<String> rewritten(
            List<String> lines, SaveGoldenKind<T> kind, List<Fixture> fixtures) throws IOException {
        var first = new ArrayList<String>();
        for (Fixture fixture : fixtures) {
            String input = SaveGoldenStore.fixture(fixture.file());
            var entries = rewritten(lines, kind, fixture.label(), input, input);
            if (fixture == fixtures.getFirst()) first.addAll(entries);
        }
        return first;
    }

    /**
     * Liest einen Spielstand aus seinem Dateitext und schreibt ihn neu. Ist er nicht lesbar, steht
     * der Fehler an der Stelle des Dateitexts.
     *
     * @param source Dateitext, der gelesen wird
     * @param input Dateitext, mit dem das Geschriebene verglichen wird, oder {@code null}
     * @return geschriebene Einträge ohne Kommentarzeilen; leer nach einem Fehler
     */
    private <T> List<String> rewritten(
            List<String> lines, SaveGoldenKind<T> kind, String label, String source, String input)
            throws IOException {
        var loaded = store.load(kind, SaveGoldenStore.bytes(source));
        if (loaded.failed() || loaded.absent()) {
            lines.add("schreiben " + label + SEPARATOR + SaveGoldenStore.describe(kind, loaded));
            return List.of();
        }
        return written(lines, kind, label, loaded.value(), input);
    }

    /**
     * Hält fest, dass die feste Datei im Format 3 jeden Schlüssel mit einem Wert ungleich der
     * Vorgabe enthält. Kommt ein Schlüssel zum Format dazu, erscheint er hier, bis auch die feste
     * Datei ihn mit einem eigenen Wert enthält.
     *
     * @param entries geschriebene Einträge der festen Datei
     * @param defaults geschriebene Einträge eines Spielstands, der nur Vorgabewerte enthält
     */
    private static String coverage(String label, List<String> entries, List<String> defaults) {
        var same = new ArrayList<String>();
        for (String entry : entries)
            if (defaults.contains(entry)) same.add(entry.substring(0, entry.indexOf(ASSIGN)));
        return "abdeckung "
                + label
                + SEPARATOR
                + "schluessel="
                + entries.size()
                + " mit-vorgabewert="
                + SaveGoldenText.orNothing(String.join(",", same));
    }

    /**
     * @return Zeilen der Solldatei {@link #EDGE_FILE}: fehlende und unbekannte Schlüssel,
     *     unbekannte Namen, Grenzen von Dateigrösse und Wertebereichen, beschädigte Dateien, alte
     *     Formate Raum für Raum, alle heute gültigen Namen und der Speicherort
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    public List<String> edgeCases() throws IOException {
        return new SaveGoldenEdges(store).lines();
    }

    /**
     * @return Zeilen der Solldatei {@link #BACKUP_FILE}: wann eine Sicherungskopie entsteht, wie
     *     sie heisst, was sie enthält und was sonst im Speicherverzeichnis liegt
     * @throws IOException wenn eine Datei nicht gelesen oder geschrieben werden kann
     */
    public List<String> backups() throws IOException {
        return new SaveGoldenBackups(store).lines();
    }

    /**
     * @return Zeilen der Solldatei {@link #SERVICE_FILE}: die Raum-Sicherung und das Profil nach
     *     dem Beginn eines Tauchgangs und das Profil nach jeder Änderung über die Anwendung
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    public List<String> application() throws IOException {
        return new SaveGoldenService(store).lines();
    }

    /**
     * @return Zeilen der Solldatei {@link #RESUME_FILE}: welche Raum-Sicherungen die Anwendung beim
     *     Start annimmt, welche sie mit welcher Meldung ablehnt und was der fortgesetzte Tauchgang
     *     als Raum-Sicherung meldet
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    public List<String> resuming() throws IOException {
        return new SaveGoldenResume(store).limits();
    }

    /**
     * @return Zeilen der Solldatei {@link #CONTINUE_FILE}: je fester Raum-Sicherung der
     *     fortgesetzte Tauchgang, ein Raum Simulation mit Zustands-Hash nach jedem Schritt und der
     *     danach gespeicherte Stand
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    public List<String> continuation() throws IOException {
        return new SaveGoldenResume(store).continuation();
    }

    private <T> Loaded<T> load(SaveGoldenKind<T> kind, Fixture fixture) throws IOException {
        return store.load(kind, SaveGoldenStore.bytes(SaveGoldenStore.fixture(fixture.file())));
    }

    /**
     * Schreibt einen Wert, gibt den Dateitext aus und prüft die Rundreise.
     *
     * @param input Text der Eingabedatei, aus der der Wert stammt, oder {@code null}
     * @return geschriebene Einträge ohne Kommentarzeilen
     */
    private <T> List<String> written(
            List<String> lines, SaveGoldenKind<T> kind, String label, T value, String input)
            throws IOException {
        Path file = save(kind, value);
        var entries = SaveGoldenStore.entries(file);
        String prefix = "schreiben " + label + SEPARATOR;
        for (String entry : entries) lines.add(prefix + entry);
        lines.add(prefix + header(file));
        var reloaded = SaveGoldenStore.load(kind, new FileGameRepository(file.getParent()));
        var trip = new StringBuilder("rundreise ").append(label).append(SEPARATOR);
        if (reloaded.failed() || reloaded.absent()) {
            lines.add(trip.append(SaveGoldenStore.describe(kind, reloaded)).toString());
            return entries;
        }
        var again = SaveGoldenStore.entries(save(kind, reloaded.value()));
        trip.append("datensatz=").append(same(sameRecord(kind, value, reloaded.value())));
        trip.append(" text=").append(same(entries.equals(again)));
        if (input != null)
            trip.append(" wie-eingabe=")
                    .append(same(entries.equals(SaveGoldenStore.entries(input))));
        lines.add(trip.toString());
        return entries;
    }

    private <T> Path save(SaveGoldenKind<T> kind, T value) throws IOException {
        Path directory = store.directory(kind.label());
        kind.write(new FileGameRepository(directory), value);
        return directory.resolve(kind.file());
    }

    private static <T> boolean sameRecord(SaveGoldenKind<T> kind, T first, T second) {
        return first.equals(second) && kind.line(first).equals(kind.line(second));
    }

    private static String header(Path file) throws IOException {
        var comments = SaveGoldenStore.comments(file);
        String first = comments.isEmpty() ? null : comments.getFirst();
        return "(kopf) kommentarzeilen="
                + comments.size()
                + " erste="
                + SaveGoldenText.quoted(first);
    }

    private static String same(boolean equal) {
        return equal ? "gleich" : "anders";
    }
}
