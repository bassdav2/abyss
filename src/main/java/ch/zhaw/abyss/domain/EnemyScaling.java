package ch.zhaw.abyss.domain;

/**
 * Rechnet Stärke, Schaden und Höchstzahlen der Gegner aus Raumtiefe, Zyklus, Eskalation und
 * Druckstufe des Tauchgangs.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link ThreatRules}.
 */
final class EnemyScaling {
    /** Absolute Obergrenze gleichzeitig lebender Gegner. */
    static final int MAX_ALIVE = 1600;

    /** Schwarmgrenze im ersten Raum ohne Eskalation und Schwierigkeit, in Gegnern. */
    private static final int HORDE_CAP_BASE = 30;

    /** Zuwachs der Schwarmgrenze je Raum über alle Durchläufe, in Gegnern. */
    private static final double HORDE_CAP_PER_DEPTH = 4.4;

    /** Zuwachs der Schwarmgrenze je Eskalationsstufe, in Gegnern. */
    private static final int HORDE_CAP_PER_ESCALATION = 14;

    /** Zuwachs der Schwarmgrenze je Quadrat der Eskalationsstufe, in Gegnern. */
    private static final double HORDE_CAP_ESCALATION_CURVE = .35;

    /** Zuwachs der Schwarmgrenze je Stufe der Schwierigkeit, in Gegnern. */
    private static final int HORDE_CAP_PER_PRESSURE = 20;

    /** Höchstzahl lebender Milben je Brutnest, die keine Eskalation überschreitet. */
    private static final int HIVE_BROOD_MAX_COUNT = 14;

    /** Lebende Milben je Brutnest ohne Eskalation. */
    private static final int HIVE_BROOD_BASE_COUNT = 4;

    /** Eskalationsstufen, die je eine weitere Milbe je Brutnest erlauben (Ganzzahldivision). */
    private static final int ESCALATIONS_PER_EXTRA_BROOD = 6;

    /** Faktor, um den das Leben der Gegner je Raumposition wächst (1 = unverändert). */
    private static final double HEALTH_GROWTH_PER_DEPTH_FACTOR = 1.075;

    /** Obergrenze des Lebensfaktors aus den Durchläufen. */
    private static final int HEALTH_RUN_CYCLE_MAX_FACTOR = 400;

    /** Zuwachs des Lebensfaktors je Durchlauf. */
    private static final double HEALTH_PER_RUN_CYCLE = 3.5;

    /** Zuwachs des Lebensfaktors je Quadrat des Durchlaufs. */
    private static final double HEALTH_RUN_CYCLE_CURVE = 1.2;

    /** Mehr Leben je Stufe der Schwierigkeit, als Anteil (0 bis 1). */
    private static final double HEALTH_PER_PRESSURE_SHARE = .15;

    /** Mehr Leben fest platzierter Gegner je Eskalationsstufe, als Anteil (0 bis 1). */
    private static final double PLACED_HEALTH_PER_ESCALATION_SHARE = .05;

    /** Mehr Leben der Schwarmgegner je Eskalationsstufe, als Anteil (0 bis 1). */
    private static final double SWARM_HEALTH_PER_ESCALATION_SHARE = .015;

    /** Lebensfaktor der Bosse ohne Eskalation, bezogen auf das Grundleben der Gegner. */
    private static final double BOSS_HEALTH_BASE_FACTOR = 1.35;

    /** Zuwachs des Lebensfaktors der Bosse je Eskalationsstufe. */
    private static final double BOSS_HEALTH_PER_ESCALATION = .1;

    /** Zuwachs des Lebensfaktors der Bosse je Quadrat der Eskalationsstufe. */
    private static final double BOSS_HEALTH_ESCALATION_CURVE = .006;

    /** Eskalationsstufe, über der Bosse zusätzlich zulegen. */
    private static final int BOSS_DEEP_ESCALATION_START = 40;

    /** Beiwert des Tiefenfaktors der Bosse: Zuwachs je potenzierter Stufe über dem Beginn. */
    private static final double BOSS_DEEP_HEALTH_CURVE = .002;

    /** Exponent, mit dem die Stufen über dem Beginn in den Tiefenfaktor der Bosse eingehen. */
    private static final int BOSS_DEEP_GROWTH_EXPONENT = 2;

    /** Faktor, um den der Schaden der Gegner je Raumposition wächst (1 = unverändert). */
    private static final double DAMAGE_GROWTH_PER_DEPTH_FACTOR = 1.045;

    /** Obergrenze des Schadensfaktors aus den Durchläufen. */
    private static final int DAMAGE_RUN_CYCLE_MAX_FACTOR = 10;

    /** Zuwachs des Schadensfaktors je Durchlauf. */
    private static final double DAMAGE_PER_RUN_CYCLE = .7;

    /** Zuwachs des Schadensfaktors je Quadrat des Durchlaufs. */
    private static final double DAMAGE_RUN_CYCLE_CURVE = .1;

    /** Mehr Schaden je Eskalationsstufe, als Anteil (0 bis 1). */
    private static final double DAMAGE_PER_ESCALATION_SHARE = .02;

    /** Mehr Schaden je Stufe der Schwierigkeit, als Anteil (0 bis 1). */
    private static final double DAMAGE_PER_PRESSURE_SHARE = .1;

    /**
     * Schadensfaktor der Gegner, solange die Figur {@link Item#GREED} trägt; der Kartentext nennt
     * «Gegner +15 % Schaden».
     */
    private static final double GREED_DAMAGE_FACTOR = 1.15;

    /** Schadensfaktor der Gegner im Entdeckermodus. */
    private static final double EXPLORER_DAMAGE_FACTOR = .75;

    private final GameRun run;

    EnemyScaling(GameRun run) {
        this.run = run;
    }

    /**
     * @return Höchstzahl gleichzeitig lebender Gegner, bis zu der Schwärme nachströmen
     */
    int hordeCap() {
        int escalation = run.escalation();
        return (int)
                Math.min(
                        MAX_ALIVE,
                        HORDE_CAP_BASE
                                + HORDE_CAP_PER_DEPTH * run.globalDepth()
                                + HORDE_CAP_PER_ESCALATION * escalation
                                + HORDE_CAP_ESCALATION_CURVE * escalation * escalation
                                + HORDE_CAP_PER_PRESSURE * run.setup.pressure());
    }

    /**
     * @return Höchstzahl lebender Milben je Brutnest
     */
    int hiveBrood() {
        return Math.min(
                HIVE_BROOD_MAX_COUNT,
                HIVE_BROOD_BASE_COUNT + run.escalation() / ESCALATIONS_PER_EXTRA_BROOD);
    }

    double enemyHealth() {
        // Exponentiell mit der Raumtiefe, damit Gegner mit dem wachsenden Build Schritt halten.
        return Math.pow(HEALTH_GROWTH_PER_DEPTH_FACTOR, run.room().depth())
                * Math.min(
                        HEALTH_RUN_CYCLE_MAX_FACTOR,
                        1
                                + run.cycle() * HEALTH_PER_RUN_CYCLE
                                + run.cycle() * run.cycle() * HEALTH_RUN_CYCLE_CURVE)
                * (1 + run.setup.pressure() * HEALTH_PER_PRESSURE_SHARE);
    }

    /**
     * @return Stärke fest platzierter Gegner: im Endgame deutlich zäher als der Schwarm
     */
    double coreHealth() {
        return enemyHealth() * (1 + PLACED_HEALTH_PER_ESCALATION_SHARE * run.escalation());
    }

    /**
     * @return Stärke der Schwarmgegner; die Flutwelle halbiert sie
     */
    double swarmHealth() {
        return enemyHealth()
                * (1 + SWARM_HEALTH_PER_ESCALATION_SHARE * run.escalation())
                * run.threats.swarmHealthFactor();
    }

    /**
     * @return Stärke der Wächter; im Endgame deutlich zäher als der Rest
     */
    double bossHealth() {
        // Wächter halten lange genug, damit jede Phase und Mechanik zu sehen ist.
        int escalation = run.escalation();
        // Ganz tief wachsen perfekte Builds schneller als quadratisch: dort legen Wächter zu.
        double deepFactor =
                1
                        + BOSS_DEEP_HEALTH_CURVE
                                * Math.pow(
                                        Math.max(0, escalation - BOSS_DEEP_ESCALATION_START),
                                        BOSS_DEEP_GROWTH_EXPONENT);
        return enemyHealth()
                * (BOSS_HEALTH_BASE_FACTOR
                        + BOSS_HEALTH_PER_ESCALATION * escalation
                        + BOSS_HEALTH_ESCALATION_CURVE * escalation * escalation)
                * deepFactor;
    }

    double enemyDamage() {
        return Math.pow(DAMAGE_GROWTH_PER_DEPTH_FACTOR, run.room().depth())
                * Math.min(
                        DAMAGE_RUN_CYCLE_MAX_FACTOR,
                        1
                                + run.cycle() * DAMAGE_PER_RUN_CYCLE
                                + run.cycle() * run.cycle() * DAMAGE_RUN_CYCLE_CURVE)
                * (1 + DAMAGE_PER_ESCALATION_SHARE * run.escalation())
                * (1 + run.setup.pressure() * DAMAGE_PER_PRESSURE_SHARE)
                * (run.player.stacks(Item.GREED) > 0 ? GREED_DAMAGE_FACTOR : 1)
                * (run.player.explorer ? EXPLORER_DAMAGE_FACTOR : 1);
    }
}
