package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Random;

/**
 * Zeichnet den Turbinenwind: Rotor mit Lampe, Warnstreifen am Boden und die Windstreifen.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class FanPainter implements FixturePainter {
    private final Frame frame;
    private final Frame emissive;

    FanPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int fx = m.direction() > 0 ? x - half : x + half;
        int cy = floor - 42;
        frame.fill(fx - 3, cy + 14, 6, floor - cy - 14, Pal.STEEL_2);
        frame.disc(fx, cy, 18, Pal.OUTLINE);
        frame.disc(fx, cy, 17, Pal.STEEL_4);
        frame.circle(fx, cy, 16, Pal.STEEL_6);
        frame.disc(fx, cy, 13, 0xFF0B0F14);
        double speed = m.active() ? 26 : m.warning() ? 10 : 1.5;
        double angle = time * speed;
        for (int b = 0; b < 4; b++) {
            double a = angle + b * Math.PI / 2;
            int ex = fx + (int) Math.round(Math.cos(a) * 12);
            int ey = cy + (int) Math.round(Math.sin(a) * 12);
            frame.line(fx, cy, ex, ey, Pal.STEEL_7);
            frame.line(fx + 1, cy, ex + 1, ey, Pal.STEEL_5);
        }
        frame.disc(fx, cy, 3, Pal.STEEL_6);
        boolean lamp = m.active() || m.warning() && ((int) (time * 6)) % 2 == 0;
        frame.fill(fx - 2, cy - 21, 4, 3, lamp ? Pal.RUST_6 : Pal.RUST_1);
        if (lamp) emissive.add(fx, cy - 20, Pal.RUST_6, .9);
        if (m.warning()) {
            int from = Math.min(fx, x + (m.direction() > 0 ? half : -half));
            int to = Math.max(fx, x + (m.direction() > 0 ? half : -half));
            for (int k = from; k < to; k += 12) frame.fill(k, floor - 1, 6, 1, 0x80F5C45E);
        }
    }

    @Override
    public void emitParticles(Fixture m, double x, Effects fx, double dt, Random random) {
        if (m.active() && random.nextDouble() < dt * 30) {
            double start = x - m.direction() * m.width() * PIXELS_PER_UNIT / 2;
            fx.burst(
                    Effects.Kind.DUST,
                    start,
                    RoomArt.FLOOR - 8 - random.nextDouble() * 100,
                    1,
                    260,
                    m.direction() > 0 ? 0 : Math.PI,
                    .08,
                    0xFFB8D0DC);
        }
    }
}
