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
     * @param p Einträge im Format 3
     * @return gelesener Spielstand
     * @throws NumberFormatException wenn der Seed fehlt oder eine Zahl unlesbar ist
     * @throws IllegalArgumentException wenn Klasse, Waffe oder Fähigkeit unbekannt sind
     */
    static RunCheckpoint read(Properties p) {
        var items = items(p);
        var route = route(p);
        return new RunCheckpoint(
                Long.parseLong(p.getProperty(KEY_SEED)),
                integer(p, KEY_CYCLE, 0),
                integer(p, KEY_PRESSURE, 0),
                integer(p, KEY_DEPTH, 0),
                integer(p, KEY_BRANCH, 0),
                DiverClass.valueOf(p.getProperty(KEY_DIVER, DEFAULT_DIVER)),
                Weapon.valueOf(p.getProperty(KEY_WEAPON, DEFAULT_WEAPON)),
                integer(p, KEY_WEAPON_LEVEL, 0),
                ActiveModule.valueOf(p.getProperty(KEY_MODULE, DEFAULT_MODULE)),
                flag(p, KEY_EXPLORER, false),
                number(p, KEY_HEALTH, DEFAULT_HEALTH),
                number(p, KEY_ENERGY, DEFAULT_ENERGY),
                integer(p, KEY_SALVAGE, 0),
                integer(p, KEY_REPAIR_KITS, DEFAULT_REPAIR_KITS),
                items,
                integer(p, KEY_KILLS, 0),
                number(p, KEY_ELAPSED, 0),
                route,
                integer(p, KEY_CORES, 0),
                flag(p, KEY_REVIVE_USED, false),
                integer(p, KEY_RUSH_STACKS, 0),
                number(p, KEY_HEALTH_PENALTY, 0),
                number(p, KEY_BONUS_HEALTH, 0),
                integer(p, KEY_LEVEL, 0),
                number(p, KEY_XP, 0),
                integer(p, KEY_PENDING_LEVEL_UPS, 0));
    }

    /**
     * Schreibt einen Spielstand in neue Einträge ohne Formatstempel; je Upgrade entsteht ein
     * Eintrag {@code item.<NAME>}.
     *
     * @param c Spielstand
     * @return Einträge
     */
    static Properties write(RunCheckpoint c) {
        var p = new Properties();
        p.setProperty(KEY_SEED, "" + c.seed());
        p.setProperty(KEY_CYCLE, "" + c.cycle());
        p.setProperty(KEY_PRESSURE, "" + c.pressure());
        p.setProperty(KEY_DEPTH, "" + c.depth());
        p.setProperty(KEY_BRANCH, "" + c.branch());
        p.setProperty(KEY_DIVER, c.diver().name());
        p.setProperty(KEY_WEAPON, c.weapon().name());
        p.setProperty(KEY_WEAPON_LEVEL, "" + c.weaponLevel());
        p.setProperty(KEY_MODULE, c.module().name());
        p.setProperty(KEY_EXPLORER, "" + c.explorer());
        p.setProperty(KEY_HEALTH, "" + c.health());
        p.setProperty(KEY_ENERGY, "" + c.energy());
        p.setProperty(KEY_SALVAGE, "" + c.salvage());
        p.setProperty(KEY_REPAIR_KITS, "" + c.repairKits());
        p.setProperty(KEY_KILLS, "" + c.kills());
        p.setProperty(KEY_ELAPSED, "" + c.elapsed());
        p.setProperty(KEY_CORES, "" + c.cores());
        p.setProperty(KEY_REVIVE_USED, "" + c.reviveUsed());
        p.setProperty(KEY_RUSH_STACKS, "" + c.rushStacks());
        p.setProperty(KEY_HEALTH_PENALTY, "" + c.healthPenalty());
        p.setProperty(KEY_BONUS_HEALTH, "" + c.bonusHealth());
        p.setProperty(KEY_LEVEL, "" + c.level());
        p.setProperty(KEY_XP, "" + c.xp());
        p.setProperty(KEY_PENDING_LEVEL_UPS, "" + c.pendingLevelUps());
        p.setProperty(
                KEY_ROUTE,
                c.route().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(LIST_SEPARATOR)));
        c.items()
                .forEach((item, count) -> p.setProperty(KEY_ITEM_PREFIX + item.name(), "" + count));
        return p;
    }

    /**
     * Liest die Upgrades in der Folge der Enum-Konstanten; Stufe 0 fällt weg.
     *
     * @param p Einträge im Format 3
     * @return Upgrades mit Stufen
     */
    private static Map<Item, Integer> items(Properties p) {
        var items = new EnumMap<Item, Integer>(Item.class);
        for (Item item : Item.values()) {
            int count = integer(p, KEY_ITEM_PREFIX + item.name(), 0);
            if (count != 0) items.put(item, count);
        }
        return items;
    }

    /**
     * Liest die Route streng; jeder Eintrag wird getrimmt.
     *
     * @param p Einträge im Format 3
     * @return gewählte Abzweige in Raumfolge
     */
    private static List<Integer> route(Properties p) {
        return Arrays.stream(p.getProperty(KEY_ROUTE, DEFAULT_ROUTE).split(LIST_SEPARATOR))
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();
    }
}
