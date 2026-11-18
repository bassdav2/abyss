package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PostProcess;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Teil des Golden-Master-Ziels «Pixelebene»: Lichtkarte und Nachbearbeitung, soweit sie ohne
 * Winkelfunktionen rechnen. Lichtkarte: Grundlicht, Punktlicht, Lichtschacht und das Anwenden mit
 * und ohne Leuchtebene in drei Rastergrössen. Nachbearbeitung: Schein, Farbstimmung samt ihrer
 * zwischengespeicherten Tabelle, Randabdunklung, Farbsaum und Bildblitz. Lichtkegel und
 * Wellenverzerrung stehen in {@link RenderPartsGolden}.
 */
final class PixelGoldenLight {
    /** Gruppe der Zeilen zur Lichtkarte. */
    static final String LIGHT = "lichtkarte";

    /** Gruppe der Zeilen zur Nachbearbeitung. */
    static final String POST = "nachbearbeitung";

    /** Breite der beleuchteten Probebilder in Pixeln. */
    static final int WIDTH = 40;

    /** Höhe der beleuchteten Probebilder in Pixeln. */
    static final int HEIGHT = 28;

    /** Rastergrössen der Lichtkarte: ein Lichtpunkt je 1, 2 oder 3 Bildpixel. */
    private static final int[] SCALES = {1, 2, 3};

    /** Erste beleuchtete Zeilen: über dem Bild, ganz oben, mitten im Bild, unter dem Bild. */
    private static final int[] TOPS = {-3, 0, 7, 100};

    /** Stärken des Scheins: keiner, die Werte des Spiels, übersteuert. */
    private static final double[] BLOOM_STRENGTHS = {0, .8, .85, .9, 2};

    /** Stärken der Randabdunklung: unter 0, keine, die Werte des Spiels, voll. */
    private static final double[] EDGE_STRENGTHS = {-1, 0, .3, .55, .85, 1};

    /** Anteile des Bildblitzes: unter 0, keiner, Zwischenwerte, voll, darüber. */
    private static final double[] FLASH_AMOUNTS = {-1, 0, .3, .6, 1, 2};

    /**
     * Verschiebungen des Farbsaums in Pixeln: keine, die beiden des Spiels, breiter als das Bild.
     */
    private static final int[] OFFSETS = {-1, 0, 1, 2, 60};

    /** Farbe der Schatten in der Farbstimmung des Titelbilds. */
    private static final int SHADOW = 0xFF0A1A36;

    /** Farbe der Lichter in der Farbstimmung des Titelbilds. */
    private static final int HIGHLIGHT = 0xFFB8E0FF;

    private PixelGoldenLight() {}

    /**
     * @return alle Zeilen zu Lichtkarte und Nachbearbeitung ohne Winkelfunktionen
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        for (int scale : SCALES) lines.addAll(lighting(scale));
        lines.addAll(emissiveLighting());
        lines.addAll(bloom());
        lines.addAll(grading());
        lines.addAll(overlays());
        return lines;
    }

    /**
     * @return gemustertes Probebild für Licht und Nachbearbeitung
     */
    static Frame picture() {
        return PixelGoldenInputs.canvas(WIDTH, HEIGHT);
    }

    /**
     * @return Leuchtebene in der Grösse des Probebilds: schwarz mit einem hellen Feld, einem Schein
     *     und einer Linie
     */
    static Frame emissive() {
        var frame = new Frame(WIDTH, HEIGHT);
        frame.clear(0);
        frame.fill(6, 5, 5, 4, 0xFFFFE29A);
        frame.glow(28, 16, 7, 0xFF6FE0D0, 1);
        frame.line(0, HEIGHT - 1, WIDTH - 1, HEIGHT - 6, 0xFFFF6B4F);
        return frame;
    }

    /**
     * Beleuchtet das Probebild mit einer frischen Lichtkarte.
     *
     * @param label Bezeichnung der Probe
     * @param scale Rastergrösse der Lichtkarte
     * @param lights Lichter, die vor dem Anwenden gesetzt werden
     * @return Zeile mit dem Hash des beleuchteten Bildes
     */
    static String lit(String label, int scale, Consumer<LightMap> lights) {
        var map = new LightMap(WIDTH, HEIGHT, scale);
        lights.accept(map);
        var picture = picture();
        map.apply(picture, null, 0);
        return LIGHT + " " + label + " raster=" + scale + " " + ArtGoldenSprites.frameText(picture);
    }

    private static List<String> lighting(int scale) {
        return List.of(
                lit("dunkel", scale, map -> {}),
                lit("grundlicht", scale, map -> map.ambient(0xFF7896B4, .92)),
                lit("grundlicht-ueberhell", scale, map -> map.ambient(0xFFFFFFFF, 2.5)),
                lit("punktlicht", scale, PixelGoldenLight::points),
                lit("lichtschacht", scale, PixelGoldenLight::shafts));
    }

    private static void points(LightMap map) {
        map.ambient(0xFF6A7A8A, .2);
        map.point(20, 14, 12, 0xFFFFC27A, .8);
        map.point(0, 0, 20, 0xFF9AD8FF, .5);
        map.point(39.5, 27.25, 6, 0xFFFF6B4F, 1.5);
        map.point(10, 20, 1.5, 0xFFFFFFFF, 1);
        map.point(10, 10, 1, 0xFFFFFFFF, 1);
        map.point(10, 10, 9, 0xFFFFFFFF, 0);
        map.point(-30, 14, 40, 0xFFB8FF9A, .3);
    }

    private static void shafts(LightMap map) {
        map.ambient(0xFF4A6A9A, .31);
        map.shaft(5, 0, 10, 28, 0xFF9CC8E8, .6);
        map.shaft(30, 10, 3, 8, 0xFFFFFFFF, 1);
        map.shaft(-4, -4, 8, 50, 0xFFFFC27A, .4);
        map.shaft(20, 5, .4, 10, 0xFFFFFFFF, 1);
    }

    private static List<String> emissiveLighting() {
        var lines = new ArrayList<String>();
        for (int top : TOPS) {
            var map = new LightMap(WIDTH, HEIGHT, 2);
            points(map);
            var picture = picture();
            map.apply(picture, emissive(), top);
            lines.add(
                    LIGHT
                            + " leuchtebene ab-zeile="
                            + top
                            + " "
                            + ArtGoldenSprites.frameText(picture));
        }
        var small = new LightMap(WIDTH / 2, HEIGHT / 2, 2);
        points(small);
        var picture = picture();
        small.apply(picture, null, 0);
        lines.add(LIGHT + " karte-kleiner-als-bild " + ArtGoldenSprites.frameText(picture));
        return lines;
    }

    private static List<String> bloom() {
        var lines = new ArrayList<String>();
        for (double strength : BLOOM_STRENGTHS) {
            var picture = picture();
            new PostProcess(WIDTH, HEIGHT).bloom(picture, emissive(), strength);
            lines.add(
                    POST
                            + " schein staerke="
                            + strength
                            + " "
                            + ArtGoldenSprites.frameText(picture));
        }
        var post = new PostProcess(WIDTH, HEIGHT);
        var twice = picture();
        post.bloom(twice, picture(), 1);
        post.bloom(twice, emissive(), .85);
        lines.add(POST + " schein-zweimal " + ArtGoldenSprites.frameText(twice));
        var odd = PixelGoldenInputs.canvas(WIDTH + 2, HEIGHT + 2);
        new PostProcess(WIDTH + 2, HEIGHT + 2)
                .bloom(odd, PixelGoldenInputs.canvas(WIDTH + 2, HEIGHT + 2), .85);
        lines.add(POST + " schein-ungerade-groesse " + ArtGoldenSprites.frameText(odd));
        return lines;
    }

    /** Wendet eine Farbstimmung auf ein frisches Probebild an. */
    private static String graded(PostProcess post, int shadow, int highlight, double amount) {
        var picture = picture();
        post.grade(picture, shadow, highlight, amount, 0);
        return ArtGoldenSprites.frameText(picture);
    }

    private static List<String> grading() {
        var lines = new ArrayList<String>();
        for (double amount : new double[] {0, .7, .8, 1})
            lines.add(
                    POST
                            + " stimmung staerke="
                            + amount
                            + " "
                            + graded(new PostProcess(WIDTH, HEIGHT), SHADOW, HIGHLIGHT, amount));
        for (int top : TOPS) {
            var picture = picture();
            new PostProcess(WIDTH, HEIGHT).grade(picture, 0xFF2A0A30, 0xFFFFB8F0, .8, top);
            lines.add(
                    POST + " stimmung ab-zeile=" + top + " " + ArtGoldenSprites.frameText(picture));
        }
        lines.add(POST + " stimmung-tabelle neue-farben " + regraded(SHADOW, 0xFFFFC08A, .8));
        lines.add(POST + " stimmung-tabelle feinere-staerke " + regraded(SHADOW, HIGHLIGHT, .8004));
        lines.add(POST + " stimmung-tabelle gleicher-schluessel " + collidingGrade());
        return lines;
    }

    /**
     * Die Tabelle der Farbstimmung wird nur neu gerechnet, wenn sich ihr Schlüssel ändert. Die
     * Probe wendet erst die Stimmung des Titelbilds an und danach eine zweite; zum Vergleich steht
     * daneben das Ergebnis der zweiten Stimmung allein.
     */
    private static String regraded(int shadow, int highlight, double amount) {
        var post = new PostProcess(WIDTH, HEIGHT);
        graded(post, SHADOW, HIGHLIGHT, .8);
        return "nach-anderer="
                + graded(post, shadow, highlight, amount)
                + " allein="
                + graded(new PostProcess(WIDTH, HEIGHT), shadow, highlight, amount);
    }

    /**
     * Zwei verschiedene Farbpaare mit demselben Schlüssel: Die zweite Stimmung erbt die Tabelle.
     */
    private static String collidingGrade() {
        var post = new PostProcess(WIDTH, HEIGHT);
        graded(post, 0x000011, 0x000000, .5);
        return "nach-anderer="
                + graded(post, 0x000000, 0x00001F, .5)
                + " allein="
                + graded(new PostProcess(WIDTH, HEIGHT), 0x000000, 0x00001F, .5);
    }

    private static List<String> overlays() {
        var lines = new ArrayList<String>();
        var post = new PostProcess(WIDTH, HEIGHT);
        for (double strength : EDGE_STRENGTHS) {
            var edge = picture();
            post.vignette(edge, strength, 0xFF05070D);
            post.vignette(edge, strength / 2, 0xFF6A1420);
            lines.add(POST + " rand staerke=" + strength + " " + ArtGoldenSprites.frameText(edge));
        }
        for (double amount : FLASH_AMOUNTS) {
            var flash = picture();
            post.flash(flash, 0xFFFFFFFF, amount);
            post.flash(flash, 0x0005070D, amount / 3);
            lines.add(POST + " blitz anteil=" + amount + " " + ArtGoldenSprites.frameText(flash));
        }
        for (int offset : OFFSETS) {
            var picture = picture();
            post.aberration(picture, offset);
            lines.add(
                    POST
                            + " farbsaum versatz="
                            + offset
                            + " "
                            + ArtGoldenSprites.frameText(picture));
        }
        return lines;
    }
}
