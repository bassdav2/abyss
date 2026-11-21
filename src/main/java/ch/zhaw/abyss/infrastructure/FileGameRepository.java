package ch.zhaw.abyss.infrastructure;

import ch.zhaw.abyss.application.GameRepository;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.RunCheckpoint;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Kleine versionierte Textdateien; kein Datenbank- oder Persistenzframework nötig. Liest die
 * Formate 1 bis 3, schreibt immer Format 3 und sichert unlesbare oder migrierte Originale vor dem
 * ersten Überschreiben als {@code .bak}.
 */
public final class FileGameRepository implements GameRepository {
    /** Aktuelle Formatversion. */
    public static final String VERSION = SaveFiles.CURRENT_FORMAT;

    /** Dateiname des Profils im Speicherverzeichnis. */
    private static final String PROFILE_FILE = "profile.properties";

    /** Dateiname des Spielstands im Speicherverzeichnis. */
    private static final String CHECKPOINT_FILE = "checkpoint.properties";

    private final SaveFiles files;

    /**
     * @param directory Verzeichnis für Profil und Raum-Sicherung
     */
    public FileGameRepository(Path directory) {
        this.files = new SaveFiles(directory);
    }

    /**
     * @return Speicherverzeichnis
     */
    public Path directory() {
        return files.directory();
    }

    /**
     * @return plattformübliches Verzeichnis oder die Systemeigenschaft {@code abyss.saveDir}
     */
    public static Path defaultDirectory() {
        String override = System.getProperty("abyss.saveDir");
        if (override != null && !override.isBlank()) return Path.of(override);
        var home = Path.of(System.getProperty("user.home"));
        if (System.getProperty("os.name").toLowerCase().contains("mac"))
            return home.resolve("Library/Application Support/Abyss");
        return home.resolve(".abyss");
    }

    @Override
    public Profile loadProfile() throws IOException {
        var path = files.path(PROFILE_FILE);
        if (!files.exists(path)) return Profile.fresh();
        try {
            var p = files.read(path);
            String version = p.getProperty(SaveFiles.KEY_VERSION);
            if (!VERSION.equals(version)) {
                files.preserveOriginal(path);
                return LegacyProfile.read(p, version);
            }
            return ProfileCodec.read(p);
        } catch (IllegalArgumentException | IOException e) {
            files.preserveOriginal(path);
            throw new IOException(
                    "Profil nicht lesbar. Das Original wird vor dem nächsten Speichern gesichert.",
                    e);
        }
    }

    @Override
    public Optional<RunCheckpoint> loadCheckpoint() throws IOException {
        var path = files.path(CHECKPOINT_FILE);
        if (!files.exists(path)) return Optional.empty();
        try {
            var p = files.read(path);
            if (!VERSION.equals(p.getProperty(SaveFiles.KEY_VERSION))) {
                LegacyCheckpoint.migrate(p);
                files.preserveOriginal(path);
            }
            return Optional.of(CheckpointCodec.read(p));
        } catch (IllegalArgumentException | NullPointerException | IOException e) {
            files.preserveOriginal(path);
            throw new IOException(
                    "Spielstand nicht lesbar. Das Original wird vor einem neuen Spielstand"
                            + " gesichert.",
                    e);
        }
    }

    @Override
    public void saveProfile(Profile profile) throws IOException {
        var p = ProfileCodec.write(profile);
        files.write(files.path(PROFILE_FILE), p);
    }

    @Override
    public void saveCheckpoint(RunCheckpoint c) throws IOException {
        var p = CheckpointCodec.write(c);
        files.write(files.path(CHECKPOINT_FILE), p);
    }

    @Override
    public void clearCheckpoint() throws IOException {
        files.delete(files.path(CHECKPOINT_FILE));
    }
}
