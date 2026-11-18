package ch.zhaw.abyss.qa.golden;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Ablage und Vergleich der Golden-Master-Sollwerte. Jeder Golden-Test erzeugt Textzeilen und
 * übergibt sie {@link #verify(Tier, String, List)}. Im Normalbetrieb werden die Zeilen mit der
 * Solldatei verglichen; bei einer Abweichung entsteht die Ist-Datei unter {@code
 * build/golden/actual} und die Meldung nennt die erste abweichende Zeile mit Soll und Ist. Mit der
 * Systemeigenschaft {@code abyss.golden.record=true} wird die Solldatei stattdessen geschrieben.
 *
 * <p>Zwei Stufen: {@link Tier#PORTABLE} gilt auf jeder Plattform. {@link Tier#REFERENCE} hängt an
 * der Mathematikbibliothek; diese Sollwerte liegen in einem Verzeichnis, das nach dem {@link
 * MathFingerprint} der aufzeichnenden Plattform heisst. Fehlt es, meldet die Prüfung {@link
 * PlatformMissingException} (der Test gilt als übersprungen), mit {@code
 * abyss.golden.required=true} einen Fehler.
 *
 * <p>Alle Pfade sind relativ zum Arbeitsverzeichnis, das die Projektwurzel sein muss. Die Klasse
 * kennt JUnit nicht; Abweichungen sind {@link AssertionError}.
 */
public final class GoldenFile {
    /** Stufe eines Sollwerts. */
    public enum Tier {
        /** Auf jeder Plattform gleich: Raumpläne, Tabellen, Partituren, Spielstände. */
        PORTABLE,
        /** An die Mathematikbibliothek gebunden: Simulation, Bilder, Ton. */
        REFERENCE
    }

    /** Systemeigenschaft: {@code true} schreibt Solldateien, statt zu vergleichen. */
    public static final String RECORD_PROPERTY = "abyss.golden.record";

    /** Systemeigenschaft: {@code true} macht fehlende Referenz-Sollwerte zum Fehler. */
    public static final String REQUIRED_PROPERTY = "abyss.golden.required";

    /** Systemeigenschaft: Commit des Produktionscodes, der beim Aufzeichnen vermerkt wird. */
    public static final String COMMIT_PROPERTY = "abyss.golden.commit";

    /** Wurzel der Sollwerte relativ zur Projektwurzel. */
    public static final Path STANDARD_ROOT = Path.of("src", "test", "resources", "golden");

    /** Verzeichnis der Ist-Dateien relativ zur Projektwurzel. */
    public static final Path STANDARD_ACTUAL = Path.of("build", "golden", "actual");

    /** Name des Verzeichnisses der portablen Sollwerte. */
    public static final String PORTABLE_DIRECTORY = "portable";

    /** Name des Verzeichnisses der festen Spielstand-Dateien (Eingaben, keine Sollwerte). */
    public static final String SAVES_DIRECTORY = "saves";

    /** Datei im Referenzverzeichnis, die die aufzeichnende Plattform beschreibt. */
    public static final String PLATFORM_FILE = "PLATFORM.txt";

    /** Vermerk, wenn beim Aufzeichnen kein Commit übergeben wurde. */
    public static final String UNKNOWN_COMMIT = "unbekannt";

    /** Anleitung, die jede Meldung über fehlende Sollwerte abschliesst. */
    private static final String RECORD_HINT =
            "Aufzeichnen nur auf unverändertem Produktionscode: ./gradlew goldenRecord"
                    + " (Anleitung: src/test/resources/golden/README.md).";

    /**
     * Paketname des Projekts; steht er in einer Zeile, hängt der Sollwert an Namen aus dem Code.
     */
    private static final Pattern PACKAGE_NAME = Pattern.compile("ch\\.zhaw\\.");

    /** Textform eines Records, etwa {@code Name[komponente=…]}. */
    private static final Pattern RECORD_TEXT =
            Pattern.compile("\\b[A-Z][A-Za-z0-9]*\\[[a-z][A-Za-z0-9]*=");

    /** Textform eines Objekts ohne eigene Darstellung, etwa {@code Name@1b2c3d4e}. */
    private static final Pattern IDENTITY_TEXT =
            Pattern.compile("[A-Za-z_$][A-Za-z0-9_$.]*@[0-9a-f]{5,8}\\b");

    /** Wird gemeldet, wenn es für diese Plattform keine Referenz-Sollwerte gibt. */
    public static final class PlatformMissingException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        /**
         * @param message Meldung mit Anleitung zum Aufzeichnen
         */
        public PlatformMissingException(String message) {
            super(message);
        }
    }

    private final Path root;
    private final Path actualRoot;
    private final boolean record;
    private final boolean required;
    private final String fingerprint;

    /**
     * Erzeugt eine Ablage mit ausdrücklichen Einstellungen, etwa für Selbsttests in einem
     * temporären Verzeichnis.
     *
     * @param root Wurzel der Sollwerte
     * @param actualRoot Verzeichnis für Ist-Dateien bei Abweichungen
     * @param record {@code true} schreibt Solldateien, statt zu vergleichen
     * @param required {@code true} macht fehlende Referenz-Sollwerte zum Fehler
     * @param fingerprint Fingerabdruck der Plattform, Name des Referenzverzeichnisses
     */
    public GoldenFile(
            Path root, Path actualRoot, boolean record, boolean required, String fingerprint) {
        this.root = root;
        this.actualRoot = actualRoot;
        this.record = record;
        this.required = required;
        this.fingerprint = fingerprint;
    }

    /**
     * @return Ablage des Projekts: Standardpfade, Betriebsart aus den Systemeigenschaften,
     *     Fingerabdruck dieser Plattform
     */
    public static GoldenFile standard() {
        return new GoldenFile(
                STANDARD_ROOT,
                STANDARD_ACTUAL,
                Boolean.getBoolean(RECORD_PROPERTY),
                Boolean.getBoolean(REQUIRED_PROPERTY),
                MathFingerprint.current());
    }

    /**
     * Vergleicht Zeilen mit der Solldatei des Projekts oder zeichnet sie auf; Kurzform für {@code
     * standard().check(…)}.
     *
     * @param tier Stufe des Sollwerts
     * @param name Dateiname der Solldatei, etwa {@code plans.txt}
     * @param lines erzeugte Zeilen ohne Zeilenumbrüche
     * @throws AssertionError bei einer Abweichung oder fehlender Solldatei
     * @throws PlatformMissingException wenn Referenz-Sollwerte für diese Plattform fehlen
     */
    public static void verify(Tier tier, String name, List<String> lines) {
        standard().check(tier, name, lines);
    }

    /**
     * @param name Dateiname eines festen Spielstands
     * @return Pfad der Datei unter {@code golden/saves} des Projekts
     */
    public static Path save(String name) {
        return STANDARD_ROOT.resolve(SAVES_DIRECTORY).resolve(name);
    }

    /**
     * Vergleicht Zeilen mit der Solldatei oder zeichnet sie auf.
     *
     * @param tier Stufe des Sollwerts
     * @param name Dateiname der Solldatei
     * @param lines erzeugte Zeilen ohne Zeilenumbrüche
     * @throws AssertionError bei einer Abweichung oder fehlender Solldatei
     * @throws PlatformMissingException wenn Referenz-Sollwerte für diese Plattform fehlen
     */
    public void check(Tier tier, String name, List<String> lines) {
        requireCanonical(name, lines);
        Path expected = directory(tier).resolve(name);
        try {
            if (record) record(tier, expected, lines);
            else compare(tier, name, expected, lines);
        } catch (IOException e) {
            throw new UncheckedIOException("Golden-Master-Datei nicht lesbar: " + expected, e);
        }
    }

    /**
     * @param tier Stufe
     * @return Verzeichnis der Sollwerte dieser Stufe
     */
    public Path directory(Tier tier) {
        return root.resolve(directoryName(tier));
    }

    /**
     * @return {@code true}, wenn diese Ablage Solldateien schreibt, statt zu vergleichen
     */
    public boolean recording() {
        return record;
    }

    private String directoryName(Tier tier) {
        return tier == Tier.PORTABLE ? PORTABLE_DIRECTORY : fingerprint;
    }

    private void record(Tier tier, Path expected, List<String> lines) throws IOException {
        String change = "neu";
        if (Files.isRegularFile(expected))
            change = firstDifference(read(expected), lines) < 0 ? "unverändert" : "geändert";
        write(expected, lines);
        if (tier == Tier.REFERENCE) write(directory(tier).resolve(PLATFORM_FILE), platformLines());
        System.out.println(
                "Golden-Master aufgezeichnet ("
                        + change
                        + "): "
                        + expected
                        + ", "
                        + lines.size()
                        + " Zeilen");
    }

    private void compare(Tier tier, String name, Path expected, List<String> lines)
            throws IOException {
        Path actual = actualRoot.resolve(directoryName(tier)).resolve(name);
        if (tier == Tier.REFERENCE) requirePlatform();
        if (!Files.isRegularFile(expected)) {
            write(actual, lines);
            throw new AssertionError(
                    "Solldatei fehlt: " + expected + ". Ist-Datei: " + actual + ". " + RECORD_HINT);
        }
        var expectedLines = read(expected);
        int difference = firstDifference(expectedLines, lines);
        if (difference < 0) {
            Files.deleteIfExists(actual);
            return;
        }
        write(actual, lines);
        throw new AssertionError(mismatch(expected, actual, expectedLines, lines, difference));
    }

    /**
     * Plattformwächter: Ohne Referenzverzeichnis für diesen Fingerabdruck wird nicht verglichen.
     */
    private void requirePlatform() {
        if (Files.isDirectory(directory(Tier.REFERENCE))) return;
        String message =
                "Für diese Plattform (Mathe-Fingerabdruck "
                        + fingerprint
                        + ") gibt es keine Referenz-Sollwerte unter "
                        + directory(Tier.REFERENCE)
                        + ". "
                        + RECORD_HINT;
        if (required)
            throw new AssertionError(message + " Verlangt durch " + REQUIRED_PROPERTY + ".");
        throw new PlatformMissingException(message + " Der Test wird übersprungen.");
    }

    private List<String> platformLines() {
        return List.of(
                "fingerabdruck=" + fingerprint,
                "betriebssystem=" + System.getProperty("os.name"),
                "architektur=" + System.getProperty("os.arch"),
                "jdk=" + System.getProperty("java.version"),
                "commit=" + System.getProperty(COMMIT_PROPERTY, UNKNOWN_COMMIT));
    }

    private static String mismatch(
            Path expected, Path actual, List<String> soll, List<String> ist, int difference) {
        return "Golden-Master weicht ab: "
                + expected
                + "\n  erste Abweichung in Zeile "
                + (difference + 1)
                + " (Soll "
                + soll.size()
                + " Zeilen, Ist "
                + ist.size()
                + " Zeilen)\n  Soll: "
                + lineOrEnd(soll, difference)
                + "\n  Ist:  "
                + lineOrEnd(ist, difference)
                + "\n  Ist-Datei: "
                + actual
                + "\n  Vergleich: diff "
                + expected
                + " "
                + actual;
    }

    private static String lineOrEnd(List<String> lines, int index) {
        return index < lines.size() ? lines.get(index) : "(Dateiende)";
    }

    /**
     * @return Index der ersten abweichenden Zeile ab 0 oder -1, wenn beide Listen gleich sind
     */
    private static int firstDifference(List<String> expected, List<String> actual) {
        int common = Math.min(expected.size(), actual.size());
        for (int index = 0; index < common; index++)
            if (!expected.get(index).equals(actual.get(index))) return index;
        return expected.size() == actual.size() ? -1 : common;
    }

    /** Liest zeilenweise; {@code LF}, {@code CRLF} und {@code CR} gelten gleichermassen. */
    private static List<String> read(Path file) throws IOException {
        return Files.readAllLines(file, StandardCharsets.UTF_8);
    }

    private static void write(Path file, List<String> lines) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.writeString(file, String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
    }

    /**
     * Weist Dateinamen ausserhalb der Ablage und Zeilen zurück, die sich nicht als Sollwert eignen:
     * Zeilenumbrüche, Paketnamen, Textformen von Records und Objektkennungen. Solche Zeilen hingen
     * an Namen aus dem Code oder wären je JVM-Start anders.
     */
    private static void requireCanonical(String name, List<String> lines) {
        if (name.isBlank() || name.startsWith("/") || name.contains(".."))
            throw new IllegalArgumentException("Ungültiger Name einer Solldatei: " + name);
        if (lines.isEmpty()) throw new IllegalArgumentException("Keine Zeilen für " + name);
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            String problem = problem(line);
            if (problem != null)
                throw new IllegalArgumentException(
                        name + ", Zeile " + (index + 1) + ": " + problem + ": " + line);
        }
    }

    private static String problem(String line) {
        if (line.indexOf('\n') >= 0 || line.indexOf('\r') >= 0) return "Zeilenumbruch in der Zeile";
        if (PACKAGE_NAME.matcher(line).find()) return "Paketname aus dem Code";
        if (RECORD_TEXT.matcher(line).find()) return "Textform eines Records";
        if (IDENTITY_TEXT.matcher(line).find()) return "Objektkennung statt Inhalt";
        return null;
    }
}
