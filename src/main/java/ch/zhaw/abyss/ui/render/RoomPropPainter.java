package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die animierten Requisiten eines Raums (Lüfter, Bildschirme, Blinklichter, Kern, Tanks,
 * Leuchtfeuer, Wasser, Kerzen) über das Raumbild.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class RoomPropPainter {
    private final Frame frame;
    private final Frame emissive;

    RoomPropPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    void draw(RoomArt room, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        double t = view.motionTime();
        for (var prop : room.props()) {
            int x = prop.x() - camX, y = prop.y() + camY;
            if (x + prop.w() < -4 || x > WIDTH_PX + 4) continue;
            switch (prop.kind()) {
                case FAN -> {
                    int cx = x + prop.w() / 2, cy = y + prop.h() / 2, r = prop.w() / 2 - 1;
                    for (int b = 0; b < 5; b++) {
                        double a = t * 4 + b * Math.PI * 2 / 5;
                        for (int k = 2; k < r; k++) {
                            double aa = a + k * .04;
                            frame.pixel(
                                    (int) Math.round(cx + Math.cos(aa) * k),
                                    (int) Math.round(cy + Math.sin(aa) * k),
                                    prop.color());
                            frame.pixel(
                                    (int) Math.round(cx + Math.cos(aa + .12) * k),
                                    (int) Math.round(cy + Math.sin(aa + .12) * k),
                                    Pal.shade(prop.color(), .6));
                        }
                    }
                    frame.disc(cx, cy, 2, Pal.STEEL_5);
                }
                case SCREEN -> {
                    for (int yy = 0; yy < prop.h(); yy++)
                        for (int xx = 0; xx < prop.w(); xx++) {
                            boolean on =
                                    ((int) (t * 8) + yy) % 3 != 0
                                            && ((xx * 7 + yy * 3 + (int) (t * 3)) % 11 < 6);
                            int c = on ? prop.color() : Pal.mix(prop.color(), Pal.INK, .8);
                            frame.pixel(x + xx, y + yy, c);
                            if (on) emissive.add(x + xx, y + yy, prop.color(), .35);
                        }
                }
                case BLINK -> {
                    for (int xx = 0; xx < prop.w(); xx += 3) {
                        boolean on = Math.sin(t * 3 + xx * 1.7 + prop.x()) > 0;
                        int c = on ? prop.color() : Pal.mix(prop.color(), Pal.INK, .7);
                        frame.pixel(x + xx, y, c);
                        if (on) emissive.add(x + xx, y, prop.color(), .9);
                    }
                }
                case CORE -> {
                    for (int yy = 0; yy < prop.h(); yy++) {
                        double wave = .6 + .4 * Math.sin(t * 2 - yy * .12);
                        for (int xx = 2; xx < prop.w() - 2; xx++) {
                            double edge = Math.min(xx, prop.w() - xx) / (prop.w() / 2.0);
                            int c = Pal.mix(Pal.GREEN_1, Pal.GREEN_5, wave * edge);
                            frame.pixel(x + xx, y + yy, c);
                            emissive.add(x + xx, y + yy, Pal.GREEN_4, .45 * wave * edge);
                        }
                    }
                }
                case TANK -> {
                    for (int k = 0; k < 5; k++) {
                        double by = y + prop.h() - ((t * 16 + k * 23 + prop.x()) % prop.h());
                        int bx =
                                x
                                        + 4
                                        + (k * 7) % Math.max(1, prop.w() - 8)
                                        + (int) Math.round(Math.sin(t * 3 + k) * 1.5);
                        frame.pixel(bx, (int) by, Pal.mix(prop.color(), Pal.WHITE, .5));
                        emissive.add(bx, (int) by, prop.color(), .4);
                    }
                }
                case BEACON -> {
                    double a = t * 5 + prop.x();
                    boolean facing = Math.cos(a) > 0;
                    int c = facing ? prop.color() : Pal.RED_1;
                    frame.fill(x + 1, y + 1, 3, 3, c);
                    if (facing) emissive.glow(x + 2, y + 2, 6, prop.color(), .8);
                }
                case WATER -> {
                    for (int xx = 0; xx < prop.w(); xx++) {
                        int yy = y + (int) Math.round(Math.sin(t * 2 + (xx + prop.x()) * .3));
                        frame.pixel(x + xx, yy, Pal.mix(prop.color(), Pal.INK, .6));
                        if ((xx + (int) (t * 4)) % 9 == 0)
                            emissive.add(x + xx, yy, prop.color(), .3);
                    }
                }
                case CANDLE -> {
                    boolean flick = Math.sin(t * 13 + prop.x() * 3) > -.3;
                    emissive.add(x, y, prop.color(), flick ? .9 : .5);
                    if (flick) frame.pixel(x, y - 1, Pal.RUST_7);
                }
                case STEAM, DRIP -> {}
            }
        }
    }
}
