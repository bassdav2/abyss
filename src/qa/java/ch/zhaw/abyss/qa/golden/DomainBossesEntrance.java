package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Fester Raumeingang der Sollwerte «Wächter» und «Gegnerarten»: eine Raum-Sicherung mit
 * ausgeschriebener Ausrüstung, aus der ein Tauchgang unmittelbar vor einem bestimmten Raum
 * fortgesetzt wird, so wie es die Endgame-Bilder tun. Damit lässt sich jeder Wächter und jede
 * Gegnerart gezielt ansteuern, ohne den Weg dorthin zu spielen.
 *
 * <p>Der Raumeingang benutzt nur öffentliche Erzeuger: die Raum-Sicherung mit ihren Positionswerten
 * und das Fortsetzen ohne Verstärkungen aus der Laufbahn. Die Figur beginnt mit der vollen
 * Integrität, die sich aus Klasse, Waffe, Modulen und Zusatzintegrität ergibt; im Entdeckermodus
 * liegt die Obergrenze höher, die Figur beginnt dort also leicht angeschlagen.
 *
 * @param cycle Zyklus ab 0
 * @param depth Raumposition
 * @param branch Abzweig des Raums
 * @param pressure Druckstufe
 * @param diver Klasse der Figur
 * @param weapon Waffe
 * @param weaponLevel Werkstattstufe der Waffe
 * @param module aktives Modul
 * @param explorer Entdeckermodus
 * @param items installierte Module mit Stufen
 * @param bonusHealth Zusatzintegrität; hält die Figur lange genug am Leben
 */
public record DomainBossesEntrance(
        int cycle,
        int depth,
        int branch,
        int pressure,
        DiverClass diver,
        Weapon weapon,
        int weaponLevel,
        ActiveModule module,
        boolean explorer,
        Map<Item, Integer> items,
        double bonusHealth) {
    /** Startwert aller festen Raumeingänge, derselbe wie in den Endgame-Bildern. */
    public static final long SEED = 4242;

    /** Energie der Figur am Raumeingang. */
    private static final double START_ENERGY = 50;

    /** Reparatursets am Raumeingang, begrenzt durch die Kapazität der Figur. */
    private static final int START_REPAIR_KITS = 2;

    /** Überladungsstufe im ersten Zyklus; so hoch, dass Levelaufstiege im Raum selten bleiben. */
    private static final int BASE_LEVEL = 20;

    /** Zuwachs der Überladungsstufe je Zyklus. */
    private static final int LEVEL_PER_CYCLE = 30;

    /**
     * Vorgefertigte Modulsätze der festen Raumeingänge, vom nackten Anzug bis zum Endgame. Die
     * Stufen stehen als Tabelle neben dem Modul; die drei Kampfsätze entsprechen den Sätzen der
     * Endgame-Bilder für den ersten, zweiten und dritten Zyklus.
     */
    public enum Kit {
        /** Keine Module: schwächste Figur, Gegner und Wächter halten am längsten. */
        BARE,
        /** Schmaler Satz für den ersten Zyklus: nur Schutz und Leben. */
        STARTER(
                stack(Item.PLATING, 3),
                stack(Item.MEDICAL, 4),
                stack(Item.NANITES, 2),
                stack(Item.SHIELD_CELL, 2)),
        /** Leichter Kampfsatz. */
        LIGHT(
                stack(Item.SERVO, 4),
                stack(Item.PLATING, 4),
                stack(Item.MEDICAL, 4),
                stack(Item.OVERCLOCK, 4),
                stack(Item.AREA, 4),
                stack(Item.LENS, 4),
                stack(Item.NANITES, 3),
                stack(Item.ORBITAL, 3),
                stack(Item.TESLA_FIELD, 3),
                stack(Item.SHIELD_CELL, 3),
                stack(Item.BLADE_WAVE, 3)),
        /** Schwerer Kampfsatz mit Kreiselmessern, Teslafeld und Entfesselungen. */
        HEAVY(
                stack(Item.SERVO, 6),
                stack(Item.PLATING, 6),
                stack(Item.MEDICAL, 6),
                stack(Item.OVERCLOCK, 6),
                stack(Item.AREA, 6),
                stack(Item.LENS, 6),
                stack(Item.NANITES, 5),
                stack(Item.ORBITAL, 6),
                stack(Item.TESLA_FIELD, 5),
                stack(Item.SHIELD_CELL, 5),
                stack(Item.BLADE_WAVE, 5),
                stack(Item.STORM_BLADES, 1),
                stack(Item.ARC_COIL, 2),
                stack(Item.THUNDERHEAD, 1),
                stack(Item.SECOND_HEART, 1)),
        /** Voller Endgame-Satz mit Grenzbrechern. */
        FULL(
                stack(Item.SERVO, 12),
                stack(Item.PLATING, 8),
                stack(Item.MEDICAL, 8),
                stack(Item.OVERCLOCK, 8),
                stack(Item.AREA, 8),
                stack(Item.LENS, 8),
                stack(Item.NANITES, 5),
                stack(Item.ORBITAL, 6),
                stack(Item.TESLA_FIELD, 5),
                stack(Item.SHIELD_CELL, 5),
                stack(Item.BLADE_WAVE, 5),
                stack(Item.STORM_BLADES, 1),
                stack(Item.ARC_COIL, 2),
                stack(Item.THUNDERHEAD, 1),
                stack(Item.SECOND_HEART, 1),
                stack(Item.MULTISHOT, 3),
                stack(Item.TEMPEST, 1),
                stack(Item.LIMIT_BREAK, 2));

        private final Map<Item, Integer> items;

        @SafeVarargs
        Kit(Map.Entry<Item, Integer>... stacks) {
            var levels = new EnumMap<Item, Integer>(Item.class);
            for (var stack : stacks) levels.put(stack.getKey(), stack.getValue());
            items = Collections.unmodifiableMap(levels);
        }

        private static Map.Entry<Item, Integer> stack(Item item, int level) {
            return Map.entry(item, level);
        }

        /**
         * @return Module dieses Satzes mit Stufen, in der Reihenfolge der Aufzählung
         */
        public Map<Item, Integer> items() {
            return items;
        }
    }

    /** Kopiert die Module in fester Reihenfolge. */
    public DomainBossesEntrance {
        var copy = new EnumMap<Item, Integer>(Item.class);
        copy.putAll(items);
        items = Collections.unmodifiableMap(copy);
    }

    /**
     * Raumeingang mit der schwächsten Figur: Mechanikerin mit Rohrzange, ohne Module, ohne
     * Druckstufe.
     *
     * @param cycle Zyklus ab 0
     * @param depth Raumposition
     * @param branch Abzweig des Raums
     * @return Raumeingang, der sich mit den folgenden Methoden abwandeln lässt
     */
    public static DomainBossesEntrance at(int cycle, int depth, int branch) {
        return new DomainBossesEntrance(
                cycle,
                depth,
                branch,
                0,
                DiverClass.MECHANIC,
                Weapon.WRENCH,
                0,
                ActiveModule.PULSE,
                false,
                Map.of(),
                0);
    }

    /**
     * @param level Druckstufe
     * @return Kopie mit dieser Druckstufe
     */
    public DomainBossesEntrance pressure(int level) {
        return new DomainBossesEntrance(
                cycle,
                depth,
                branch,
                level,
                diver,
                weapon,
                weaponLevel,
                module,
                explorer,
                items,
                bonusHealth);
    }

    /**
     * @param who Klasse
     * @param ability aktives Modul
     * @return Kopie mit dieser Klasse und diesem aktiven Modul
     */
    public DomainBossesEntrance diver(DiverClass who, ActiveModule ability) {
        return new DomainBossesEntrance(
                cycle,
                depth,
                branch,
                pressure,
                who,
                weapon,
                weaponLevel,
                ability,
                explorer,
                items,
                bonusHealth);
    }

    /**
     * @param tool Waffe
     * @param level Werkstattstufe der Waffe
     * @return Kopie mit dieser Waffe
     */
    public DomainBossesEntrance weapon(Weapon tool, int level) {
        return new DomainBossesEntrance(
                cycle,
                depth,
                branch,
                pressure,
                diver,
                tool,
                level,
                module,
                explorer,
                items,
                bonusHealth);
    }

    /**
     * @return Kopie im Entdeckermodus
     */
    public DomainBossesEntrance exploring() {
        return new DomainBossesEntrance(
                cycle,
                depth,
                branch,
                pressure,
                diver,
                weapon,
                weaponLevel,
                module,
                true,
                items,
                bonusHealth);
    }

    /**
     * @param kit Modulsatz
     * @return Kopie mit diesem Modulsatz
     */
    public DomainBossesEntrance kit(Kit kit) {
        return new DomainBossesEntrance(
                cycle,
                depth,
                branch,
                pressure,
                diver,
                weapon,
                weaponLevel,
                module,
                explorer,
                kit.items(),
                bonusHealth);
    }

    /**
     * @param bonus Zusatzintegrität
     * @return Kopie mit dieser Zusatzintegrität
     */
    public DomainBossesEntrance health(double bonus) {
        return new DomainBossesEntrance(
                cycle,
                depth,
                branch,
                pressure,
                diver,
                weapon,
                weaponLevel,
                module,
                explorer,
                items,
                bonus);
    }

    /**
     * Setzt den Tauchgang an diesem Raumeingang fort. Verstärkungen aus der Laufbahn gibt es keine;
     * alle Module, die in Bergungen auftauchen können, und alle Waffen sind freigeschaltet.
     *
     * @return Tauchgang im ersten Schritt des Raums
     */
    public GameRun open() {
        var stats = StatSheet.compute(diver, weapon, weaponLevel, items, bonusHealth);
        var pool = EnumSet.noneOf(Item.class);
        pool.addAll(Item.lootable());
        return GameRun.restore(checkpoint(stats), pool, EnumSet.allOf(Weapon.class));
    }

    /**
     * Beschreibt den Raumeingang eines fortgesetzten Tauchgangs für die Solldatei.
     *
     * @param run Tauchgang im ersten Schritt des Raums
     * @return zwei Zeilenenden: die Raum-Sicherung im Klartext und der Raum mit einem Hash über
     *     alles, was am Eingang feststeht; der Aufrufer stellt den Namen seines Szenarios davor
     */
    public static List<String> describe(GameRun run) {
        var hash = new Hash64();
        StateDigest.roomEntry(hash, run);
        return List.of(
                "eingang: " + StateDigest.checkpointText(run.view().checkpoint()),
                "raum: "
                        + StateDigest.roomText(run.view().room(), run.view().cycle())
                        + " eingangshash="
                        + hash.hex());
    }

    private RunCheckpoint checkpoint(StatSheet stats) {
        return new RunCheckpoint(
                SEED,
                cycle,
                pressure,
                depth,
                branch,
                diver,
                weapon,
                weaponLevel,
                module,
                explorer,
                stats.maxHealth(),
                START_ENERGY,
                0, // Schrott
                Math.min(START_REPAIR_KITS, stats.maxRepairKits()),
                items,
                0, // Abschüsse
                0, // Tauchzeit in Sekunden
                route(),
                0, // Datenkerne
                false, // Notfallkapsel noch nicht verbraucht
                0, // Stufen des Tiefenrauschs
                0, // Integritätsopfer
                bonusHealth,
                BASE_LEVEL + cycle * LEVEL_PER_CYCLE,
                0, // Überladung zur nächsten Stufe
                0); // offene Levelaufstiege
    }

    /** Weg bis zu diesem Raum: immer der erste Abzweig, zuletzt der Abzweig des Raums selbst. */
    private List<Integer> route() {
        var route = new ArrayList<Integer>();
        for (int position = 0; position < depth; position++) route.add(0);
        route.add(branch);
        return route;
    }
}
