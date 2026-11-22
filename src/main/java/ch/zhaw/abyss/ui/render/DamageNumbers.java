package ch.zhaw.abyss.ui.render;

/**
 * Kürzt Schadenszahlen für die schwebende Anzeige über einem Treffer.
 *
 * <p>Nicht zuständig für Lage, Farbe und Dauer der Anzeige; die bestimmt {@link HitFeedback}.
 */
final class DamageNumbers {
    /** Betrag, ab dem die Schadenszahl in Millionen erscheint. */
    private static final int MILLION = 1_000_000;

    /** {@link #MILLION} als Gleitkommazahl; Teiler der Millionenanzeige. */
    private static final double MILLION_D = MILLION;

    /** Betrag, ab dem die Schadenszahl in Tausendern erscheint. */
    private static final int THOUSANDS_FROM = 10_000;

    /** Teiler der Tausenderanzeige. */
    private static final int THOUSAND = 1000;

    private DamageNumbers() {}

    /**
     * Kürzt eine Schadenszahl: ab zehntausend mit K, ab einer Million mit M und einer
     * Nachkommastelle im Format der Standardsprache der JVM.
     *
     * @param amount Schaden, wird gerundet
     * @return Anzeigetext der Zahl
     */
    static String number(double amount) {
        long value = Math.round(amount);
        if (value >= MILLION) return String.format("%.1fM", value / MILLION_D);
        if (value >= THOUSANDS_FROM) return (value / THOUSAND) + "K";
        return Long.toString(value);
    }
}
