package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet das Boot im Längsschnitt: Propeller, Leitwerk, schattierten Rumpf, Turm und die Reihe
 * der 24 beleuchteten Räume in vier farbig gekennzeichneten Sektionen.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst).
 */
final class SubmarineHull {
    static final int[] HULL_RAMP = {
        0xFF0C1118,
        0xFF141C26,
        0xFF1C2834,
        0xFF263646,
        0xFF324658,
        0xFF42586C,
        0xFF587088,
        0xFF7890A6
    };
    private final Frame frame, emissive;
    private final SubmarineRoomWindows windows;
    private final SubmarineHullFittings fittings;

    /**
     * Lage und Grösse des Rumpfs im Bild.
     *
     * @param x linke Kante in Pixeln
     * @param cy vertikale Mitte in Pixeln
     * @param w Länge in Pixeln
     * @param h Höhe in Pixeln
     */
    record Placement(int x, int cy, int w, int h) {}

    SubmarineHull(Frame frame, Frame emissive, LightMap lights, PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.fittings = new SubmarineHullFittings(frame, emissive, font);
        this.windows = new SubmarineRoomWindows(frame, emissive, lights);
    }

    /**
     * Zeichnet den Rumpf mit 24 Räumen.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param time Zeit
     * @param current markierte Raumtiefe oder -1
     * @param marks 1 markiert Bosse
     * @param calm ruhige Darstellung
     */
    void draw(Placement placement, double time, int current, int marks, boolean calm) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        int top = cy - h / 2, bottom = cy + h / 2;
        int stern = 70, bow = 44;
        fittings.drawPropeller(x, cy, time, calm);
        drawTailFins(placement, stern, bow);
        drawHullBody(placement, stern, bow);
        drawSeams(placement, stern, bow);
        drawRust(placement, stern, bow);
        fittings.drawTower(x, w, top, time, calm);
        fittings.drawRudderAndName(placement, bow);
        windows.drawRoomWindows(placement, time, current, marks, calm);
        // Scheinwerfer am Bug
        emissive.glow(x + w - 12, cy, 5, Pal.WHITE, 1);
        fittings.drawBubbles(x, cy, time, calm);
    }

    private void drawTailFins(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Leitwerk am Heck: Ruder oben und unten, Tiefenruder seitlich
        for (int i = 0; i < 22; i++) {
            int fin = Math.max(0, 22 - (int) Math.round(i * 1.15));
            int fx = x + 4 + i;
            int r = radius(fx - x, w, h, stern, bow);
            int upper = cy - r - fin, lower = cy + r + fin;
            for (int yy = upper; yy < cy - r + 2; yy++)
                frame.pixel(fx, yy, yy == upper ? 0xFF8AA0B4 : HULL_RAMP[4]);
            for (int yy = cy + r - 2; yy <= lower; yy++)
                frame.pixel(fx, yy, yy == lower ? 0xFF2E5A74 : HULL_RAMP[2]);
        }
    }

    private void drawHullBody(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Rumpf: zylindrisch schattiert mit Bayer-Raster
        for (int xx = x; xx < x + w; xx++) {
            int r = radius(xx - x, w, h, stern, bow);
            for (int yy = cy - r; yy <= cy + r; yy++) {
                double t = (yy - cy) / (double) Math.max(1, r);
                double v = Math.pow((1 - t) / 2, 1.25);
                v += .22 * Math.exp(-Math.pow((t + .58) / .14, 2));
                if (xx > x + w - bow) v *= .8 + .2 * (x + w - xx) / (double) bow;
                double level = Math.max(0, Math.min(.999, v)) * (HULL_RAMP.length - 1);
                int idx =
                        (int) (level + SubmarineScene.BAYER[(yy & 3) * 4 + (xx & 3)] / 16.0 - .25);
                idx = Math.max(0, Math.min(HULL_RAMP.length - 1, idx));
                frame.pixel(xx, yy, HULL_RAMP[idx]);
            }
            frame.pixel(xx, cy - r - 1, Pal.OUTLINE);
            frame.pixel(xx, cy + r + 1, Pal.OUTLINE);
            if (r > h / 2 - 3) frame.pixel(xx, cy - r, 0xFF9AB2C6);
            frame.pixel(xx, cy + r, 0xFF2E5A74);
        }
    }

    private void drawSeams(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Plattennähte, Nieten, Ballastschlitze
        for (int xx = x + stern - 8; xx < x + w - bow; xx += 22) {
            int r = radius(xx - x, w, h, stern, bow);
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

    private void drawRust(Placement placement, int stern, int bow) {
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

    private static int radius(int offset, int w, int h, int stern, int bow) {
        double half = h / 2.0;
        if (offset < stern) {
            double u = offset / (double) stern;
            return (int) Math.round(half * (.25 + .75 * (1 - (1 - u) * (1 - u))));
        }
        if (offset > w - bow) {
            double u = (w - offset) / (double) bow;
            return (int) Math.round(half * Math.sqrt(Math.max(0, 1 - (1 - u) * (1 - u))));
        }
        return (int) half;
    }
}
