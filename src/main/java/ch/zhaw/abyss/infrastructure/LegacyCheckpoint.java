package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.integer;
import static ch.zhaw.abyss.infrastructure.PropertyReader.number;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/** Überträgt die Einträge eines Spielstands der Formate 1 und 2 in die Einträge des Formats 3. */
final class LegacyCheckpoint {
    /**
     * Raumposition im Format 3 je Raumposition 0 bis 11 im Format 1; nie beschrieben und nie
     * herausgereicht.
     */
    private static final int[] FORMAT_1_ROOM_INDEX = {0, 1, 2, 5, 6, 7, 8, 11, 12, 13, 16, 17};

    private LegacyCheckpoint() {}

    /**
     * Überträgt eine Raum-Sicherung der Formate 1 und 2 bestmöglich: gleiche Sektion, gültige
     * Abzweige, bekannte Module. Die Mechanikerin mit Rohrzange übernimmt den alten Build.
     */
    static void migrate(Properties p) {
        boolean first = "1".equals(p.getProperty("version"));
        int oldDepth = integer(p, "depth", 0);
        var oldRoute =
                Arrays.stream(p.getProperty("route", "0").split(","))
                        .map(String::trim)
                        .map(Integer::parseInt)
                        .toList();
        if (oldRoute.size() != oldDepth + 1)
            throw new IllegalArgumentException("Ungültige alte Route");
        int depth = first ? FORMAT_1_ROOM_INDEX[oldDepth] : oldDepth;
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
