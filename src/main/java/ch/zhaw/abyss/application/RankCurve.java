package ch.zhaw.abyss.application;

/**
 * Rechnet gesammelte Erfahrung in Rang und Fortschritt zum nächsten Rang um.
 *
 * <p>Muster: Information Expert (aus {@link Career} gelöst), Mitspieler {@link Career}.
 */
final class RankCurve {
    private RankCurve() {}

    /**
     * @param rank aktueller Rang
     * @return Erfahrung vom Rang zum nächsten Rang
     */
    static long xpForRank(int rank) {
        return 400 + 150L * rank;
    }

    /**
     * @param xp gesammelte Erfahrung
     * @return erreichter Rang
     */
    static int rankFor(long xp) {
        return standing(xp).rank();
    }

    /**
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
        while (xp >= need && rank < 9999) {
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
