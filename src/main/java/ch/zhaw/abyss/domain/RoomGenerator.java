package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt reproduzierbar den Raumplan jeder Position einer Route durch vier Sektionen mit je einem
 * Wächter. Seed, Durchlauf und Schwierigkeit bestimmen Raumarten, Geometrie, Gegnerwellen und
 * Kisten; der Weg nach vorn existiert immer.
 *
 * <p>Nicht zuständig für die einzelnen Schritte: Route ({@link RouteMap}), Zufallsströme ({@link
 * RoomStreams}), Eskalation ({@link Escalation}), Geometrie ({@link LayoutGenerator}), Raumzustand
 * ({@link ConditionRules}), Bedrohung ({@link ThreatPicker}), Wellen ({@link WaveGenerator}),
 * Hindernisse und Kisten ({@link ObstaclePlacer}), Schrott und Schmugglerdrohne ({@link
 * SalvagePlanner}), Raumtechnik ({@link FixturePlacer}) und Schwärme ({@link HordeGenerator}).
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
     * Raumindex, ab dem die Eskalation einsetzt: Raum 20 des ersten Durchlaufs. Einstieg für die
     * Tests ({@code TablesCatalogs}).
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

    /** Routen-Seed. */
    private final long seed;

    /** Durchlauf ab 0. */
    private final int cycle;

    /** Schwierigkeit ab 0. */
    private final int pressure;

    /** Aufbau der Route für Seed und Durchlauf. */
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
     * Generator für eine Route; legt die Schritte mit Durchlauf und Schwierigkeit an. Zieht nicht.
     *
     * @param seed Routen-Seed
     * @param cycle Durchlauf ab 0
     * @param pressure Schwierigkeit ab 0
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
     * Generator mit Schwierigkeit 0.
     *
     * @param seed Routen-Seed
     * @param cycle Durchlauf ab 0
     */
    public RoomGenerator(long seed, int cycle) {
        this(seed, cycle, 0);
    }

    /**
     * Eskalationsstufe eines Raums: 0 bis Raum 19 des ersten Durchlaufs, danach +1 je Raum über
     * alle Durchläufe. Sie treibt Schwarmgrösse, Raumbreite, Wellen und Gegnermischung im Endgame.
     * Siehe {@link Escalation#level(int, int)}.
     *
     * @param cycle Durchlauf ab 0
     * @param depth Raumposition
     * @return Eskalationsstufe ab 0
     */
    public static int escalation(int cycle, int depth) {
        return Escalation.level(cycle, depth);
    }

    /**
     * Schwarmvervielfacher der Eskalation: anfangs ein deutlicher Sprung, danach quadratisch. Siehe
     * {@link Escalation#surge(int)}. Einstieg für die Tests ({@code EndgameTest}, {@code
     * ScalingGolden}, {@code ContentCatalog}).
     *
     * @param escalation Eskalationsstufe
     * @return Faktor ab 1
     */
    public static double surge(int escalation) {
        return Escalation.surge(escalation);
    }

    /**
     * Höchstzahl fest platzierter Gegner pro Welle in einer Eskalationsstufe. Siehe {@link
     * Escalation#maxFixedEnemies(int)}. Einstieg für die Tests ({@code RoomGeneratorTest}, {@code
     * ScalingGolden}).
     *
     * @param escalation Eskalationsstufe
     * @return Höchstzahl fest platzierter Gegner pro Welle
     */
    public static int maxCore(int escalation) {
        return Escalation.maxFixedEnemies(escalation);
    }

    /**
     * Ob eine Raumposition keine Wahl zwischen zwei Räumen lässt: Start, Wächterraum, Werkstatt und
     * Brücke. Siehe {@link RouteMap#fixed(int)}.
     *
     * @param depth Raumposition
     * @return {@code true}, wenn es an dieser Position keine Wahl gibt
     */
    public static boolean fixed(int depth) {
        return RouteMap.fixed(depth);
    }

    /**
     * Ob an einer Raumposition ein Wächter wartet. Siehe {@link RouteMap#bossDepth(int)}.
     *
     * @param depth Raumposition
     * @return {@code true} für Wächterräume und Brücke
     */
    public static boolean bossDepth(int depth) {
        return RouteMap.bossDepth(depth);
    }

    /**
     * Ob an einer Raumposition eine Werkstatt liegt. Siehe {@link RouteMap#workshopDepth(int)}.
     * Einstieg für die Tests ({@code PlanGolden}).
     *
     * @param depth Raumposition
     * @return {@code true} für Werkstätten
     */
    public static boolean workshopDepth(int depth) {
        return RouteMap.workshopDepth(depth);
    }

    /**
     * Erzeugt die wählbaren Räume einer Position, je Abzweig mit eigenen Strömen.
     *
     * @param depth Raumposition
     * @return wählbare Räume, einer oder zwei
     * @throws IllegalArgumentException bei einer Raumposition ausserhalb der Route
     */
    public List<RoomPlan> choices(int depth) {
        if (depth < 0 || depth >= ROOM_COUNT)
            throw new IllegalArgumentException("Ungültige Raumtiefe");
        var rooms = new ArrayList<RoomPlan>();
        for (int branch = 0; branch < (RouteMap.fixed(depth) ? 1 : MAX_CHOICES); branch++)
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
                || branch == SIDE_BRANCH && RouteMap.fixed(depth))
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
        draft.salvage(SalvagePlanner.baseSalvage(context.kind(), context.sector()));
        var smuggler = streams.smuggler();
        SalvagePlanner.addSmuggler(draft, smuggler);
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
     * Wählt das Raumthema; zieht nur in Kampfräumen einen Wert aus dem Hauptstrom, als ersten Zug
     * des Raums.
     *
     * @param context Eckdaten des Raums
     * @param random Hauptstrom
     * @return Raumthema
     */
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
     * Wächter einer Sektion im ersten Durchlauf. Einstieg für die Tests ({@code PlanGolden}).
     *
     * @param sector Sektorindex
     * @return Wächter des Sektors im ersten Durchlauf
     */
    public static EnemyKind boss(int sector) {
        return boss(sector, 0);
    }

    /**
     * Wächter einer Sektion in einem Durchlauf. Siehe {@link SectorProfile#boss(int)}. Einstieg für
     * die Tests ({@code PlanGolden}).
     *
     * @param sector Sektorindex
     * @param cycle Durchlauf ab 0
     * @return Wächter des Sektors; auf der Brücke ab dem zweiten Durchlauf die Prismenkaiserin
     */
    public static EnemyKind boss(int sector, int cycle) {
        return SectorProfile.of(sector).boss(cycle);
    }

    /**
     * Kurzbeschreibung für die Routenwahl; zieht nicht.
     *
     * @param context Eckdaten des Raums
     * @return Spieltext der Raumart, für Arena und Brücke nach Sektion und Durchlauf
     */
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
