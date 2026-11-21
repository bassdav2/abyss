package ch.zhaw.abyss.application;

/**
 * Aussehen der Taucherfigur als vier Indizes in die Farb- und Formkataloge der Darstellung;
 * Spielregeln hängen nicht davon ab.
 *
 * <p>Nicht zuständig für Namen und Preise der Optionen ({@link CosmeticSlot}, {@link
 * UnlockCatalog}).
 *
 * @param suit Anzugfarbe
 * @param helmet Helmform
 * @param visor Visierfarbe
 * @param trim Metallton von Helm und Beschlägen
 */
public record Cosmetics(int suit, int helmet, int visor, int trim) {
    /** Anzahl Anzugfarben. */
    public static final int SUITS = 8;

    /** Anzahl Helmformen. */
    public static final int HELMETS = 4;

    /** Anzahl Visierfarben. */
    public static final int VISORS = 6;

    /** Anzahl Metalltöne. */
    public static final int TRIMS = 4;

    /** Optionen je Stelle, die von Beginn an frei sind ({@value}). */
    static final int FREE_OPTIONS = 2;

    /** Vorgabe: gelber Anzug, runder Stahlhelm, cyanfarbenes Visier, Metallton 1. */
    public static final Cosmetics DEFAULT = new Cosmetics(0, 0, 0, 1);

    /**
     * Prüft die Indizes.
     *
     * @throws IllegalArgumentException wenn ein Index ausserhalb seiner Stelle liegt
     */
    public Cosmetics {
        if (suit < 0
                || suit >= SUITS
                || helmet < 0
                || helmet >= HELMETS
                || visor < 0
                || visor >= VISORS
                || trim < 0
                || trim >= TRIMS) throw new IllegalArgumentException("Ungültiges Aussehen");
    }

    /**
     * Liefert die Freischalt-Kennung einer Option; die ersten {@value #FREE_OPTIONS} Optionen jeder
     * Stelle sind frei.
     *
     * @param category {@code suit}, {@code helmet}, {@code visor} oder {@code trim}
     * @param index Index der Option
     * @return Kennung im Freischaltkatalog oder {@code null} für freie Optionen
     */
    public static String unlockId(String category, int index) {
        return index < FREE_OPTIONS ? null : "cosmetic:" + category + ":" + index;
    }
}
