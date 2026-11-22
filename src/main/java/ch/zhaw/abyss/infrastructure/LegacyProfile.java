package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.LIST_SEPARATOR;
import static ch.zhaw.abyss.infrastructure.PropertyReader.integer;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.RoomGenerator;

import java.util.HashSet;
import java.util.Properties;

/**
 * Überträgt ein Profil der Formate 1 und 2 direkt ins heutige Profil, ohne Zwischenschritt über das
 * Format 2.
 *
 * <p>Nicht zuständig für die Werte, die alle Formate gleich schreiben ({@link ProfileCodec}), und
 * für das Vormerken des alten Profils ({@link FileGameRepository}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Data Mapper (Abbildung der Formate 1 und 2 auf das Profil), Mitspieler {@link
 * ProfileCodec}.
 */
final class LegacyProfile {
    /** Räume je Durchlauf im Format 1. */
    private static final int FORMAT_1_ROOM_COUNT = 12;

    /** Räume je Durchlauf im Format 2. */
    private static final int FORMAT_2_ROOM_COUNT = 18;

    /** Höchstzahl der Kerne als Dank für alten Fortschritt; alte Kerne verfallen. */
    private static final int MAX_THANKS_CORES = 20;

    /** Begonnene Tauchgänge je Kern des Danks. */
    private static final int RUNS_PER_THANKS_CORE = 2;

    /** Dateischlüssel der Formate 1 und 2: freigeschaltete Fähigkeiten, kommagetrennt. */
    private static final String KEY_UNLOCKED = "unlocked";

    /** Rückfallwert der freigeschalteten Fähigkeiten, heute gleich {@code ActiveModule.PULSE}. */
    private static final String DEFAULT_UNLOCKED = "PULSE";

    private LegacyProfile() {}

    /**
     * Überträgt ein Profil der Formate 1 und 2 direkt ins heutige Profil. Die weiteste Raumnummer
     * wird auf die heutige Raumzahl umgerechnet, freigeschaltete Fähigkeiten werden zu
     * Freischaltungen, und die Kerne sind ein Dank für die begonnenen Tauchgänge.
     *
     * @param properties Einträge im Format 1 oder 2
     * @param version gelesener Formatstempel, {@code "1"} oder {@code "2"}
     * @return übertragenes Profil
     * @throws NumberFormatException wenn eine Zahl unlesbar ist, auch der danach verworfene Wert
     *     der alten Kerne
     * @throws IllegalArgumentException wenn die alte Raumnummer ausserhalb des alten Formats liegt
     *     oder eine Fähigkeit unbekannt ist
     * @throws NullPointerException wie {@link ProfileCodec#read(Properties, int, int,
     *     java.util.Set)}
     */
    static Profile read(Properties properties, String version) {
        var unlocks = new HashSet<String>();
        int bestRoom = integer(properties, ProfileCodec.KEY_BEST_ROOM, 0);
        int cores = integer(properties, ProfileCodec.KEY_CORES, 0);
        int oldRooms =
                SaveFiles.FORMAT_1.equals(version) ? FORMAT_1_ROOM_COUNT : FORMAT_2_ROOM_COUNT;
        if (bestRoom < 0 || bestRoom > oldRooms)
            throw new IllegalArgumentException("Ungültiger alter Fortschritt");
        bestRoom = (int) Math.round(bestRoom * (double) RoomGenerator.ROOM_COUNT / oldRooms);
        for (String key :
                properties.getProperty(KEY_UNLOCKED, DEFAULT_UNLOCKED).split(LIST_SEPARATOR)) {
            var module = ActiveModule.valueOf(key.trim());
            if (!module.startsUnlocked()) unlocks.add(Unlock.of(module));
        }
        // Dank für bisherigen Fortschritt: ein Kern je RUNS_PER_THANKS_CORE begonnene Tauchgänge,
        // höchstens MAX_THANKS_CORES.
        cores =
                Math.min(
                        MAX_THANKS_CORES,
                        integer(properties, ProfileCodec.KEY_RUNS, 0) / RUNS_PER_THANKS_CORE);
        return ProfileCodec.read(properties, bestRoom, cores, unlocks);
    }
}
