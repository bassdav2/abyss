package ch.zhaw.abyss.infrastructure;

import ch.zhaw.abyss.application.GameRepository;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.RunCheckpoint;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Speichert Profil und Spielstand in zwei kleinen versionierten Textdateien; kein Datenbank- oder
 * Persistenzframework nötig. Liest die Formate 1 bis 3, schreibt immer Format 3 und merkt unlesbare
 * oder übertragene Originale vor, damit sie vor dem ersten Überschreiben als {@code
 * <Datei>.recovered-<Zufallsteil>.bak} gesichert werden.
 *
 * <p>Nicht zuständig für Dateizugriff ({@link SaveFiles}), Schlüssel und Lesearten ({@link
 * ProfileCodec}, {@link CheckpointCodec}) und die alten Formate ({@link LegacyProfile}, {@link
 * LegacyCheckpoint}); der Adapter legt nur die Reihenfolge fest.
 *
 * <p>Muster: Adapter (auf zwei Properties-Dateien), Mitspieler {@link GameRepository}, {@link
 * SaveFiles}, {@link ProfileCodec}, {@link CheckpointCodec}.
 */
public final class FileGameRepository implements GameRepository {
    /**
     * Aktuelle Formatversion ({@value}). Ohne Aufrufer ausserhalb der Klasse; bleibt als
     * öffentlicher Vertrag.
     */
    public static final String VERSION = SaveFiles.CURRENT_FORMAT;

    /** Dateiname des Profils im Speicherverzeichnis. */
    private static final String PROFILE_FILE = "profile.properties";

    /** Dateiname des Spielstands im Speicherverzeichnis. */
    private static final String CHECKPOINT_FILE = "checkpoint.properties";

    /** Einzige Dateiablage dieses Repositorys; sie hält die Vormerkungen der Originale. */
    private final SaveFiles files;

    /**
     * Legt ein Repository für ein Speicherverzeichnis an; das Verzeichnis entsteht erst beim
     * Schreiben.
     *
     * @param directory Verzeichnis für Profil und Spielstand
     */
    public FileGameRepository(Path directory) {
        this.files = new SaveFiles(directory);
    }

    /**
     * Liefert das Speicherverzeichnis. Ohne Aufrufer ausserhalb der Klasse; bleibt als öffentlicher
     * Vertrag.
     *
     * @return Speicherverzeichnis
     */
    public Path directory() {
        return files.directory();
    }

    /**
     * Wählt das Speicherverzeichnis nach Systemeigenschaft und Betriebssystem.
     *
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

    /**
     * {@inheritDoc}
     *
     * <p>Ein Profil der Formate 1 und 2 wird vorgemerkt, bevor es übertragen wird; ein unlesbares
     * Profil, sobald der Fehler feststeht.
     */
    @Override
    public Profile loadProfile() throws IOException {
        var path = files.path(PROFILE_FILE);
        if (!files.exists(path)) return Profile.fresh();
        try {
            var properties = files.read(path);
            String version = properties.getProperty(SaveFiles.KEY_VERSION);
            if (!VERSION.equals(version)) {
                files.preserveOriginal(path);
                return LegacyProfile.read(properties, version);
            }
            return ProfileCodec.read(properties);
        } catch (IllegalArgumentException | IOException e) {
            files.preserveOriginal(path);
            throw new IOException(
                    "Profil nicht lesbar. Das Original wird vor dem nächsten Speichern gesichert.",
                    e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Ein Spielstand der Formate 1 und 2 wird erst übertragen und danach vorgemerkt; ein
     * unlesbarer Spielstand, sobald der Fehler feststeht.
     */
    @Override
    public Optional<RunCheckpoint> loadCheckpoint() throws IOException {
        var path = files.path(CHECKPOINT_FILE);
        if (!files.exists(path)) return Optional.empty();
        try {
            var properties = files.read(path);
            if (!VERSION.equals(properties.getProperty(SaveFiles.KEY_VERSION))) {
                LegacyCheckpoint.migrate(properties);
                files.preserveOriginal(path);
            }
            return Optional.of(CheckpointCodec.read(properties));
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
        var properties = ProfileCodec.write(profile);
        files.write(files.path(PROFILE_FILE), properties);
    }

    @Override
    public void saveCheckpoint(RunCheckpoint checkpoint) throws IOException {
        var properties = CheckpointCodec.write(checkpoint);
        files.write(files.path(CHECKPOINT_FILE), properties);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Eine Vormerkung des Originals bleibt bestehen.
     */
    @Override
    public void clearCheckpoint() throws IOException {
        files.delete(files.path(CHECKPOINT_FILE));
    }
}
