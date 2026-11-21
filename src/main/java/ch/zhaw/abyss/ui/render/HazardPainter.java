package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Raumgefahren (Dampf, Strom, Säure, Feuer, Sperrfeuer) und löst beim Einschlag des
 * Sperrfeuers einmalig Explosion, Blitz und Kamerawackeln aus.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class HazardPainter {
    private final Frame frame;
    private final Frame emissive;
    private final Effects fx;
    private final Camera camera;
    private final java.util.Set<Hazard> detonated =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    HazardPainter(WorldCanvas canvas, Effects fx, Camera camera) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.fx = fx;
        this.camera = camera;
    }

    void draw(Hazard h, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int x = toPixels(h.x()) - camX,
                w = (int) Math.round(h.width() * PIXELS_PER_UNIT),
                floor = RoomArt.FLOOR + camY;
        int left = x - w / 2;
        switch (h.kind()) {
            case STEAM, ELECTRIC -> drawGrate(h, left, w, floor, view);
            case ACID -> drawAcidPool(left, w, floor, view);
            case FIRE -> drawFireGlow(left, w, floor);
            case BARRAGE -> drawBarrage(h, left, w, floor, view);
        }
    }

    private void drawGrate(Hazard h, int left, int w, int floor, FrameView view) {
        frame.fill(left, floor - 1, w, 3, Pal.STEEL_1);
        for (int i = left + 1; i < left + w; i += 3) frame.pixel(i, floor, Pal.STEEL_3);
        int warn = h.kind() == Hazard.Kind.STEAM ? Pal.RUST_5 : Pal.TEAL_5;
        if (h.warning()) {
            boolean blink = ((int) (view.time() * 10)) % 2 == 0;
            for (int i = left; i < left + w; i += 2) {
                frame.pixel(i, floor - 2, blink ? warn : Pal.INK);
                if (blink) emissive.add(i, floor - 2, warn, .7);
            }
        }
        if (h.active() && h.kind() == Hazard.Kind.ELECTRIC) {
            var r = fx.random();
            for (int k = 0; k < 3; k++) {
                int x1 = left + r.nextInt(Math.max(1, w)), x2 = left + r.nextInt(Math.max(1, w));
                int y2 = floor - 4 - r.nextInt(8);
                emissive.lineAdd(x1, floor - 1, x2, y2, Pal.TEAL_5, 1);
                frame.line(x1, floor - 1, x2, y2, Pal.TEAL_6);
            }
        }
    }

    private void drawAcidPool(int left, int w, int floor, FrameView view) {
        for (int i = left; i < left + w; i++) {
            int c = ((i + (int) (view.time() * 6)) % 5 == 0) ? Pal.GREEN_5 : Pal.GREEN_3;
            frame.pixel(i, floor - 1, c);
            frame.pixel(i, floor, Pal.GREEN_2);
            emissive.add(i, floor - 1, Pal.GREEN_4, .5);
        }
    }

    private void drawFireGlow(int left, int w, int floor) {
        for (int i = left; i < left + w; i += 2) emissive.add(i, floor - 1, Pal.RUST_6, .6);
    }

    private void drawBarrage(Hazard h, int left, int w, int floor, FrameView view) {
        if (h.warning()) {
            boolean blink = ((int) (view.time() * 12)) % 2 == 0;
            for (int yy = 30; yy < floor; yy += 2) {
                frame.pixel(left, yy, Frame.alpha(Pal.RED_4, .5));
                frame.pixel(left + w - 1, yy, Frame.alpha(Pal.RED_4, .5));
            }
            for (int i = left; i < left + w; i++) {
                frame.pixel(i, floor - 1, blink ? Pal.RED_4 : Pal.RED_2);
                if (blink) emissive.add(i, floor - 1, Pal.RED_4, .8);
            }
        } else if (h.active() && detonated.add(h)) {
            fx.explosion(toPixels(h.x()), RoomArt.FLOOR - 8, w * .6, false);
            fx.bolt(toPixels(h.x()), 0, toPixels(h.x()), RoomArt.FLOOR, .12, Pal.RUST_6);
            camera.shake(.15);
        }
    }
}
