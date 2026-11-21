package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.integer;
import static ch.zhaw.abyss.infrastructure.PropertyReader.number;

import ch.zhaw.abyss.application.GameRepository;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Weapon;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Kleine versionierte Textdateien; kein Datenbank- oder Persistenzframework nötig. Liest die
 * Formate 1 bis 3, schreibt immer Format 3 und sichert unlesbare oder migrierte Originale vor dem
 * ersten Überschreiben als {@code .bak}.
 */
public final class FileGameRepository implements GameRepository {
    /** Aktuelle Formatversion. */
    public static final String VERSION = "3";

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
        var path = files.path("profile.properties");
        if (!files.exists(path)) return Profile.fresh();
        try {
            var p = files.read(path);
            String version = p.getProperty("version");
            if (!VERSION.equals(version)) {
                files.preserveOriginal(path);
                return readLegacyProfile(p, version);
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
        var path = files.path("checkpoint.properties");
        if (!files.exists(path)) return Optional.empty();
        try {
            var p = files.read(path);
            if (!VERSION.equals(p.getProperty("version"))) {
                migrateCheckpoint(p);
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
        files.write(files.path("profile.properties"), p);
    }

    @Override
    public void saveCheckpoint(RunCheckpoint c) throws IOException {
        var p = CheckpointCodec.write(c);
        files.write(files.path("checkpoint.properties"), p);
    }

    @Override
    public void clearCheckpoint() throws IOException {
        files.delete(files.path("checkpoint.properties"));
    }

    /** Überträgt ein Profil der Formate 1 und 2 direkt ins heutige Profil. */
    private static Profile readLegacyProfile(Properties p, String version) {
        var unlocks = new HashSet<String>();
        int bestRoom = integer(p, "bestRoom", 0);
        int cores = integer(p, "cores", 0);
        int oldRooms = "1".equals(version) ? 12 : 18;
        if (bestRoom < 0 || bestRoom > oldRooms)
            throw new IllegalArgumentException("Ungültiger alter Fortschritt");
        bestRoom = (int) Math.round(bestRoom * (double) RoomGenerator.ROOM_COUNT / oldRooms);
        for (String key : p.getProperty("unlocked", "PULSE").split(",")) {
            var module = ActiveModule.valueOf(key.trim());
            if (!module.startsUnlocked()) unlocks.add(Unlock.of(module));
        }
        // Dankeschön für bisherigen Fortschritt: ein Kern pro zwei Tauchgänge, höchstens
        // 20.
        cores = Math.min(20, integer(p, "runs", 0) / 2);
        return ProfileCodec.read(p, bestRoom, cores, unlocks);
    }

    /**
     * Überträgt eine Raum-Sicherung der Formate 1 und 2 bestmöglich: gleiche Sektion, gültige
     * Abzweige, bekannte Module. Die Mechanikerin mit Rohrzange übernimmt den alten Build.
     */
    private static void migrateCheckpoint(Properties p) {
        boolean first = "1".equals(p.getProperty("version"));
        int[] legacy = {0, 1, 2, 5, 6, 7, 8, 11, 12, 13, 16, 17};
        int oldDepth = integer(p, "depth", 0);
        var oldRoute =
                Arrays.stream(p.getProperty("route", "0").split(","))
                        .map(String::trim)
                        .map(Integer::parseInt)
                        .toList();
        if (oldRoute.size() != oldDepth + 1)
            throw new IllegalArgumentException("Ungültige alte Route");
        int depth = first ? legacy[oldDepth] : oldDepth;
        depth = Math.min(depth, 15);
        var route = new ArrayList<Integer>();
        for (int i = 0; i <= depth; i++) {
            int value = i < oldRoute.size() && !first ? oldRoute.get(i) : 0;
            route.add(RoomGenerator.fixed(i) ? 0 : Math.max(0, Math.min(1, value)));
        }
        p.setProperty("depth", "" + depth);
        p.setProperty("branch", "" + route.getLast());
        p.setProperty(
                "route", route.stream().map(String::valueOf).collect(Collectors.joining(",")));
        p.setProperty("diver", DiverClass.MECHANIC.name());
        p.setProperty("weapon", Weapon.WRENCH.name());
        for (String key : List.copyOf(p.stringPropertyNames())) {
            if (!key.startsWith("upgrade.")) continue;
            var item = Item.parse(key.substring("upgrade.".length()));
            if (item != null)
                p.setProperty(
                        "item." + item.name(), "" + Math.min(item.maxStacks(), integer(p, key, 0)));
            p.remove(key);
        }
        double health = number(p, "health", 100);
        p.setProperty("health", "" + Math.max(1, Math.min(health, 100)));
        p.setProperty("energy", "" + Math.min(number(p, "energy", 100), 100));
        p.setProperty("repairKits", "" + Math.min(3, integer(p, "repairKits", 1)));
    }
}
