package ch.zhaw.abyss.ui.art;

/**
 * Zweigelenk-Kinematik eines Glieds der Taucherfigur: findet zu zwei Endpunkten das mittlere Gelenk
 * (Knie oder Ellbogen).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Pure Fabrication (aus {@link DiverArt} gelöst).
 */
final class Kinematics {
    /** Abstand der Endpunkte, unter dem sie als zusammenfallend gelten, in Pixeln. */
    private static final double COINCIDENT_DISTANCE_PX = .01;

    /** Länge jedes der beiden Segmente in Pixeln. */
    private final double segment;

    /** Beugerichtung des Gelenks: positiv nach vorn, negativ nach hinten. */
    private final int bend;

    /**
     * Legt ein Glied aus zwei gleich langen Segmenten an.
     *
     * @param segment Länge jedes Segments in Pixeln
     * @param bend Beugerichtung des Gelenks: 1 nach vorn, -1 nach hinten
     */
    Kinematics(double segment, int bend) {
        this.segment = segment;
        this.bend = bend;
    }

    /**
     * Berechnet das mittlere Gelenk zwischen zwei Endpunkten. Liegen die Endpunkte weiter als zwei
     * Segmente auseinander oder fallen sie zusammen, liegt das Gelenk in ihrer Mitte (gestrecktes
     * Glied).
     *
     * @param ax erster Endpunkt (Hüfte oder Schulter), Spalte in Pixeln
     * @param ay erster Endpunkt, Zeile in Pixeln
     * @param bx zweiter Endpunkt (Knöchel oder Hand), Spalte in Pixeln
     * @param by zweiter Endpunkt, Zeile in Pixeln
     * @return Gelenk als neues Array {@code {x, y}} in Pixeln
     */
    double[] joint(double ax, double ay, double bx, double by) {
        double dx = bx - ax, dy = by - ay, d = Math.hypot(dx, dy);
        double mx = (ax + bx) / 2, my = (ay + by) / 2;
        if (d >= segment * 2 || d < COINCIDENT_DISTANCE_PX) return new double[] {mx, my};
        double h = Math.sqrt(segment * segment - (d / 2) * (d / 2));
        double nx = -dy / d, ny = dx / d;
        if (nx * bend < 0) {
            nx = -nx;
            ny = -ny;
        }
        return new double[] {mx + nx * h, my + ny * h};
    }
}
