package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Zeichnet den Auftakt vor dem ersten Tauchgang: das treibende Boot, drei Erzählzeilen und den
 * Schriftzug.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst).
 */
final class SubmarineIntro {
    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final Ocean ocean;
    private final PixelFont font;
    private final SubmarineHull hull;

    SubmarineIntro(SubmarineScene.Stage stage, Ocean ocean, PixelFont font, SubmarineHull hull) {
        this.frame = stage.frame();
        this.emissive = stage.emissive();
        this.lights = stage.lights();
        this.post = stage.post();
        this.ocean = ocean;
        this.font = font;
        this.hull = hull;
    }

    void draw(double t, boolean calm) {
        emissive.clear(0);
        ocean.draw(frame, emissive, calm ? 0 : t * 10, 0, calm);
        lights.ambient(0xFF6A7A8A, .6);
        int boatX = (int) Math.round(-150 + t * 24);
        hull.draw(new SubmarineHull.Placement(boatX, 158, 280, 42), t, -1, -1, calm);
        lights.cone(boatX + 274, 160, 0, .28, 230, 0xFFBFE8FF, .8);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, .8);
        post.vignette(frame, .7, Pal.INK);
        String[] lines = {
            "U-24. SEIT JAHREN TAUCHT DAS BOOT DURCH DIE TIEFE.",
            "VORN AUF DER BRÜCKE BESTIMMT DER LOTSE DEN KURS.",
            "HINTEN IM HECK HAST DU NICHTS MEHR ZU VERLIEREN."
        };
        double out = Math.max(0, Math.min(1, (8.6 - t) * 2));
        drawStoryLines(lines, t, out);
        drawIntroTitle(t, out);
        String skip = "TASTE · ÜBERSPRINGEN";
        font.drawShadow(frame, skip, 474 - font.width(skip, 1), 258, 0x90C8D4DC, Pal.OUTLINE, 1);
        if (t > 8.2) post.flash(frame, Pal.INK, Math.min(1, (t - 8.2) / .8));
    }

    private void drawStoryLines(String[] lines, double t, double out) {
        for (int i = 0; i < lines.length; i++) {
            double a = Math.max(0, Math.min(1, (t - .6 - i * 1.6) * 1.5)) * out;
            if (a > 0)
                font.drawCentered(
                        frame,
                        lines[i],
                        240,
                        44 + i * 16,
                        Frame.alpha(Pal.BONE, a),
                        Frame.alpha(Pal.OUTLINE, a),
                        1);
        }
    }

    private void drawIntroTitle(double t, double out) {
        double title = Math.max(0, Math.min(1, (t - 5.4) * 1.5)) * out;
        if (title > 0) {
            String text = "VOM HECK BIS ZUR BRÜCKE";
            font.drawOutlined(
                    frame,
                    text,
                    240 - font.width(text, 2) / 2,
                    214,
                    Frame.alpha(Pal.RUST_6, title),
                    Frame.alpha(Pal.OUTLINE, title),
                    2);
        }
    }
}
