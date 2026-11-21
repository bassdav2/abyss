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

    private final double segment;
    private final int bend;

    Kinematics(double segment, int bend) {
        this.segment = segment;
        this.bend = bend;
    }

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
