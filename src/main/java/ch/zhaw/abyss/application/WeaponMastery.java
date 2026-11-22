package ch.zhaw.abyss.application;

/**
 * Rechnet die Meisterschaftserfahrung einer Waffe in Stufe und Fortschritt zur nächsten Stufe um.
 *
 * <p>Die Zahl der Stufen entspricht {@link ch.zhaw.abyss.domain.MetaBonus#MAX_MASTERY}; nichts im
 * Code prüft das.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Information Expert (kennt die Schwellen der Meisterschaft), Mitspieler {@link Career}.
 */
final class WeaponMastery {
    /** Kumulierte Meisterschaftserfahrung, ab der Stufe 1 bis 10 erreicht ist. */
    private static final long[] LEVEL_THRESHOLDS_XP = {
        150, 400, 800, 1400, 2200, 3200, 4500, 6000, 8000, 10500
    };

    /** Nur statische Funktionen, keine Exemplare. */
    private WeaponMastery() {}

    /**
     * Liefert die Stufe zu gesammelter Meisterschaftserfahrung.
     *
     * @param xp Meisterschaftserfahrung einer Waffe
     * @return Meisterschaftsstufe 0 bis 10
     */
    static int levelFor(long xp) {
        int level = 0;
        while (level < LEVEL_THRESHOLDS_XP.length && xp >= LEVEL_THRESHOLDS_XP[level]) level++;
        return level;
    }

    /**
     * Liefert den Fortschritt innerhalb der erreichten Stufe.
     *
     * @param xp Meisterschaftserfahrung einer Waffe
     * @return Anteil 0 bis 1 zur nächsten Meisterschaftsstufe, 1 auf der Höchststufe
     */
    static double progress(long xp) {
        int level = levelFor(xp);
        if (level >= LEVEL_THRESHOLDS_XP.length) return 1;
        long from = level == 0 ? 0 : LEVEL_THRESHOLDS_XP[level - 1];
        return (xp - from) / (double) (LEVEL_THRESHOLDS_XP[level] - from);
    }
}
