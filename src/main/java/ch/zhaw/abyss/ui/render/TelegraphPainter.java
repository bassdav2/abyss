package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Telegraph;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Vorwarnungen der Gegner: Ziellinie, Bodenstreifen, Kreis, Strahl und Säule.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class TelegraphPainter {
    private final Frame frame;
    private final Frame emissive;

    TelegraphPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    void draw(Enemy e, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var t = e.telegraph();
        if (t == null) return;
        boolean blink = ((int) (view.time() * 14)) % 2 == 0;
        int color = blink ? Pal.RED_4 : Pal.RED_3;
        switch (t.shape()) {
            case AIM -> drawAim(t, camX, camY, color);
            case FLOOR -> {
                int a = toPixels(Math.min(t.x1(), t.x2())) - camX,
                        b = toPixels(Math.max(t.x1(), t.x2())) - camX;
                int y = toPixels(t.y1() > 0 ? t.y1() : GameRun.FLOOR) + camY;
                for (int x = a; x <= b; x++) {
                    boolean stripe = ((x + (int) (view.time() * 20)) / 3) % 2 == 0;
                    frame.pixel(x, y - 1, stripe ? color : Frame.alpha(Pal.RED_2, .6));
                    if (stripe) emissive.add(x, y - 1, Pal.RED_4, .7);
                    if (stripe && blink) frame.pixel(x, y - 2, Frame.alpha(Pal.RED_4, .5));
                }
            }
            case CIRCLE -> drawCircle(t, camX, camY, color, view);
            case BEAM -> drawBeam(e, t, camY, color, view);
            case COLUMN -> drawColumn(t, camX, camY, color);
        }
    }

    private void drawAim(Telegraph t, int camX, int camY, int color) {
        int x1 = toPixels(t.x1()) - camX,
                y1 = toPixels(t.y1()) + camY,
                x2 = toPixels(t.x2()) - camX,
                y2 = toPixels(t.y2()) + camY;
        double len = Math.hypot(x2 - x1, y2 - y1);
        for (int i = 0; i < len; i += 2) {
            if ((i / 4) % 2 == 1) continue;
            int x = (int) Math.round(x1 + (x2 - x1) * i / len),
                    y = (int) Math.round(y1 + (y2 - y1) * i / len);
            frame.pixel(x, y, Frame.alpha(color, .8));
            emissive.add(x, y, Pal.RED_4, .5);
        }
        frame.circle(x2, y2, 4, color);
        emissive.add(x2, y2, Pal.RED_4, 1);
    }

    private void drawCircle(Telegraph t, int camX, int camY, int color, FrameView view) {
        int r = (int) Math.round(t.x2() * PIXELS_PER_UNIT);
        int cx = toPixels(t.x1()) - camX, cy = toPixels(t.y1()) + camY;
        int steps = Math.max(16, r * 5);
        for (int i = 0; i < steps; i += 2) {
            double ang = i * Math.PI * 2 / steps + view.time();
            int x = (int) Math.round(cx + Math.cos(ang) * r),
                    y = (int) Math.round(cy + Math.sin(ang) * r);
            frame.pixel(x, y, color);
            emissive.add(x, y, Pal.RED_4, .6);
        }
    }

    private void drawBeam(Enemy e, Telegraph t, int camY, int color, FrameView view) {
        int y = toPixels(t.y1()) + camY;
        double progress = 1 - Math.max(0, e.stateTime()) / 1.1;
        for (int x = 0; x < WIDTH_PX; x++) {
            if (((x + (int) (view.time() * 30)) / 4) % 2 == 0) frame.pixel(x, y, color);
            emissive.add(x, y, Pal.GREEN_4, .25 + .5 * progress);
        }
        if (progress > .6) {
            for (int x = 0; x < WIDTH_PX; x += 2) emissive.add(x, y - 1, Pal.GREEN_4, .4);
        }
    }

    private void drawColumn(Telegraph t, int camX, int camY, int color) {
        int x = toPixels(t.x1()) - camX, r = (int) Math.round(t.x2() * PIXELS_PER_UNIT);
        for (int yy = 20; yy < RoomArt.FLOOR; yy += 3) {
            frame.pixel(x - r, yy + camY, Frame.alpha(Pal.RED_4, .5));
            frame.pixel(x + r, yy + camY, Frame.alpha(Pal.RED_4, .5));
        }
        for (int xx = x - r; xx <= x + r; xx++) {
            frame.pixel(xx, RoomArt.FLOOR - 1 + camY, color);
            emissive.add(xx, RoomArt.FLOOR - 1 + camY, Pal.RED_4, .6);
        }
    }
}
