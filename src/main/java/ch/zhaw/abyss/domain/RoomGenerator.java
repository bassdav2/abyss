package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt reproduzierbar den Raumplan jeder Position einer Route durch vier Sektionen mit je einem
 * Wächter. Seed, Zyklus und Druckstufe bestimmen Raumarten, Geometrie, Gegnerwellen und Kisten; der
 * Weg nach vorn existiert immer.
 *
 * <p>Nicht zuständig für den Aufbau der Route ({@link RouteMap}), die Ableitung der Zufallsströme
 * ({@link RoomStreams}) und die Formeln der Eskalation ({@link Escalation}).
 *
 * <p>Muster: Fassade (ruft die Schritte der Raumerzeugung ausgeschrieben in fester Folge),
 * Mitspieler {@link RoomContext}, {@link RoomDraft}, {@link SectorProfile}.
 */
public final class RoomGenerator {
    /** Anzahl Sektionen des Bootes; Wert aus {@link RouteMap#SECTORS}. */
    public static final int SECTORS = RouteMap.SECTORS;

    /** Räume pro Sektion; Wert aus {@link RouteMap#SECTOR_ROOMS}. */
    public static final int SECTOR_ROOMS = RouteMap.SECTOR_ROOMS;

    /** Gesamtzahl der Raumpositionen vom Heck bis zur Brücke. */
    public static final int ROOM_COUNT = RouteMap.ROOM_COUNT;

    /**
     * Raumindex, ab dem die Eskalation einsetzt: Raum 20 des ersten Zyklus. Ohne Aufrufer
     * ausserhalb; bleibt wegen der öffentlichen Schnittstelle.
     */
    public static final int ESCALATION_START = Escalation.START_DEPTH;

    /** Kennung des Hauptwegs, des kleinsten gültigen Abzweigs. */
    private static final int MAIN_BRANCH = 0;

    /** Kennung des Nebenabzweigs. */
    private static final int SIDE_BRANCH = 1;

    /** Höchstzahl wählbarer Räume an einer Position. */
    private static final int MAX_CHOICES = 2;

    /** Anzahl Darstellungsvarianten eines Raums. */
    private static final int VARIANT_COUNT = 4;

    /** Schrott einer Patrouille in der Hecksektion. */
    private static final int COMBAT_SALVAGE = 6;

    /** Zusätzlicher Schrott einer Patrouille je Sektion. */
    private static final int COMBAT_SALVAGE_PER_SECTOR = 2;

    /** Schrott eines schwer bewachten Raums in der Hecksektion. */
    private static final int ELITE_SALVAGE = 14;

    /** Zusätzlicher Schrott eines schwer bewachten Raums je Sektion. */
    private static final int ELITE_SALVAGE_PER_SECTOR = 3;

    /** Schrott eines Wächterraums. */
    private static final int BOSS_SALVAGE = 30;

    /** Schrott eines Versorgungsraums. */
    private static final int CACHE_SALVAGE = 10;

    /** Obergrenze eines Prozentzugs. */
    private static final int PERCENT = 100;

    /** Raumposition, ab der eine Schmugglerdrohne erscheinen kann. */
    private static final int SMUGGLER_MIN_DEPTH = 2;

    /** Chance einer Schmugglerdrohne in Prozent. */
    private static final int SMUGGLER_CHANCE_PERCENT = 14;

    /** Früheste Lage der Schmugglerdrohne als Anteil der Raumbreite. */
    private static final double SMUGGLER_X_SHARE = .55;

    /** Streuung der Schmugglerdrohne als Anteil der Raumbreite. */
    private static final double SMUGGLER_X_SPREAD_SHARE = .3;

    /** Flughöhe der Schmugglerdrohne über dem Boden in Welteinheiten. */
    private static final int SMUGGLER_HEIGHT = 190;

    /** Routen-Seed. */
    private final long seed;

    /** Zyklus ab 0. */
    private final int cycle;

    /** Druckstufe ab 0. */
    private final int pressure;

    /** Aufbau der Route für Seed und Zyklus. */
    private final RouteMap route;

    /** Schritt des Raumzustands. */
    private final ConditionRules conditionRules;

    /** Schritt der Bedrohung. */
    private final ThreatPicker threatPicker;

    /** Schritt der Schwarmkontingente. */
    private final HordeGenerator hordeGenerator;

    /** Schritt der Wellen fest platzierter Gegner. */
    private final WaveGenerator waveGenerator;

    /**
     * @param seed Routen-Seed
     * @param cycle Zyklus ab 0
     * @param pressure Druckstufe ab 0
     */
    public RoomGenerator(long seed, int cycle, int pressure) {
        this.seed = seed;
        this.cycle = cycle;
        this.pressure = pressure;
        this.route = new RouteMap(seed, cycle);
        this.conditionRules = new ConditionRules(cycle, pressure);
        this.threatPicker = new ThreatPicker(cycle, pressure);
        this.hordeGenerator = new HordeGenerator(cycle, pressure);
        this.waveGenerator = new WaveGenerator(cycle, pressure);
    }

    /**
     * Generator ohne Druckstufe.
     *
     * @param seed Routen-Seed
     * @param cycle Zyklus ab 0
     */
    public RoomGenerator(long seed, int cycle) {
        this(seed, cycle, 0);
    }

    /**
     * Eskalationsstufe eines Raums: 0 bis Raum 19 des ersten Zyklus, danach +1 je Raum über alle
     * Zyklen. Sie treibt Schwarmgrösse, Raumbreite, Wellen und Gegnermischung im Endgame.
     *
     * @param cycle Zyklus ab 0
     * @param depth Raumposition
     * @return Eskalationsstufe ab 0
     *     <p>Übergang: Leitet weiter an {@link Escalation#level(int, int)}.
     */
    public static int escalation(int cycle, int depth) {
        return Escalation.level(cycle, depth);
    }

    /**
     * Schwarmvervielfacher der Eskalation: anfangs ein deutlicher Sprung, danach quadratisch.
     *
     * @param escalation Eskalationsstufe
     * @return Faktor ab 1
     *     <p>Übergang: Leitet weiter an {@link Escalation#surge(int)}.
     */
    public static double surge(int escalation) {
        return Escalation.surge(escalation);
    }

    /**
     * Übergang: Leitet weiter an {@link Escalation#maxCore(int)}.
     *
     * @param escalation Eskalationsstufe
     * @return Höchstzahl fest platzierter Gegner pro Welle
     */
    public static int maxCore(int escalation) {
        return Escalation.maxCore(escalation);
    }

    /**
     * Übergang: Leitet weiter an {@link RouteMap#fixed(int)}.
     *
     * @param depth Raumposition
     * @return {@code true}, wenn es an dieser Position keine Wahl gibt
     */
    public static boolean fixed(int depth) {
        return RouteMap.fixed(depth);
    }

    /**
     * Übergang: Leitet weiter an {@link RouteMap#bossDepth(int)}.
     *
     * @param depth Raumposition
     * @return {@code true} für Sektorwächter und Brücke
     */
    public static boolean bossDepth(int depth) {
        return RouteMap.bossDepth(depth);
    }

    /**
     * Übergang: Leitet weiter an {@link RouteMap#workshopDepth(int)}.
     *
     * @param depth Raumposition
     * @return {@code true} für Werkstätten
     */
    public static boolean workshopDepth(int depth) {
        return RouteMap.workshopDepth(depth);
    }

    /**
     * @param depth Raumposition
     * @return wählbare Räume, einer oder zwei
     * @throws IllegalArgumentException bei einer Raumposition ausserhalb der Route
     */
    public List<RoomPlan> choices(int depth) {
        if (depth < 0 || depth >= ROOM_COUNT)
            throw new IllegalArgumentException("Ungültige Raumtiefe");
        var rooms = new ArrayList<RoomPlan>();
        for (int branch = 0; branch < (fixed(depth) ? 1 : MAX_CHOICES); branch++)
            rooms.add(room(depth, branch));
        return List.copyOf(rooms);
    }

    /**
     * Erzeugt einen Raum deterministisch. Die Schritte laufen in fester Folge; der Hauptstrom zieht
     * Thema, Breite, Stegvorlagen, Wellen, Gefahren, Kisten und zuletzt die Variante, jeder übrige
     * Schritt hat einen eigenen Strom aus {@link RoomStreams}.
     *
     * @param depth Raumposition
     * @param branch Abzweig
     * @return Raumplan
     * @throws IllegalArgumentException bei ungültiger Position oder einem Nebenabzweig an fester
     *     Position
     */
    public RoomPlan room(int depth, int branch) {
        if (depth < 0
                || depth >= ROOM_COUNT
                || branch < MAIN_BRANCH
                || branch > SIDE_BRANCH
                || branch == SIDE_BRANCH && fixed(depth))
            throw new IllegalArgumentException("Ungültiger Raum");
        var streams = new RoomStreams(seed, cycle, pressure, depth, branch);
        var random = streams.main();
        var context = RoomContext.create(route, cycle, depth, branch);
        var draft = new RoomDraft(context);
        draft.theme(theme(context, random));
        draft.layout(LayoutGenerator.layout(context, random, streams.skyDeck()));
        // Eigener Zufallsstrom, damit Raumzustände die übrigen Raumdaten nicht verschieben.
        var special = streams.condition();
        draft.condition(conditionRules.condition(context, special));
        draft.threat(threatPicker.threat(context, draft.condition(), streams.threat()));
        draft.waves(waveGenerator.waves(context, draft.layout(), random, draft.threat()));
        ObstaclePlacer.addPipeHazards(draft, random);
        draft.crates(ObstaclePlacer.crates(context.kind(), draft.layout(), random));
        draft.salvage(baseSalvage(context.kind(), context.sector()));
        var smuggler = streams.smuggler();
        addSmuggler(draft, smuggler);
        conditionRules.applyCondition(draft, special);
        return draft.build(
                random.nextInt(VARIANT_COUNT),
                description(context),
                FixturePlacer.fixtures(
                        context, draft.layout(), draft.hazards(), streams.fixtures()),
                hordeGenerator.hordes(
                        context,
                        draft.waves().size(),
                        draft.condition(),
                        draft.threat(),
                        streams.hordes()));
    }

    /**
     * @param kind Raumart
     * @param sector Sektorindex
     * @return Schrott beim Sichern vor dem Faktor des Raumzustands
     */
    private static int baseSalvage(RoomPlan.Kind kind, int sector) {
        return switch (kind) {
            case COMBAT -> COMBAT_SALVAGE + COMBAT_SALVAGE_PER_SECTOR * sector;
            case ELITE -> ELITE_SALVAGE + ELITE_SALVAGE_PER_SECTOR * sector;
            case BOSS, BRIDGE -> BOSS_SALVAGE;
            case CACHE -> CACHE_SALVAGE;
            default -> 0;
        };
    }

    /** Gelegentlich flieht eine Schmugglerdrohne mit Beute durch den Raum. */
    private static void addSmuggler(RoomDraft draft, Random smuggler) {
        var context = draft.context();
        if (context.kind() == RoomPlan.Kind.COMBAT
                && context.depth() >= SMUGGLER_MIN_DEPTH
                && draft.condition() != RoomCondition.BREACH
                && smuggler.nextInt(PERCENT) < SMUGGLER_CHANCE_PERCENT
                && !draft.waves().isEmpty()
                && draft.waves().getFirst().size() < maxCore(context.escalation())) {
            var first = new ArrayList<>(draft.waves().getFirst());
            first.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SMUGGLER,
                            Affix.NONE,
                            draft.layout().width()
                                    * (SMUGGLER_X_SHARE
                                            + smuggler.nextDouble() * SMUGGLER_X_SPREAD_SHARE),
                            GameRun.FLOOR - SMUGGLER_HEIGHT));
            var copy = new ArrayList<List<RoomPlan.Spawn>>(draft.waves());
            copy.set(0, first);
            draft.waves(copy);
        }
    }

    /** Wählt das Raumthema; zieht nur in Kampfräumen einen Wert aus dem Hauptstrom. */
    private static RoomTheme theme(RoomContext context, Random random) {
        return switch (context.kind()) {
            case WORKSHOP -> RoomTheme.WORKSHOP;
            case MERCHANT -> RoomTheme.MARKET;
            case SHRINE -> RoomTheme.SHRINE;
            case CACHE -> RoomTheme.STORAGE;
            case BRIDGE -> RoomTheme.BRIDGE;
            case BOSS -> SectorProfile.of(context.sector()).bossTheme();
            case COMBAT, ELITE -> {
                var themes = RoomTheme.combatThemes(context.sector());
                yield themes[random.nextInt(themes.length)];
            }
        };
    }

    /**
     * Ohne Aufrufer; bleibt wegen der öffentlichen Schnittstelle.
     *
     * @param sector Sektorindex
     * @return Wächter des Sektors im ersten Zyklus
     */
    public static EnemyKind boss(int sector) {
        return boss(sector, 0);
    }

    /**
     * Übergang: Leitet weiter an {@link SectorProfile#boss(int)}.
     *
     * @param sector Sektorindex
     * @param cycle Zyklus ab 0
     * @return Wächter des Sektors; auf der Brücke ab dem zweiten Zyklus die Prismenkaiserin
     */
    public static EnemyKind boss(int sector, int cycle) {
        return SectorProfile.of(sector).boss(cycle);
    }

    /** Kurzbeschreibung für die Routenwahl. */
    private static String description(RoomContext context) {
        return switch (context.kind()) {
            case COMBAT -> "Besiege alle Gegner, hol dir ein Upgrade und zerschlag Kisten.";
            case ELITE -> "Drei Patrouillen und ein Elitegegner. Seltene Beute und ein Kern.";
            case WORKSHOP -> "Gratis heilen, ein Upgrade, Medkits und eine stärkere Waffe.";
            case CACHE -> "Sicherer Umweg: Vorräte, Medkit und Schrott.";
            case MERCHANT -> "Eine Händlerin im Dunkeln. Upgrades gegen Schrott.";
            case SHRINE -> "Ein vergessener Schrein. Macht verlangt ein Opfer.";
            case BOSS -> SectorProfile.of(context.sector()).bossDescription();
            case BRIDGE ->
                    context.cycle() > 0
                            ? "Am Grund des Abgrunds wartet etwas Leuchtendes."
                            : "Die letzte Begegnung. Der Lotse erwartet dich.";
        };
    }
}
