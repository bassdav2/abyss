package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameRepository;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.CampaignPilot;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Feste Ausgangslagen für die Golden-Master-Tests der Bordsystem-Bildschirme: ein Speicher im
 * Arbeitsspeicher, Profile vom ersten Start bis zur gefüllten Laufbahn und Raumeingänge, die einen
 * Tauchgang ohne langes Vorspielen in eine bestimmte Lage bringen (Händlerin, Druckkapelle,
 * Werkstatt, Brücke, offene Levelaufstiege).
 *
 * <p>Die Klasse benutzt nur die öffentliche API der Produktion. Laufbahnen mit gekauften Knoten
 * erfüllen die Regel der Golden-Läufe: Je Klasse tragen höchstens {@value #STABLE_NODES} Knoten
 * dieselbe Wirkung bei, weil die Summe ab dem dritten Knoten von der Reihenfolge einer Menge
 * abhängt und zwischen zwei Programmstarts im letzten Bit kippen kann ({@link
 * #requireStableBonus(Career)}).
 */
public final class ScreenFixtures {
    /** Startwert aller Tauchgänge der Bildschirm-Sollwerte. */
    public static final long SEED = 4242;

    /** Höchstzahl Knoten derselben Wirkung, deren Summe von der Reihenfolge unabhängig ist. */
    public static final int STABLE_NODES = 2;

    /** Längste Simulation in Sekunden, bis ein Raum gesichert oder der Tauchgang zu Ende ist. */
    public static final double FIGHT_SECONDS = 600;

    /**
     * Laufbahnerfahrung der gefüllten Laufbahn: Rang 20 (ab 36 500) und neun Zehntel des Wegs zu
     * Rang 21, damit die Rangleiste fast voll ist und ihre Breite auf jede Rundung reagiert.
     */
    private static final long VETERAN_XP = 39_560;

    /** Laufbahnerfahrung für Rang 10: genug Punkte für vier Knoten bis «Erweiterte Auswahl». */
    private static final long CHOOSER_XP = 10_750;

    /** Laufbahn- und Klassenerfahrung knapp unter dem ersten Rang (400). */
    private static final long RISING_XP = 380;

    /** Meisterschaftserfahrung knapp unter der ersten Stufe (150). */
    private static final long RISING_MASTERY_XP = 140;

    /** Datenkerne des gefüllten Profils: genug für einzelne Käufe, zu wenig für alles. */
    private static final int VETERAN_CORES = 64;

    /** Werkstattstufe der Waffe in vorbereiteten Raumeingängen je Zyklus. */
    private static final int WEAPON_LEVELS_PER_CYCLE = 2;

    /** Grundwert und Zuwachs je Zyklus der Bonusintegrität in vorbereiteten Raumeingängen. */
    private static final double ENTRANCE_BONUS_HEALTH = 150;

    /** Energie beim Betreten eines vorbereiteten Raumeingangs. */
    private static final double ENTRANCE_ENERGY = 60;

    /** Anteil der Integrität, mit dem eine Figur ohne Eingaben beim Wächter sicher unterliegt. */
    private static final double DOOMED_HEALTH = .01;

    /** Zahl verschiedener Module, mit der das Raster der Ausrüstung (15 je Zeile) umbricht. */
    private static final int CROWDED_ITEMS = 19;

    /** Überladungsstufe eines vorbereiteten Raumeingangs ohne offene Aufstiege. */
    private static final int ENTRANCE_LEVEL = 20;

    private ScreenFixtures() {}

    // ---------------------------------------------------------------------------------------------
    // Speicher
    // ---------------------------------------------------------------------------------------------

    /**
     * Speicher im Arbeitsspeicher. Er zählt die Schreibzugriffe, damit die Sollwerte festhalten,
     * wann ein Bildschirm speichert.
     */
    public static final class Memory implements GameRepository {
        private Profile profile;
        private Optional<RunCheckpoint> checkpoint;
        private int profileSaves;
        private int checkpointSaves;
        private int checkpointClears;

        /**
         * @param profile gespeichertes Profil
         * @param checkpoint gespeicherter Raumeingang oder {@code null}
         */
        public Memory(Profile profile, RunCheckpoint checkpoint) {
            this.profile = profile;
            this.checkpoint = Optional.ofNullable(checkpoint);
        }

        /**
         * @return gespeichertes Profil
         */
        @Override
        public Profile loadProfile() {
            return profile;
        }

        /**
         * @return gespeicherter Raumeingang oder leer
         */
        @Override
        public Optional<RunCheckpoint> loadCheckpoint() {
            return checkpoint;
        }

        /**
         * @param next neues Profil
         */
        @Override
        public void saveProfile(Profile next) {
            profile = next;
            profileSaves++;
        }

        /**
         * @param next neuer Raumeingang
         */
        @Override
        public void saveCheckpoint(RunCheckpoint next) {
            checkpoint = Optional.of(next);
            checkpointSaves++;
        }

        /** Entfernt den gespeicherten Raumeingang. */
        @Override
        public void clearCheckpoint() {
            checkpoint = Optional.empty();
            checkpointClears++;
        }

        /**
         * @return Schreibzugriffe als Klartext: Profil, Raumeingang, Löschungen
         */
        public String writes() {
            return "profil:"
                    + profileSaves
                    + ",raum:"
                    + checkpointSaves
                    + ",weg:"
                    + checkpointClears;
        }
    }

    /**
     * @param profile gespeichertes Profil
     * @return frischer Speicher ohne Raumeingang
     */
    public static Memory memory(Profile profile) {
        return new Memory(profile, null);
    }

    // ---------------------------------------------------------------------------------------------
    // Profile
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Profil des ersten Starts: nichts freigeschaltet, keine Kerne
     */
    public static Profile fresh() {
        return Profile.fresh();
    }

    /**
     * @param cores Datenkerne
     * @return Profil des ersten Starts mit Datenkernen für Kaufabläufe
     */
    public static Profile funded(int cores) {
        var base = Profile.fresh();
        return new Profile(
                base.runs(),
                base.wins(),
                base.bestRoom(),
                base.bestCycle(),
                base.totalKills(),
                cores,
                base.maxPressure(),
                base.unlocks(),
                base.discovered(),
                base.achievements(),
                base.cosmetics(),
                base.loadout(),
                base.settings(),
                base.career());
    }

    /**
     * Gefülltes Profil: zwei weitere Klassen, Waffen, Fähigkeiten, Baupläne und Aussehen gekauft,
     * Sammlung und Logbuch teilweise gefüllt, Laufbahn auf Rang 20 mit Knoten in fünf Bäumen und
     * freien Punkten für einen weiteren Kauf.
     *
     * @return Profil nach vielen Tauchgängen
     */
    public static Profile veteran() {
        return new Profile(
                37,
                4,
                RoomGenerator.ROOM_COUNT,
                2,
                5_821,
                VETERAN_CORES,
                3,
                VETERAN_UNLOCKS,
                VETERAN_DISCOVERED,
                VETERAN_ACHIEVEMENTS,
                new Cosmetics(2, 1, 3, 2),
                new Loadout(DiverClass.HARPOONER, Weapon.HARPOON, ActiveModule.SONAR, 2, false),
                Settings.DEFAULT,
                veteranCareer());
    }

    /**
     * Profil kurz vor mehreren Aufstiegen: Ein einziger erfolgreicher Tauchgang hebt den
     * Laufbahnrang, den Rang der Mechanikerin und die Meisterschaft der Rohrzange.
     *
     * @return Profil des ersten Starts mit angesparter Erfahrung
     */
    public static Profile rising() {
        var career =
                new Career(
                        RISING_XP,
                        Map.of(DiverClass.MECHANIC, RISING_XP),
                        Map.of(Weapon.WRENCH, RISING_MASTERY_XP),
                        Set.of());
        return withCareer(Profile.fresh(), career);
    }

    /**
     * Profil mit dem Knoten «Erweiterte Auswahl»: Jeder Levelaufstieg bietet eine Karte mehr an.
     *
     * @return Profil des ersten Starts mit Laufbahnrang 10 und vier Knoten im Tiefenbaum
     */
    public static Profile chooser() {
        var career =
                new Career(
                        CHOOSER_XP,
                        Map.of(),
                        Map.of(),
                        Set.of("d.xp1", "d.magnet", "d.xp2", "d.choice"));
        requireStableBonus(career);
        return withCareer(Profile.fresh(), career);
    }

    /**
     * @param profile Ausgangsprofil
     * @param career Laufbahn
     * @return Kopie mit dieser Laufbahn
     */
    public static Profile withCareer(Profile profile, Career career) {
        return new Profile(
                profile.runs(),
                profile.wins(),
                profile.bestRoom(),
                profile.bestCycle(),
                profile.totalKills(),
                profile.cores(),
                profile.maxPressure(),
                profile.unlocks(),
                profile.discovered(),
                profile.achievements(),
                profile.cosmetics(),
                profile.loadout(),
                profile.settings(),
                career);
    }

    private static final Set<String> VETERAN_UNLOCKS =
            Set.of(
                    "diver:HARPOONER",
                    "diver:WELDER",
                    "weapon:TORCH_LANCE",
                    "weapon:HARPOON",
                    "weapon:GRAPPLE",
                    "module:ARC",
                    "module:SONAR",
                    "module:AEGIS",
                    "module:CRYO",
                    "item:CHAIN_REACTION",
                    "item:LANTERN",
                    "item:COMPASS",
                    "item:NOVA",
                    "perk:hull1",
                    "perk:hull2",
                    "perk:kit",
                    "cosmetic:suit:2",
                    "cosmetic:suit:5",
                    "cosmetic:helmet:2",
                    "cosmetic:visor:3",
                    "cosmetic:trim:2");

    private static final Set<Item> VETERAN_DISCOVERED =
            Set.of(
                    Item.SERVO,
                    Item.PLATING,
                    Item.CAPACITOR,
                    Item.MEDICAL,
                    Item.COOLANT,
                    Item.LANCE,
                    Item.OVERCLOCK,
                    Item.THRUSTER,
                    Item.MAGNET,
                    Item.LENS,
                    Item.IGNITER,
                    Item.TOOLBELT,
                    Item.AREA,
                    Item.ARC_COIL,
                    Item.JETPACK,
                    Item.NANITES,
                    Item.BARRIER,
                    Item.SHIELD_CELL,
                    Item.CRIT_DAMAGE,
                    Item.ORBITAL,
                    Item.MULTISHOT,
                    Item.SECOND_HEART,
                    Item.OVERCHARGE,
                    Item.GLASS_HULL,
                    Item.FEVER,
                    Item.STORM_BLADES,
                    Item.DEATH_EYE);

    private static final Set<Achievement> VETERAN_ACHIEVEMENTS =
            Set.of(
                    Achievement.FIRST_ROOM,
                    Achievement.WARDEN,
                    Achievement.REACTOR,
                    Achievement.BROOD,
                    Achievement.BRIDGE,
                    Achievement.CYCLE,
                    Achievement.COLLECTOR,
                    Achievement.HUNTER,
                    Achievement.TRIAL,
                    Achievement.WIN_MECHANIC,
                    Achievement.WIN_HARPOONER,
                    Achievement.ABYSS,
                    Achievement.UNLEASHED);

    /** Gekaufte Knoten der gefüllten Laufbahn; je Klasse höchstens zwei mit derselben Wirkung. */
    private static final Set<String> VETERAN_NODES =
            Set.of(
                    "d.dmg1",
                    "d.dmg2",
                    "d.speed",
                    "d.crit",
                    "d.xp1",
                    "d.magnet",
                    "d.xp2",
                    "d.hp1",
                    "d.armor1",
                    "a.forge1",
                    "a.master",
                    "a.rotor",
                    "b.cores1",
                    "m.1",
                    "m.2",
                    "m.6",
                    "h.1",
                    "h.2",
                    "h.3",
                    "h.4",
                    "h.6",
                    "w.1");

    private static Career veteranCareer() {
        var career =
                new Career(
                        VETERAN_XP,
                        Map.of(
                                DiverClass.MECHANIC, 5_000L,
                                DiverClass.HARPOONER, 9_100L,
                                DiverClass.WELDER, 1_000L),
                        Map.of(
                                Weapon.WRENCH, 12_000L,
                                Weapon.HARPOON, 2_500L,
                                Weapon.KNIVES, 500L,
                                Weapon.TORCH_LANCE, 100L,
                                Weapon.DRILL, 900L),
                        VETERAN_NODES);
        requireStableBonus(career);
        return career;
    }

    /**
     * Prüft die Regel der Golden-Läufe für Laufbahnen: Für keine Klasse dürfen mehr als {@value
     * #STABLE_NODES} gekaufte Knoten dieselbe Wirkung beitragen. Vor jedem Tauchgang aufrufen, der
     * seine Verstärkungen aus einer Laufbahn bezieht.
     *
     * @param career Laufbahn
     * @throws IllegalStateException wenn eine Summe von der Reihenfolge der Knoten abhinge
     */
    public static void requireStableBonus(Career career) {
        for (var perk : SkillTree.Perk.values()) {
            int account = 0;
            var perClass = new EnumMap<DiverClass, Integer>(DiverClass.class);
            for (String id : career.nodes()) {
                var node = SkillTree.SkillNode.find(id).orElseThrow();
                if (node.perk() != perk) continue;
                if (node.tree().classTree()) perClass.merge(node.tree().diver(), 1, Integer::sum);
                else account++;
            }
            int most = perClass.values().stream().mapToInt(Integer::intValue).max().orElse(0);
            if (account + most > STABLE_NODES)
                throw new IllegalStateException(
                        "Laufbahn ungeeignet für Sollwerte: mehr als "
                                + STABLE_NODES
                                + " Knoten mit der Wirkung "
                                + perk);
        }
    }

    /**
     * @param profile Ausgangsprofil
     * @param loadout gemerkte Vorbereitung, auch eine, die das Profil gar nicht besitzt
     * @return Kopie mit dieser Vorbereitung
     */
    public static Profile withLoadout(Profile profile, Loadout loadout) {
        return new Profile(
                profile.runs(),
                profile.wins(),
                profile.bestRoom(),
                profile.bestCycle(),
                profile.totalKills(),
                profile.cores(),
                profile.maxPressure(),
                profile.unlocks(),
                profile.discovered(),
                profile.achievements(),
                profile.cosmetics(),
                loadout,
                profile.settings(),
                profile.career());
    }

    /**
     * @return Einstellungen, in denen jeder Wert von der Vorgabe abweicht
     */
    public static Settings contrarySettings() {
        return new Settings(1, 0, true, true, true, 0, false, false);
    }

    // ---------------------------------------------------------------------------------------------
    // Raumeingänge
    // ---------------------------------------------------------------------------------------------

    /**
     * Bauplan eines gespeicherten Raumeingangs. Ohne weitere Angaben: Mechanikerin mit Rohrzange im
     * ersten Raum des ersten Zyklus, volle Integrität, etwas Schrott und zwei Medkits.
     */
    public static final class Entrance {
        private int cycle;
        private int pressure;
        private int depth;
        private int branch;
        private DiverClass diver = DiverClass.MECHANIC;
        private final Map<Item, Integer> items = new EnumMap<>(Item.class);
        private int salvage = 120;
        private int repairKits = 2;
        private int pendingLevelUps;
        private double healthShare = 1;

        private Entrance() {}

        /**
         * @param value Zyklus ab 0
         * @return dieser Bauplan
         */
        public Entrance cycle(int value) {
            cycle = value;
            return this;
        }

        /**
         * @param value Druckstufe
         * @return dieser Bauplan
         */
        public Entrance pressure(int value) {
            pressure = value;
            return this;
        }

        /**
         * @param value tauchende Klasse; Waffe und Fähigkeit sind ihre Startausrüstung
         * @return dieser Bauplan
         */
        public Entrance diver(DiverClass value) {
            diver = value;
            return this;
        }

        /**
         * @param item Modul
         * @param stacks Stufe
         * @return dieser Bauplan
         */
        public Entrance item(Item item, int stacks) {
            items.put(item, stacks);
            return this;
        }

        /**
         * @param value Schrott
         * @return dieser Bauplan
         */
        public Entrance salvage(int value) {
            salvage = value;
            return this;
        }

        /**
         * @param value Medkits
         * @return dieser Bauplan
         */
        public Entrance repairKits(int value) {
            repairKits = value;
            return this;
        }

        /**
         * @param value offene Levelaufstiege
         * @return dieser Bauplan
         */
        public Entrance pendingLevelUps(int value) {
            pendingLevelUps = value;
            return this;
        }

        /**
         * @param share Anteil der höchsten Integrität, grösser als 0 und höchstens 1
         * @return dieser Bauplan
         */
        public Entrance health(double share) {
            healthShare = share;
            return this;
        }

        /**
         * Legt den Eingang in einen bestimmten Raum.
         *
         * @param depthValue Raumposition ab 0
         * @param branchValue Abzweig
         * @return dieser Bauplan
         */
        public Entrance at(int depthValue, int branchValue) {
            depth = depthValue;
            branch = branchValue;
            return this;
        }

        /**
         * Legt den Eingang in den ersten Raum dieses Zyklus, der die Bedingung erfüllt.
         *
         * @param wanted Bedingung an den Raum
         * @return dieser Bauplan
         * @throws IllegalStateException wenn der Zyklus keinen solchen Raum enthält
         */
        public Entrance inRoom(Predicate<RoomPlan> wanted) {
            var generator = new RoomGenerator(SEED, cycle, pressure);
            for (int d = 0; d < RoomGenerator.ROOM_COUNT; d++)
                for (RoomPlan room : generator.choices(d))
                    if (wanted.test(room)) return at(room.depth(), room.branch());
            throw new IllegalStateException("Kein passender Raum in Zyklus " + cycle);
        }

        /**
         * Legt den Eingang in den ersten Raum dieser Art.
         *
         * @param kind Raumart
         * @return dieser Bauplan
         */
        public Entrance inKind(RoomPlan.Kind kind) {
            return inRoom(room -> room.kind() == kind);
        }

        /**
         * Legt den Eingang in den ersten friedlichen Raum (er gilt beim Betreten als gesichert),
         * dessen Routenwahl einen Raum mit der Bedingung anbietet.
         *
         * @param wanted Bedingung an einen der nächsten Räume
         * @return dieser Bauplan
         * @throws IllegalStateException wenn der Zyklus keine solche Stelle enthält
         */
        public Entrance beforeRoom(Predicate<RoomPlan> wanted) {
            var generator = new RoomGenerator(SEED, cycle, pressure);
            return inRoom(
                    room ->
                            !room.hostile()
                                    && room.depth() + 1 < RoomGenerator.ROOM_COUNT
                                    && generator.choices(room.depth() + 1).stream()
                                            .anyMatch(wanted));
        }

        /**
         * @return Raumeingang mit dem Weg über den jeweils ersten Abzweig bis zu diesem Raum
         */
        public RunCheckpoint build() {
            var route = new ArrayList<Integer>();
            for (int d = 0; d < depth; d++) route.add(0);
            route.add(branch);
            int weaponLevel = Math.min(Weapon.MAX_LEVEL, 2 + cycle * WEAPON_LEVELS_PER_CYCLE);
            double bonusHealth = ENTRANCE_BONUS_HEALTH * (1 + cycle);
            double maxHealth =
                    StatSheet.compute(diver, diver.weapon(), weaponLevel, items, bonusHealth)
                            .maxHealth();
            return new RunCheckpoint(
                    SEED,
                    cycle,
                    pressure,
                    depth,
                    branch,
                    diver,
                    diver.weapon(),
                    weaponLevel,
                    diver.module(),
                    false,
                    maxHealth * healthShare,
                    ENTRANCE_ENERGY,
                    salvage,
                    repairKits,
                    items,
                    0,
                    0,
                    route,
                    0,
                    false,
                    0,
                    0,
                    bonusHealth,
                    ENTRANCE_LEVEL + pendingLevelUps,
                    0,
                    pendingLevelUps);
        }
    }

    /**
     * @return Bauplan mit je einem Modul von acht Synergiepaaren; bietet eine Bergung oder ein
     *     Levelaufstieg den Partner an, zeigt die Karte den Hinweis auf die Synergie
     */
    public static Entrance halfSynergyEntrance() {
        return entrance()
                .item(Item.THRUSTER, 1)
                .item(Item.IGNITER, 1)
                .item(Item.LENS, 1)
                .item(Item.CRYO_COIL, 1)
                .item(Item.MAGNET, 1)
                .item(Item.PLATING, 1)
                .item(Item.NANITES, 1)
                .item(Item.BALLAST, 1);
    }

    /**
     * @return Bauplan beim ersten Wächter mit schwachem Build und fast ohne Integrität; ohne
     *     Eingaben unterliegt die Figur dort
     */
    public static Entrance doomedEntrance() {
        return entrance()
                .inKind(RoomPlan.Kind.BOSS)
                .health(DOOMED_HEALTH)
                .item(Item.SERVO, 2)
                .item(Item.LENS, 2)
                .item(Item.MAGNET, 1);
    }

    /**
     * @return Bauplan in der zweiten Runde, an dem ein ausgereiztes Modul und sein Partner beim
     *     Levelaufstieg die Evolution anbieten
     */
    public static Entrance evolutionEntrance() {
        return entrance()
                .cycle(1)
                .at(2, 0)
                .item(Item.ORBITAL, 6)
                .item(Item.AREA, 2)
                .item(Item.SERVO, 4)
                .item(Item.MEDICAL, 4);
    }

    /**
     * @return neuer Bauplan eines Raumeingangs
     */
    public static Entrance entrance() {
        return new Entrance();
    }

    /**
     * @return Bauplan mit einem starken Build aus häufigen und seltenen Modulen, zwei Synergien und
     *     einem ausgereizten Modul kurz vor der Evolution
     */
    public static Entrance strongEntrance() {
        return entrance()
                .item(Item.SERVO, 8)
                .item(Item.PLATING, 8)
                .item(Item.MEDICAL, 8)
                .item(Item.BALLAST, 2)
                .item(Item.NANITES, 5)
                .item(Item.RECOVERY, 3)
                .item(Item.SHIELD_CELL, 5)
                .item(Item.LENS, 6)
                .item(Item.ORBITAL, 6)
                .item(Item.SECOND_HEART, 1);
    }

    /**
     * @return Bauplan mit so vielen verschiedenen Modulen, dass das Raster der Ausrüstung eine
     *     zweite Zeile braucht
     */
    public static Entrance crowdedEntrance() {
        var entrance = entrance();
        for (Item item : Item.lootable().subList(0, CROWDED_ITEMS)) entrance.item(item, 1);
        return entrance;
    }

    // ---------------------------------------------------------------------------------------------
    // Simulation
    // ---------------------------------------------------------------------------------------------

    /**
     * Lässt den Testspieler kämpfen, bis der Raum gesichert oder der Tauchgang zu Ende ist. Die
     * Schritte laufen wie im Spiel über den Anwendungsdienst.
     *
     * @param service Anwendungsdienst mit laufendem Tauchgang
     * @param expected Phase, in der der Kampf enden muss
     * @throws IllegalStateException wenn der Kampf anders oder gar nicht endet
     */
    public static void fight(GameService service, GameRun.Phase expected) {
        simulate(service, true, expected);
    }

    /**
     * Lässt die Figur ohne Eingaben stehen, bis der Raum gesichert oder der Tauchgang zu Ende ist.
     *
     * @param service Anwendungsdienst mit laufendem Tauchgang
     * @param expected Phase, in der das Abwarten enden muss
     * @throws IllegalStateException wenn es anders oder gar nicht endet
     */
    public static void idle(GameService service, GameRun.Phase expected) {
        simulate(service, false, expected);
    }

    private static void simulate(GameService service, boolean piloted, GameRun.Phase expected) {
        GameRun run = service.run();
        long limit = Math.round(FIGHT_SECONDS * Replay.STEPS_PER_SECOND);
        for (long step = 0; step < limit && run.view().phase() == GameRun.Phase.RUNNING; step++) {
            InputFrame input = piloted ? CampaignPilot.input(run) : InputFrame.NONE;
            service.step(Replay.STEP_SECONDS, input);
            run.drainEvents();
        }
        if (run.view().phase() != expected)
            throw new IllegalStateException(
                    "Ausgangslage nicht erreicht: erwartet "
                            + expected
                            + ", ist "
                            + run.view().phase());
    }
}
