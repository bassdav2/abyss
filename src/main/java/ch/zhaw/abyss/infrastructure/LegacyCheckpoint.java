package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.CheckpointCodec.DEFAULT_ENERGY;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.DEFAULT_HEALTH;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.DEFAULT_REPAIR_KITS;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.DEFAULT_ROUTE;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_BRANCH;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_DEPTH;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_DIVER;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_ENERGY;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_HEALTH;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_ITEM_PREFIX;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_REPAIR_KITS;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_ROUTE;
import static ch.zhaw.abyss.infrastructure.CheckpointCodec.KEY_WEAPON;
import static ch.zhaw.abyss.infrastructure.PropertyReader.LIST_SEPARATOR;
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
    /** Tiefste Raumposition, auf die ein alter Spielstand übertragen wird. */
    private static final int DEEPEST_MIGRATED_ROOM = 15;

    /** Hauptabzweig; feste Räume und das Format 1 kennen nur ihn. */
    private static final int MAIN_BRANCH = 0;

    /** Letzter gültiger Abzweig. */
    private static final int LAST_BRANCH = 1;

    /** Mindestleben nach der Übertragung. */
    private static final int MIN_MIGRATED_HEALTH = 1;

    /** Höchstes Leben der alten Formate. */
    private static final int MAX_LEGACY_HEALTH = 100;

    /** Höchste Energie der alten Formate. */
    private static final int MAX_LEGACY_ENERGY = 100;

    /** Höchstzahl der Medkits der alten Formate. */
    private static final int MAX_LEGACY_REPAIR_KITS = 3;

    /** Anfang des Schlüssels je Upgrade in den Formaten 1 und 2, gefolgt vom Namen. */
    private static final String KEY_UPGRADE_PREFIX = "upgrade.";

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
        boolean first = SaveFiles.FORMAT_1.equals(p.getProperty(SaveFiles.KEY_VERSION));
        int oldDepth = integer(p, KEY_DEPTH, 0);
        var oldRoute =
                Arrays.stream(p.getProperty(KEY_ROUTE, DEFAULT_ROUTE).split(LIST_SEPARATOR))
                        .map(String::trim)
                        .map(Integer::parseInt)
                        .toList();
        if (oldRoute.size() != oldDepth + 1)
            throw new IllegalArgumentException("Ungültige alte Route");
        int depth = first ? FORMAT_1_ROOM_INDEX[oldDepth] : oldDepth;
        depth = Math.min(depth, DEEPEST_MIGRATED_ROOM);
        var route = migratedRoute(oldRoute, depth, first);
        p.setProperty(KEY_DEPTH, "" + depth);
        p.setProperty(KEY_BRANCH, "" + route.getLast());
        p.setProperty(
                KEY_ROUTE,
                route.stream().map(String::valueOf).collect(Collectors.joining(LIST_SEPARATOR)));
        p.setProperty(KEY_DIVER, DiverClass.MECHANIC.name());
        p.setProperty(KEY_WEAPON, Weapon.WRENCH.name());
        migrateUpgrades(p);
        capResources(p);
    }

    private static ArrayList<Integer> migratedRoute(
            List<Integer> oldRoute, int depth, boolean first) {
        var route = new ArrayList<Integer>();
        for (int i = 0; i <= depth; i++) {
            int value = i < oldRoute.size() && !first ? oldRoute.get(i) : MAIN_BRANCH;
            route.add(
                    RoomGenerator.fixed(i)
                            ? MAIN_BRANCH
                            : Math.max(MAIN_BRANCH, Math.min(LAST_BRANCH, value)));
        }
        return route;
    }

    private static void migrateUpgrades(Properties p) {
        for (String key : List.copyOf(p.stringPropertyNames())) {
            if (!key.startsWith(KEY_UPGRADE_PREFIX)) continue;
            var item = Item.parse(key.substring(KEY_UPGRADE_PREFIX.length()));
            if (item != null)
                p.setProperty(
                        KEY_ITEM_PREFIX + item.name(),
                        "" + Math.min(item.maxStacks(), integer(p, key, 0)));
            p.remove(key);
        }
    }

    private static void capResources(Properties p) {
        double health = number(p, KEY_HEALTH, DEFAULT_HEALTH);
        p.setProperty(
                KEY_HEALTH,
                "" + Math.max(MIN_MIGRATED_HEALTH, Math.min(health, MAX_LEGACY_HEALTH)));
        p.setProperty(
                KEY_ENERGY,
                "" + Math.min(number(p, KEY_ENERGY, DEFAULT_ENERGY), MAX_LEGACY_ENERGY));
        p.setProperty(
                KEY_REPAIR_KITS,
                ""
                        + Math.min(
                                MAX_LEGACY_REPAIR_KITS,
                                integer(p, KEY_REPAIR_KITS, DEFAULT_REPAIR_KITS)));
    }
}
