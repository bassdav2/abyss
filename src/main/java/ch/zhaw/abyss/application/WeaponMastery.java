package ch.zhaw.abyss.application;

/**
 * Rechnet die Meisterschaftserfahrung einer Waffe in Stufe und Fortschritt zur nächsten Stufe um.
 *
 * <p>Muster: Information Expert (aus {@link Career} gelöst), Mitspieler {@link Career}.
 */
final class WeaponMastery {
    /** Kumulierte Meisterschaftserfahrung je Stufe 1 bis 10. */
    private static final long[] MASTERY = {
        150, 400, 800, 1400, 2200, 3200, 4500, 6000, 8000, 10500
    };

    private WeaponMastery() {}

    /**
     * @param value Meisterschaftserfahrung einer Waffe
     * @return Meisterschaftsstufe 0 bis 10
     */
    static int levelFor(long value) {
        int level = 0;
        while (level < MASTERY.length && value >= MASTERY[level]) level++;
        return level;
    }

    /**
     * @param value Meisterschaftserfahrung einer Waffe
     * @return Anteil 0 bis 1 zur nächsten Meisterschaftsstufe, 1 auf der Höchststufe
     */
    static double progress(long value) {
        int level = levelFor(value);
        if (level >= MASTERY.length) return 1;
        long from = level == 0 ? 0 : MASTERY[level - 1];
        return (value - from) / (double) (MASTERY[level] - from);
    }
}
