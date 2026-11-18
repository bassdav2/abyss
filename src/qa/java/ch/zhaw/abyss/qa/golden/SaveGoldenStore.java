package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.infrastructure.FileGameRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Arbeitsverzeichnisse und Ladeversuche der Spielstand-Sollwerte. Jeder Fall bekommt ein eigenes,
 * leeres Verzeichnis unter einer Wurzel, die der Aufrufer stellt und wieder entfernt. Die Klasse
 * legt Eingaben unter den Dateinamen ab, die das Spiel erwartet, lädt sie mit einem frischen
 * Speicherzugriff und liest geschriebene Dateien so, wie sie in die Sollwerte eingehen: ohne
 * Kommentarzeilen, weil die zweite Kommentarzeile das Datum des Speicherns trägt.
 */
final class SaveGoldenStore {
    /** Klartext für einen Ladeversuch ohne Datei. */
    static final String NOTHING_STORED = "nichts gespeichert";

    /** Beginn einer Kommentarzeile in den Spielstand-Dateien. */
    private static final String COMMENT = "#";

    /** Ersatz für die zufällige Ziffernfolge im Namen einer Sicherungskopie oder Zwischendatei. */
    private static final String RANDOM_MARK = "#";

    /**
     * Zufällige Ziffernfolge, die das Betriebssystem in den Namen einer Sicherungskopie ({@code
     * ….recovered-<Ziffern>.bak}) oder einer Zwischendatei ({@code .abyss-<Ziffern>.tmp}) setzt.
     */
    private static final Pattern RANDOM_PART = Pattern.compile("(?<=\\.recovered-|^\\.abyss-)\\d+");

    /** Stellen der laufenden Nummer im Namen eines Arbeitsverzeichnisses. */
    private static final String NUMBER_FORMAT = "%03d-%s";

    /**
     * Ergebnis eines Ladeversuchs.
     *
     * @param value geladener Wert; {@code null} nach einem Fehler oder wenn es die Datei nicht gibt
     * @param failure Beschreibung des Fehlers oder {@code null}
     * @param <T> Art des geladenen Werts
     */
    record Loaded<T>(T value, String failure) {
        /**
         * @return {@code true}, wenn das Laden fehlschlug
         */
        boolean failed() {
            return failure != null;
        }

        /**
         * @return {@code true}, wenn das Laden gelang, es aber nichts zu laden gab
         */
        boolean absent() {
            return failure == null && value == null;
        }
    }

    private final Path root;
    private int count;

    /**
     * @param root leeres Verzeichnis, unter dem die Arbeitsverzeichnisse entstehen
     */
    SaveGoldenStore(Path root) {
        this.root = root;
    }

    /**
     * Legt ein neues, leeres Speicherverzeichnis an.
     *
     * @param name sprechender Namensteil für die Fehlersuche
     * @return angelegtes Verzeichnis
     * @throws IOException wenn das Verzeichnis nicht angelegt werden kann
     */
    Path directory(String name) throws IOException {
        count++;
        return Files.createDirectories(
                root.resolve(String.format(Locale.ROOT, NUMBER_FORMAT, count, name)));
    }

    /**
     * Legt ein neues Speicherverzeichnis mit einer Eingabedatei an.
     *
     * @param name sprechender Namensteil für die Fehlersuche
     * @param file Dateiname im Speicherverzeichnis
     * @param content Inhalt der Datei oder {@code null}, wenn die Datei fehlen soll
     * @return angelegtes Verzeichnis
     * @throws IOException wenn Verzeichnis oder Datei nicht geschrieben werden können
     */
    Path directory(String name, String file, byte[] content) throws IOException {
        Path directory = directory(name);
        if (content != null) Files.write(directory.resolve(file), content);
        return directory;
    }

    /**
     * Lädt eine Spielstand-Datei aus einem neuen Speicherverzeichnis mit einem frischen
     * Speicherzugriff.
     *
     * @param kind Art der Datei
     * @param content Inhalt der Datei oder {@code null}, wenn die Datei fehlen soll
     * @param <T> Art des geladenen Werts
     * @return Ergebnis des Ladeversuchs
     * @throws IOException wenn die Eingabe nicht abgelegt werden kann
     */
    <T> Loaded<T> load(SaveGoldenKind<T> kind, byte[] content) throws IOException {
        return load(kind, new FileGameRepository(directory(kind.label(), kind.file(), content)));
    }

    /**
     * Lädt eine Spielstand-Datei und beschreibt jeden Fehler, auch einen, den der Ladevorgang nicht
     * abfängt.
     *
     * @param kind Art der Datei
     * @param repository Speicherzugriff
     * @param <T> Art des geladenen Werts
     * @return Ergebnis des Ladeversuchs
     */
    static <T> Loaded<T> load(SaveGoldenKind<T> kind, FileGameRepository repository) {
        try {
            return new Loaded<>(kind.read(repository), null);
        } catch (IOException | RuntimeException error) {
            return new Loaded<>(null, SaveGoldenText.failure(error));
        }
    }

    /**
     * Lädt einen festen Spielstand, den ein Ablauf als Wert zum Speichern braucht. Ist er nicht
     * lesbar, kann der Ablauf nicht stattfinden; was am Lesen abweicht, zeigt die Solldatei der
     * gelesenen Spielstände.
     *
     * @param kind Art der Datei
     * @param name Dateiname unter {@code golden/saves}
     * @param <T> Art des geladenen Werts
     * @return geladener Wert
     * @throws IOException wenn die Eingabe fehlt oder nicht abgelegt werden kann
     * @throws IllegalStateException wenn die Datei nicht lesbar ist
     */
    <T> T require(SaveGoldenKind<T> kind, String name) throws IOException {
        var loaded = load(kind, bytes(fixture(name)));
        if (loaded.failed() || loaded.absent())
            throw new IllegalStateException(
                    "Fester Spielstand " + name + " ist nicht lesbar: " + describe(kind, loaded));
        return loaded.value();
    }

    /**
     * @param kind Art der Datei
     * @param loaded Ergebnis eines Ladeversuchs
     * @param <T> Art des geladenen Werts
     * @return Fehler, Hinweis auf die fehlende Datei oder der kanonische Klartext des Werts
     */
    static <T> String describe(SaveGoldenKind<T> kind, Loaded<T> loaded) {
        if (loaded.failed()) return loaded.failure();
        if (loaded.absent()) return NOTHING_STORED;
        return kind.line(loaded.value());
    }

    /**
     * @return Pfad unter der Wurzel, an dem noch kein Verzeichnis besteht
     */
    Path absent() {
        count++;
        return root.resolve(String.format(Locale.ROOT, NUMBER_FORMAT, count, "fehlt"))
                .resolve("tiefer");
    }

    /**
     * @param name Dateiname eines festen Spielstands unter {@code golden/saves}
     * @return Inhalt der Datei
     * @throws IOException wenn die Datei fehlt oder nicht lesbar ist
     */
    static String fixture(String name) throws IOException {
        return Files.readString(GoldenFile.save(name), StandardCharsets.UTF_8);
    }

    /**
     * @param text Inhalt einer Spielstand-Datei
     * @return Inhalt in der Kodierung der Spielstand-Dateien
     */
    static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Liest die Einträge einer Spielstand-Datei in der Reihenfolge der Datei.
     *
     * @param file Datei
     * @return alle Zeilen ausser den Kommentarzeilen
     * @throws IOException wenn die Datei fehlt oder nicht lesbar ist
     */
    static List<String> entries(Path file) throws IOException {
        var entries = new ArrayList<String>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8))
            if (!line.startsWith(COMMENT)) entries.add(line);
        return entries;
    }

    /**
     * @param text Inhalt einer Spielstand-Datei
     * @return alle Zeilen ausser den Kommentarzeilen
     */
    static List<String> entries(String text) {
        return text.lines().filter(line -> !line.startsWith(COMMENT)).toList();
    }

    /**
     * @param file Datei
     * @return Kommentarzeilen der Datei in der Reihenfolge der Datei
     * @throws IOException wenn die Datei fehlt oder nicht lesbar ist
     */
    static List<String> comments(Path file) throws IOException {
        var comments = new ArrayList<String>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8))
            if (line.startsWith(COMMENT)) comments.add(line);
        return comments;
    }

    /**
     * Listet ein Speicherverzeichnis. Zufällige Ziffern in den Namen von Sicherungskopien und
     * Zwischendateien sind durch ein festes Zeichen ersetzt, damit die Namen vergleichbar sind.
     *
     * @param directory Speicherverzeichnis
     * @return sortierte Dateinamen nach Muster; leer, wenn das Verzeichnis fehlt
     * @throws IOException wenn das Verzeichnis nicht gelesen werden kann
     */
    static List<String> listing(Path directory) throws IOException {
        var names = new ArrayList<String>();
        for (Path file : files(directory))
            names.add(RANDOM_PART.matcher(file.getFileName().toString()).replaceAll(RANDOM_MARK));
        names.sort(null);
        return names;
    }

    /**
     * @param directory Speicherverzeichnis
     * @param suffix Endung der gesuchten Dateien
     * @return Dateien mit dieser Endung, nach Namen sortiert
     * @throws IOException wenn das Verzeichnis nicht gelesen werden kann
     */
    static List<Path> files(Path directory, String suffix) throws IOException {
        var matching = new ArrayList<Path>();
        for (Path file : files(directory))
            if (file.getFileName().toString().endsWith(suffix)) matching.add(file);
        return matching;
    }

    /**
     * @param first Datei
     * @param content erwarteter Inhalt
     * @return {@code true}, wenn die Datei Byte für Byte diesen Inhalt hat
     * @throws IOException wenn die Datei nicht lesbar ist
     */
    static boolean holds(Path first, byte[] content) throws IOException {
        return Arrays.equals(Files.readAllBytes(first), content);
    }

    private static List<Path> files(Path directory) throws IOException {
        if (!Files.isDirectory(directory)) return List.of();
        try (var stream = Files.list(directory)) {
            return stream.sorted().toList();
        }
    }
}
