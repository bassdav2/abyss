package ch.zhaw.abyss.infrastructure;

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

/** Bildet ein Profil auf die Einträge der Datei im Format 3 ab und zurück. */
final class ProfileCodec {
    private ProfileCodec() {}

    /**
     * Liest ein Profil im Format 3; unbekannte Freischaltungen fallen weg.
     *
     * @param p Einträge im Format 3
     * @return gelesenes Profil
     */
    static Profile read(Properties p) {
        var unlocks = new HashSet<String>();
        int bestRoom = integer(p, "bestRoom", 0);
        int cores = integer(p, "cores", 0);
        for (String id : list(p, "unlocks")) if (Unlock.find(id).isPresent()) unlocks.add(id);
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
     */
    static Profile read(Properties p, int bestRoom, int cores, Set<String> unlocks) {
        var discovered = discovered(p);
        var achievements = achievements(p);
        var settings = SettingsCodec.read(p);
        var cosmetics = cosmetics(p);
        var loadout = loadout(p);
        return new Profile(
                integer(p, "runs", 0),
                integer(p, "wins", 0),
                bestRoom,
                integer(p, "bestCycle", 0),
                integer(p, "kills", 0),
                cores,
                integer(p, "maxPressure", 0),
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

    private static EnumSet<Item> discovered(Properties p) {
        var discovered = EnumSet.noneOf(Item.class);
        for (String name : list(p, "discovered")) {
            var item = Item.parse(name);
            if (item != null) discovered.add(item);
        }
        return discovered;
    }

    private static EnumSet<Achievement> achievements(Properties p) {
        var achievements = EnumSet.noneOf(Achievement.class);
        for (String name : list(p, "achievements"))
            for (var achievement : Achievement.values())
                if (achievement.name().equals(name)) achievements.add(achievement);
        return achievements;
    }

    private static Cosmetics cosmetics(Properties p) {
        return new Cosmetics(
                integer(p, "suit", 0),
                integer(p, "helmet", 0),
                integer(p, "visor", 0),
                integer(p, "trim", 0));
    }

    private static Loadout loadout(Properties p) {
        var loadout = Loadout.DEFAULT;
        if (p.getProperty("loadout.diver") != null)
            loadout =
                    new Loadout(
                            DiverClass.valueOf(p.getProperty("loadout.diver")),
                            Weapon.valueOf(p.getProperty("loadout.weapon")),
                            ActiveModule.valueOf(p.getProperty("loadout.module")),
                            integer(p, "loadout.pressure", 0),
                            flag(p, "loadout.explorer", false));
        return loadout;
    }

    private static void writeStatistics(Properties p, Profile profile) {
        p.setProperty("runs", "" + profile.runs());
        p.setProperty("wins", "" + profile.wins());
        p.setProperty("bestRoom", "" + profile.bestRoom());
        p.setProperty("bestCycle", "" + profile.bestCycle());
        p.setProperty("kills", "" + profile.totalKills());
        p.setProperty("cores", "" + profile.cores());
        p.setProperty("maxPressure", "" + profile.maxPressure());
    }

    private static void writeCollections(Properties p, Profile profile) {
        p.setProperty(
                "unlocks", profile.unlocks().stream().sorted().collect(Collectors.joining(",")));
        p.setProperty(
                "discovered",
                profile.discovered().stream()
                        .map(Enum::name)
                        .sorted()
                        .collect(Collectors.joining(",")));
        p.setProperty(
                "achievements",
                profile.achievements().stream()
                        .map(Enum::name)
                        .sorted()
                        .collect(Collectors.joining(",")));
    }

    private static void writeCosmetics(Properties p, Cosmetics c) {
        p.setProperty("suit", "" + c.suit());
        p.setProperty("helmet", "" + c.helmet());
        p.setProperty("visor", "" + c.visor());
        p.setProperty("trim", "" + c.trim());
    }

    private static void writeLoadout(Properties p, Loadout l) {
        p.setProperty("loadout.diver", l.diver().name());
        p.setProperty("loadout.weapon", l.weapon().name());
        p.setProperty("loadout.module", l.module().name());
        p.setProperty("loadout.pressure", "" + l.pressure());
        p.setProperty("loadout.explorer", "" + l.explorer());
    }
}
