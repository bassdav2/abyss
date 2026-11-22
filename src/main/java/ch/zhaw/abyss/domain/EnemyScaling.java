package ch.zhaw.abyss.domain;

/**
 * Rechnet Leben, Schaden und Höchstzahlen der Gegner aus Raumposition, Durchlauf, Eskalation und
 * Schwierigkeit des Tauchgangs.
 *
 * <p>Nicht zuständig für die Regeln der Bedrohungen: Den Faktor der Flutwelle liefert {@link
 * ThreatRules}, er geht als letzter Operand in das Leben der Schwarmgegner ein. Die Klasse zieht
 * keinen Zufall und ändert nichts am Tauchgang.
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

    /**
     * Tauchgang, dessen Stand in die Formeln eingeht; jeder Wert wird erst beim Rechnen gelesen.
     */
    private final GameRun run;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    EnemyScaling(GameRun run) {
        this.run = run;
    }

    /**
     * Rechnet die Schwarmgrenze des aktuellen Raums.
     *
     * @return Höchstzahl gleichzeitig lebender Gegner, bis zu der Schwärme nachströmen; höchstens
     *     {@link #MAX_ALIVE}
     */
    int hordeCap() {
        int escalation = run.view().escalation();
        return (int)
                Math.min(
                        MAX_ALIVE,
                        HORDE_CAP_BASE
                                + HORDE_CAP_PER_DEPTH * run.view().globalDepth()
                                + HORDE_CAP_PER_ESCALATION * escalation
                                + HORDE_CAP_ESCALATION_CURVE * escalation * escalation
                                + HORDE_CAP_PER_PRESSURE * run.setup.pressure());
    }

    /**
     * Rechnet, wie viele Milben ein Brutnest gleichzeitig am Leben hält.
     *
     * @return Höchstzahl lebender Milben je Brutnest
     */
    int hiveBrood() {
        return Math.min(
                HIVE_BROOD_MAX_COUNT,
                HIVE_BROOD_BASE_COUNT + run.view().escalation() / ESCALATIONS_PER_EXTRA_BROOD);
    }

    /**
     * Rechnet das Grundleben der Gegner aus Raumposition, Durchlauf und Schwierigkeit.
     *
     * @return Faktor auf das Leben der Gegnerart (1 = erster Raum im ersten Durchlauf ohne
     *     Schwierigkeit)
     */
    double enemyHealth() {
        // Exponentiell mit der Raumposition, damit Gegner mit dem wachsenden Build Schritt halten.
        return Math.pow(HEALTH_GROWTH_PER_DEPTH_FACTOR, run.view().room().depth())
                * Math.min(
                        HEALTH_RUN_CYCLE_MAX_FACTOR,
                        1
                                + run.view().cycle() * HEALTH_PER_RUN_CYCLE
                                + run.view().cycle() * run.view().cycle() * HEALTH_RUN_CYCLE_CURVE)
                * (1 + run.setup.pressure() * HEALTH_PER_PRESSURE_SHARE);
    }

    /**
     * Rechnet das Leben der fest platzierten Gegner einer Welle.
     *
     * @return Faktor auf das Leben der Gegnerart; wächst mit der Eskalation stärker als der des
     *     Schwarms
     */
    double coreHealth() {
        return enemyHealth() * (1 + PLACED_HEALTH_PER_ESCALATION_SHARE * run.view().escalation());
    }

    /**
     * Rechnet das Leben der Schwarmgegner.
     *
     * @return Faktor auf das Leben der Gegnerart; die Bedrohung Flutwelle senkt ihn ({@link
     *     ThreatRules#swarmHealthFactor()})
     */
    double swarmHealth() {
        return enemyHealth()
                * (1 + SWARM_HEALTH_PER_ESCALATION_SHARE * run.view().escalation())
                * run.threats.swarmHealthFactor();
    }

    /**
     * Rechnet das Leben der Bosse.
     *
     * @return Faktor auf das Leben der Gegnerart; wächst quadratisch mit der Eskalation und über
     *     Stufe {@value #BOSS_DEEP_ESCALATION_START} zusätzlich
     */
    double bossHealth() {
        // Bosse halten lange genug, damit jede Phase und Mechanik zu sehen ist.
        int escalation = run.view().escalation();
        // Ganz tief wachsen perfekte Builds schneller als quadratisch: dort legen Bosse zu.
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

    /**
     * Rechnet den Schaden der Gegner aus Raumposition, Durchlauf, Eskalation und Schwierigkeit,
     * dazu die Faktoren für {@link Item#GREED} und den Entdeckermodus.
     *
     * @return Faktor auf jeden Grundschaden eines Gegners (1 = erster Raum im ersten Durchlauf ohne
     *     Schwierigkeit, Gier und Entdeckermodus)
     */
    double enemyDamage() {
        return Math.pow(DAMAGE_GROWTH_PER_DEPTH_FACTOR, run.view().room().depth())
                * Math.min(
                        DAMAGE_RUN_CYCLE_MAX_FACTOR,
                        1
                                + run.view().cycle() * DAMAGE_PER_RUN_CYCLE
                                + run.view().cycle() * run.view().cycle() * DAMAGE_RUN_CYCLE_CURVE)
                * (1 + DAMAGE_PER_ESCALATION_SHARE * run.view().escalation())
                * (1 + run.setup.pressure() * DAMAGE_PER_PRESSURE_SHARE)
                * (run.player.build.stacks(Item.GREED) > 0 ? GREED_DAMAGE_FACTOR : 1)
                * (run.player.build.explorer ? EXPLORER_DAMAGE_FACTOR : 1);
    }
}
