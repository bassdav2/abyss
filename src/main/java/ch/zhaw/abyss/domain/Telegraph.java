package ch.zhaw.abyss.domain;

/**
 * Sichtbare Vorwarnung eines Angriffs. Die Domäne beschreibt nur Form und Lage; die Darstellung
 * entscheidet über Farben und Animation.
 *
 * <p>Die vier Zahlen bedeuten je Form etwas anderes; die Belegung steht an {@link Shape} und ist
 * Vertrag mit der Darstellung. Die Erzeuger {@link #aim}, {@link #floor}, {@link #circle}, {@link
 * #beam} und {@link #column} benennen sie. Ohne Aufrufer; sie bleiben als Ziel für die Verhalten,
 * die ihre Vorwarnungen heute noch über den Konstruktor anlegen.
 *
 * @param shape Form der Warnung
 * @param x1 erste Zahl in Welteinheiten: Ursprung, ein Ende oder Mitte, je nach Form
 * @param y1 zweite Zahl in Welteinheiten: Höhe des Ursprungs, der Fläche oder der Mitte
 * @param x2 dritte Zahl in Welteinheiten: Zielpunkt, anderes Ende, Radius, Länge oder halbe Breite
 * @param y2 vierte Zahl in Welteinheiten: Höhe des Zielpunkts oder Dicke; sonst ohne Bedeutung
 */
public record Telegraph(Shape shape, double x1, double y1, double x2, double y2) {
    /** Formen von Vorwarnungen. */
    public enum Shape {
        /** Zielstrahl von Schütze zu Ziel: Ursprung (x1, y1), Zielpunkt (x2, y2). */
        AIM,
        /** Bodenzone zwischen x1 und x2 auf Höhe y1 (bis 0: Raumboden); y2 ohne Bedeutung. */
        FLOOR,
        /** Kreisfläche um (x1, y1) mit Radius x2; y2 ist 0. */
        CIRCLE,
        /**
         * Horizontaler Strahl über die gesamte Raumbreite auf Höhe y1; x1 ist 0, x2 die Länge und
         * y2 die Dicke.
         */
        BEAM,
        /** Senkrechte Einschlagsäule bei x1 mit halber Breite x2; y1 und y2 sind 0. */
        COLUMN
    }

    /**
     * Erzeugt einen Zielstrahl von der Mündung des Schützen zum Ziel.
     *
     * @param fromX Ursprung des Strahls, x in Welteinheiten
     * @param fromY Ursprung des Strahls, y in Welteinheiten
     * @param toX Zielpunkt, x in Welteinheiten
     * @param toY Zielpunkt, y in Welteinheiten
     * @return Vorwarnung der Form {@link Shape#AIM}
     */
    static Telegraph aim(double fromX, double fromY, double toX, double toY) {
        return new Telegraph(Shape.AIM, fromX, fromY, toX, toY);
    }

    /**
     * Erzeugt eine Bodenzone zwischen zwei Stellen. Die Reihenfolge der beiden Enden ist frei.
     *
     * @param fromX ein Ende der Zone, x in Welteinheiten
     * @param surfaceY Höhe der Fläche, auf der die Zone liegt, in Welteinheiten; Werte bis 0 stehen
     *     für den Raumboden
     * @param toX anderes Ende der Zone, x in Welteinheiten
     * @param y2 Wert der Komponente {@code y2}; für die Form ohne Bedeutung und unverändert
     *     abgelegt, weil die Verhalten hier teils die Fusshöhe des Gegners, teils 0 eintragen
     * @return Vorwarnung der Form {@link Shape#FLOOR}
     */
    static Telegraph floor(double fromX, double surfaceY, double toX, double y2) {
        return new Telegraph(Shape.FLOOR, fromX, surfaceY, toX, y2);
    }

    /**
     * Erzeugt eine Kreisfläche.
     *
     * @param centerX Mittelpunkt, x in Welteinheiten
     * @param centerY Mittelpunkt, y in Welteinheiten
     * @param radius Radius in Welteinheiten
     * @return Vorwarnung der Form {@link Shape#CIRCLE}
     */
    static Telegraph circle(double centerX, double centerY, double radius) {
        return new Telegraph(Shape.CIRCLE, centerX, centerY, radius, 0);
    }

    /**
     * Erzeugt einen waagrechten Strahl, der am linken Raumrand beginnt.
     *
     * @param centerY Höhe der Strahlmitte in Welteinheiten
     * @param length Länge des Strahls in Welteinheiten, in der Regel die Raumbreite
     * @param thickness Dicke des Strahls in Welteinheiten
     * @return Vorwarnung der Form {@link Shape#BEAM}
     */
    static Telegraph beam(double centerY, double length, double thickness) {
        return new Telegraph(Shape.BEAM, 0, centerY, length, thickness);
    }

    /**
     * Erzeugt eine senkrechte Einschlagsäule über die ganze Raumhöhe.
     *
     * @param centerX Mitte der Säule, x in Welteinheiten
     * @param halfWidth halbe Breite der Säule in Welteinheiten
     * @return Vorwarnung der Form {@link Shape#COLUMN}
     */
    static Telegraph column(double centerX, double halfWidth) {
        return new Telegraph(Shape.COLUMN, centerX, 0, halfWidth, 0);
    }
}
