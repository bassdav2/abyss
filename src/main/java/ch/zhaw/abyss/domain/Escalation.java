package ch.zhaw.abyss.domain;

/**
 * Rechnet die Formeln der Eskalationsstufe im Endgame: Stufe eines Raums, Schwarmvervielfacher und
 * Höchstzahl fest platzierter Gegner.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomGenerator}.
 * Zustandslos.
 */
final class Escalation {
    static final int START_DEPTH = 19;

    /** Höchstzahl fest platzierter Gegner pro Welle; Schwärme kommen zusätzlich. */
    static final int MAX_CORE = 10;

    private Escalation() {}

    static int level(int cycle, int depth) {
        return Math.max(0, cycle * RouteMap.ROOM_COUNT + depth - START_DEPTH + 1);
    }

    static double surge(int escalation) {
        return 1 + .22 * escalation + .007 * escalation * escalation;
    }

    static int maxCore(int escalation) {
        return Math.min(26, MAX_CORE + Math.max(0, escalation - 2) / 2);
    }
}
