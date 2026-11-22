package ch.zhaw.abyss.application;

/**
 * Rechnet gesammelte Erfahrung in Rang und Fortschritt zum nächsten Rang um; gilt für das Konto und
 * für jede Klasse. Jeder Rang braucht {@value #RANK_UP_XP_PER_RANK} Erfahrung mehr als der vorige.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Information Expert (kennt Bedarf und Höchstwert der Ränge), Mitspieler {@link Career}.
 */
final class RankCurve {
    /** Erfahrung für den Aufstieg von Rang 0 auf Rang 1: {@value}. */
    private static final int BASE_RANK_UP_XP = 400;

    /** Mehrbedarf an Erfahrung für den Aufstieg je bereits erreichtem Rang. */
    private static final long RANK_UP_XP_PER_RANK = 150L;

    /** Höchster erreichbarer Rang: {@value}. */
    private static final int MAX_RANK = 9999;

    /** Nur statische Funktionen, keine Exemplare. */
    private RankCurve() {}

    /**
     * Liefert den Bedarf für den nächsten Aufstieg.
     *
     * @param rank aktueller Rang
     * @return Erfahrung vom Rang zum nächsten Rang
     */
    static long xpForRank(int rank) {
        return BASE_RANK_UP_XP + RANK_UP_XP_PER_RANK * rank;
    }

    /**
     * Liefert den Rang zu gesammelter Erfahrung.
     *
     * @param xp gesammelte Erfahrung
     * @return erreichter Rang, höchstens {@value #MAX_RANK}
     */
    static int rankFor(long xp) {
        return standing(xp).rank();
    }

    /**
     * Liefert den Fortschritt im erreichten Rang.
     *
     * @param xp gesammelte Erfahrung
     * @return Anteil 0 bis 1 auf dem Weg zum nächsten Rang
     */
    static double rankProgress(long xp) {
        Standing standing = standing(xp);
        return standing.xpIntoRank() / (double) standing.xpForNextRank();
    }

    /**
     * Zieht den Bedarf Rang für Rang von der Erfahrung ab, bis sie für den nächsten Aufstieg nicht
     * mehr reicht oder der Höchstrang erreicht ist.
     *
     * @param xp gesammelte Erfahrung
     * @return erreichter Rang mit der darin gesammelten Erfahrung und dem Bedarf zum nächsten Rang
     */
    private static Standing standing(long xp) {
        int rank = 0;
        long need = xpForRank(0);
        while (xp >= need && rank < MAX_RANK) {
            xp -= need;
            rank++;
            need = xpForRank(rank);
        }
        return new Standing(rank, xp, need);
    }

    /**
     * Stand auf der Rangkurve.
     *
     * @param rank erreichter Rang
     * @param xpIntoRank Erfahrung, die im erreichten Rang schon gesammelt ist
     * @param xpForNextRank Erfahrung vom erreichten Rang zum nächsten
     */
    private record Standing(int rank, long xpIntoRank, long xpForNextRank) {}
}
