package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.LIST_SEPARATOR;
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

/**
 * Bildet einen Spielstand auf die Einträge der Datei im Format 3 ab und zurück; alle Schlüssel des
 * Spielstands stehen hier.
 *
 * <p>Nicht zuständig für Datei-E/A ({@link SaveFiles}), die Formate 1 und 2 ({@link
 * LegacyCheckpoint}) und die Prüfung, ob der Spielstand zum Spiel passt ({@code GameRun.restore}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Data Mapper (Abbildung Spielstand zu Datei), Mitspieler {@link RunCheckpoint}, {@link
 * PropertyReader}.
 */
final class CheckpointCodec {
    /** Dateischlüssel: Seed der Route, ungetrimmt und ohne Rückfallwert gelesen. */
    private static final String KEY_SEED = "seed";

    /** Dateischlüssel: Durchlauf. */
    private static final String KEY_CYCLE = "cycle";

    /** Dateischlüssel: Schwierigkeit. */
    private static final String KEY_PRESSURE = "pressure";

    /** Dateischlüssel: Raumposition. */
    static final String KEY_DEPTH = "depth";

    /** Dateischlüssel: gewählter Abzweig. */
    static final String KEY_BRANCH = "branch";

    /** Dateischlüssel: Name der Klasse. */
    static final String KEY_DIVER = "diver";

    /** Dateischlüssel: Name der Waffe. */
    static final String KEY_WEAPON = "weapon";

    /** Dateischlüssel: Waffenstufe. */
    private static final String KEY_WEAPON_LEVEL = "weaponLevel";

    /** Dateischlüssel: Name der Fähigkeit. */
    private static final String KEY_MODULE = "module";

    /** Dateischlüssel: Entdeckermodus. */
    private static final String KEY_EXPLORER = "explorer";

    /** Dateischlüssel: Leben. */
    static final String KEY_HEALTH = "health";

    /** Dateischlüssel: Energie. */
    static final String KEY_ENERGY = "energy";

    /** Dateischlüssel: Schrott. */
    private static final String KEY_SALVAGE = "salvage";

    /** Dateischlüssel: Medkits. */
    static final String KEY_REPAIR_KITS = "repairKits";

    /** Dateischlüssel: Abschüsse des Tauchgangs. */
    private static final String KEY_KILLS = "kills";

    /** Dateischlüssel: Tauchzeit in Sekunden. */
    private static final String KEY_ELAPSED = "elapsed";

    /** Dateischlüssel: im Tauchgang gesammelte Kerne. */
    private static final String KEY_CORES = "cores";

    /** Dateischlüssel: Notfallkapsel verbraucht. */
    private static final String KEY_REVIVE_USED = "reviveUsed";

    /** Dateischlüssel: Stufen des Tiefenrauschs. */
    private static final String KEY_RUSH_STACKS = "rushStacks";

    /** Dateischlüssel: dauerhaft geopfertes Leben. */
    private static final String KEY_HEALTH_PENALTY = "healthPenalty";

    /** Dateischlüssel: dauerhaftes Zusatzleben. */
    private static final String KEY_BONUS_HEALTH = "bonusHealth";

    /** Dateischlüssel: Level. */
    private static final String KEY_LEVEL = "level";

    /** Dateischlüssel: XP zum nächsten Level. */
    private static final String KEY_XP = "xp";

    /** Dateischlüssel: offene Level-Ups. */
    private static final String KEY_PENDING_LEVEL_UPS = "pendingLevelUps";

    /** Dateischlüssel: gewählte Abzweige, kommagetrennt. */
    static final String KEY_ROUTE = "route";

    /** Dateischlüssel: Anfang des Schlüssels je Upgrade, gefolgt vom Namen. */
    static final String KEY_ITEM_PREFIX = "item.";

    /** Rückfallwert des Lebens. */
    static final int DEFAULT_HEALTH = 100;

    /** Rückfallwert der Energie. */
    static final int DEFAULT_ENERGY = 100;

    /** Rückfallwert der Medkits. */
    static final int DEFAULT_REPAIR_KITS = 1;

    /** Rückfallwert der Route: nur der erste Raum. */
    static final String DEFAULT_ROUTE = "0";

    /** Rückfallwert der Klasse, heute gleich {@code DiverClass.MECHANIC}. */
    private static final String DEFAULT_DIVER = "MECHANIC";

    /** Rückfallwert der Waffe, heute gleich {@code Weapon.WRENCH}. */
    private static final String DEFAULT_WEAPON = "WRENCH";

    /** Rückfallwert der Fähigkeit, heute gleich {@code ActiveModule.PULSE}. */
    private static final String DEFAULT_MODULE = "PULSE";

    private CheckpointCodec() {}

    /**
     * Liest einen Spielstand; Upgrades und Route werden vor den übrigen Werten gelesen.
     *
     * @param properties Einträge im Format 3
     * @return gelesener Spielstand
     * @throws NumberFormatException wenn der Seed fehlt oder eine Zahl unlesbar ist
     * @throws IllegalArgumentException wenn Klasse, Waffe oder Fähigkeit unbekannt sind
     */
    static RunCheckpoint read(Properties properties) {
        var items = items(properties);
        var route = route(properties);
        return new RunCheckpoint(
                Long.parseLong(properties.getProperty(KEY_SEED)),
                integer(properties, KEY_CYCLE, 0),
                integer(properties, KEY_PRESSURE, 0),
                integer(properties, KEY_DEPTH, 0),
                integer(properties, KEY_BRANCH, 0),
                DiverClass.valueOf(properties.getProperty(KEY_DIVER, DEFAULT_DIVER)),
                Weapon.valueOf(properties.getProperty(KEY_WEAPON, DEFAULT_WEAPON)),
                integer(properties, KEY_WEAPON_LEVEL, 0),
                ActiveModule.valueOf(properties.getProperty(KEY_MODULE, DEFAULT_MODULE)),
                flag(properties, KEY_EXPLORER, false),
                number(properties, KEY_HEALTH, DEFAULT_HEALTH),
                number(properties, KEY_ENERGY, DEFAULT_ENERGY),
                integer(properties, KEY_SALVAGE, 0),
                integer(properties, KEY_REPAIR_KITS, DEFAULT_REPAIR_KITS),
                items,
                integer(properties, KEY_KILLS, 0),
                number(properties, KEY_ELAPSED, 0),
                route,
                integer(properties, KEY_CORES, 0),
                flag(properties, KEY_REVIVE_USED, false),
                integer(properties, KEY_RUSH_STACKS, 0),
                number(properties, KEY_HEALTH_PENALTY, 0),
                number(properties, KEY_BONUS_HEALTH, 0),
                integer(properties, KEY_LEVEL, 0),
                number(properties, KEY_XP, 0),
                integer(properties, KEY_PENDING_LEVEL_UPS, 0));
    }

    /**
     * Schreibt einen Spielstand in neue Einträge ohne Formatstempel; je Upgrade entsteht ein
     * Eintrag {@code item.<NAME>}.
     *
     * @param checkpoint Spielstand
     * @return Einträge
     */
    static Properties write(RunCheckpoint checkpoint) {
        var properties = new Properties();
        properties.setProperty(KEY_SEED, "" + checkpoint.seed());
        properties.setProperty(KEY_CYCLE, "" + checkpoint.cycle());
        properties.setProperty(KEY_PRESSURE, "" + checkpoint.pressure());
        properties.setProperty(KEY_DEPTH, "" + checkpoint.depth());
        properties.setProperty(KEY_BRANCH, "" + checkpoint.branch());
        properties.setProperty(KEY_DIVER, checkpoint.diver().name());
        properties.setProperty(KEY_WEAPON, checkpoint.weapon().name());
        properties.setProperty(KEY_WEAPON_LEVEL, "" + checkpoint.weaponLevel());
        properties.setProperty(KEY_MODULE, checkpoint.module().name());
        properties.setProperty(KEY_EXPLORER, "" + checkpoint.explorer());
        properties.setProperty(KEY_HEALTH, "" + checkpoint.health());
        properties.setProperty(KEY_ENERGY, "" + checkpoint.energy());
        properties.setProperty(KEY_SALVAGE, "" + checkpoint.salvage());
        properties.setProperty(KEY_REPAIR_KITS, "" + checkpoint.repairKits());
        properties.setProperty(KEY_KILLS, "" + checkpoint.kills());
        properties.setProperty(KEY_ELAPSED, "" + checkpoint.elapsed());
        properties.setProperty(KEY_CORES, "" + checkpoint.cores());
        properties.setProperty(KEY_REVIVE_USED, "" + checkpoint.reviveUsed());
        properties.setProperty(KEY_RUSH_STACKS, "" + checkpoint.rushStacks());
        properties.setProperty(KEY_HEALTH_PENALTY, "" + checkpoint.healthPenalty());
        properties.setProperty(KEY_BONUS_HEALTH, "" + checkpoint.bonusHealth());
        properties.setProperty(KEY_LEVEL, "" + checkpoint.level());
        properties.setProperty(KEY_XP, "" + checkpoint.xp());
        properties.setProperty(KEY_PENDING_LEVEL_UPS, "" + checkpoint.pendingLevelUps());
        properties.setProperty(
                KEY_ROUTE,
                checkpoint.route().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(LIST_SEPARATOR)));
        checkpoint
                .items()
                .forEach(
                        (item, count) ->
                                properties.setProperty(KEY_ITEM_PREFIX + item.name(), "" + count));
        return properties;
    }

    /**
     * Liest die Upgrades in der Folge der Enum-Konstanten; Stufe 0 fällt weg.
     *
     * @param properties Einträge im Format 3
     * @return Upgrades mit Stufen
     */
    private static Map<Item, Integer> items(Properties properties) {
        var items = new EnumMap<Item, Integer>(Item.class);
        for (Item item : Item.values()) {
            int count = integer(properties, KEY_ITEM_PREFIX + item.name(), 0);
            if (count != 0) items.put(item, count);
        }
        return items;
    }

    /**
     * Liest die Route streng; jeder Eintrag wird getrimmt.
     *
     * @param properties Einträge im Format 3
     * @return gewählte Abzweige in Raumfolge
     */
    private static List<Integer> route(Properties properties) {
        return Arrays.stream(properties.getProperty(KEY_ROUTE, DEFAULT_ROUTE).split(LIST_SEPARATOR))
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();
    }
}
