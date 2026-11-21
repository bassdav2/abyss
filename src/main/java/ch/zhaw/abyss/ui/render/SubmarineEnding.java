package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Zeichnet die Siegesszene: Das Boot steigt aus der Tiefe zur Oberfläche auf.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst).
 */
final class SubmarineEnding {
    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final PixelFont font;
    private final SubmarineHull hull;

    SubmarineEnding(SubmarineScene.Stage stage, PixelFont font, SubmarineHull hull) {
        this.frame = stage.frame();
        this.emissive = stage.emissive();
        this.lights = stage.lights();
        this.post = stage.post();
        this.font = font;
        this.hull = hull;
    }

    void draw(double t, boolean calm) {
        emissive.clear(0);
        double rise = Math.min(1, t / 8.0);
        double ease = rise * rise * (3 - 2 * rise);
        int surface = (int) Math.round(-30 + ease * 118);
        drawSkyAndSea(surface, ease);
        drawSun(surface);
        drawRisingShafts(t, calm, surface, ease);
        int subX = (int) Math.round(30 + ease * 60), subY = (int) Math.round(236 - ease * 124);
        lights.ambient(0xFFC0DCF0, .9 + .15 * ease);
        hull.draw(new SubmarineHull.Placement(subX, subY, 330, 50), t, -1, -1, calm);
        drawWaveLine(t, surface);
        if (ease > .98 && !calm) drawSpray(t, subX, surface);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, .9);
        post.vignette(frame, .3, Pal.INK);
        drawEndingTitles(t);
    }

    private void drawSkyAndSea(int surface, double ease) {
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

    private void drawSun(int surface) {
        if (surface > 12) {
            int sunY = surface - 20;
            frame.disc(424, sunY, 11, 0xFFFFF2CC);
            emissive.glow(424, sunY, 28, 0xFFFFE0A0, .9);
        }
    }

    private void drawRisingShafts(double t, boolean calm, int surface, double ease) {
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

    private void drawWaveLine(double t, int surface) {
        for (int x = 0; x < frame.width(); x++) {
            int wy = surface + (int) Math.round(Math.sin(x * .09 + t * 2.2) * 1.5);
            frame.fill(x, wy, 1, 2, 0xFFE8F8FF);
        }
    }

    private void drawSpray(double t, int subX, int surface) {
        for (int k = 0; k < 16; k++) {
            int fx = subX + 200 + (int) (Math.sin(t * 3 + k * 1.7) * 30);
            frame.pixel(fx, surface - 1 - (k % 3), 0xFFFFFFFF);
        }
    }

    private void drawEndingTitles(double t) {
        double title = Math.max(0, Math.min(1, (t - 1.2) * 1.5));
        if (title > 0) {
            String text = "BRÜCKE EROBERT";
            font.drawOutlined(
                    frame,
                    text,
                    240 - font.width(text, 3) / 2,
                    22,
                    Frame.alpha(Pal.BONE, title),
                    Frame.alpha(Pal.OUTLINE, title),
                    3);
        }
        double sub = Math.max(0, Math.min(1, (t - 2.8) * 1.5));
        if (sub > 0)
            font.drawCentered(
                    frame,
                    "DAS BOOT STEIGT AUF. DU BESTIMMST DEN KURS.",
                    240,
                    52,
                    Frame.alpha(Pal.RUST_7, sub),
                    Frame.alpha(Pal.OUTLINE, sub),
                    1);
        if (t > 2 && ((int) (t * 2)) % 2 == 0)
            font.drawCentered(frame, "LEERTASTE · WEITER", 240, 256, Pal.BONE, Pal.OUTLINE, 1);
    }
}
