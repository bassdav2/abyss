package ch.zhaw.abyss.application;

import java.util.List;

/**
 * Wählbare Stelle des Aussehens: Schlüssel der Kennung, Anzeigename und Zahl der Optionen.
 *
 * <p>Es gibt genau vier geteilte Exemplare als Konstanten; es entsteht nie ein weiteres.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Information Expert (Kennungsschema des Aussehens an einer Stelle), Mitspieler {@link
 * Cosmetics}, {@link UnlockCatalog}.
 *
 * @param key Schlüssel in der Kennung {@code cosmetic:<key>:<index>}
 * @param title angezeigter Name der Stelle
 * @param options Zahl der Optionen; die ersten {@value Cosmetics#FREE_OPTIONS} sind frei
 */
public record CosmeticSlot(String key, String title, int options) {
    /** Anzugfarbe. */
    public static final CosmeticSlot SUIT = new CosmeticSlot("suit", "Anzugfarbe", Cosmetics.SUITS);

    /** Helmform. */
    public static final CosmeticSlot HELMET =
            new CosmeticSlot("helmet", "Helmform", Cosmetics.HELMETS);

    /** Visierfarbe. */
    public static final CosmeticSlot VISOR =
            new CosmeticSlot("visor", "Visierfarbe", Cosmetics.VISORS);

    /** Metallton. */
    public static final CosmeticSlot TRIM = new CosmeticSlot("trim", "Metallton", Cosmetics.TRIMS);

    /** Alle Stellen in Katalogfolge. */
    public static final List<CosmeticSlot> ALL = List.of(SUIT, HELMET, VISOR, TRIM);

    /**
     * Liefert die Freischalt-Kennung einer Option dieser Stelle.
     *
     * @param index Index der Option ab 0
     * @return Kennung oder {@code null} für freie Optionen
     */
    public String unlockId(int index) {
        return Cosmetics.unlockId(key, index);
    }
}
