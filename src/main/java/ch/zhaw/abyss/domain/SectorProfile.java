package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Hält die Raumdaten, die nur von der Sektion abhängen: Wächter, Bossraum, Gegnerauswahl,
 * Schwarmmischung, Technikauswahl und Bossarena.
 *
 * <p>Nicht zuständig für den Sektionsnamen ({@link RoomPlan#sectorName(int)}).
 *
 * <p>Muster: Datentabelle (eine Zeile je Sektion, Rückfall auf die letzte), Mitspieler {@link
 * RoomGenerator}.
 */
final class SectorProfile {
    // Spaltenfolge: Bossthema, Bosstext, Wächter, Wächter ab dem zweiten Zyklus, Gegnerauswahl,
    // Gegnerauswahl vor Tiefe 2, Schwarmarten und -anteile, dieselben vor Tiefe 3, Technikauswahl,
    // Anlagen der Bossarena.
    static final SectorProfile STERN =
            new SectorProfile(
                    RoomTheme.BULKHEAD,
                    "Der Schottmeister: Weiche seinem Ansturm aus, dann nutze die" + " Pause.",
                    EnemyKind.WARDEN,
                    EnemyKind.WARDEN,
                    new WeightedTable<>(
                            new EnemyKind[] {
                                EnemyKind.SCUTTLER,
                                EnemyKind.DRONE,
                                EnemyKind.SENTINEL,
                                EnemyKind.BOMBER
                            },
                            new int[] {5, 3, 2, 2}),
                    new WeightedTable<>(
                            new EnemyKind[] {
                                EnemyKind.SCUTTLER,
                                EnemyKind.DRONE,
                                EnemyKind.SENTINEL,
                                EnemyKind.BOMBER
                            },
                            new int[] {5, 3, 0, 0}),
                    new EnemyKind[] {EnemyKind.MITE, EnemyKind.FUSE},
                    new double[] {.88, .12},
                    new EnemyKind[] {EnemyKind.MITE},
                    new double[] {1},
                    new WeightedTable<>(
                            new Fixture.Kind[] {
                                Fixture.Kind.CONVEYOR, Fixture.Kind.CONSOLE, Fixture.Kind.PRESS
                            },
                            new int[] {3, 3, 1}),
                    List.of(
                            new ArenaFixture(Fixture.Kind.PRESS, .38, 1, -1),
                            new ArenaFixture(Fixture.Kind.PRESS, .66, 1, -2.2)));

    static final SectorProfile ENGINE_DECK =
            new SectorProfile(
                    RoomTheme.REACTOR,
                    "Der Reaktorkern: Springe über Wellen, lies seine Strahlen.",
                    EnemyKind.REACTOR,
                    EnemyKind.REACTOR,
                    new WeightedTable<>(
                            new EnemyKind[] {
                                EnemyKind.SCUTTLER,
                                EnemyKind.DRONE,
                                EnemyKind.BOMBER,
                                EnemyKind.WELDER,
                                EnemyKind.TURRET,
                                EnemyKind.MINELAYER,
                                EnemyKind.SENTINEL
                            },
                            new int[] {3, 3, 2, 3, 2, 2, 2}),
                    null,
                    new EnemyKind[] {
                        EnemyKind.MITE, EnemyKind.NANODRONE, EnemyKind.FUSE, EnemyKind.SPITTER
                    },
                    new double[] {.5, .25, .13, .12},
                    null,
                    null,
                    new WeightedTable<>(
                            new Fixture.Kind[] {
                                Fixture.Kind.VENT_PAD,
                                Fixture.Kind.FAN,
                                Fixture.Kind.PRESS,
                                Fixture.Kind.CONSOLE
                            },
                            new int[] {3, 2, 3, 2}),
                    List.of(
                            new ArenaFixture(Fixture.Kind.VENT_PAD, .38, 1, 0),
                            new ArenaFixture(Fixture.Kind.CONSOLE, .55, 1, 0),
                            new ArenaFixture(Fixture.Kind.VENT_PAD, .72, 1, 0)));

    static final SectorProfile RESEARCH_DECK =
            new SectorProfile(
                    RoomTheme.HATCHERY,
                    "Die Brutmutter: Etwas Grosses schwimmt hinter dem Glas.",
                    EnemyKind.BROOD,
                    EnemyKind.BROOD,
                    new WeightedTable<>(
                            new EnemyKind[] {
                                EnemyKind.JELLY,
                                EnemyKind.EEL,
                                EnemyKind.DRONE,
                                EnemyKind.SCUTTLER,
                                EnemyKind.SHIELDBEARER,
                                EnemyKind.TURRET,
                                EnemyKind.WELDER
                            },
                            new int[] {4, 3, 2, 2, 2, 1, 1}),
                    null,
                    new EnemyKind[] {
                        EnemyKind.GLOWFISH,
                        EnemyKind.MITE,
                        EnemyKind.SPITTER,
                        EnemyKind.CRAB,
                        EnemyKind.LANCER
                    },
                    new double[] {.4, .2, .14, .13, .13},
                    null,
                    null,
                    new WeightedTable<>(
                            new Fixture.Kind[] {
                                Fixture.Kind.VENT_PAD,
                                Fixture.Kind.CONSOLE,
                                Fixture.Kind.PRESS,
                                Fixture.Kind.CONVEYOR
                            },
                            new int[] {2, 3, 1, 1}),
                    List.of(
                            new ArenaFixture(Fixture.Kind.VENT_PAD, .38, 1, 0),
                            new ArenaFixture(Fixture.Kind.CONSOLE, .52, 1, 0),
                            new ArenaFixture(Fixture.Kind.VENT_PAD, .66, 1, 0)));

    // Der Bossraum dieser Sektion ist die Brücke; Bossthema und Bosstext sind unerreicht und
    // entsprechen dem bisherigen Rückfall.
    static final SectorProfile COMMAND_DECK =
            new SectorProfile(
                    RoomTheme.HATCHERY,
                    "Die Brutmutter: Etwas Grosses schwimmt hinter dem Glas.",
                    EnemyKind.CAPTAIN,
                    EnemyKind.EMPRESS,
                    new WeightedTable<>(
                            new EnemyKind[] {
                                EnemyKind.ENFORCER,
                                EnemyKind.SEEKER,
                                EnemyKind.SENTINEL,
                                EnemyKind.SHIELDBEARER,
                                EnemyKind.DRONE,
                                EnemyKind.TURRET,
                                EnemyKind.MINELAYER,
                                EnemyKind.BOMBER,
                                EnemyKind.WELDER
                            },
                            new int[] {4, 4, 2, 2, 1, 2, 1, 2, 1}),
                    null,
                    new EnemyKind[] {
                        EnemyKind.NANODRONE,
                        EnemyKind.MITE,
                        EnemyKind.GLOWFISH,
                        EnemyKind.LANCER,
                        EnemyKind.CRAB,
                        EnemyKind.PRISM,
                        EnemyKind.FUSE
                    },
                    new double[] {.25, .17, .1, .15, .12, .11, .1},
                    null,
                    null,
                    new WeightedTable<>(
                            new Fixture.Kind[] {
                                Fixture.Kind.LASER,
                                Fixture.Kind.CONSOLE,
                                Fixture.Kind.FAN,
                                Fixture.Kind.VENT_PAD
                            },
                            new int[] {4, 2, 2, 1}),
                    List.of(
                            new ArenaFixture(Fixture.Kind.CONSOLE, .36, 1, 0),
                            new ArenaFixture(Fixture.Kind.LASER, .5, 1, -1),
                            new ArenaFixture(Fixture.Kind.LASER, .72, 1, -3)));

    /**
     * Feste Anlage einer Bossarena.
     *
     * @param kind Anlagenart
     * @param widthShare Lage als Anteil der Raumbreite (0 bis 1)
     * @param direction Ausrichtung, 1 oder -1
     * @param start Startversatz des Takts in Sekunden
     */
    record ArenaFixture(Fixture.Kind kind, double widthShare, int direction, double start) {}

    private static final int FULL_CREW_DEPTH = 2;
    private static final int FULL_SWARM_DEPTH = 3;

    private final RoomTheme bossTheme;
    private final String bossDescription;
    private final EnemyKind boss;
    private final EnemyKind laterBoss;
    private final WeightedTable<EnemyKind> crew;
    private final WeightedTable<EnemyKind> shallowCrew;
    private final EnemyKind[] swarmKinds;
    private final double[] swarmShares;
    private final EnemyKind[] shallowSwarmKinds;
    private final double[] shallowSwarmShares;
    private final WeightedTable<Fixture.Kind> fixtures;
    private final List<ArenaFixture> arena;

    /** Fehlende Spalten für die flachen Räume übernehmen die Werte der tiefen Räume. */
    private SectorProfile(
            RoomTheme bossTheme,
            String bossDescription,
            EnemyKind boss,
            EnemyKind laterBoss,
            WeightedTable<EnemyKind> crew,
            WeightedTable<EnemyKind> shallowCrew,
            EnemyKind[] swarmKinds,
            double[] swarmShares,
            EnemyKind[] shallowSwarmKinds,
            double[] shallowSwarmShares,
            WeightedTable<Fixture.Kind> fixtures,
            List<ArenaFixture> arena) {
        this.bossTheme = bossTheme;
        this.bossDescription = bossDescription;
        this.boss = boss;
        this.laterBoss = laterBoss;
        this.crew = crew;
        this.shallowCrew = shallowCrew == null ? crew : shallowCrew;
        this.swarmKinds = swarmKinds;
        this.swarmShares = swarmShares;
        this.shallowSwarmKinds = shallowSwarmKinds == null ? swarmKinds : shallowSwarmKinds;
        this.shallowSwarmShares = shallowSwarmShares == null ? swarmShares : shallowSwarmShares;
        this.fixtures = fixtures;
        this.arena = arena;
    }

    static SectorProfile of(int sector) {
        return switch (sector) {
            case 0 -> STERN;
            case 1 -> ENGINE_DECK;
            case 2 -> RESEARCH_DECK;
            default -> COMMAND_DECK;
        };
    }

    RoomTheme bossTheme() {
        return bossTheme;
    }

    String bossDescription() {
        return bossDescription;
    }

    EnemyKind boss(int cycle) {
        return cycle > 0 ? laterBoss : boss;
    }

    WeightedTable<EnemyKind> crew(int depth) {
        return depth >= FULL_CREW_DEPTH ? crew : shallowCrew;
    }

    EnemyKind[] swarmKinds(int depth) {
        return depth >= FULL_SWARM_DEPTH ? swarmKinds : shallowSwarmKinds;
    }

    double[] swarmShares(int depth) {
        return depth >= FULL_SWARM_DEPTH ? swarmShares : shallowSwarmShares;
    }

    WeightedTable<Fixture.Kind> fixtures() {
        return fixtures;
    }

    List<ArenaFixture> arena() {
        return arena;
    }
}
