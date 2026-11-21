package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.integer;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.RoomGenerator;

import java.util.HashSet;
import java.util.Properties;

/** Überträgt ein Profil der Formate 1 und 2 direkt ins heutige Profil. */
final class LegacyProfile {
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
}
