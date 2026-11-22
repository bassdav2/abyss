package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Begehbare Geometrie eines Raums: Breite, Boden und Laufstege. Hintergrundgrafik ist keine
 * Kollisionsgeometrie; nur diese Daten entscheiden über Stehen, Fallen und Landen.
 *
 * @param width Raumbreite in Welteinheiten; ein Bildschirm entspricht 1600 Einheiten
 * @param platforms einseitig begehbare Laufstege; die Liste wird unveränderlich kopiert
 * @param rewardX Position der Beutekapsel beziehungsweise der Händlerin in Welteinheiten
 */
public record RoomLayout(double width, List<Platform> platforms, double rewardX) {
    /** Innerer Abstand zu den Schotten, den keine Figur überschreitet. */
    public static final double WALL = 44;

    /** Grösste Raumbreite in Bildschirmbreiten. */
    private static final int MAX_WIDTH_IN_VIEWS = 4;

    /** Abstand des Ausgangsschotts zum rechten Raumende in Welteinheiten. */
    private static final int EXIT_INSET = 90;

    /**
     * Höhe in Welteinheiten, um die eine Fläche über der Fusshöhe liegen darf und trotzdem zählt.
     */
    private static final double SURFACE_TOLERANCE = .5;

    /**
     * Prüft Breite, Lage der Beute und Plattformlage.
     *
     * @throws IllegalArgumentException bei einer Breite unter einem oder über {@value
     *     #MAX_WIDTH_IN_VIEWS} Bildschirmen, bei Beute ausserhalb der Schotten oder bei einem Steg
     *     ausserhalb des Raums oder auf Bodenhöhe
     */
    public RoomLayout {
        platforms = List.copyOf(platforms);
        if (width < WorldGeometry.VIEW_WIDTH
                || width > MAX_WIDTH_IN_VIEWS * WorldGeometry.VIEW_WIDTH)
            throw new IllegalArgumentException("Ungültige Raumbreite");
        if (rewardX < WALL || rewardX > width - WALL)
            throw new IllegalArgumentException("Beute liegt ausserhalb des Raums");
        for (Platform platform : platforms)
            if (platform.x() < 0 || platform.right() > width || platform.y() >= WorldGeometry.FLOOR)
                throw new IllegalArgumentException("Plattform liegt ausserhalb des Raums");
    }

    /**
     * @return x-Position des rechten Ausgangsschotts in Welteinheiten
     */
    public double exitX() {
        return width - EXIT_INSET;
    }

    /**
     * Liefert die Standhöhe direkt unter einer Position.
     *
     * @param x horizontale Position in Welteinheiten
     * @param fromY aktuelle Fusshöhe in Welteinheiten; nur tiefere Flächen zählen, mit einer
     *     Toleranz von {@value #SURFACE_TOLERANCE}
     * @return nächste Fläche unter der Position, mindestens der Boden
     */
    public double surfaceBelow(double x, double fromY) {
        double best = WorldGeometry.FLOOR;
        for (Platform platform : platforms)
            if (platform.covers(x)
                    && platform.y() >= fromY - SURFACE_TOLERANCE
                    && platform.y() < best) best = platform.y();
        return best;
    }
}
