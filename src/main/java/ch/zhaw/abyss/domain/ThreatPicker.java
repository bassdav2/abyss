package ch.zhaw.abyss.domain;

import java.util.Random;

/**
 * Wählt die Bedrohung eines Kampfraums aus dem eigenen Strom der Bedrohung.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomContext}.
 * Zustandslos.
 */
final class ThreatPicker {
    /** Höchste Chance einer Bedrohung im Endgame in Prozent. */
    private static final int THREAT_CHANCE_MAX_PERCENT = 90;

    /** Grundchance einer Bedrohung im Endgame in Prozent. */
    private static final int ENDGAME_THREAT_CHANCE_PERCENT = 55;

    /** Zusätzliche Chance einer Bedrohung je Eskalationsstufe in Prozentpunkten. */
    private static final int ENDGAME_THREAT_CHANCE_PER_LEVEL = 2;

    /** Grundchance einer Bedrohung vor dem Endgame in Prozent. */
    private static final int THREAT_CHANCE_PERCENT = 12;

    /** Zusätzliche Chance einer Bedrohung je Sektion in Prozentpunkten. */
    private static final int THREAT_CHANCE_PER_SECTOR = 9;

    /** Zusätzliche Chance einer Bedrohung je Schwierigkeitsstufe in Prozentpunkten. */
    private static final int THREAT_CHANCE_PER_PRESSURE = 3;

    /** Durchlauf ab 0. */
    private final int cycle;

    /** Schwierigkeit ab 0. */
    private final int pressure;

    /**
     * @param cycle Durchlauf ab 0
     * @param pressure Schwierigkeit ab 0
     */
    ThreatPicker(int cycle, int pressure) {
        this.cycle = cycle;
        this.pressure = pressure;
    }

    /**
     * Wählt die Bedrohung eines Kampfraums. Im ersten Durchlauf selten und erst ab dem
     * Maschinendeck, im Endgame fast immer. Frühe Rückgaben ziehen nicht, sonst erst ein
     * Prozentzug, dann die Auswahl.
     *
     * @param context Eckdaten des Raums
     * @param condition bereits gewählter Raumzustand; ein Hüllenbruch schliesst eine Bedrohung aus
     * @param random Strom der Bedrohung
     * @return Bedrohung, {@link Threat#NONE} ohne Bedrohung
     */
    Threat threat(RoomContext context, RoomCondition condition, Random random) {
        if (context.kind() != RoomPlan.Kind.COMBAT && context.kind() != RoomPlan.Kind.ELITE)
            return Threat.NONE;
        // Ohne Wahl keine Prüfung: feste Räume und Hüllenbrüche bleiben frei.
        if (cycle == 0 && context.depth() < RouteMap.SECTOR_ROOMS
                || RouteMap.fixed(context.depth())
                || condition == RoomCondition.BREACH) return Threat.NONE;
        int chance =
                context.escalation() > 0
                        ? Math.min(
                                THREAT_CHANCE_MAX_PERCENT,
                                ENDGAME_THREAT_CHANCE_PERCENT
                                        + ENDGAME_THREAT_CHANCE_PER_LEVEL * context.escalation())
                        : THREAT_CHANCE_PERCENT
                                + THREAT_CHANCE_PER_SECTOR * context.sector()
                                + THREAT_CHANCE_PER_PRESSURE * pressure;
        if (random.nextInt(RoomStreams.PERCENT) >= chance) return Threat.NONE;
        var options = Threat.values();
        return options[1 + random.nextInt(options.length - 1)];
    }
}
