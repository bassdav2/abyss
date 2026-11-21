package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Lebewesen der Tiefsee: den gelegentlich vorbeiziehenden Leviathan, Fischschwärme und
 * ferne Leuchtwesen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Ocean} gelöst).
 */
final class OceanCreatures {
    private final int width, height;

    OceanCreatures(int width, int height) {
        this.width = width;
        this.height = height;
    }

    void drawLeviathan(Frame frame, Frame emissive, double t, boolean calm, int far) {
        // Leviathan zieht alle 45 Sekunden vorbei
        double cycle = t % 45;
        if (!calm && cycle < 14) {
            double lx = width + 120 - cycle / 14 * (width + 400);
            int ly = (int) (height * .38 + Math.sin(cycle * .5) * 8);
            int dark = Pal.mix(far, 0xFF000000, .55);
            for (int i = 0; i < 180; i++) {
                double r = 22 * Math.sin(Math.PI * Math.min(1, i / 170.0)) + 3;
                int cx = (int) (lx + i);
                int cy = (int) (ly + Math.sin(i * .05 + cycle) * 6);
                frame.fill(cx, (int) (cy - r * .6), 1, (int) (r * 1.2), dark);
            }
            emissive.add((int) lx + 14, ly - 4, Pal.RUST_6, .9);
            emissive.add((int) lx + 15, ly - 4, Pal.RUST_5, .6);
        }
    }

    void drawFishSchools(Frame frame, double camX, double t, int far) {
        // Fischschwarm
        for (int k = 0; k < 3; k++) {
            double sx =
                    ((t * (12 + k * 5) + k * 200 - camX * .4) % (width + 200) + width + 200)
                                    % (width + 200)
                            - 100;
            int sy = 60 + k * 45;
            for (int f = 0; f < 9; f++) {
                int fx = (int) (sx + (f % 3) * 7 + Math.sin(t * 2 + f) * 2);
                int fy = (int) (sy + (f / 3) * 5 + Math.cos(t * 1.7 + f) * 2);
                frame.fill(fx, fy, 3, 1, Pal.mix(far, Pal.TIDE, .6));
                frame.pixel(fx - 1, fy, Pal.mix(far, Pal.TIDE, .4));
            }
        }
    }

    void drawGlowCreatures(Frame frame, Frame emissive, double camX, double t, int far) {
        // Ferne Leuchtwesen
        for (int k = 0; k < 8; k++) {
            double x = ((k * 67 + Math.sin(t * .3 + k) * 20 - camX * .25) % width + width) % width;
            double y = 40 + (k * 53) % 150 + Math.sin(t * .5 + k * 2) * 6;
            double pulse = .5 + .5 * Math.sin(t * 1.5 + k);
            int color = k % 3 == 0 ? Pal.VIOLET_4 : Pal.TEAL_5;
            emissive.add((int) x, (int) y, color, .35 * pulse);
            frame.pixel((int) x, (int) y, Pal.mix(far, color, .5));
        }
    }
}
