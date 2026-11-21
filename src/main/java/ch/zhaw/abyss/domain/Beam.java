package ch.zhaw.abyss.domain;

/**
 * Ein Lichtstrahl als Strecke, etwa der Sonnentanz der Prismenkaiserin. Die Domäne legt Lage und
 * Zustand fest; Treffer prüft die Bossstrategie, die Darstellung zeichnet ihn.
 *
 * @param x1 Ursprung x in Welteinheiten
 * @param y1 Ursprung y in Welteinheiten
 * @param x2 Ende x in Welteinheiten
 * @param y2 Ende y in Welteinheiten
 * @param width Breite der Trefferzone in Welteinheiten
 * @param live {@code false} während der Vorwarnung, {@code true} sobald er schadet
 * @param hue Farbton 0 bis 1
 */
public record Beam(
        double x1, double y1, double x2, double y2, double width, boolean live, double hue) {
    /**
     * Prüft, ob ein Kreis den Strahl berührt: Der Abstand des Mittelpunkts zur Strecke ist
     * höchstens Radius plus halbe Strahlbreite. Ein Strahl der Länge 0 wirkt wie ein Punkt am
     * Ursprung.
     *
     * @param px Mittelpunkt x in Welteinheiten
     * @param py Mittelpunkt y in Welteinheiten
     * @param radius Radius um den Punkt in Welteinheiten
     * @return {@code true}, wenn der Kreis den Strahl berührt
     */
    public boolean touches(double px, double py, double radius) {
        double dx = x2 - x1, dy = y2 - y1;
        double length = dx * dx + dy * dy;
        double t = length <= 0 ? 0 : ((px - x1) * dx + (py - y1) * dy) / length;
        t = Math.max(0, Math.min(1, t));
        double cx = x1 + dx * t, cy = y1 + dy * t;
        return Math.hypot(px - cx, py - cy) <= radius + width / 2;
    }
}
