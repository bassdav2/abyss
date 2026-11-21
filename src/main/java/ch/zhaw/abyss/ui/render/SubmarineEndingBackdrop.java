package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den Hintergrund der Siegesszene: Himmel und Meer mit Raster, Sonne, Lichtstrahlen unter
 * Wasser, die Wellenlinie und die Gischt am Bug.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineEnding} gelöst).
 */
final class SubmarineEndingBackdrop {
    private final Frame frame, emissive;

    SubmarineEndingBackdrop(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    void drawSkyAndSea(int surface, double ease) {
        for (int y = 0; y < frame.height(); y++) {
            int color;
            if (y < surface)
                color = Pal.mix(0xFF6FA6DA, 0xFFFFC08A, y / (double) Math.max(1, surface));
            else {
                double depth = Math.min(1, (y - surface) / 210.0);
                color =
                        Pal.mix(
                                Pal.mix(0xFF0E2A48, 0xFF4AA2C4, ease),
                                0xFF050E1C,
                                Math.pow(depth, .7));
            }
            for (int x = 0; x < frame.width(); x++) {
                int dither = SubmarineScene.BAYER[(y & 3) * 4 + (x & 3)];
                frame.pixel(x, y, dither > 13 ? Pal.mix(color, 0xFF000000, .06) : color);
            }
        }
    }

    void drawSun(int surface) {
        if (surface > 12) {
            int sunY = surface - 20;
            frame.disc(424, sunY, 11, 0xFFFFF2CC);
            emissive.glow(424, sunY, 28, 0xFFFFE0A0, .9);
        }
    }

    void drawRisingShafts(double t, boolean calm, int surface, double ease) {
        for (int k = 0; k < 7; k++) {
            double sway = calm ? 0 : Math.sin(t * .5 + k) * 5;
            int sx = 20 + k * 70 + (int) sway;
            for (int y = Math.max(0, surface); y < frame.height(); y++)
                frame.addRect(
                        sx + (y - surface) / 3,
                        y,
                        10 + k % 3 * 4,
                        1,
                        0xFFBFE8FF,
                        .09 * ease * (1 - (y - surface) / 270.0));
        }
    }

    void drawWaveLine(double t, int surface) {
        for (int x = 0; x < frame.width(); x++) {
            int wy = surface + (int) Math.round(Math.sin(x * .09 + t * 2.2) * 1.5);
            frame.fill(x, wy, 1, 2, 0xFFE8F8FF);
        }
    }

    void drawSpray(double t, int subX, int surface) {
        for (int k = 0; k < 16; k++) {
            int fx = subX + 200 + (int) (Math.sin(t * 3 + k * 1.7) * 30);
            frame.pixel(fx, surface - 1 - (k % 3), 0xFFFFFFFF);
        }
    }
}
