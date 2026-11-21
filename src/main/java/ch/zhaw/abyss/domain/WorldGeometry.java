package ch.zhaw.abyss.domain;

/**
 * Hält die Masse der Spielwelt und klemmt Werte in einen Bereich.
 *
 * <p>Die Klasse kennt keine andere Klasse der Domäne. Wer in der Domäne ein Weltmass braucht, liest
 * es hier; {@link GameRun} bietet dieselben Werte den bestehenden Nutzern unter seinem Namen an.
 */
public final class WorldGeometry {
    /** Breite eines Bildschirms in Welteinheiten. */
    public static final double VIEW_WIDTH = 1600;

    /** Höhe eines Raums in Welteinheiten. */
    public static final double HEIGHT = 900;

    /** Fusshöhe des Bodens: senkrechte Lage in Welteinheiten; die Achse wächst nach unten. */
    public static final double FLOOR = 620;

    private WorldGeometry() {}

    /**
     * Klemmt einen Wert in einen Bereich.
     *
     * <p>Bitgenau (V6): nicht durch {@link Math#clamp(double, double, double)} ersetzen. Liegt
     * {@code min} über {@code max}, liefert diese Methode {@code min} und wirft nicht.
     *
     * @param value Wert
     * @param min untere Grenze
     * @param max obere Grenze
     * @return {@code value}, nach oben auf {@code max} und danach nach unten auf {@code min}
     *     begrenzt
     */
    static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
