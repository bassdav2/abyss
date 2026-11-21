package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt die Schwarmkontingente je Welle eines Raums aus einem eigenen Strom, der für alle Wellen
 * des Raums derselbe bleibt.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link SectorProfile}.
 */
final class HordeGenerator {
    /** Obergrenze der Schwarmgegner pro Welle. */
    static final int MAX_HORDE = 4000;

    /** Schwarmgegner je Welle im allerersten Raum. */
    private static final int FIRST_ROOM_HORDE = 3;

    /** Wachstum des Schwarmkontingents je weitere Welle als Anteil. */
    private static final double HORDE_GROWTH_PER_WAVE = .25;

    /** Grundmenge der Schwärme in Kampfräumen. */
    private static final int COMBAT_HORDE_BASE = 3;

    /** Zusätzliche Schwarmmenge je erreichter Raumposition. */
    private static final double COMBAT_HORDE_PER_REACH = 1.6;

    /** Grundmenge der Schwärme in Wächterräumen. */
    private static final int BOSS_HORDE_BASE = 5;

    /** Zusätzliche Schwarmmenge im Wächterraum je Sektion. */
    private static final int BOSS_HORDE_PER_SECTOR = 5;

    /** Zusätzliche Schwarmmenge im Wächterraum je Zyklus. */
    private static final int BOSS_HORDE_PER_CYCLE = 4;

    /** Schwarmfaktor schwer bewachter Räume im Endgame. */
    private static final double ELITE_ENDGAME_HORDE_FACTOR = 1.25;

    /** Schwarmfaktor schwer bewachter Räume vor dem Endgame. */
    private static final double ELITE_HORDE_FACTOR = 1.5;

    /** Schwarmfaktor bei Alarm. */
    private static final double ALARM_HORDE_FACTOR = 1.5;

    /** Schwarmfaktor bei Hüllenbruch. */
    private static final double BREACH_HORDE_FACTOR = .6;

    /** Schwarmfaktor der Bedrohung Flut. */
    private static final int FLOOD_HORDE_FACTOR = 3;

    /** Schwarmfaktor der Bedrohung Kolosse. */
    private static final double COLOSSUS_HORDE_FACTOR = .35;

    /** Schwarmfaktor der Bedrohung Brutnester. */
    private static final double NESTS_HORDE_FACTOR = .5;

    /** Zusätzlicher Schwarmvervielfacher je Druckstufe. */
    private static final double HORDE_SCALE_PER_PRESSURE = .4;

    /** Kleinster Streufaktor eines Schwarmanteils. */
    private static final double SPLIT_SPREAD_MIN_FACTOR = .85;

    /** Streubreite eines Schwarmanteils. */
    private static final double SPLIT_SPREAD_SHARE = .3;

    /** Zyklus ab 0. */
    private final int cycle;

    /** Druckstufe ab 0. */
    private final int pressure;

    /**
     * @param cycle Zyklus ab 0
     * @param pressure Druckstufe ab 0
     */
    HordeGenerator(int cycle, int pressure) {
        this.cycle = cycle;
        this.pressure = pressure;
    }

    /**
     * Schwarmkontingente je Welle. Sie wachsen mit Raumtiefe, Zyklus und Druckstufe: früh begleiten
     * eine Handvoll Milben die Patrouille, im Endgame strömen hunderte Gegner nach. Eigener
     * Zufallsstrom, damit die übrigen Raumdaten unverändert bleiben.
     */
    List<List<RoomPlan.Horde>> hordes(
            RoomContext context,
            int waveCount,
            RoomCondition condition,
            Threat threat,
            Random random) {
        var result = new ArrayList<List<RoomPlan.Horde>>();
        // Über die Zyklen zählt die Tiefe weiter; die Eskalation übernimmt das Wachstum.
        int reach =
                Math.min(cycle * RouteMap.ROOM_COUNT + context.depth(), RouteMap.ROOM_COUNT - 1);
        double scale = hordeScale() * Escalation.surge(context.escalation());
        for (int wave = 0; wave < waveCount; wave++) {
            double base = hordeBase(context, reach, condition, threat);
            boolean boss =
                    context.kind() == RoomPlan.Kind.BOSS || context.kind() == RoomPlan.Kind.BRIDGE;
            int total =
                    context.depth() == 0 && cycle == 0
                            ? FIRST_ROOM_HORDE
                            : (int)
                                    Math.min(
                                            MAX_HORDE,
                                            Math.round(
                                                    base
                                                            * (boss ? hordeScale() : scale)
                                                            * (1 + wave * HORDE_GROWTH_PER_WAVE)));
            result.add(total <= 0 ? List.of() : split(context, threat, total, random));
        }
        return result;
    }

    /**
     * @param context Eckdaten des Raums
     * @param reach erreichte Raumposition über alle Zyklen, höchstens die letzte Position
     * @param condition Raumzustand
     * @param threat Bedrohung
     * @return Grundmenge der Schwarmgegner einer Welle vor Skalierung und Wachstum
     */
    private double hordeBase(
            RoomContext context, int reach, RoomCondition condition, Threat threat) {
        double base =
                switch (context.kind()) {
                    case COMBAT, ELITE -> COMBAT_HORDE_BASE + reach * COMBAT_HORDE_PER_REACH;
                    case BOSS, BRIDGE ->
                            context.sector() == 0 && cycle == 0
                                    ? 0
                                    : BOSS_HORDE_BASE
                                            + BOSS_HORDE_PER_SECTOR * context.sector()
                                            + BOSS_HORDE_PER_CYCLE * cycle;
                    default -> 0;
                };
        if (context.kind() == RoomPlan.Kind.ELITE)
            base *= context.escalation() > 0 ? ELITE_ENDGAME_HORDE_FACTOR : ELITE_HORDE_FACTOR;
        if (condition == RoomCondition.ALARM) base *= ALARM_HORDE_FACTOR;
        if (condition == RoomCondition.BREACH) base *= BREACH_HORDE_FACTOR;
        base *=
                switch (threat) {
                    case FLOOD -> FLOOD_HORDE_FACTOR;
                    case COLOSSUS -> COLOSSUS_HORDE_FACTOR;
                    case NESTS -> NESTS_HORDE_FACTOR;
                    default -> 1;
                };
        return base;
    }

    /**
     * Ohne Aufrufer ausserhalb; paketintern wie bisher.
     *
     * @return Vervielfacher der Schwarmgrösse aus der Druckstufe, ab 1
     */
    double hordeScale() {
        return 1 + HORDE_SCALE_PER_PRESSURE * pressure;
    }

    /**
     * Wählt die Schwarmmischung nach Bedrohung, Endgame oder Sektion und teilt die Gesamtzahl auf.
     *
     * @param context Eckdaten des Raums
     * @param threat Bedrohung
     * @param total Schwarmgegner der Welle, positiv
     * @param random Strom der Schwärme, einer für alle Wellen des Raums
     * @return Kontingente je Art, ohne leere
     */
    private static List<RoomPlan.Horde> split(
            RoomContext context, Threat threat, int total, Random random) {
        EnemyKind[] kinds;
        double[] share;
        if (threat == Threat.SKY) {
            kinds =
                    new EnemyKind[] {
                        EnemyKind.GLOWFISH, EnemyKind.NANODRONE, EnemyKind.LANCER, EnemyKind.PRISM
                    };
            share = new double[] {.3, .3, .2, .2};
        } else if (threat == Threat.BARRAGE) {
            kinds =
                    new EnemyKind[] {
                        EnemyKind.SPITTER, EnemyKind.PRISM, EnemyKind.MITE, EnemyKind.FUSE
                    };
            share = new double[] {.35, .3, .2, .15};
        } else if (threat == Threat.ARMORED) {
            kinds = new EnemyKind[] {EnemyKind.CRAB, EnemyKind.MITE, EnemyKind.SPITTER};
            share = new double[] {.3, .4, .3};
        } else if (threat == Threat.FLOOD) {
            kinds = new EnemyKind[] {EnemyKind.MITE, EnemyKind.FUSE, EnemyKind.GLOWFISH};
            share = new double[] {.5, .25, .25};
        } else if (context.escalation() > 0) {
            // Im Endgame mischt der Abgrund alle Schwärme: acht Arten, acht Angriffe.
            kinds =
                    new EnemyKind[] {
                        EnemyKind.MITE,
                        EnemyKind.NANODRONE,
                        EnemyKind.GLOWFISH,
                        EnemyKind.FUSE,
                        EnemyKind.SPITTER,
                        EnemyKind.CRAB,
                        EnemyKind.LANCER,
                        EnemyKind.PRISM
                    };
            share = new double[] {.17, .14, .12, .13, .12, .11, .11, .10};
        } else {
            var profile = SectorProfile.of(context.sector());
            kinds = profile.swarmKinds(context.depth());
            share = profile.swarmShares(context.depth());
        }
        return distribute(kinds, share, total, random);
    }

    /**
     * Teilt die Gesamtzahl nach Anteilen auf die Arten auf. Zieht je Art ausser der letzten genau
     * einen Wert; die letzte Art bekommt den Rest.
     */
    private static List<RoomPlan.Horde> distribute(
            EnemyKind[] kinds, double[] share, int total, Random random) {
        var result = new ArrayList<RoomPlan.Horde>();
        int left = total;
        for (int i = 0; i < kinds.length; i++) {
            int count =
                    i == kinds.length - 1
                            ? left
                            : Math.min(
                                    left,
                                    (int)
                                            Math.round(
                                                    total
                                                            * share[i]
                                                            * (SPLIT_SPREAD_MIN_FACTOR
                                                                    + random.nextDouble()
                                                                            * SPLIT_SPREAD_SHARE)));
            left -= count;
            if (count > 0) result.add(new RoomPlan.Horde(kinds[i], count));
        }
        return result;
    }
}
