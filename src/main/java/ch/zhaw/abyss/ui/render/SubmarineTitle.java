package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Zeichnet das Titelbild: Meer mit Lichtschächten, das gleitende Boot und den Schriftzug.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst).
 */
final class SubmarineTitle {
    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final Ocean ocean;
    private final PixelFont font;
    private final SubmarineHull hull;

    SubmarineTitle(SubmarineScene.Stage stage, Ocean ocean, PixelFont font, SubmarineHull hull) {
        this.frame = stage.frame();
        this.emissive = stage.emissive();
        this.lights = stage.lights();
        this.post = stage.post();
        this.ocean = ocean;
        this.font = font;
        this.hull = hull;
    }

    void draw(double time, boolean calm, boolean showTitle) {
        emissive.clear(0);
        double drift = calm ? 0 : time * 6;
        ocean.draw(frame, emissive, drift, 3, calm);
        drawSurfaceShafts(time, calm);
        int bob = calm ? 0 : (int) Math.round(Math.sin(time * .6) * 2);
        lights.ambient(0xFF7896B4, .92);
        hull.draw(new SubmarineHull.Placement(24, 150 + bob, 432, 64), time, -1, -1, calm);
        lights.point(440, 150 + bob, 120, 0xFFBFE8FF, .6);
        lights.cone(456, 150 + bob, 0, .3, 260, 0xFFBFE8FF, .8);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, .9);
        post.grade(frame, 0xFF0A1A36, 0xFFB8E0FF, .7, 0);
        post.vignette(frame, .55, Pal.INK);
        if (showTitle) drawLogo();
    }

    private void drawSurfaceShafts(double time, boolean calm) {
        // Lichtschächte von der Oberfläche
        for (int k = 0; k < 6; k++) {
            double sway = calm ? 0 : Math.sin(time * .3 + k * 1.3) * 6;
            int sx = 30 + k * 84 + (int) sway;
            int width = 14 + (k * 7) % 12;
            for (int yy = 0; yy < 230; yy++) {
                double fade = (1 - yy / 230.0) * (.05 + .02 * ((k * 5) % 3));
                frame.addRect(sx + yy * 2 / 5, yy, width, 1, 0xFF9CC8E8, fade);
            }
        }
    }

    private void drawLogo() {
        int w = font.width("ABYSS", 7);
        int x = 240 - w / 2, y = 30;
        font.drawOutlined(frame, "ABYSS", x, y, Pal.BONE, Pal.OUTLINE, 7);
        for (int yy = y + 28; yy < y + 49; yy++)
            for (int xx = x - 2; xx < x + w + 2; xx++) {
                int c = frame.pixels()[yy * frame.width() + xx];
                if (c == Pal.BONE)
                    frame.pixels()[yy * frame.width() + xx] =
                            Pal.mix(Pal.BONE, Pal.TEAL_5, (yy - y - 28) / 24.0);
            }
        font.drawCentered(
                frame, "VOM HECK BIS ZUR BRÜCKE", 240, y + 58, Pal.RUST_6, Pal.OUTLINE, 1);
    }
}
