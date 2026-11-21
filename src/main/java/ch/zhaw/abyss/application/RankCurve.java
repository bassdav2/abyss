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
        int rank = 0;
        long need = xpForRank(0);
        while (xp >= need && rank < 9999) {
            xp -= need;
            rank++;
            need = xpForRank(rank);
        }
        return rank;
    }

    /**
     * @param xp gesammelte Erfahrung
     * @return Anteil 0 bis 1 auf dem Weg zum nächsten Rang
     */
    static double rankProgress(long xp) {
        int rank = 0;
        long need = xpForRank(0);
        while (xp >= need && rank < 9999) {
            xp -= need;
            rank++;
            need = xpForRank(rank);
        }
        return xp / (double) need;
    }
}
