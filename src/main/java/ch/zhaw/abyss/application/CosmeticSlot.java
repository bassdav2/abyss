package ch.zhaw.abyss.application;

import java.util.List;

/**
 * Wählbare Stelle des Aussehens: Schlüssel der Kennung, Anzeigename und Zahl der Optionen.
 *
 * <p>Muster: Information Expert (Kennungsschema des Aussehens an einer Stelle), Mitspieler {@link
 * Cosmetics}, {@link UnlockCatalog}.
 *
 * @param key Schlüssel in der Kennung {@code cosmetic:<key>:<index>}
 * @param title angezeigter Name der Stelle
 * @param options Zahl der Optionen
 */
record CosmeticSlot(String key, String title, int options) {
    /** Anzugfarbe. */
    static final CosmeticSlot SUIT = new CosmeticSlot("suit", "Anzugfarbe", Cosmetics.SUITS);

    /** Helmform. */
    static final CosmeticSlot HELMET = new CosmeticSlot("helmet", "Helmform", Cosmetics.HELMETS);

    /** Visierfarbe. */
    static final CosmeticSlot VISOR = new CosmeticSlot("visor", "Visierfarbe", Cosmetics.VISORS);

    /** Metallton. */
    static final CosmeticSlot TRIM = new CosmeticSlot("trim", "Metallton", Cosmetics.TRIMS);

    /** Alle Stellen in Katalogfolge. */
    static final List<CosmeticSlot> ALL = List.of(SUIT, HELMET, VISOR, TRIM);

    /**
     * Liefert die Freischalt-Kennung einer Option dieser Stelle.
     *
     * @param index Index der Option
     * @return Kennung oder {@code null} für freie Optionen
     */
    String unlockId(int index) {
        return Cosmetics.unlockId(key, index);
    }
}
