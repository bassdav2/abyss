package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Hält die Daten, die nur von der Sektion abhängen: Name, Kampfthemen, Notschaltereffekt, Wächter,
 * Bossraum, Gegnerauswahl, Schwarmmischung, Technikauswahl und Bossarena.
 *
 * <p>Datentabelle: eine Zeile je Sektion als Konstante, gewichtete Spalten als {@link
 * WeightedTable}. Die Zeilen sind feste Exemplare einer Klasse statt einer Aufzählung: Eine Sektion
 * ist im ganzen Modell ein Index, und die Zeilen werden nie aufgezählt, verglichen oder
 * gespeichert, sondern nur über {@link #of(int)} nachgeschlagen; jeder Index ausserhalb 0 bis 2
 * fällt dort auf die letzte Zeile. Zustandslos.
 */
final class SectorProfile {
    // Spaltenfolge: Name, Kampfthemen, Notschaltereffekt, Bossthema, Bosstext, Wächter, Wächter
    // ab dem zweiten Durchlauf, Gegnerauswahl, Gegnerauswahl vor Tiefe 2, Schwarmarten und
    // -anteile, dieselben vor Tiefe 3, Technikauswahl, Anlagen der Bossarena.

    /** Hecksektion (Sektorindex 0). */
    static final SectorProfile STERN =
            new SectorProfile(
                    "HECKSEKTION",
                    new RoomTheme[] {
                        RoomTheme.QUARTERS,
                        RoomTheme.CARGO,
                        RoomTheme.MESS,
                        RoomTheme.TORPEDO,
                        RoomTheme.BRIG,
                        RoomTheme.GALLEY,
                        RoomTheme.LAUNDRY
                    },
                    ConsoleEffect.TORPEDO_TUBE,
                    RoomTheme.BULKHEAD,
                    "Der Schottmeister: Weiche seinem Ansturm aus, dann nutze die Pause.",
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

    /** Maschinendeck (Sektorindex 1). */
    static final SectorProfile ENGINE_DECK =
            new SectorProfile(
                    "MASCHINENDECK",
                    new RoomTheme[] {
                        RoomTheme.ENGINE,
                        RoomTheme.COOLING,
                        RoomTheme.BALLAST,
                        RoomTheme.PUMPS,
                        RoomTheme.BOILER,
                        RoomTheme.GENERATOR
                    },
                    ConsoleEffect.STEAM_VALVE,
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

    /** Forschungsdeck (Sektorindex 2). */
    static final SectorProfile RESEARCH_DECK =
            new SectorProfile(
                    "FORSCHUNGSDECK",
                    new RoomTheme[] {
                        RoomTheme.LAB,
                        RoomTheme.GARDEN,
                        RoomTheme.MEDBAY,
                        RoomTheme.AQUARIUM,
                        RoomTheme.ARCHIVE,
                        RoomTheme.CRYO
                    },
                    ConsoleEffect.COLD_CHAMBER,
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

    // Der Bossraum dieser Sektion ist die Brücke; Bossthema und Bosstext dieser Zeile sind
    // unerreicht.

    /** Kommandodeck (Sektorindex 3 und jeder Index ausserhalb 0 bis 2). */
    static final SectorProfile COMMAND_DECK =
            new SectorProfile(
                    "KOMMANDODECK",
                    new RoomTheme[] {
                        RoomTheme.SECURITY,
                        RoomTheme.OBSERVATORY,
                        RoomTheme.COMMAND_HALL,
                        RoomTheme.SIGNAL,
                        RoomTheme.ARMORY,
                        RoomTheme.MAPROOM
                    },
                    ConsoleEffect.OVERLOAD,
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

    /** Raumposition, ab der die volle Gegnerauswahl gilt; davor die flache Auswahl. */
    private static final int FULL_CREW_DEPTH = 2;

    /** Raumposition, ab der die volle Schwarmmischung gilt; davor die flache Mischung. */
    private static final int FULL_SWARM_DEPTH = 3;

    /** Sektionsname in Grossbuchstaben. */
    private final String name;

    /** Reguläre Kampfthemen in Ziehreihenfolge ohne Boss- und Sonderräume; nie beschrieben. */
    private final RoomTheme[] combatThemes;

    /** Effekt der Notschalter dieser Sektion. */
    private final ConsoleEffect consoleEffect;

    /** Thema des Wächterraums. */
    private final RoomTheme bossTheme;

    /** Kurzbeschreibung des Wächterraums. */
    private final String bossDescription;

    /** Wächter im ersten Durchlauf. */
    private final EnemyKind boss;

    /** Wächter ab dem zweiten Durchlauf. */
    private final EnemyKind laterBoss;

    /** Gegnerauswahl ab {@link #FULL_CREW_DEPTH}. */
    private final WeightedTable<EnemyKind> crew;

    /** Gegnerauswahl vor {@link #FULL_CREW_DEPTH}. */
    private final WeightedTable<EnemyKind> shallowCrew;

    /** Schwarmarten ab {@link #FULL_SWARM_DEPTH}; nie beschrieben. */
    private final EnemyKind[] swarmKinds;

    /** Anteile der Schwarmarten (0 bis 1) ab {@link #FULL_SWARM_DEPTH}; nie beschrieben. */
    private final double[] swarmShares;

    /** Schwarmarten vor {@link #FULL_SWARM_DEPTH}; nie beschrieben. */
    private final EnemyKind[] shallowSwarmKinds;

    /** Anteile der Schwarmarten (0 bis 1) vor {@link #FULL_SWARM_DEPTH}; nie beschrieben. */
    private final double[] shallowSwarmShares;

    /** Auswahl der Raumtechnik in Kampfräumen. */
    private final WeightedTable<Fixture.Kind> fixtures;

    /** Feste Anlagen der Bossarena in Reihenfolge. */
    private final List<ArenaFixture> arena;

    /**
     * Fehlende Spalten für die flachen Räume ({@code null}) übernehmen die Werte der tiefen Räume.
     *
     * @param name Sektionsname in Grossbuchstaben
     * @param combatThemes reguläre Kampfthemen in Ziehreihenfolge
     * @param consoleEffect Effekt der Notschalter
     * @param bossTheme Thema des Wächterraums
     * @param bossDescription Kurzbeschreibung des Wächterraums
     * @param boss Wächter im ersten Durchlauf
     * @param laterBoss Wächter ab dem zweiten Durchlauf
     * @param crew volle Gegnerauswahl
     * @param shallowCrew flache Gegnerauswahl oder {@code null}
     * @param swarmKinds volle Schwarmarten
     * @param swarmShares Anteile der vollen Schwarmarten (0 bis 1)
     * @param shallowSwarmKinds flache Schwarmarten oder {@code null}
     * @param shallowSwarmShares Anteile der flachen Schwarmarten oder {@code null}
     * @param fixtures Auswahl der Raumtechnik
     * @param arena Anlagen der Bossarena
     */
    private SectorProfile(
            String name,
            RoomTheme[] combatThemes,
            ConsoleEffect consoleEffect,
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
        this.name = name;
        this.combatThemes = combatThemes;
        this.consoleEffect = consoleEffect;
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

    /**
     * Schlägt die Zeile einer Sektion nach; jeder Index ausserhalb 0 bis 2 fällt auf das
     * Kommandodeck.
     *
     * @param sector Sektorindex
     * @return Zeile der Sektion
     */
    static SectorProfile of(int sector) {
        return switch (sector) {
            case 0 -> STERN;
            case 1 -> ENGINE_DECK;
            case 2 -> RESEARCH_DECK;
            default -> COMMAND_DECK;
        };
    }

    /** Sektionsname in Grossbuchstaben. */
    String name() {
        return name;
    }

    /**
     * Liefert je Aufruf ein neues Array in Ziehreihenfolge; der Generator zieht daraus mit einem
     * Index.
     *
     * @return reguläre Kampfthemen der Sektion ohne Boss- und Sonderräume
     */
    RoomTheme[] combatThemes() {
        return combatThemes.clone();
    }

    /** Effekt der Notschalter dieser Sektion. */
    ConsoleEffect consoleEffect() {
        return consoleEffect;
    }

    /** Thema des Wächterraums. */
    RoomTheme bossTheme() {
        return bossTheme;
    }

    /** Kurzbeschreibung des Wächterraums. */
    String bossDescription() {
        return bossDescription;
    }

    /**
     * Liefert den Wächter der Sektion für einen Durchlauf.
     *
     * @param cycle Durchlauf ab 0
     * @return Wächter; auf dem Kommandodeck ab dem zweiten Durchlauf die Prismenkaiserin
     */
    EnemyKind boss(int cycle) {
        return cycle > 0 ? laterBoss : boss;
    }

    /**
     * Liefert die Gegnerauswahl für eine Raumposition.
     *
     * @param depth Raumposition ab 0, auch im Endgame die Position des aktuellen Raums
     * @return Gegnerauswahl für diese Position
     */
    WeightedTable<EnemyKind> crew(int depth) {
        return depth >= FULL_CREW_DEPTH ? crew : shallowCrew;
    }

    /**
     * Liefert die Schwarmarten für eine Raumposition.
     *
     * @param depth Raumposition ab 0
     * @return Schwarmarten für diese Position; der Aufrufer liest das Array nur
     */
    EnemyKind[] swarmKinds(int depth) {
        return depth >= FULL_SWARM_DEPTH ? swarmKinds : shallowSwarmKinds;
    }

    /**
     * Liefert die Anteile der Schwarmarten für eine Raumposition.
     *
     * @param depth Raumposition ab 0
     * @return Anteile der Schwarmarten (0 bis 1); der Aufrufer liest das Array nur
     */
    double[] swarmShares(int depth) {
        return depth >= FULL_SWARM_DEPTH ? swarmShares : shallowSwarmShares;
    }

    /** Auswahl der Raumtechnik in Kampfräumen. */
    WeightedTable<Fixture.Kind> fixtures() {
        return fixtures;
    }

    /** Feste Anlagen der Bossarena in Reihenfolge. */
    List<ArenaFixture> arena() {
        return arena;
    }
}
