package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Raumeingänge für die Tabellen-Sollwerte. Ein Tauchgang lässt sich über die öffentliche API an
 * jedem Raum mit jeder Ausrüstung fortsetzen; so entstehen Angebote, Gegnerwerte und Grenzen eines
 * Raums, ohne den Weg dorthin zu spielen. Diese Klasse ist die einzige Stelle der Tabellen-Ziele,
 * die eine Raum-Sicherung mit ihrem Positionskonstruktor baut.
 */
final class TablesRuns {
    /** Integrität eines Raumeingangs, wenn nichts anderes verlangt ist; unter jedem Höchstwert. */
    static final double STANDARD_HEALTH = 40;

    /** Energie eines Raumeingangs; unter jedem Höchstwert. */
    static final double STANDARD_ENERGY = 50;

    /** Reparatursets eines Raumeingangs; unter jeder Kapazität. */
    static final int STANDARD_KITS = 1;

    /** Bonusintegrität des Entdeckermodus, wie die Figur sie sich selbst gutschreibt. */
    private static final double EXPLORER_HEALTH = 50;

    private TablesRuns() {}

    /**
     * Ein Raumeingang mit Ausrüstung. Die Felder haben Vorgaben für einen gewöhnlichen Eingang und
     * werden über die Setzer verkettet angepasst.
     */
    static final class Entry {
        private long seed;
        private int cycle;
        private int pressure;
        private int depth;
        private int branch;
        private DiverClass diver = DiverClass.MECHANIC;
        private Weapon weapon = DiverClass.MECHANIC.weapon();
        private int weaponLevel;
        private ActiveModule module = DiverClass.MECHANIC.module();
        private boolean explorer;
        private final EnumMap<Item, Integer> items = new EnumMap<>(Item.class);
        private double health = STANDARD_HEALTH;
        private boolean fullHealth;
        private double energy = STANDARD_ENERGY;
        private int salvage;
        private int repairKits = STANDARD_KITS;
        private int level;
        private int pendingLevelUps;
        private double xp;
        private int kills;
        private int cores;
        private int rushStacks;
        private boolean reviveUsed;
        private double elapsed;
        private double healthPenalty;
        private double bonusHealth;
        private List<Integer> route;
        private Set<Item> itemPool = RunSetup.defaultItems();
        private Set<Weapon> weaponPool = RunSetup.defaultWeapons();
        private MetaBonus meta = MetaBonus.NONE;

        /**
         * @param seed Routen-Seed
         * @param cycle Zyklus
         * @param pressure Druckstufe
         * @return dieser Eingang
         */
        Entry route(long seed, int cycle, int pressure) {
            this.seed = seed;
            this.cycle = cycle;
            this.pressure = pressure;
            return this;
        }

        /**
         * @param depth Raumposition
         * @param branch Abzweig
         * @return dieser Eingang
         */
        Entry room(int depth, int branch) {
            this.depth = depth;
            this.branch = branch;
            return this;
        }

        /**
         * Setzt die Klasse samt ihrer Startwaffe und ihrem Startmodul.
         *
         * @param diver Klasse
         * @return dieser Eingang
         */
        Entry diver(DiverClass diver) {
            this.diver = diver;
            this.weapon = diver.weapon();
            this.module = diver.module();
            return this;
        }

        /**
         * @param weapon Waffe
         * @param level Werkstattstufe
         * @return dieser Eingang
         */
        Entry weapon(Weapon weapon, int level) {
            this.weapon = weapon;
            this.weaponLevel = level;
            return this;
        }

        /**
         * @param module aktives Modul
         * @return dieser Eingang
         */
        Entry module(ActiveModule module) {
            this.module = module;
            return this;
        }

        /**
         * @param explorer Entdeckermodus
         * @return dieser Eingang
         */
        Entry explorer(boolean explorer) {
            this.explorer = explorer;
            return this;
        }

        /**
         * @param item Modul
         * @param stacks Stufe
         * @return dieser Eingang
         */
        Entry item(Item item, int stacks) {
            items.put(item, stacks);
            return this;
        }

        /**
         * @param build Module mit Stufen, die zusätzlich installiert sind
         * @return dieser Eingang
         */
        Entry items(Map<Item, Integer> build) {
            items.putAll(build);
            return this;
        }

        /**
         * @param salvage Schrott
         * @param repairKits Reparatursets
         * @return dieser Eingang
         */
        Entry supplies(int salvage, int repairKits) {
            this.salvage = salvage;
            this.repairKits = repairKits;
            return this;
        }

        /**
         * @param level Überladungsstufe
         * @param pendingLevelUps offene Levelaufstiege
         * @return dieser Eingang
         */
        Entry level(int level, int pendingLevelUps) {
            this.level = level;
            this.pendingLevelUps = pendingLevelUps;
            return this;
        }

        /**
         * @param health Integrität beim Betreten
         * @param energy Energie beim Betreten
         * @return dieser Eingang
         */
        Entry vitals(double health, double energy) {
            this.health = health;
            this.energy = energy;
            return this;
        }

        /**
         * @param xp gesammelte Überladung zur nächsten Stufe
         * @param elapsed Tauchzeit in Sekunden
         * @return dieser Eingang
         */
        Entry progress(double xp, double elapsed) {
            this.xp = xp;
            this.elapsed = elapsed;
            return this;
        }

        /**
         * @param kills Abschüsse
         * @param cores Datenkerne
         * @param rushStacks Stufen des Tiefenrauschs
         * @return dieser Eingang
         */
        Entry counters(int kills, int cores, int rushStacks) {
            this.kills = kills;
            this.cores = cores;
            this.rushStacks = rushStacks;
            return this;
        }

        /**
         * @param healthPenalty Integritätsopfer aus Druckkapellen
         * @param bonusHealth Bonusintegrität aus dem Archiv
         * @param reviveUsed Notfallkapsel bereits verbraucht
         * @return dieser Eingang
         */
        Entry sacrifices(double healthPenalty, double bonusHealth, boolean reviveUsed) {
            this.healthPenalty = healthPenalty;
            this.bonusHealth = bonusHealth;
            this.reviveUsed = reviveUsed;
            return this;
        }

        /**
         * Ersetzt den Weg, der sonst über Abzweig 0 bis zum Raum führt.
         *
         * @param route gewählte Abzweige bis einschliesslich dieses Raums
         * @return dieser Eingang
         */
        Entry path(List<Integer> route) {
            this.route = route;
            return this;
        }

        /**
         * Die Figur betritt den Raum mit voller Integrität statt mit dem Standardwert.
         *
         * @return dieser Eingang
         */
        Entry fullHealth() {
            this.fullHealth = true;
            return this;
        }

        /**
         * @param itemPool freigeschaltete Module
         * @param weaponPool freigeschaltete Waffen
         * @return dieser Eingang
         */
        Entry pools(Set<Item> itemPool, Set<Weapon> weaponPool) {
            this.itemPool = itemPool;
            this.weaponPool = weaponPool;
            return this;
        }

        /**
         * @param meta dauerhafte Verstärkungen, fest vorgegeben
         * @return dieser Eingang
         */
        Entry meta(MetaBonus meta) {
            this.meta = meta;
            return this;
        }

        /**
         * @return Raum-Sicherung dieses Eingangs; der Weg führt über Abzweig 0 bis zum Raum
         */
        RunCheckpoint checkpoint() {
            return new RunCheckpoint(
                    seed,
                    cycle,
                    pressure,
                    depth,
                    branch,
                    diver,
                    weapon,
                    weaponLevel,
                    module,
                    explorer,
                    fullHealth ? maxHealth() : health,
                    energy,
                    salvage,
                    repairKits,
                    items,
                    kills,
                    elapsed,
                    route != null ? route : straightRoute(),
                    cores,
                    reviveUsed,
                    rushStacks,
                    healthPenalty,
                    bonusHealth,
                    level,
                    xp,
                    pendingLevelUps);
        }

        private List<Integer> straightRoute() {
            var straight = new ArrayList<Integer>(Collections.nCopies(Math.max(0, depth), 0));
            straight.add(branch);
            return straight;
        }

        /**
         * @return höchste Integrität der Figur an diesem Eingang, wie die Figur sie selbst rechnet
         */
        double maxHealth() {
            double bonus = bonusHealth + (explorer ? EXPLORER_HEALTH : 0) - healthPenalty;
            return StatSheet.compute(diver, weapon, weaponLevel, items, bonus, meta).maxHealth();
        }

        /**
         * @return fortgesetzter Tauchgang an diesem Raumeingang
         * @throws IllegalArgumentException wenn die Produktion den Eingang zurückweist
         */
        GameRun restore() {
            return GameRun.restore(checkpoint(), itemPool, weaponPool, meta);
        }

        /**
         * @return lesbarer Kontext: Startwert, Zyklus, Druckstufe, Raum, Abzweig, Klasse und Waffe
         */
        String text() {
            return String.format(
                    Locale.ROOT,
                    "startwert=%d zyklus=%d druckstufe=%d raum=%02d abzweig=%d klasse=%s"
                            + " waffe=%s:%d",
                    seed,
                    cycle,
                    pressure,
                    depth,
                    branch,
                    diver.name(),
                    weapon.name(),
                    weaponLevel);
        }
    }

    /**
     * @return neuer Raumeingang mit Vorgaben: Mechanikerin am Heck, keine Module
     */
    static Entry entry() {
        return new Entry();
    }

    /** Installierte Module mit Stufen, verkettet aufgebaut. */
    static final class Build extends EnumMap<Item, Integer> {
        private static final long serialVersionUID = 1L;

        private Build() {
            super(Item.class);
        }

        /**
         * @param item Modul
         * @param stacks Stufe
         * @return diese Ausstattung
         */
        Build with(Item item, int stacks) {
            put(item, stacks);
            return this;
        }
    }

    /**
     * @return leere Ausstattung
     */
    static Build build() {
        return new Build();
    }

    /**
     * Startbedingungen eines neuen Tauchgangs mit den anfangs verfügbaren Vorräten. Einzige Stelle
     * der Tabellen-Ziele mit dem Positionskonstruktor der Startbedingungen.
     *
     * @param seed Routen-Seed
     * @param diver Klasse
     * @param weapon Startwaffe
     * @param module aktives Modul
     * @param explorer Entdeckermodus
     * @param pressure Druckstufe
     * @param perks Zugaben des Archivs: Bonusintegrität, zusätzliche Sets, Startschrott
     * @return Startbedingungen
     * @throws IllegalArgumentException wenn die Produktion die Werte zurückweist
     */
    static RunSetup setup(
            long seed,
            DiverClass diver,
            Weapon weapon,
            ActiveModule module,
            boolean explorer,
            int pressure,
            Perks perks) {
        return new RunSetup(
                seed,
                diver,
                weapon,
                module,
                explorer,
                pressure,
                RunSetup.defaultItems(),
                RunSetup.defaultWeapons(),
                perks.bonusHealth(),
                perks.bonusKits(),
                perks.startSalvage());
    }

    /**
     * Zugaben des Archivs für einen neuen Tauchgang.
     *
     * @param bonusHealth dauerhafte Bonusintegrität
     * @param bonusKits zusätzliche Reparatursets
     * @param startSalvage Schrott beim Start
     */
    record Perks(double bonusHealth, int bonusKits, int startSalvage) {
        /** Keine Zugaben. */
        static final Perks NONE = new Perks(0, 0, 0);
    }

    /**
     * Sucht den ersten Raum einer Art in einer Sektion.
     *
     * @param generator Raumerzeuger
     * @param sector Sektion
     * @param kind gesuchte Raumart
     * @return Raumplan oder {@code null}, wenn die Sektion keinen solchen Raum hat
     */
    static RoomPlan find(RoomGenerator generator, int sector, RoomPlan.Kind kind) {
        int first = sector * RoomGenerator.SECTOR_ROOMS;
        for (int depth = first; depth < first + RoomGenerator.SECTOR_ROOMS; depth++)
            for (RoomPlan plan : generator.choices(depth)) if (plan.kind() == kind) return plan;
        return null;
    }

    /**
     * @return alle Module, die in Bergungen vorkommen können, als freigeschalteter Vorrat
     */
    static Set<Item> everyItem() {
        return EnumSet.allOf(Item.class);
    }

    /**
     * @return alle Waffen als freigeschalteter Vorrat
     */
    static Set<Weapon> everyWeapon() {
        return EnumSet.allOf(Weapon.class);
    }

    /**
     * Führt Simulationsschritte ohne Eingabe aus und entnimmt die Ereignisse je Schritt genau
     * einmal.
     *
     * @param run Tauchgang
     * @param steps Zahl der Schritte
     * @return alle Ereignisse dieser Schritte in Entstehungsreihenfolge
     */
    static List<GameEvent> idle(GameRun run, int steps) {
        var events = new ArrayList<GameEvent>();
        for (int step = 0; step < steps; step++) {
            run.update(Replay.STEP_SECONDS, InputFrame.NONE);
            events.addAll(run.drainEvents());
        }
        return events;
    }

    /**
     * Lesbarer Stand der Figur nach einer Entscheidung: Vorräte, Waffe und Module.
     *
     * @param run Tauchgang
     * @return eine Zeile ohne Zeilenumbruch
     */
    static String playerText(GameRun run) {
        Player player = run.view().player();
        var text = new StringJoiner(" ");
        text.add("leben=" + player.health() + "/" + player.maxHealth());
        text.add("energie=" + player.supplies().energy() + "/" + player.supplies().maxEnergy());
        text.add("schild=" + player.protection().shield())
                .add("schrott=" + player.supplies().salvage());
        text.add(
                "sets="
                        + player.supplies().repairKits()
                        + "/"
                        + player.build().stats().maxRepairKits());
        text.add("waffe=" + player.build().weapon().name() + ":" + player.build().weaponLevel());
        text.add("stufe=" + player.level()).add("aufstiege=" + run.view().pendingLevelUps());
        text.add("module=" + TablesText.items(player.build().items()));
        return text.toString();
    }

    /**
     * @param events Ereignisse
     * @return Art, Betrag und Text je Ereignis, etwa {@code UPGRADE(0.0;Servoverstärker)}, oder «-»
     */
    static String eventText(List<GameEvent> events) {
        var text = new StringJoiner(" ");
        for (GameEvent event : events)
            text.add(
                    event.type().name()
                            + "("
                            + event.amount()
                            + ";"
                            + TablesText.plain(event.text())
                            + ")");
        return TablesText.orNothing(text.toString());
    }
}
