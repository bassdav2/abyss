package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die dunklen Vordergrund-Silhouetten eines Raums mit Parallaxe über die beleuchtete Welt.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class ForegroundPainter {
    private final Frame frame;

    ForegroundPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
    }

    void draw(RoomArt room, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        double parallax = 1.35;
        int dark = 0xFF03050A;
        int rim = Pal.mix(room.accent(), dark, .75);
        for (var f : room.foreground()) {
            int x = (int) Math.round(f.x() - camX * parallax);
            if (x < -40 || x > WIDTH_PX + 40) continue;
            switch (f.kind()) {
                case 0 -> drawGirder(f, x, camY, dark, rim);
                case 1 -> drawPillar(x, camY, dark, rim);
                case 2 -> {
                    for (int i = 0; i < 60; i++)
                        frame.fill(x + i, HEIGHT_PX - 20 - i / 2 + camY, 3, 3, dark);
                }
                case 3 -> {
                    frame.fill(x, HEIGHT_PX - 34 + camY, 50, 34, dark);
                    frame.fill(x + 6, HEIGHT_PX - 44 + camY, 16, 10, dark);
                    frame.fill(x, HEIGHT_PX - 34 + camY, 50, 1, rim);
                }
                default -> {
                    for (int y = 0; y < 40 + f.size() * 2; y += 3) {
                        frame.fill(x, y + camY, 2, 2, dark);
                        frame.pixel(x + 1, y + 1 + camY, dark);
                    }
                }
            }
        }
    }

    private void drawGirder(RoomArt.Foreground f, int x, int camY, int dark, int rim) {
        int span = 40 + f.size();
        for (int i = 0; i <= span; i++) {
            double t = i / (double) span;
            int y = (int) Math.round(4 + 4 * f.size() * t * (1 - t)) + camY;
            frame.fill(x + i, y, 1, 3, dark);
            frame.pixel(x + i, y, rim);
        }
    }

    private void drawPillar(int x, int camY, int dark, int rim) {
        frame.fill(x, 0, 6, HEIGHT_PX, Frame.alpha(dark, .88));
        frame.fill(x + 1, 0, 1, HEIGHT_PX, rim);
        for (int y = 20; y < HEIGHT_PX; y += 60) frame.fill(x - 2, y + camY, 10, 3, dark);
    }
}
