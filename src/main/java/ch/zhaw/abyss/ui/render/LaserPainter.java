package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

import java.util.Random;

/**
 * Zeichnet das Lasergitter: Emitter an Decke und Boden hinter, Strahl vor den Figuren, dazu Licht
 * und Funken.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte; Emitter unter der Decke und
 * auf der Bodenlinie.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class LaserPainter implements FixturePainter {
    private final Frame frame;
    private final Frame emissive;

    LaserPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        int camY = pass.camY();
        int top = CEILING + camY;
        boolean on = m.disabled() <= 0;
        int color = on ? Pal.RED_3 : Pal.STEEL_3;
        frame.fill(x - 4, top, 9, 7, Pal.OUTLINE);
        frame.fill(x - 3, top + 1, 7, 5, Pal.STEEL_4);
        frame.fill(x - 1, top + 5, 3, 2, color);
        frame.fill(x - 4, floor - 6, 9, 6, Pal.OUTLINE);
        frame.fill(x - 3, floor - 5, 7, 5, Pal.STEEL_4);
        frame.fill(x - 1, floor - 6, 3, 2, color);
        if (on) {
            emissive.add(x, top + 6, Pal.RED_4, .8);
            emissive.add(x, floor - 6, Pal.RED_4, .8);
        }
    }

    @Override
    public void drawFront(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int camY = pass.camY();
        int top = CEILING + camY + 7, bottom = floor - 6;
        if (m.active()) {
            double flicker = .85 + .15 * Math.sin(time * 90);
            for (int y = top; y < bottom; y++) {
                frame.fill(x - 1, y, 3, 1, Pal.mix(0xFFFF4070, Pal.WHITE, .3 * flicker));
                frame.pixel(x, y, Pal.WHITE);
                emissive.add(x - 1, y, 0xFFFF3060, .6 * flicker);
                emissive.add(x, y, 0xFFFF6090, 1);
                emissive.add(x + 1, y, 0xFFFF3060, .6 * flicker);
            }
        } else if (m.warning()) {
            boolean blink = ((int) (time * 14)) % 2 == 0;
            if (blink) for (int y = top; y < bottom; y += 3) frame.pixel(x, y, 0xC0FF5070);
        }
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        if (m.active()) lights.point(x, 110, 60, 0xFFFF3060, .55);
    }

    @Override
    public void emitParticles(Fixture m, double x, Effects fx, double dt, Random random) {
        if (m.active() && random.nextDouble() < dt * 10)
            fx.burst(
                    Effects.Kind.SPARK, x, RoomArt.FLOOR - 4, 1, 50, -Math.PI / 2, 1.5, 0xFFFF6080);
    }
}
