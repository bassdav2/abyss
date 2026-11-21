package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.render.SubmarineHull.Placement;

/**
 * Zeichnet die Reihe der 24 beleuchteten Raumfenster im Rumpf samt Bossmarken und Positionsmarke.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineHull} gelöst).
 */
final class SubmarineRoomWindows {
    private static final int[] SECTOR_LIGHT = {0xFFFFB866, 0xFF9CFF8A, 0xFFC8A4FF, 0xFF8AD4FF};
    private final Frame frame, emissive;
    private final LightMap lights;

    SubmarineRoomWindows(Frame frame, Frame emissive, LightMap lights) {
        this.frame = frame;
        this.emissive = emissive;
        this.lights = lights;
    }

    void drawRoomWindows(Placement placement, double time, int current, int marks, boolean calm) {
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
}
