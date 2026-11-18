package ch.zhaw.abyss.domain;

/** Hält die Masse der Spielwelt und klemmt Werte in einen Bereich dieser Welt. */
public final class WorldGeometry {
    /** Breite eines Bildschirms in Welteinheiten. */
    public static final double VIEW_WIDTH = 1600;

    /** Höhe eines Raums in Welteinheiten. */
    public static final double HEIGHT = 900;

    /** Fusshöhe des Bodens. */
    public static final double FLOOR = 620;

    private WorldGeometry() {}

    static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
