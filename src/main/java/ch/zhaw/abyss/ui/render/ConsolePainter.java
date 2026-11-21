package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Zeichnet den Notschalter mit Bildschirm, Ladebalken und Lampe in der Farbe seiner Sektion samt
 * seinem Licht.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class ConsolePainter implements FixturePainter {
    private final Frame frame;
    private final Frame emissive;

    ConsolePainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int top = floor - 28;
        int color = consoleColor(m);
        frame.fill(x - 10, top, 20, 28, Pal.OUTLINE);
        frame.fill(x - 9, top + 1, 18, 27, Pal.STEEL_4);
        frame.fill(x - 9, top + 1, 18, 1, Pal.STEEL_6);
        frame.fill(x - 9, top + 1, 1, 27, Pal.STEEL_5);
        frame.fill(x - 7, top + 3, 14, 9, 0xFF040A0E);
        if (m.active()) {
            boolean blink = ((int) (time * 3)) % 2 == 0;
            frame.fill(x - 6, top + 4, 12, 7, Frame.alpha(color, blink ? .9 : .65));
            emissive.addRect(x - 6, top + 4, 12, 7, color, .9);
            emissive.glow(x, top + 7, 12, color, .25);
        } else {
            int filled = (int) Math.round(12 * m.charge());
            frame.fill(x - 6, top + 9, filled, 2, color);
            emissive.addRect(x - 6, top + 9, filled, 2, color, .7);
        }
        frame.fill(x - 7, top + 15, 14, 4, Pal.STEEL_2);
        frame.fill(x - 2, top + 14, 4, 4, m.active() ? Pal.RED_3 : Pal.RED_1);
        if (m.active()) emissive.add(x, top + 15, Pal.RED_4, .8);
        for (int k = 0; k < 3; k++) frame.fill(x - 7 + k * 5, top + 22, 3, 2, Pal.STEEL_2);
        frame.fill(x - 1, top - 5, 2, 5, Pal.STEEL_5);
        boolean lamp = m.active() && ((int) (time * 2)) % 2 == 0;
        frame.fill(x - 2, top - 7, 4, 2, lamp ? color : Pal.STEEL_3);
        if (lamp) emissive.add(x, top - 6, color, 1);
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        lights.point(x, RoomArt.FLOOR - 18, 28, consoleColor(m), m.active() ? .6 : .2);
    }

    private static int consoleColor(Fixture m) {
        return switch (m.sector()) {
            case 0 -> Pal.RUST_6;
            case 1 -> 0xFFE8F4F8;
            case 2 -> Pal.TEAL_5;
            default -> Pal.RED_4;
        };
    }
}
