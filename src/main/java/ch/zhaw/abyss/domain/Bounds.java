package ch.zhaw.abyss.domain;

/**
 * Achsenparalleles Rechteck für Trefferzonen in Welteinheiten. Die linke obere Ecke liegt bei
 * ({@code x}, {@code y}); grössere y-Werte liegen weiter unten.
 *
 * @param x linke Kante in Welteinheiten
 * @param y obere Kante in Welteinheiten
 * @param width Breite in Welteinheiten
 * @param height Höhe in Welteinheiten
 */
public record Bounds(double x, double y, double width, double height) {
    /**
     * Prüft, ob sich zwei Rechtecke echt überlappen; blosses Berühren der Kanten zählt nicht.
     *
     * @param other anderes Rechteck
     * @return {@code true} bei Überlappung
     */
    public boolean intersects(Bounds other) {
        return x < other.x + other.width
                && x + width > other.x
                && y < other.y + other.height
                && y + height > other.y;
    }

    /**
     * Prüft, ob ein Punkt im Rechteck liegt; die Kanten zählen dazu. Im Spiel ohne Aufrufer;
     * Einstieg für die Tests ({@code TablesLimits}).
     *
     * @param px horizontale Position in Welteinheiten
     * @param py vertikale Position in Welteinheiten
     * @return {@code true}, wenn der Punkt im Rechteck oder auf seinem Rand liegt
     */
    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }
}
