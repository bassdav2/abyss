package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.render.SubmarineHull.Placement;

/**
 * Zeichnet die Beplankung des Rumpfs: Plattennähte mit Nieten, Längslinien, Ballastschlitze und
 * Rostspuren.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineHull} gelöst).
 */
final class SubmarineHullPlating {
    private final Frame frame;

    SubmarineHullPlating(Frame frame) {
        this.frame = frame;
    }

    void drawSeams(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Plattennähte, Nieten, Ballastschlitze
        for (int xx = x + stern - 8; xx < x + w - bow; xx += 22) {
            int r = SubmarineHull.radius(xx - x, w, h, stern, bow);
            for (int yy = cy - r + 2; yy < cy + r - 1; yy++) frame.pixel(xx, yy, 0x60000000);
            for (int yy = cy - r + 4; yy < cy + r - 3; yy += 5) {
                frame.pixel(xx + 2, yy, yy < cy ? 0xC0A8BCCC : 0x80586878);
                frame.pixel(xx - 2, yy, yy < cy ? 0xC0A8BCCC : 0x80586878);
            }
        }
        for (int xx = x + stern; xx < x + w - bow; xx++) {
            frame.pixel(xx, cy - h / 2 + h * 3 / 10, 0x50000000);
            frame.pixel(xx, cy + h / 2 - h / 5, 0x60000000);
            if ((xx - x) % 7 < 3) frame.pixel(xx, cy + h / 2 - h / 8, 0xFF0A0E14);
        }
    }

    void drawRust(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w();
        // Rostspuren unter den Nähten
        for (int k = 0; k < 18; k++) {
            int rx = x + stern + (k * 97 + 31) % (w - stern - bow);
            int len = 4 + (k * 13) % 11;
            int sy = cy + 11 + (k % 3) * 3;
            for (int j = 0; j < len; j++)
                frame.pixel(rx, sy + j, Frame.alpha(0xFF7A4020, .55 * (1 - j / (double) len)));
        }
    }
}
