package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.LIST_SEPARATOR;
import static ch.zhaw.abyss.infrastructure.PropertyReader.flag;
import static ch.zhaw.abyss.infrastructure.PropertyReader.integer;
import static ch.zhaw.abyss.infrastructure.PropertyReader.list;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Bildet ein Profil auf die Einträge der Datei im Format 3 ab und zurück; die Schlüssel von
 * Statistik, Sammlungen, Aussehen und Vorbereitung stehen hier.
 *
 * <p>Nicht zuständig für Einstellungen ({@link SettingsCodec}), Talente ({@link CareerCodec}), die
 * Formate 1 und 2 ({@link LegacyProfile}) und Datei-E/A ({@link SaveFiles}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Data Mapper (Abbildung Profil zu Datei), Mitspieler {@link Profile}, {@link
 * SettingsCodec}, {@link CareerCodec}, {@link PropertyReader}.
 */
final class ProfileCodec {
    /** Dateischlüssel: begonnene Tauchgänge. */
    static final String KEY_RUNS = "runs";

    /** Dateischlüssel: Siege. */
    private static final String KEY_WINS = "wins";

    /** Dateischlüssel: weiteste Raumnummer ab 1. */
    static final String KEY_BEST_ROOM = "bestRoom";

    /** Dateischlüssel: höchster Durchlauf. */
    private static final String KEY_BEST_CYCLE = "bestCycle";

    /** Dateischlüssel: Abschüsse insgesamt. */
    private static final String KEY_KILLS = "kills";

    /** Dateischlüssel: verfügbare Kerne. */
    static final String KEY_CORES = "cores";

    /** Dateischlüssel: höchste wählbare Schwierigkeit. */
    private static final String KEY_MAX_PRESSURE = "maxPressure";

    /** Dateischlüssel: gekaufte Freischaltungen, kommagetrennt. */
    private static final String KEY_UNLOCKS = "unlocks";

    /** Dateischlüssel: entdeckte Upgrades, kommagetrennt. */
    private static final String KEY_DISCOVERED = "discovered";

    /** Dateischlüssel: erreichte Erfolge, kommagetrennt. */
    private static final String KEY_ACHIEVEMENTS = "achievements";

    /** Dateischlüssel: Anzugfarbe. */
    private static final String KEY_SUIT = "suit";

    /** Dateischlüssel: Helmform. */
    private static final String KEY_HELMET = "helmet";

    /** Dateischlüssel: Visierfarbe. */
    private static final String KEY_VISOR = "visor";

    /** Dateischlüssel: Metallton. */
    private static final String KEY_TRIM = "trim";

    /** Dateischlüssel: Klasse der letzten Vorbereitung. */
    private static final String KEY_LOADOUT_DIVER = "loadout.diver";

    /** Dateischlüssel: Waffe der letzten Vorbereitung. */
    private static final String KEY_LOADOUT_WEAPON = "loadout.weapon";

    /** Dateischlüssel: Fähigkeit der letzten Vorbereitung. */
    private static final String KEY_LOADOUT_MODULE = "loadout.module";

    /** Dateischlüssel: Schwierigkeit der letzten Vorbereitung. */
    private static final String KEY_LOADOUT_PRESSURE = "loadout.pressure";

    /** Dateischlüssel: Entdeckermodus der letzten Vorbereitung. */
    private static final String KEY_LOADOUT_EXPLORER = "loadout.explorer";

    private ProfileCodec() {}

    /**
     * Liest ein Profil im Format 3; unbekannte Freischaltungen fallen weg.
     *
     * @param p Einträge im Format 3
     * @return gelesenes Profil
     * @throws NumberFormatException wenn eine Zahl unlesbar ist
     * @throws IllegalArgumentException wenn Klasse, Waffe oder Fähigkeit der Vorbereitung unbekannt
     *     sind oder ein Wert ausserhalb des Profils liegt
     * @throws NullPointerException wenn die Vorbereitung eine Klasse, aber keine Waffe oder keine
     *     Fähigkeit nennt; der Adapter fängt sie nicht
     */
    static Profile read(Properties p) {
        var unlocks = new HashSet<String>();
        int bestRoom = integer(p, KEY_BEST_ROOM, 0);
        int cores = integer(p, KEY_CORES, 0);
        for (String id : list(p, KEY_UNLOCKS)) if (Unlock.find(id).isPresent()) unlocks.add(id);
        return read(p, bestRoom, cores, unlocks);
    }

    /**
     * Liest alles, was die Formate 1 bis 3 gleich schreiben, und baut daraus das Profil.
     *
     * @param p Einträge
     * @param bestRoom weiteste erreichte Raumnummer ab 1
     * @param cores verfügbare Kerne
     * @param unlocks Kennungen gekaufter Freischaltungen
     * @return gelesenes Profil
     * @throws NumberFormatException wenn eine Zahl unlesbar ist
     * @throws IllegalArgumentException wenn Klasse, Waffe oder Fähigkeit der Vorbereitung unbekannt
     *     sind oder ein Wert ausserhalb des Profils liegt
     * @throws NullPointerException wenn die Vorbereitung eine Klasse, aber keine Waffe oder keine
     *     Fähigkeit nennt; der Adapter fängt sie nicht
     */
    static Profile read(Properties p, int bestRoom, int cores, Set<String> unlocks) {
        var discovered = discovered(p);
        var achievements = achievements(p);
        var settings = SettingsCodec.read(p);
        var cosmetics = cosmetics(p);
        var loadout = loadout(p);
        return new Profile(
                integer(p, KEY_RUNS, 0),
                integer(p, KEY_WINS, 0),
                bestRoom,
                integer(p, KEY_BEST_CYCLE, 0),
                integer(p, KEY_KILLS, 0),
                cores,
                integer(p, KEY_MAX_PRESSURE, 0),
                unlocks,
                discovered,
                achievements,
                cosmetics,
                loadout,
                settings,
                CareerCodec.read(p));
    }

    /**
     * Schreibt ein Profil in neue Einträge ohne Formatstempel.
     *
     * @param profile Profil
     * @return Einträge
     */
    static Properties write(Profile profile) {
        var p = new Properties();
        CareerCodec.write(p, profile.career());
        writeStatistics(p, profile);
        writeCollections(p, profile);
        writeCosmetics(p, profile.cosmetics());
        writeLoadout(p, profile.loadout());
        SettingsCodec.write(p, profile.settings());
        return p;
    }

    /**
     * Liest die entdeckten Upgrades; unbekannte Namen fallen weg.
     *
     * @param p Einträge
     * @return entdeckte Upgrades
     */
    private static EnumSet<Item> discovered(Properties p) {
        var discovered = EnumSet.noneOf(Item.class);
        for (String name : list(p, KEY_DISCOVERED)) {
            var item = Item.parse(name);
            if (item != null) discovered.add(item);
        }
        return discovered;
    }

    /**
     * Liest die erreichten Erfolge; unbekannte Namen fallen weg.
     *
     * @param p Einträge
     * @return erreichte Erfolge
     */
    private static EnumSet<Achievement> achievements(Properties p) {
        var achievements = EnumSet.noneOf(Achievement.class);
        for (String name : list(p, KEY_ACHIEVEMENTS))
            for (var achievement : Achievement.values())
                if (achievement.name().equals(name)) achievements.add(achievement);
        return achievements;
    }

    /**
     * Liest das Aussehen; fehlende Stellen fallen auf 0 zurück.
     *
     * @param p Einträge
     * @return gelesenes Aussehen
     */
    private static Cosmetics cosmetics(Properties p) {
        // Bitgenau (V26): trim fällt auf 0 zurück, obwohl Cosmetics.DEFAULT den Metallton 1 hat.
        return new Cosmetics(
                integer(p, KEY_SUIT, 0),
                integer(p, KEY_HELMET, 0),
                integer(p, KEY_VISOR, 0),
                integer(p, KEY_TRIM, 0));
    }

    /**
     * Liest die letzte Vorbereitung; ohne Klasse gilt {@code Loadout.DEFAULT}.
     *
     * @param p Einträge
     * @return gelesene Vorbereitung
     */
    private static Loadout loadout(Properties p) {
        var loadout = Loadout.DEFAULT;
        // Bitgenau (V26): Fehlen Waffe oder Fähigkeit, wirft valueOf(null) eine
        // NullPointerException.
        if (p.getProperty(KEY_LOADOUT_DIVER) != null)
            loadout =
                    new Loadout(
                            DiverClass.valueOf(p.getProperty(KEY_LOADOUT_DIVER)),
                            Weapon.valueOf(p.getProperty(KEY_LOADOUT_WEAPON)),
                            ActiveModule.valueOf(p.getProperty(KEY_LOADOUT_MODULE)),
                            integer(p, KEY_LOADOUT_PRESSURE, 0),
                            flag(p, KEY_LOADOUT_EXPLORER, false));
        return loadout;
    }

    private static void writeStatistics(Properties p, Profile profile) {
        p.setProperty(KEY_RUNS, "" + profile.runs());
        p.setProperty(KEY_WINS, "" + profile.wins());
        p.setProperty(KEY_BEST_ROOM, "" + profile.bestRoom());
        p.setProperty(KEY_BEST_CYCLE, "" + profile.bestCycle());
        p.setProperty(KEY_KILLS, "" + profile.totalKills());
        p.setProperty(KEY_CORES, "" + profile.cores());
        p.setProperty(KEY_MAX_PRESSURE, "" + profile.maxPressure());
    }

    private static void writeCollections(Properties p, Profile profile) {
        p.setProperty(
                KEY_UNLOCKS,
                profile.unlocks().stream().sorted().collect(Collectors.joining(LIST_SEPARATOR)));
        p.setProperty(
                KEY_DISCOVERED,
                profile.discovered().stream()
                        .map(Enum::name)
                        .sorted()
                        .collect(Collectors.joining(LIST_SEPARATOR)));
        p.setProperty(
                KEY_ACHIEVEMENTS,
                profile.achievements().stream()
                        .map(Enum::name)
                        .sorted()
                        .collect(Collectors.joining(LIST_SEPARATOR)));
    }

    private static void writeCosmetics(Properties p, Cosmetics c) {
        p.setProperty(KEY_SUIT, "" + c.suit());
        p.setProperty(KEY_HELMET, "" + c.helmet());
        p.setProperty(KEY_VISOR, "" + c.visor());
        p.setProperty(KEY_TRIM, "" + c.trim());
    }

    private static void writeLoadout(Properties p, Loadout l) {
        p.setProperty(KEY_LOADOUT_DIVER, l.diver().name());
        p.setProperty(KEY_LOADOUT_WEAPON, l.weapon().name());
        p.setProperty(KEY_LOADOUT_MODULE, l.module().name());
        p.setProperty(KEY_LOADOUT_PRESSURE, "" + l.pressure());
        p.setProperty(KEY_LOADOUT_EXPLORER, "" + l.explorer());
    }
}
