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
    private final SubmarineEndingBackdrop backdrop;

    SubmarineEnding(SubmarineScene.Stage stage, PixelFont font, SubmarineHull hull) {
        this.frame = stage.frame();
        this.emissive = stage.emissive();
        this.lights = stage.lights();
        this.post = stage.post();
        this.font = font;
        this.hull = hull;
        this.backdrop = new SubmarineEndingBackdrop(frame, emissive);
    }

    void draw(double t, boolean calm) {
        emissive.clear(0);
        double rise = Math.min(1, t / 8.0);
        double ease = rise * rise * (3 - 2 * rise);
        int surface = (int) Math.round(-30 + ease * 118);
        backdrop.drawSkyAndSea(surface, ease);
        backdrop.drawSun(surface);
        backdrop.drawRisingShafts(t, calm, surface, ease);
        int subX = (int) Math.round(30 + ease * 60), subY = (int) Math.round(236 - ease * 124);
        lights.ambient(0xFFC0DCF0, .9 + .15 * ease);
        hull.draw(new SubmarineHull.Placement(subX, subY, 330, 50), t, -1, -1, calm);
        backdrop.drawWaveLine(t, surface);
        if (ease > .98 && !calm) backdrop.drawSpray(t, subX, surface);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, .9);
        post.vignette(frame, .3, Pal.INK);
        drawEndingTitles(t);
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
