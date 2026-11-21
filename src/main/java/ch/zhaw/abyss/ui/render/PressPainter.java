package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Zeichnet die Hydraulikpresse: Gehäuse an der Decke hinter, Stempel vor den Figuren, dazu das
 * Warnlicht.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte; Gehäuse unter der Decke,
 * Warnstreifen auf der Bodenlinie.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class PressPainter implements FixturePainter {
    private final Frame frame;
    private final Frame emissive;

    PressPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int camY = pass.camY();
        int top = CEILING + camY;
        frame.fill(x - half - 4, top, half * 2 + 8, 11, Pal.OUTLINE);
        frame.fill(x - half - 3, top + 1, half * 2 + 6, 9, Pal.STEEL_4);
        frame.fill(x - half - 3, top + 1, half * 2 + 6, 1, Pal.STEEL_6);
        for (int k = 0; k < half * 2 + 6; k += 4)
            frame.fill(x - half - 3 + k, top + 8, 2, 2, (k / 4) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        boolean lamp = m.warning() && ((int) (time * 8)) % 2 == 0;
        frame.fill(x - 2, top + 3, 4, 3, lamp ? Pal.RED_4 : Pal.RED_1);
        if (lamp) emissive.add(x, top + 4, Pal.RED_4, 1);
        if (m.warning()) {
            frame.fill(x - half, floor - 2, half * 2, 2, 0x70FF4030);
            for (int k = x - half; k < x + half; k += 6) frame.fill(k, floor - 1, 3, 1, Pal.RED_4);
        }
    }

    @Override
    public void drawFront(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int camY = pass.camY();
        int top = CEILING + camY + 11;
        int bottom = floor - (int) Math.round(m.pressHeight() * 118);
        int shake = m.warning() ? (int) Math.round(Math.sin(time * 70)) : 0;
        int blockTop = bottom - 14;
        frame.fill(x - 4 + shake, top, 8, Math.max(0, blockTop - top), Pal.OUTLINE);
        frame.fill(x - 3 + shake, top, 6, Math.max(0, blockTop - top), Pal.STEEL_5);
        frame.fill(x - 3 + shake, top, 2, Math.max(0, blockTop - top), Pal.STEEL_7);
        frame.fill(x - half + shake, blockTop, half * 2, 14, Pal.OUTLINE);
        frame.fill(x - half + 1 + shake, blockTop + 1, half * 2 - 2, 12, Pal.STEEL_4);
        frame.fill(x - half + 1 + shake, blockTop + 1, half * 2 - 2, 2, Pal.STEEL_6);
        for (int k = 0; k < half * 2 - 2; k += 5)
            frame.fill(
                    x - half + 1 + k + shake,
                    bottom - 4,
                    3,
                    3,
                    (k / 5) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        if (m.warning()) lights.point(x, CEILING + 12, 26, Pal.RED_4, .7);
    }
}
