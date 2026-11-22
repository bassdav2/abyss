package ch.zhaw.abyss.domain;

/**
 * Rechnet die Formeln der Eskalationsstufe im Endgame: Stufe eines Raums, Schwarmvervielfacher und
 * Höchstzahl fest platzierter Gegner.
 *
 * <p>Zustandslos.
 */
final class Escalation {
    /**
     * Raumposition ab 0, ab der im ersten Durchlauf die Eskalation einsetzt: {@value} (Raum 20).
     */
    static final int START_DEPTH = 19;

    /**
     * Grundwert der Höchstzahl fest platzierter Gegner pro Welle vor dem Zuschlag der Eskalation;
     * Schwärme kommen zusätzlich.
     */
    static final int MAX_CORE = 10;

    /** Linearer Zuwachs des Schwarmvervielfachers je Eskalationsstufe. */
    private static final double SURGE_PER_LEVEL = .22;

    /** Quadratischer Zuwachs des Schwarmvervielfachers je Eskalationsstufe. */
    private static final double SURGE_CURVE = .007;

    /** Obergrenze der Höchstzahl fest platzierter Gegner pro Welle: {@value}. */
    private static final int MAX_CORE_LIMIT = 26;

    /** Eskalationsstufen ohne Zuschlag auf die Höchstzahl fest platzierter Gegner. */
    private static final int MAX_CORE_GRACE_LEVELS = 2;

    /**
     * Eskalationsstufen je weiterem fest platziertem Gegner über dem Grundwert (Ganzzahldivision).
     */
    private static final int ESCALATIONS_PER_EXTRA_FIXED_ENEMY = 2;

    /** Keine Exemplare; nur statische Formeln. */
    private Escalation() {}

    /**
     * @param cycle Durchlauf ab 0
     * @param depth Raumposition ab 0
     * @return Eskalationsstufe ab 0: 0 bis Raum 19 des ersten Durchlaufs, danach +1 je Raum über
     *     alle Durchläufe
     */
    static int level(int cycle, int depth) {
        return Math.max(0, cycle * RouteMap.ROOM_COUNT + depth - START_DEPTH + 1);
    }

    /**
     * Schwarmvervielfacher; die Auswertung bleibt {@code (SURGE_CURVE * e) * e}.
     *
     * @param escalation Eskalationsstufe ab 0
     * @return Faktor ab 1
     */
    static double surge(int escalation) {
        return 1 + SURGE_PER_LEVEL * escalation + SURGE_CURVE * escalation * escalation;
    }

    /**
     * @param escalation Eskalationsstufe ab 0
     * @return Höchstzahl fest platzierter Gegner pro Welle, höchstens {@value #MAX_CORE_LIMIT}
     */
    static int maxCore(int escalation) {
        return Math.min(
                MAX_CORE_LIMIT,
                MAX_CORE
                        + Math.max(0, escalation - MAX_CORE_GRACE_LEVELS)
                                / ESCALATIONS_PER_EXTRA_FIXED_ENEMY);
    }
}
