package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

import java.util.Random;

/**
 * Zeichnet die Dampfdüse im Boden samt ihrem Licht und dem aufsteigenden Dampf.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class VentPainter implements FixturePainter {
    private final Frame frame;
    private final Frame emissive;

    VentPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int left = x - half, width = half * 2;
        frame.fill(left - 2, floor - 4, width + 4, 5, Pal.OUTLINE);
        frame.fill(left - 1, floor - 3, width + 2, 4, Pal.STEEL_4);
        frame.fill(left - 1, floor - 3, width + 2, 1, Pal.STEEL_6);
        boolean ready = m.active();
        if (ready) emissive.glow(x, floor - 3, half + 3, Pal.TEAL_4, .25);
        double pulse = .5 + .5 * Math.sin(time * 6);
        for (int k = left + 2; k < left + width - 2; k += 3) {
            frame.fill(k, floor - 2, 1, 2, ready ? Pal.TEAL_4 : 0xFF0C1015);
            if (ready) emissive.add(k, floor - 2, Pal.TEAL_5, .5 + .4 * pulse);
        }
        frame.fill(left, floor - 3, width, 1, ready ? Pal.TEAL_5 : Pal.STEEL_4);
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        if (m.active()) lights.point(x, RoomArt.FLOOR - 2, 22, Pal.TEAL_5, .45);
    }

    @Override
    public void emitParticles(Fixture m, double x, Effects fx, double dt, Random random) {
        if (m.active() && random.nextDouble() < dt * 8)
            fx.burst(
                    Effects.Kind.STEAM,
                    x + (random.nextDouble() - .5) * 12,
                    RoomArt.FLOOR - 2,
                    1,
                    30,
                    -Math.PI / 2,
                    .4,
                    0xFFCCE8F0);
    }
}
