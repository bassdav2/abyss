package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.LIST_SEPARATOR;
import static ch.zhaw.abyss.infrastructure.PropertyReader.integer;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.RoomGenerator;

import java.util.HashSet;
import java.util.Properties;

/** Überträgt ein Profil der Formate 1 und 2 direkt ins heutige Profil. */
final class LegacyProfile {
    /** Räume je Durchlauf im Format 1. */
    private static final int FORMAT_1_ROOM_COUNT = 12;

    /** Räume je Durchlauf im Format 2. */
    private static final int FORMAT_2_ROOM_COUNT = 18;

    /** Höchstzahl der Kerne als Dank für alten Fortschritt. */
    private static final int MAX_THANKS_CORES = 20;

    /** Begonnene Tauchgänge je Kern des Danks. */
    private static final int RUNS_PER_THANKS_CORE = 2;

    /** Dateischlüssel der Formate 1 und 2: freigeschaltete Fähigkeiten, kommagetrennt. */
    private static final String KEY_UNLOCKED = "unlocked";

    /** Rückfallwert der freigeschalteten Fähigkeiten, heute gleich {@code ActiveModule.PULSE}. */
    private static final String DEFAULT_UNLOCKED = "PULSE";

    private LegacyProfile() {}

    /**
     * Überträgt ein Profil der Formate 1 und 2 direkt ins heutige Profil.
     *
     * @param p Einträge im Format 1 oder 2
     * @param version gelesener Formatstempel
     * @return übertragenes Profil
     */
    static Profile read(Properties p, String version) {
        var unlocks = new HashSet<String>();
        int bestRoom = integer(p, ProfileCodec.KEY_BEST_ROOM, 0);
        int cores = integer(p, ProfileCodec.KEY_CORES, 0);
        int oldRooms =
                SaveFiles.FORMAT_1.equals(version) ? FORMAT_1_ROOM_COUNT : FORMAT_2_ROOM_COUNT;
        if (bestRoom < 0 || bestRoom > oldRooms)
            throw new IllegalArgumentException("Ungültiger alter Fortschritt");
        bestRoom = (int) Math.round(bestRoom * (double) RoomGenerator.ROOM_COUNT / oldRooms);
        for (String key : p.getProperty(KEY_UNLOCKED, DEFAULT_UNLOCKED).split(LIST_SEPARATOR)) {
            var module = ActiveModule.valueOf(key.trim());
            if (!module.startsUnlocked()) unlocks.add(Unlock.of(module));
        }
        // Dankeschön für bisherigen Fortschritt: ein Kern pro zwei Tauchgänge, höchstens
        // 20.
        cores =
                Math.min(
                        MAX_THANKS_CORES,
                        integer(p, ProfileCodec.KEY_RUNS, 0) / RUNS_PER_THANKS_CORE);
        return ProfileCodec.read(p, bestRoom, cores, unlocks);
    }
}
