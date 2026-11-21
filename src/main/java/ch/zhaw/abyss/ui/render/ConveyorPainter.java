package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Förderband mit laufenden Pfeilen und den beiden Warnpfosten.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class ConveyorPainter implements FixturePainter {
    private final Frame frame;
    private final Frame emissive;

    ConveyorPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int left = x - half, width = half * 2, top = floor - 5;
        frame.fill(left - 1, top - 1, width + 2, 8, Pal.OUTLINE);
        frame.fill(left, top, width, 6, 0xFF252B33);
        frame.fill(left, top, width, 1, 0xFF6A7480);
        frame.fill(left, top + 5, width, 1, 0xFF0C0F13);
        int shift = (int) Math.floor(time * 38 * m.direction());
        for (int i = 0; i < width + 10; i += 10) {
            int cx = left + Math.floorMod(i + shift, width + 10) - 5;
            if (cx < left + 1 || cx > left + width - 6) continue;
            for (int k = 0; k < 3; k++) {
                int tx = m.direction() > 0 ? cx + k : cx + 2 - k;
                frame.pixel(tx, top + 1 + k, 0xFFC8CED4);
                frame.pixel(tx, top + 4 - k, 0xFFC8CED4);
            }
        }
        for (int side = 0; side < 2; side++) {
            int px = side == 0 ? left - 5 : left + width + 1;
            frame.fill(px, top - 8, 5, 14, Pal.OUTLINE);
            for (int k = 0; k < 12; k++)
                frame.fill(px + 1, top - 7 + k, 3, 1, (k / 3) % 2 == 0 ? Pal.RUST_6 : Pal.INK);
            boolean blink = ((int) (time * 4) + side) % 2 == 0;
            frame.fill(px + 1, top - 10, 3, 2, blink ? Pal.RUST_6 : Pal.RUST_2);
            if (blink) emissive.add(px + 2, top - 10, Pal.RUST_6, .9);
        }
    }
}
