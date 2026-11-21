package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.flag;
import static ch.zhaw.abyss.infrastructure.PropertyReader.integer;
import static ch.zhaw.abyss.infrastructure.PropertyReader.number;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Weapon;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

/** Bildet einen Spielstand auf die Einträge der Datei im Format 3 ab und zurück. */
final class CheckpointCodec {
    private CheckpointCodec() {}

    /**
     * Liest einen Spielstand; Upgrades und Route werden vor den übrigen Werten gelesen.
     *
     * @param p Einträge im Format 3
     * @return gelesener Spielstand
     */
    static RunCheckpoint read(Properties p) {
        var items = items(p);
        var route = route(p);
        return new RunCheckpoint(
                Long.parseLong(p.getProperty("seed")),
                integer(p, "cycle", 0),
                integer(p, "pressure", 0),
                integer(p, "depth", 0),
                integer(p, "branch", 0),
                DiverClass.valueOf(p.getProperty("diver", "MECHANIC")),
                Weapon.valueOf(p.getProperty("weapon", "WRENCH")),
                integer(p, "weaponLevel", 0),
                ActiveModule.valueOf(p.getProperty("module", "PULSE")),
                flag(p, "explorer", false),
                number(p, "health", 100),
                number(p, "energy", 100),
                integer(p, "salvage", 0),
                integer(p, "repairKits", 1),
                items,
                integer(p, "kills", 0),
                number(p, "elapsed", 0),
                route,
                integer(p, "cores", 0),
                flag(p, "reviveUsed", false),
                integer(p, "rushStacks", 0),
                number(p, "healthPenalty", 0),
                number(p, "bonusHealth", 0),
                integer(p, "level", 0),
                number(p, "xp", 0),
                integer(p, "pendingLevelUps", 0));
    }

    /**
     * Schreibt einen Spielstand in neue Einträge ohne Formatstempel.
     *
     * @param c Spielstand
     * @return Einträge
     */
    static Properties write(RunCheckpoint c) {
        var p = new Properties();
        p.setProperty("seed", "" + c.seed());
        p.setProperty("cycle", "" + c.cycle());
        p.setProperty("pressure", "" + c.pressure());
        p.setProperty("depth", "" + c.depth());
        p.setProperty("branch", "" + c.branch());
        p.setProperty("diver", c.diver().name());
        p.setProperty("weapon", c.weapon().name());
        p.setProperty("weaponLevel", "" + c.weaponLevel());
        p.setProperty("module", c.module().name());
        p.setProperty("explorer", "" + c.explorer());
        p.setProperty("health", "" + c.health());
        p.setProperty("energy", "" + c.energy());
        p.setProperty("salvage", "" + c.salvage());
        p.setProperty("repairKits", "" + c.repairKits());
        p.setProperty("kills", "" + c.kills());
        p.setProperty("elapsed", "" + c.elapsed());
        p.setProperty("cores", "" + c.cores());
        p.setProperty("reviveUsed", "" + c.reviveUsed());
        p.setProperty("rushStacks", "" + c.rushStacks());
        p.setProperty("healthPenalty", "" + c.healthPenalty());
        p.setProperty("bonusHealth", "" + c.bonusHealth());
        p.setProperty("level", "" + c.level());
        p.setProperty("xp", "" + c.xp());
        p.setProperty("pendingLevelUps", "" + c.pendingLevelUps());
        p.setProperty(
                "route", c.route().stream().map(String::valueOf).collect(Collectors.joining(",")));
        c.items().forEach((item, count) -> p.setProperty("item." + item.name(), "" + count));
        return p;
    }

    private static Map<Item, Integer> items(Properties p) {
        var items = new EnumMap<Item, Integer>(Item.class);
        for (Item item : Item.values()) {
            int count = integer(p, "item." + item.name(), 0);
            if (count != 0) items.put(item, count);
        }
        return items;
    }

    private static List<Integer> route(Properties p) {
        return Arrays.stream(p.getProperty("route", "0").split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();
    }
}
