package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Das Boot im Längsschnitt: für den Titelbildschirm langsam durch die Tiefe gleitend, für die
 * Bootskarte mit markierter Position. Vom Heck (links) bis zur Brücke (rechts) liegen 24
 * beleuchtete Räume in vier farbig gekennzeichneten Sektionen.
 */
public final class SubmarineScene {
    static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
    private final Frame frame, emissive;
    private final LightMap lights;
    private final PostProcess post;
    private final Ocean ocean;
    private final PixelFont font;
    private final SubmarineHull hull;

    SubmarineScene(
            Frame frame,
            Frame emissive,
            LightMap lights,
            PostProcess post,
            Ocean ocean,
            PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.lights = lights;
        this.post = post;
        this.ocean = ocean;
        this.font = font;
        this.hull = new SubmarineHull(frame, emissive, lights, font);
    }

    /**
     * Titelbild mit Schriftzug.
     *
     * @param time Zeit in Sekunden
     * @param calm ruhige Darstellung
     * @param showTitle Schriftzug zeichnen
     */
    void title(double time, boolean calm, boolean showTitle) {
        emissive.clear(0);
        double drift = calm ? 0 : time * 6;
        ocean.draw(frame, emissive, drift, 3, calm);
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
        int bob = calm ? 0 : (int) Math.round(Math.sin(time * .6) * 2);
        lights.ambient(0xFF7896B4, .92);
        hull.draw(new SubmarineHull.Placement(24, 150 + bob, 432, 64), time, -1, -1, calm);
        lights.point(440, 150 + bob, 120, 0xFFBFE8FF, .6);
        lights.cone(456, 150 + bob, 0, .3, 260, 0xFFBFE8FF, .8);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, .9);
        post.grade(frame, 0xFF0A1A36, 0xFFB8E0FF, .7, 0);
        post.vignette(frame, .55, Pal.INK);
        if (showTitle) {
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

    /**
     * Kurzer Auftakt vor dem ersten Tauchgang: Das Boot treibt durch die Tiefe, drei Zeilen
     * erzählen die Ausgangslage.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param calm ruhige Darstellung
     */
    void intro(double t, boolean calm) {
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

    /**
     * Abschluss nach dem Sieg: Das Boot steigt aus der Tiefe zur Oberfläche auf.
     *
     * @param t Sekunden seit Beginn der Szene
     * @param calm ruhige Darstellung
     */
    void ending(double t, boolean calm) {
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
                int dither = BAYER[(y & 3) * 4 + (x & 3)];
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

    /**
     * Bootskarte mit Position und Route.
     *
     * @param time Zeit
     * @param current aktuelle Raumtiefe
     * @param bossDepths ob Bosspositionen markiert werden
     */
    void map(double time, int current, boolean bossDepths) {
        emissive.clear(0);
        ocean.draw(frame, emissive, time * 4, 3, true);
        lights.ambient(0xFF7896B4, .9);
        hull.draw(
                new SubmarineHull.Placement(20, 138, 440, 76),
                time,
                current,
                bossDepths ? 1 : 0,
                false);
        lights.apply(frame, emissive, 0);
        post.bloom(frame, emissive, .8);
        post.vignette(frame, .5, Pal.INK);
    }
}
