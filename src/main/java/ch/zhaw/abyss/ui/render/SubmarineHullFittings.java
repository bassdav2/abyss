package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SubmarineHull.Placement;

/**
 * Zeichnet die Anbauten des Rumpfs: Propeller, Turm, Bugruder mit Kennung und die Blasen am Heck.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineHull} gelöst).
 */
final class SubmarineHullFittings {
    private final Frame frame, emissive;
    private final PixelFont font;

    SubmarineHullFittings(Frame frame, Frame emissive, PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.font = font;
    }

    void drawPropeller(int x, int cy, double time, boolean calm) {
        // Propeller mit Welle
        double spin = calm ? 0 : time * 8;
        frame.fill(x - 12, cy - 1, 14, 3, 0xFF1A2028);
        for (int b = 0; b < 3; b++) {
            double a = spin + b * Math.PI * 2 / 3;
            int len = (int) Math.round(Math.cos(a) * 13);
            int shade = Math.sin(a) > 0 ? 0xFF6A5A40 : 0xFF3A3024;
            frame.fill(x - 11, cy - Math.max(0, -len), 4, Math.abs(len), shade);
            frame.fill(x - 11, cy, 4, Math.max(0, len), shade);
        }
        frame.fill(x - 13, cy - 2, 3, 5, 0xFF8A7A58);
    }

    void drawTower(int x, int w, int top, double time, boolean calm) {
        // Turm mit Tiefenrudern, Periskop und Antenne
        int towerX = x + (int) (w * .64), towerW = 52, towerH = 26;
        for (int row = 0; row < towerH; row++) {
            double u = row / (double) towerH;
            int left = towerX + (int) Math.round((1 - u) * 12), right = towerX + towerW - 2;
            int c =
                    SubmarineHull.HULL_RAMP[
                            Math.min(SubmarineHull.HULL_RAMP.length - 1, 5 - (int) (u * 3))];
            frame.fill(left, top - towerH + row, right - left, 1, c);
            frame.pixel(left - 1, top - towerH + row, Pal.OUTLINE);
            frame.pixel(right, top - towerH + row, Pal.OUTLINE);
        }
        frame.fill(towerX + 12, top - towerH - 1, towerW - 14, 1, Pal.OUTLINE);
        frame.fill(towerX + 13, top - towerH, towerW - 16, 1, 0xFFA8BED0);
        frame.fill(towerX + 4, top - 14, towerW + 14, 3, Pal.OUTLINE);
        frame.fill(towerX + 5, top - 13, towerW + 12, 1, SubmarineHull.HULL_RAMP[4]);
        frame.fill(towerX + 34, top - towerH - 18, 3, 18, 0xFF222C38);
        frame.fill(towerX + 34, top - towerH - 18, 9, 3, 0xFF222C38);
        frame.pixel(towerX + 42, top - towerH - 17, 0xFFBFE8FF);
        frame.fill(towerX + 20, top - towerH - 12, 1, 12, 0xFF3A4A5A);
        boolean beacon = calm || ((int) (time * 1.5)) % 2 == 0;
        if (beacon) {
            frame.pixel(towerX + 20, top - towerH - 13, Pal.RED_4);
            emissive.glow(towerX + 20, top - towerH - 13, 3, Pal.RED_4, .9);
        }
        for (int k = 0; k < 3; k++) {
            int wx = towerX + 22 + k * 8, wy = top - towerH + 7;
            frame.fill(wx - 1, wy - 1, 5, 4, Pal.OUTLINE);
            frame.fill(wx, wy, 3, 2, Pal.RUST_6);
            emissive.addRect(wx, wy, 3, 2, Pal.RUST_6, .9);
        }
    }

    void drawRudderAndName(Placement placement, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Bugruder und Kennung
        frame.fill(x + w - bow - 24, cy + 4, 20, 3, Pal.OUTLINE);
        frame.fill(x + w - bow - 23, cy + 4, 18, 1, SubmarineHull.HULL_RAMP[4]);
        font.draw(frame, "U-24", x + w - bow - 34, cy + h / 2 - 17, 0x90C8D4DC, 1);
    }

    void drawBubbles(int x, int cy, double time, boolean calm) {
        // Blasen am Heck
        if (!calm) {
            for (int k = 0; k < 14; k++) {
                double age = (time * .8 + k * .37) % 3;
                int bx = (int) (x - 14 - age * 30 + Math.sin(age * 5 + k) * 3);
                int by = (int) (cy + Math.sin(k) * 8 - age * 22);
                frame.pixel(bx, by, 0xFF8FB8C8);
                if (k % 3 == 0) frame.circle(bx, by, 1, 0xFF6F98A8);
            }
        }
    }
}
