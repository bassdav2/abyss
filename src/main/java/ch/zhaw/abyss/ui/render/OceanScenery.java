package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die ortsfesten Schichten der Tiefsee: Lichtschächte von oben und Tang am Grund.
 *
 * <p>Muster: Pure Fabrication (aus {@link Ocean} gelöst).
 */
final class OceanScenery {
    private final int width, height;

    OceanScenery(int width, int height) {
        this.width = width;
        this.height = height;
    }

    void drawLightShafts(Frame frame, double camX, double t) {
        // Lichtschächte von oben
        for (int s = 0; s < 4; s++) {
            double base =
                    ((s * 173 - camX * .08 + Math.sin(t * .2 + s) * 20) % (width + 160)
                                            + width
                                            + 160)
                                    % (width + 160)
                            - 80;
            for (int y = 0; y < height * .75; y++) {
                double fade = 1 - y / (height * .75);
                int x0 = (int) (base + y * .35);
                for (int w = 0; w < 18 + s * 5; w++)
                    if (((x0 + w + y) & 3) != 0) frame.add(x0 + w, y, 0xFF6FB8C8, .06 * fade);
            }
        }
    }

    void drawKelp(Frame frame, double camX, double t, int far) {
        // Tang
        for (int k = 0; k < 14; k++) {
            double x = ((k * 91 - camX * .32) % (width + 60) + width + 60) % (width + 60) - 30;
            int len = 50 + (k * 37) % 70;
            for (int y = 0; y < len; y++) {
                int px = (int) (x + Math.sin(y * .08 + t * .8 + k) * (y * .12));
                frame.pixel(px, height - y, Pal.mix(Pal.GREEN_0, far, .35));
                if (y % 9 == 4) frame.pixel(px + 1, height - y, Pal.GREEN_1);
            }
        }
    }
}
