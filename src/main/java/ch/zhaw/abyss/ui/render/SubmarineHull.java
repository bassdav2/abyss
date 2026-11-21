package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.RoomGenerator;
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
    private static final int[] SECTOR_LIGHT = {0xFFFFB866, 0xFF9CFF8A, 0xFFC8A4FF, 0xFF8AD4FF};
    private static final int[] HULL_RAMP = {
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
    private final LightMap lights;
    private final PixelFont font;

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
        this.lights = lights;
        this.font = font;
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
        drawPropeller(x, cy, time, calm);
        drawTailFins(placement, stern, bow);
        drawHullBody(placement, stern, bow);
        drawSeams(placement, stern, bow);
        drawRust(placement, stern, bow);
        drawTower(x, w, top, time, calm);
        drawRudderAndName(placement, bow);
        drawRoomWindows(placement, time, current, marks, calm);
        // Scheinwerfer am Bug
        emissive.glow(x + w - 12, cy, 5, Pal.WHITE, 1);
        drawBubbles(x, cy, time, calm);
    }

    private void drawPropeller(int x, int cy, double time, boolean calm) {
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

    private void drawTower(int x, int w, int top, double time, boolean calm) {
        // Turm mit Tiefenrudern, Periskop und Antenne
        int towerX = x + (int) (w * .64), towerW = 52, towerH = 26;
        for (int row = 0; row < towerH; row++) {
            double u = row / (double) towerH;
            int left = towerX + (int) Math.round((1 - u) * 12), right = towerX + towerW - 2;
            int c = HULL_RAMP[Math.min(HULL_RAMP.length - 1, 5 - (int) (u * 3))];
            frame.fill(left, top - towerH + row, right - left, 1, c);
            frame.pixel(left - 1, top - towerH + row, Pal.OUTLINE);
            frame.pixel(right, top - towerH + row, Pal.OUTLINE);
        }
        frame.fill(towerX + 12, top - towerH - 1, towerW - 14, 1, Pal.OUTLINE);
        frame.fill(towerX + 13, top - towerH, towerW - 16, 1, 0xFFA8BED0);
        frame.fill(towerX + 4, top - 14, towerW + 14, 3, Pal.OUTLINE);
        frame.fill(towerX + 5, top - 13, towerW + 12, 1, HULL_RAMP[4]);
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

    private void drawRudderAndName(Placement placement, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Bugruder und Kennung
        frame.fill(x + w - bow - 24, cy + 4, 20, 3, Pal.OUTLINE);
        frame.fill(x + w - bow - 23, cy + 4, 18, 1, HULL_RAMP[4]);
        font.draw(frame, "U-24", x + w - bow - 34, cy + h / 2 - 17, 0x90C8D4DC, 1);
    }

    private void drawRoomWindows(
            Placement placement, double time, int current, int marks, boolean calm) {
        int x = placement.x(), cy = placement.cy(), w = placement.w();
        // Räume als Fensterreihe
        int rooms = RoomGenerator.ROOM_COUNT;
        int roomW = (w - 110) / rooms;
        for (int i = 0; i < rooms; i++) {
            int rx = x + 40 + i * roomW, ry = cy - 10;
            int sector = i / RoomGenerator.SECTOR_ROOMS;
            int light = SECTOR_LIGHT[sector];
            boolean boss = RoomGenerator.bossDepth(i);
            double flicker = calm ? 1 : .75 + .25 * Math.sin(time * 2 + i * 1.7);
            if (!calm && (i * 7 + (int) (time * 3)) % 23 == 0) flicker = .3;
            boolean passed = current >= 0 && i < current;
            boolean here = i == current;
            int fill = passed ? Pal.mix(light, 0xFF000000, .5) : light;
            drawRoomGlass(rx, ry, roomW, fill, flicker);
            if (boss && marks > 0) drawBossMarker(rx, ry, roomW);
            if (here) drawPositionMarker(rx, ry, roomW, time);
            drawRoomReflection(rx, ry, roomW, fill, flicker);
            lights.point(rx + roomW / 2.0, ry + 8, 24, light, .35 * flicker);
        }
    }

    private void drawRoomGlass(int rx, int ry, int roomW, int fill, double flicker) {
        frame.rect(rx, ry - 1, roomW, 20, Pal.OUTLINE);
        frame.fill(rx + 1, ry - 1, roomW - 2, 1, 0xFF8A7A58);
        frame.fill(rx + 1, ry, roomW - 2, 18, 0xFF0A0E14);
        for (int yy = 1; yy < 17; yy++)
            for (int xx = 2; xx < roomW - 3; xx++) {
                double v = (1 - yy / 18.0) * flicker;
                int c = Pal.mix(0xFF0A0E14, fill, .45 + .5 * v);
                frame.pixel(rx + xx, ry + yy, c);
                emissive.add(rx + xx, ry + yy, fill, .28 * v);
            }
    }

    private void drawBossMarker(int rx, int ry, int roomW) {
        frame.fill(rx + roomW / 2 - 1, ry + 5, 3, 3, Pal.RED_4);
        emissive.add(rx + roomW / 2, ry + 6, Pal.RED_4, 1);
    }

    private void drawPositionMarker(int rx, int ry, int roomW, double time) {
        double pulse = .5 + .5 * Math.sin(time * 6);
        frame.rect(rx, ry - 1, roomW, 20, Pal.WHITE);
        emissive.glow(rx + roomW / 2, ry + 9, 12, Pal.WHITE, .5 * pulse);
        frame.fill(rx + roomW / 2 - 1, ry + 12, 3, 5, Pal.RUST_6);
        frame.fill(rx + roomW / 2 - 2, ry + 9, 5, 3, Pal.RUST_6);
    }

    private void drawRoomReflection(int rx, int ry, int roomW, int fill, double flicker) {
        for (int k = 0; k < 4; k++)
            frame.fill(
                    rx + 2,
                    ry + 19 + k,
                    roomW - 4,
                    1,
                    Frame.alpha(fill, .22 * flicker * (1 - k / 4.0)));
    }

    private void drawBubbles(int x, int cy, double time, boolean calm) {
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
