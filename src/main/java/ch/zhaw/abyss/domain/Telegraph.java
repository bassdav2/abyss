package ch.zhaw.abyss.domain;

/**
 * Sichtbare Vorwarnung eines Angriffs. Die Domäne beschreibt nur Form und Lage; die Darstellung
 * entscheidet über Farben und Animation.
 *
 * @param shape Form der Warnung
 * @param x1 Startpunkt oder linke Kante
 * @param y1 Startpunkt oder obere Kante
 * @param x2 Zielpunkt oder rechte Kante
 * @param y2 Zielpunkt oder untere Kante
 */
public record Telegraph(Shape shape, double x1, double y1, double x2, double y2) {
    /** Formen von Vorwarnungen. */
    public enum Shape {
        /** Zielstrahl von Schütze zu Ziel. */
        AIM,
        /** Bodenzone zwischen x1 und x2. */
        FLOOR,
        /** Kreisfläche um (x1, y1) mit Radius x2. */
        CIRCLE,
        /** Horizontaler Strahl über die gesamte Raumbreite auf Höhe y1. */
        BEAM,
        /** Senkrechte Einschlagsäule bei x1. */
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
