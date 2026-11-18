package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.CANVAS_HEIGHT;
import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.CANVAS_WIDTH;
import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.COLORS;
import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.OPAQUE;
import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.drawn;
import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.stencil;
import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.tone;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.List;

/**
 * Golden-Master-Ziel «Pixelebene»: hält die Grundoperationen fest, aus denen jedes Bild des Spiels
 * entsteht. Diese Klasse prüft den Bildpuffer (Punkte, Flächen, Linien, Kreise, Einzelbilder mit
 * Tönung und Deckkraft, Vergrössern, Streifen, Ausschnitt), die Farbfunktionen und das Einzelbild
 * samt Skalierung; Schrift, Paletten, Pinsel, Lichtkarte und Nachbearbeitung liefern die
 * Nachbarklassen.
 *
 * <p>Jede Probe läuft auf einem gemusterten Bildpuffer mit festen Eingaben; die Zahlen in den
 * Proben sind diese Eingaben (Koordinaten, Grössen, Farben). Jede Zeichenprobe läuft zweimal, frei
 * und unter einem Ausschnitt. Alle Rechnungen dieser Datei sind ganzzahlig oder benutzen nur
 * Grundrechenarten, Wurzel und Rundung; die Sollwerte gelten deshalb auf jeder Plattform.
 * Operationen mit Winkelfunktionen stehen in {@link RenderPartsGolden}.
 */
public final class PixelGolden {
    /** Solldatei: Grundoperationen der Pixelebene, portabel. */
    public static final String FILE = "pixel.txt";

    /** Gruppe der Zeilen zum Bildpuffer. */
    private static final String FRAME = "bild";

    /** Gruppe der Zeilen zu den Farbfunktionen. */
    private static final String COLOR = "farbe";

    /** Gruppe der Zeilen zum Einzelbild. */
    private static final String SPRITE = "einzelbild";

    /** Deckkraft von drei Vierteln als oberstes Byte eines Farbwerts. */
    private static final int VEIL = 0xC0000000;

    /** Schrittweite der Rasterproben in Pixeln; das Raster reicht über alle Ränder hinaus. */
    private static final int GRID_STEP = 3;

    /** Überstand der Rasterproben über den Bildrand in Pixeln. */
    private static final int GRID_MARGIN = 2;

    /** Höchstzahl der Punkte einer Linie; danach bricht der Bildpuffer die Linie ab. */
    private static final int LINE_GUARD = 4096;

    /** Ziel einer Linie in Pixeln, die weit länger wäre als die Höchstzahl ihrer Punkte. */
    private static final int ENDLESS = 6000;

    /** Stärken für Licht, Tönung und Deckkraft: unter 0, 0, Zwischenwerte, 1 und darüber. */
    private static final double[] AMOUNTS = {-.5, 0, .3, .999, 1, 1.7};

    /** Stufen der Deckkraft für die Mischung zweier Farben. */
    private static final int[] BLEND_ALPHAS = {0, 1, 64, 127, 128, 200, 254, 255};

    /** Vergrösserungen des Einzelbilds: verkleinert, unverändert, Koloss, ganzzahlig, krumm. */
    private static final double[] SCALES = {.01, .3, .5, 1, ArtGolden.GIANT_FACTOR, 2, 2.5, 3.3};

    private PixelGolden() {}

    /**
     * @return alle Zeilen der Solldatei {@link #FILE}
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(frames());
        lines.addAll(colors());
        lines.addAll(sprites());
        lines.addAll(PixelGoldenFont.lines());
        lines.addAll(PixelGoldenPalette.lines());
        lines.addAll(PixelGoldenPainter.lines());
        lines.addAll(PixelGoldenLight.lines());
        return lines;
    }

    /**
     * @return Zeilen zu allen Zeichenoperationen des Bildpuffers
     */
    public static List<String> frames() {
        var lines = new ArrayList<String>();
        lines.add(emptyFrame());
        lines.addAll(points());
        lines.addAll(areas());
        lines.addAll(strokes());
        lines.addAll(rounds());
        lines.addAll(spriteDrawing());
        lines.addAll(spriteVariants());
        lines.addAll(copies());
        return lines;
    }

    private static String emptyFrame() {
        var frame = new Frame(CANVAS_WIDTH, CANVAS_HEIGHT);
        return FRAME
                + " neu "
                + frame.width()
                + "x"
                + frame.height()
                + " "
                + ArtGoldenSprites.frameText(frame);
    }

    private static List<String> points() {
        return List.of(
                drawn(FRAME, "leeren", f -> f.clear(0x00123456)),
                drawn(FRAME, "ausschnitt-leer", PixelGolden::emptyClip),
                drawn(FRAME, "ausschnitt-zurueck", PixelGolden::resetClip),
                drawn(FRAME, "ausschnitt-uebergross", PixelGolden::hugeClip),
                drawn(FRAME, "punkt", f -> grid(f, (x, y, n) -> f.pixel(x, y, tone(n)))),
                drawn(
                        FRAME,
                        "licht",
                        f ->
                                grid(
                                        f,
                                        (x, y, n) ->
                                                f.add(
                                                        x,
                                                        y,
                                                        COLORS[n % COLORS.length],
                                                        AMOUNTS[n % AMOUNTS.length]))));
    }

    private static void emptyClip(Frame frame) {
        frame.clip(10, 10, 0, 0);
        frame.fill(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT, 0xFFFFFFFF);
    }

    private static void resetClip(Frame frame) {
        frame.clip(10, 10, 4, 4);
        frame.resetClip();
        frame.fill(1, 1, CANVAS_WIDTH - 2, CANVAS_HEIGHT - 2, 0x80FFFFFF);
    }

    private static void hugeClip(Frame frame) {
        frame.clip(-20, -20, 500, 500);
        frame.fill(-5, -5, 500, 500, 0x80FF0000);
    }

    /** Empfänger eines Rasterpunkts. */
    @FunctionalInterface
    private interface GridPoint {
        /**
         * @param x Spalte
         * @param y Zeile
         * @param index laufende Nummer des Punkts
         */
        void at(int x, int y, int index);
    }

    /** Läuft ein Raster ab, das auf allen Seiten über den Bildrand hinausreicht. */
    private static void grid(Frame frame, GridPoint point) {
        int index = 0;
        for (int y = -GRID_MARGIN; y < frame.height() + GRID_MARGIN; y += GRID_STEP)
            for (int x = -GRID_MARGIN; x < frame.width() + GRID_MARGIN; x += GRID_STEP)
                point.at(x, y, index++);
    }

    private static List<String> areas() {
        return List.of(
                drawn(FRAME, "flaeche-deckend", f -> f.fill(2, 2, 30, 20, 0xFF336699)),
                drawn(FRAME, "flaeche-halb", f -> f.fill(2, 2, 30, 20, 0x80336699)),
                drawn(FRAME, "flaeche-durchsichtig", f -> f.fill(8, 6, 20, 12, 0x00336699)),
                drawn(FRAME, "flaeche-ueber-rand", PixelGolden::fillsAcrossEdges),
                drawn(FRAME, "flaeche-ohne-groesse", PixelGolden::fillsWithoutSize),
                drawn(FRAME, "lichtflaeche", PixelGolden::lightAreas),
                drawn(FRAME, "rahmen", PixelGolden::borders),
                drawn(FRAME, "rahmen-schmal", PixelGolden::thinBorders));
    }

    private static void fillsAcrossEdges(Frame frame) {
        frame.fill(-4, -3, 10, 8, 0xC0FF0000);
        frame.fill(CANVAS_WIDTH - 5, 4, 20, 6, 0xC000FF00);
        frame.fill(10, CANVAS_HEIGHT - 3, 6, 20, 0xC00000FF);
        frame.fill(-100, 15, 400, 2, 0xFF010203);
    }

    private static void fillsWithoutSize(Frame frame) {
        frame.fill(5, 5, 0, 10, 0xFFFFFFFF);
        frame.fill(5, 5, 10, 0, 0xFFFFFFFF);
        frame.fill(20, 20, -6, -6, 0xFFFFFFFF);
    }

    private static void lightAreas(Frame frame) {
        frame.addRect(3, 3, 12, 9, 0xFF8040, .5);
        frame.addRect(-5, 20, 30, 40, 0x4080FF, 1.5);
        frame.addRect(30, -5, 40, 12, 0xFFFFFF, .1);
        frame.addRect(20, 12, 8, 8, 0xFFFFFF, 0);
    }

    private static void borders(Frame frame) {
        frame.rect(5, 5, 20, 10, 0xFFFFFFFF);
        frame.rect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT, 0xFF00FF00);
        frame.rect(-3, 20, 12, 30, 0x80FF00FF);
        frame.rect(30, 8, 14, 14, 0x40000000);
    }

    private static void thinBorders(Frame frame) {
        frame.rect(4, 4, 1, 1, 0x80FFFFFF);
        frame.rect(8, 4, 2, 2, 0x80FFFFFF);
        frame.rect(14, 4, 9, 1, 0x80FFFFFF);
        frame.rect(26, 4, 1, 9, 0x80FFFFFF);
        frame.rect(30, 4, 9, 2, 0x80FFFFFF);
        frame.rect(4, 18, 0, 5, 0x80FFFFFF);
    }

    private static List<String> strokes() {
        return List.of(
                drawn(FRAME, "linie-stern", f -> star((x, y, n) -> f.line(24, 18, x, y, tone(n)))),
                drawn(FRAME, "linie-punkt", f -> f.line(7, 7, 7, 7, 0xFFFFFFFF)),
                drawn(
                        FRAME,
                        "linie-endlos",
                        f -> f.line(20 - LINE_GUARD, 9, ENDLESS, 9, 0xFFFFFFFF)),
                drawn(
                        FRAME,
                        "lichtlinie-stern",
                        f ->
                                star(
                                        (x, y, n) ->
                                                f.lineAdd(
                                                        24,
                                                        18,
                                                        x,
                                                        y,
                                                        COLORS[n % COLORS.length],
                                                        AMOUNTS[n % AMOUNTS.length]))),
                drawn(
                        FRAME,
                        "lichtlinie-endlos",
                        f -> f.lineAdd(27 + LINE_GUARD, 24, -ENDLESS, 24, 0x808080, .5)));
    }

    /** Liefert Endpunkte rund um die Bildmitte: alle Richtungen, flach, steil und über den Rand. */
    private static void star(GridPoint end) {
        int[][] ends = {
            {47, 18}, {47, 30}, {40, 35}, {24, 40}, {10, 35}, {-3, 25}, {0, 18}, {2, 4},
            {12, 0}, {24, -5}, {33, 1}, {50, 6}, {25, 18}, {24, 19}, {60, 60}, {-9, -9}
        };
        for (int index = 0; index < ends.length; index++)
            end.at(ends[index][0], ends[index][1], index + 1);
    }

    private static List<String> rounds() {
        return List.of(
                drawn(FRAME, "scheibe", f -> radii((x, y, r) -> f.disc(x, y, r, veiled(r)))),
                drawn(FRAME, "scheibe-gross", PixelGolden::bigDiscs),
                drawn(FRAME, "scheibe-ueber-rand", f -> f.disc(46, 2, 9, 0xC0FFFFFF)),
                drawn(FRAME, "kreis", f -> radii((x, y, r) -> f.circle(x, y, r, veiled(r)))),
                drawn(FRAME, "kreis-gross", PixelGolden::bigCircles),
                drawn(FRAME, "kreis-ueber-rand", f -> f.circle(1, 33, 11, 0xC0FFFFFF)),
                drawn(
                        FRAME,
                        "schein",
                        f ->
                                radii(
                                        (x, y, r) ->
                                                f.glow(
                                                        x,
                                                        y,
                                                        r,
                                                        COLORS[r % COLORS.length],
                                                        AMOUNTS[(r + 2) % AMOUNTS.length]))),
                drawn(FRAME, "schein-gross", f -> f.glow(30, 14, 25, 0xFFE0A0, .9)),
                drawn(FRAME, "schein-ohne-radius", f -> f.glow(10, 10, -3, 0xFFFFFF, 1)));
    }

    /** Farbe für runde Formen: zu drei Vierteln deckend, mit dem Radius wechselnd. */
    private static int veiled(int radius) {
        return VEIL | COLORS[radius % COLORS.length];
    }

    private static void bigDiscs(Frame frame) {
        frame.disc(24, 18, 18, veiled(2));
        frame.disc(8, 26, 12, veiled(3));
        frame.disc(40, 8, 5, 0xFFFFFFFF);
    }

    private static void bigCircles(Frame frame) {
        frame.circle(24, 18, 17, veiled(2));
        frame.circle(8, 26, 12, veiled(3));
        frame.circle(24, 18, 16, 0xFFFFFFFF);
    }

    /** Liefert Mittelpunkte in einem Raster mit wachsendem Radius von 0 bis 11. */
    private static void radii(GridPoint center) {
        for (int radius = 0; radius < 12; radius++)
            center.at(4 + (radius % 4) * 13, 5 + (radius / 4) * 12, radius);
    }

    private static List<String> spriteDrawing() {
        var sprite = stencil();
        return List.of(
                drawn(FRAME, "figur", f -> places((x, y, n) -> f.draw(sprite, x, y, false))),
                drawn(
                        FRAME,
                        "figur-gespiegelt",
                        f -> places((x, y, n) -> f.draw(sprite, x, y, true))),
                drawn(FRAME, "figur-fehlt", f -> f.draw(null, 10, 10, false)),
                drawn(FRAME, "figur-getoent", f -> tinted(f, sprite)),
                drawn(FRAME, "figur-durchscheinend", f -> faded(f, sprite)),
                drawn(
                        FRAME,
                        "figur-schatten",
                        f -> places((x, y, n) -> f.silhouette(sprite, x, y, n % 2 == 1, tone(n)))),
                drawn(FRAME, "figur-schatten-fehlt", f -> f.silhouette(null, 5, 5, false, -1)));
    }

    /** Liefert Ankerpositionen: mitten im Bild, an jedem Rand angeschnitten und ganz ausserhalb. */
    private static void places(GridPoint anchor) {
        int[][] spots = {
            {12, 14}, {30, 20}, {2, 3}, {46, 8}, {24, 37}, {-3, 30}, {47, 35}, {70, 70}, {22, 9}
        };
        for (int index = 0; index < spots.length; index++)
            anchor.at(spots[index][0], spots[index][1], index + 1);
    }

    private static void tinted(Frame frame, Sprite sprite) {
        for (int index = 0; index < AMOUNTS.length; index++)
            frame.draw(sprite, 6 + index * 7, 12, index % 2 == 1, 0xFFFFFFFF, AMOUNTS[index], 1);
        for (int index = 0; index < AMOUNTS.length; index++)
            frame.draw(sprite, 6 + index * 7, 26, false, 0x80D8403A, AMOUNTS[index], .7);
    }

    private static void faded(Frame frame, Sprite sprite) {
        for (int index = 0; index < AMOUNTS.length; index++)
            frame.draw(sprite, 6 + index * 7, 18, index % 2 == 0, 0, 0, AMOUNTS[index]);
    }

    private static List<String> spriteVariants() {
        var sprite = stencil();
        return List.of(
                drawn(FRAME, "figur-licht", f -> lit(f, sprite)),
                drawn(FRAME, "figur-licht-fehlt", f -> f.drawAdd(null, 5, 5, false, 1)),
                drawn(FRAME, "figur-vergroessert-1", f -> f.drawScaled(sprite, 3, 2, 1, 1)),
                drawn(FRAME, "figur-vergroessert-2", f -> f.drawScaled(sprite, 3, 2, 2, .999)),
                drawn(FRAME, "figur-vergroessert-3", f -> f.drawScaled(sprite, 30, 20, 3, .5)),
                drawn(
                        FRAME,
                        "figur-vergroessert-ueberdeckt",
                        f -> f.drawScaled(sprite, 9, 9, 4, 3)),
                drawn(FRAME, "figur-vergroessert-nichts", f -> scaledToNothing(f, sprite)));
    }

    private static void lit(Frame frame, Sprite sprite) {
        for (int index = 0; index < AMOUNTS.length; index++)
            frame.drawAdd(sprite, 6 + index * 7, 12, index % 2 == 1, AMOUNTS[index]);
        frame.drawAdd(sprite.glow(), -2, 30, false, 3);
        frame.drawAdd(sprite.glow(), 47, 35, true, .5);
    }

    private static void scaledToNothing(Frame frame, Sprite sprite) {
        frame.drawScaled(sprite, 3, 2, 0, 1);
        frame.drawScaled(sprite, 3, 2, 2, 0);
        frame.drawScaled(sprite, 3, 2, 2, -1);
        frame.drawScaled(null, 3, 2, 2, 1);
    }

    private static List<String> copies() {
        var small = PixelGoldenInputs.veiled(16, 10);
        var wide = PixelGoldenInputs.veiled(60, 50);
        int[] strip = PixelGoldenInputs.translucent(64, 20, 1);
        return List.of(
                drawn(FRAME, "vergroessern-1", f -> f.upscale(small, 1)),
                drawn(FRAME, "vergroessern-2", f -> f.upscale(small, 2)),
                drawn(FRAME, "vergroessern-3", f -> f.upscale(small, 3)),
                drawn(FRAME, "vergroessern-4", f -> f.upscale(small, 4)),
                drawn(FRAME, "vergroessern-zu-gross", f -> f.upscale(wide, 2)),
                drawn(FRAME, "streifen", f -> f.copyStrip(strip, 64, 7, 4, 12)),
                drawn(FRAME, "streifen-links-ueber", f -> f.copyStrip(strip, 64, -5, 0, 100)),
                drawn(FRAME, "streifen-rechts-ueber", f -> f.copyStrip(strip, 64, 40, 30, 15)),
                drawn(FRAME, "streifen-oben-ueber", f -> f.copyStrip(strip, 64, 0, -6, 15)),
                drawn(FRAME, "streifen-ohne-zeilen", f -> f.copyStrip(strip, 64, 0, 3, 0)));
    }

    /**
     * @return Zeilen zu den Farbfunktionen des Bildpuffers: Mischen, Addieren, Überblenden und
     *     Deckkraft setzen, je ein Hash über ein festes Gitter von Eingaben
     */
    public static List<String> colors() {
        var blend = new Hash64();
        var add = new Hash64();
        var mix = new Hash64();
        var alpha = new Hash64();
        for (int below : COLORS)
            for (int above : COLORS) {
                for (int level : BLEND_ALPHAS) blend.add(Frame.blend(below, above, level));
                for (double amount : AMOUNTS) {
                    if (amount >= 0) add.add(Frame.addColor(OPAQUE | below, above, amount));
                    mix.add(Frame.mix(below, OPAQUE | above, amount));
                }
            }
        for (int color : COLORS)
            for (double amount : AMOUNTS) alpha.add(Frame.alpha(OPAQUE | color, amount));
        return List.of(
                COLOR + " mischen " + blend.hex(),
                COLOR + " addieren " + add.hex(),
                COLOR + " ueberblenden " + mix.hex(),
                COLOR + " deckkraft " + alpha.hex(),
                COLOR
                        + " beispiele "
                        + ArtGoldenSprites.colorText(Frame.blend(0x102030, 0xF0E0D0, 128))
                        + " "
                        + ArtGoldenSprites.colorText(Frame.addColor(0xFF102030, 0xF0E0D0, .5))
                        + " "
                        + ArtGoldenSprites.colorText(Frame.mix(0xFF102030, 0xFFF0E0D0, .25))
                        + " "
                        + ArtGoldenSprites.colorText(Frame.alpha(0xFF102030, .5)));
    }

    /**
     * @return Zeilen zum Einzelbild: Abfragen, Leuchtebene, Ablehnung falscher Pixelzahlen und
     *     Skalierung mit allen Faktoren
     */
    public static List<String> sprites() {
        var lines = new ArrayList<String>();
        var sprite = stencil();
        lines.add(SPRITE + " mass " + ArtGoldenSprites.spriteText(sprite));
        lines.add(SPRITE + " abfragen " + probes(sprite));
        lines.add(SPRITE + " kopie " + copyText(sprite));
        lines.add(SPRITE + " leuchtebene " + glowText());
        lines.add(SPRITE + " falsche-pixelzahl " + rejectionText());
        for (double factor : SCALES)
            lines.add(
                    SPRITE
                            + " skaliert faktor="
                            + factor
                            + " "
                            + ArtGoldenSprites.spriteText(sprite.scaled(factor)));
        return lines;
    }

    /** Fragt Pixel innerhalb und rund um das Einzelbild ab. */
    private static String probes(Sprite sprite) {
        var hash = new Hash64();
        for (int y = -1; y <= sprite.height(); y++)
            for (int x = -1; x <= sprite.width(); x++) hash.add(sprite.get(x, y));
        return hash.hex();
    }

    private static String copyText(Sprite sprite) {
        int before = sprite.get(1, 0);
        sprite.pixels()[1] = ~before;
        return "abfrage-liefert-kopie=" + (sprite.get(1, 0) == before ? "ja" : "nein");
    }

    private static String glowText() {
        var plain = new Sprite(new int[] {1, 2, 3, 4}, 2, 2, 0, 1);
        var glow = new Sprite(new int[] {5, 6, 7, 8}, 2, 2, 1, 0);
        boolean none = plain.glow() == null;
        boolean same = plain.withGlow(glow) == plain;
        return "anfangs-ohne="
                + (none ? "ja" : "nein")
                + " setzen-liefert-dasselbe="
                + (same ? "ja" : "nein")
                + " danach="
                + ArtGoldenSprites.spriteText(plain);
    }

    private static String rejectionText() {
        try {
            new Sprite(new int[5], 2, 3, 0, 0);
            return "angenommen";
        } catch (IllegalArgumentException rejected) {
            return "abgelehnt";
        }
    }
}
