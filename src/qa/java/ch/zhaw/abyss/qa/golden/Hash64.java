package ch.zhaw.abyss.qa.golden;

/**
 * Reihenfolgeempfindlicher 64-Bit-Hash für die Sollwerte der Golden-Master-Tests. Jeder Wert wird
 * als {@code long} eingemischt (FNV-1a über ganze Werte statt Bytes, danach Nachmischen der oberen
 * Bits). Der Hash ist kein Schutz gegen Absicht, sondern ein Fingerabdruck: Er ändert sich, sobald
 * ein einziges Bit eines Werts oder die Reihenfolge zweier Werte anders ist.
 *
 * <p>Regeln für Aufrufer: Gleitkommazahlen gehen mit ihrem rohen Bitmuster ein, Aufzählungen mit
 * ihrer Ordnungszahl ({@link #ordinal(Enum)}), Mengen und Abbildungen nur in fester Reihenfolge.
 * Textformen von Records ({@code toString()}) gehören nie in einen Hash, weil darin Namen aus dem
 * Code stehen.
 */
public final class Hash64 {
    /** Startwert des FNV-1a-Verfahrens für 64 Bit. */
    private static final long OFFSET_BASIS = 0xcbf29ce484222325L;

    /** Multiplikator des FNV-1a-Verfahrens für 64 Bit. */
    private static final long PRIME = 0x100000001b3L;

    /**
     * Verschiebung in Bit, mit der die oberen Bits nach jedem Wert in die unteren gemischt werden.
     */
    private static final int MIX_SHIFT = 29;

    /** Ersatzwert für {@code null}; als Länge oder Ordnungszahl kommt er sonst nie vor. */
    private static final long NULL_MARK = -1;

    /** Wert für {@code true}. */
    private static final long TRUE_MARK = 1;

    /** Wert für {@code false}; bewusst nicht 0, damit ein fehlender Wert auffällt. */
    private static final long FALSE_MARK = 2;

    /** Anzahl Hexadezimalziffern eines 64-Bit-Werts. */
    private static final int HEX_DIGITS = 16;

    private long state = OFFSET_BASIS;

    /** Erzeugt einen leeren Hash mit dem festen Startwert. */
    public Hash64() {}

    /**
     * Mischt eine ganze Zahl ein.
     *
     * @param value Wert
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 add(long value) {
        state ^= value;
        state *= PRIME;
        state ^= state >>> MIX_SHIFT;
        return this;
    }

    /**
     * Mischt eine ganze Zahl ein; gleichwertig zu {@link #add(long)} mit demselben Wert.
     *
     * @param value Wert
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 add(int value) {
        return add((long) value);
    }

    /**
     * Mischt einen Wahrheitswert ein.
     *
     * @param value Wert
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 add(boolean value) {
        return add(value ? TRUE_MARK : FALSE_MARK);
    }

    /**
     * Mischt eine Gleitkommazahl mit ihrem rohen Bitmuster ein. {@code 0.0} und {@code -0.0} sowie
     * verschiedene NaN-Muster ergeben verschiedene Hashes.
     *
     * @param value Wert
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 add(double value) {
        return add(Double.doubleToRawLongBits(value));
    }

    /**
     * Mischt einen Text Zeichen für Zeichen und danach seine Länge ein.
     *
     * @param text Text oder {@code null}
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 add(String text) {
        if (text == null) return add(NULL_MARK);
        for (int index = 0; index < text.length(); index++) add((long) text.charAt(index));
        return add((long) text.length());
    }

    /**
     * Mischt die Ordnungszahl einer Aufzählungskonstante ein. Das ist die Regel für Aufzählungen:
     * Die Ordnungszahl trägt Verhalten (Reihenfolgen, Tabellen, Ereignisbeträge), der Name nicht.
     *
     * @param constant Konstante oder {@code null}
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 ordinal(Enum<?> constant) {
        return add(constant == null ? NULL_MARK : constant.ordinal());
    }

    /**
     * Mischt den Namen einer Aufzählungskonstante ein. Nur dort verwenden, wo der Name selbst
     * Verhalten ist, etwa weil er in Spielständen oder als Ereignistext steht.
     *
     * @param constant Konstante oder {@code null}
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 name(Enum<?> constant) {
        return add(constant == null ? null : constant.name());
    }

    /**
     * Mischt ein Feld ganzer Zahlen und danach seine Länge ein, etwa die Pixel eines Bildes.
     *
     * @param values Werte oder {@code null}
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 add(int[] values) {
        if (values == null) return add(NULL_MARK);
        for (int value : values) add((long) value);
        return add((long) values.length);
    }

    /**
     * Mischt ein Feld von Gleitkommazahlen (rohe Bitmuster) und danach seine Länge ein, etwa die
     * Abtastwerte eines Tonpuffers.
     *
     * @param values Werte oder {@code null}
     * @return dieser Hash, für Aufrufketten
     */
    public Hash64 add(double[] values) {
        if (values == null) return add(NULL_MARK);
        for (double value : values) add(Double.doubleToRawLongBits(value));
        return add((long) values.length);
    }

    /**
     * @return aktueller Hashwert
     */
    public long value() {
        return state;
    }

    /**
     * @return aktueller Hashwert als 16 Hexadezimalziffern in Kleinbuchstaben
     */
    public String hex() {
        return hex(state);
    }

    /**
     * Formatiert einen 64-Bit-Wert so, wie er in Solldateien steht.
     *
     * @param value Wert, etwa ein Hash oder das Bitmuster einer Gleitkommazahl
     * @return 16 Hexadezimalziffern in Kleinbuchstaben
     */
    public static String hex(long value) {
        String digits = Long.toHexString(value);
        return "0".repeat(HEX_DIGITS - digits.length()) + digits;
    }

    /**
     * Formatiert das rohe Bitmuster einer Gleitkommazahl für Klartextzeilen.
     *
     * @param value Wert
     * @return 16 Hexadezimalziffern in Kleinbuchstaben
     */
    public static String bits(double value) {
        return hex(Double.doubleToRawLongBits(value));
    }
}
