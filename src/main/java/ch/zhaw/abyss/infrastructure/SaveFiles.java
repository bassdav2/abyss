package ch.zhaw.abyss.infrastructure;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * Liest und schreibt die Dateien eines Speicherverzeichnisses sicher: Grössengrenze, Prüfung des
 * Formatstempels, Schreiben über eine Zwischendatei und Sicherungskopie vorgemerkter Originale.
 *
 * <p>Nicht zuständig für den Inhalt der Einträge (Codecs) und dafür, wann ein Original vorgemerkt
 * wird ({@link FileGameRepository}). Je Repository gibt es genau ein Exemplar; die Vormerkungen
 * gelten nur für dieses Exemplar.
 *
 * <p>Muster: Pure Fabrication (trennt die sichere Datei-E/A von der Abbildung der Einträge),
 * Mitspieler {@link FileGameRepository}.
 */
final class SaveFiles {
    /** Dateischlüssel des Formatstempels. */
    static final String KEY_VERSION = "version";

    /** Formatstempel des Formats 1. */
    static final String FORMAT_1 = "1";

    /** Formatstempel des Formats 2. */
    private static final String FORMAT_2 = "2";

    /** Formatstempel des aktuellen Formats; geschrieben wird immer dieses. */
    static final String CURRENT_FORMAT = "3";

    /** Kopfzeile jeder geschriebenen Datei. */
    private static final String FILE_COMMENT = "ABYSS local save";

    /** Teil des Namens einer Sicherungskopie zwischen Dateiname und Zufallsteil. */
    private static final String BACKUP_INFIX = ".recovered-";

    /** Endung einer Sicherungskopie. */
    private static final String BACKUP_SUFFIX = ".bak";

    /** Anfang des Namens einer Zwischendatei. */
    private static final String TEMPORARY_PREFIX = ".abyss-";

    /** Endung einer Zwischendatei. */
    private static final String TEMPORARY_SUFFIX = ".tmp";

    /** Grösste lesbare Datei in Bytes (64 KiB); grössere werden abgelehnt. */
    private static final long MAX_FILE_BYTES = 64 * 1024;

    /** Speicherverzeichnis für Profil und Spielstand. */
    private final Path directory;

    /**
     * Pfade, deren Original vor dem nächsten Überschreiben kopiert wird; ein Eintrag fällt erst
     * nach dieser Kopie weg.
     */
    private final Set<Path> preserveBeforeReplace = new HashSet<>();

    /**
     * Legt die Dateiablage für ein Verzeichnis an.
     *
     * @param directory Verzeichnis für Profil und Spielstand
     */
    SaveFiles(Path directory) {
        this.directory = directory;
    }

    /**
     * Liefert das Speicherverzeichnis.
     *
     * @return Speicherverzeichnis
     */
    Path directory() {
        return directory;
    }

    /**
     * Bildet den Pfad einer Datei im Speicherverzeichnis.
     *
     * @param fileName Dateiname
     * @return Pfad für Lesen, Vormerken und Schreiben
     */
    Path path(String fileName) {
        return directory.resolve(fileName);
    }

    /**
     * Prüft, ob eine Datei vorhanden ist.
     *
     * @param path Pfad aus {@link #path(String)}
     * @return {@code true}, wenn die Datei besteht
     */
    boolean exists(Path path) {
        return Files.exists(path);
    }

    /**
     * Löscht eine Datei, falls vorhanden. Eine Vormerkung des Pfads bleibt bestehen.
     *
     * @param path Pfad aus {@link #path(String)}
     * @throws IOException wenn das Löschen scheitert
     */
    void delete(Path path) throws IOException {
        Files.deleteIfExists(path);
    }

    /**
     * Merkt das Original einer Datei vor, damit vor dem nächsten Überschreiben eine Kopie entsteht.
     * Die Vormerkung gilt nur für dieses Exemplar.
     *
     * @param path Pfad aus {@link #path(String)}
     */
    void preserveOriginal(Path path) {
        preserveBeforeReplace.add(path);
    }

    /**
     * Liest eine Datei der Formate 1 bis 3. Die Meldungen sprechen auch beim Profil vom Spielstand.
     *
     * @param path Pfad aus {@link #path(String)}
     * @return gelesene Einträge samt Formatstempel
     * @throws IOException wenn die Datei fehlt, grösser als {@value #MAX_FILE_BYTES} Bytes,
     *     unlesbar oder in unbekanntem Format ist
     */
    Properties read(Path path) throws IOException {
        if (Files.size(path) > MAX_FILE_BYTES)
            throw new IOException("Spielstand ist unerwartet gross.");
        var properties = new Properties();
        properties.load(new StringReader(Files.readString(path, StandardCharsets.UTF_8)));
        String version = properties.getProperty(KEY_VERSION);
        if (!FORMAT_1.equals(version)
                && !FORMAT_2.equals(version)
                && !CURRENT_FORMAT.equals(version))
            throw new IOException("Unbekannte Spielstand-Version.");
        return properties;
    }

    /**
     * Schreibt Einträge im aktuellen Format über eine Zwischendatei; ein vorgemerktes Original wird
     * vorher in eine Sicherungskopie kopiert. Verschoben wird atomar, wo das Dateisystem es kann.
     *
     * @param target Pfad aus {@link #path(String)}
     * @param properties Einträge ohne Formatstempel; der Stempel {@value #CURRENT_FORMAT} wird
     *     hineingesetzt
     * @throws IOException wenn Kopie oder Schreiben scheitert
     */
    void write(Path target, Properties properties) throws IOException {
        Files.createDirectories(directory);
        if (preserveBeforeReplace.contains(target) && Files.exists(target)) {
            Path backup =
                    Files.createTempFile(
                            directory, target.getFileName() + BACKUP_INFIX, BACKUP_SUFFIX);
            try {
                Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException error) {
                Files.deleteIfExists(backup);
                throw error;
            }
            preserveBeforeReplace.remove(target);
        }
        properties.setProperty(KEY_VERSION, CURRENT_FORMAT);
        var text = new StringWriter();
        properties.store(text, FILE_COMMENT);
        Path temporary = Files.createTempFile(directory, TEMPORARY_PREFIX, TEMPORARY_SUFFIX);
        try {
            Files.writeString(temporary, text.toString(), StandardCharsets.UTF_8);
            try {
                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
