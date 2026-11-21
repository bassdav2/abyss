package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Wasser der Raumzustände: die steigende Flut des Hüllenbruchs und die Wasserstrahlen
 * des Drucklecks.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class WaterPainter {
    private final Frame frame;
    private final Frame emissive;

    WaterPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /** Hüllenbruch: Wasser steigt über den Boden und wird nach dem Abdichten abgepumpt. */
    void drawFlood(GameRun run, FrameView view) {
        int camY = view.camY();
        double level = run.breachLevel();
        if (level <= 0) return;
        int floor = RoomArt.FLOOR + camY, depth = (int) Math.round(level * 22);
        for (int x = 0; x < WIDTH_PX; x++) {
            int surface =
                    floor - depth + (int) Math.round(Math.sin(x * .12 + view.time() * 2.4) * 1.2);
            frame.fill(x, surface, 1, floor + 4 - surface, 0x5A2E6E8C);
            frame.pixel(x, surface, 0xB0A8D8E8);
            if ((x + (int) (view.time() * 20)) % 17 == 0) emissive.add(x, surface, 0xFF4A8AA8, .4);
        }
    }

    /** Druckleck: Wasserstrahlen von der Decke über den zusätzlichen Dampfaustritten. */
    void drawLeaks(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        if (run.room().condition() != RoomCondition.LEAK) return;
        int floor = RoomArt.FLOOR + camY;
        for (var h : run.hazards()) {
            if (h.kind() != Hazard.Kind.STEAM) continue;
            int x = toPixels(h.x()) - camX + 16;
            if (x < -16 || x > WIDTH_PX + 16) continue;
            for (int y = 22 + camY; y < floor; y++) {
                double phase = (view.time() * 110 + y + x) % 11;
                frame.pixel(x, y, phase < 5 ? 0xB08FD4F0 : 0x605A9AB8);
                frame.pixel(x + 1, y, phase < 7 ? 0x807FC8E8 : 0x405A9AB8);
                if (phase < 2) frame.pixel(x - 1, y, 0x607FC8E8);
                if (phase < 5) emissive.add(x, y, 0xFF3A7A9A, .15);
            }
            frame.fill(x - 1, 20 + camY, 4, 3, 0xFF2A3440);
            for (int dx = -14; dx <= 14; dx++)
                frame.pixel(
                        x + dx, floor, Frame.alpha(0xFF6FB8D8, .55 * (1 - Math.abs(dx) / 15.0)));
        }
    }
}
