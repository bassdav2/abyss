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

/** Liest und schreibt die Dateien eines Speicherverzeichnisses sicher. */
final class SaveFiles {
    private static final long MAX_FILE_BYTES = 64 * 1024;
    private final Path directory;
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
     * Löscht eine Datei, falls vorhanden.
     *
     * @param path Pfad aus {@link #path(String)}
     * @throws IOException wenn das Löschen scheitert
     */
    void delete(Path path) throws IOException {
        Files.deleteIfExists(path);
    }

    /**
     * Merkt das Original einer Datei vor, damit vor dem nächsten Überschreiben eine Kopie entsteht.
     *
     * @param path Pfad aus {@link #path(String)}
     */
    void preserveOriginal(Path path) {
        preserveBeforeReplace.add(path);
    }

    /**
     * Liest eine Datei der Formate 1 bis 3.
     *
     * @param path Pfad aus {@link #path(String)}
     * @return gelesene Einträge
     * @throws IOException wenn die Datei zu gross, unlesbar oder in unbekanntem Format ist
     */
    Properties read(Path path) throws IOException {
        if (Files.size(path) > MAX_FILE_BYTES)
            throw new IOException("Spielstand ist unerwartet gross.");
        var p = new Properties();
        p.load(new StringReader(Files.readString(path, StandardCharsets.UTF_8)));
        String version = p.getProperty("version");
        if (!"1".equals(version)
                && !"2".equals(version)
                && !FileGameRepository.VERSION.equals(version))
            throw new IOException("Unbekannte Spielstand-Version.");
        return p;
    }

    /**
     * Schreibt Einträge im aktuellen Format über eine Zwischendatei; ein vorgemerktes Original wird
     * vorher kopiert.
     *
     * @param target Pfad aus {@link #path(String)}
     * @param p Einträge ohne Formatstempel
     * @throws IOException wenn Kopie oder Schreiben scheitert
     */
    void write(Path target, Properties p) throws IOException {
        Files.createDirectories(directory);
        if (preserveBeforeReplace.contains(target) && Files.exists(target)) {
            Path backup =
                    Files.createTempFile(directory, target.getFileName() + ".recovered-", ".bak");
            try {
                Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException error) {
                Files.deleteIfExists(backup);
                throw error;
            }
            preserveBeforeReplace.remove(target);
        }
        p.setProperty("version", FileGameRepository.VERSION);
        var text = new StringWriter();
        p.store(text, "ABYSS local save");
        Path temporary = Files.createTempFile(directory, ".abyss-", ".tmp");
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
