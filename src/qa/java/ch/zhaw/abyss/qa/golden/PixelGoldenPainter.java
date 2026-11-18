package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.art.Painter;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Teil des Golden-Master-Ziels «Pixelebene»: der Pinsel, mit dem alle Grafiken gemalt werden. Je
 * Zeichenprimitiv entsteht eine Zeile mit dem Einzelbild, das der Pinsel danach liefert (Farbebene
 * und Leuchtebene): Punkte, Rechtecke, Kasten, Ellipse, Kugel, Strich, Linie, Vieleck, Bitmuster,
 * Kontur, Randlicht, Ersetzen und Löschen. Nur Grundrechenarten und Rundung, also portabel; der
 * gedrehte Stempel rechnet mit Winkelfunktionen und steht in {@link RenderPartsGolden}.
 */
final class PixelGoldenPainter {
    /** Gruppe der Zeilen zum Pinsel. */
    static final String GROUP = "pinsel";

    /** Breite der Malfläche der Proben in Pixeln. */
    static final int WIDTH = 24;

    /** Höhe der Malfläche der Proben in Pixeln. */
    static final int HEIGHT = 20;

    /** Höchstzahl der Punkte einer Linie; danach bricht der Pinsel die Linie ab. */
    private static final int LINE_GUARD = 2048;

    /** Ziel einer Linie in Pixeln, die weit länger wäre als die Höchstzahl ihrer Punkte. */
    private static final int ENDLESS = 3000;

    /** Farbrampe der Proben mit drei Stufen: dunkel, mittel, hell. */
    private static final int[] RAMP_3 = {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6};

    /** Farbrampe der Proben mit vier Stufen: dunkel, mittel, hell, Glanz. */
    private static final int[] RAMP_4 = {Pal.RUST_1, Pal.RUST_3, Pal.RUST_5, Pal.RUST_7};

    /** Bitmuster der Proben: Kleinbuchstaben malen, Grossbuchstaben leuchten, {@code O} nicht. */
    static final String[] BITMAP = {"..aa..", ".aBBa.", "aOccOa", ".a  a.", "x.aa.B"};

    /** Farben des Bitmusters als Paare aus Zeichen und Farbe. */
    static final Object[] BITMAP_COLORS = {
        "a", Pal.STEEL_5, "B", Pal.TEAL_5, "O", Pal.RUST_6, "c", Pal.RED_3
    };

    /** Farben, zwischen denen die Linienprobe wechselt. */
    private static final int[] BASE_TONES = {Pal.STEEL_6, Pal.RUST_5, Pal.TEAL_4};

    private PixelGoldenPainter() {}

    /**
     * @return alle Zeilen zum Pinsel ausser dem gedrehten Stempel
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.add(sizeLine());
        lines.addAll(dots());
        lines.addAll(shapes());
        lines.addAll(strokes());
        lines.addAll(finishes());
        return lines;
    }

    /**
     * Malt auf eine leere Fläche und liest das Ergebnis als Einzelbild.
     *
     * @param label Bezeichnung der Probe
     * @param action Zeichenoperationen
     * @return Zeile mit Farbebene und Leuchtebene
     */
    static String painted(String label, Consumer<Painter> action) {
        var painter = new Painter(WIDTH, HEIGHT);
        action.accept(painter);
        return GROUP + " " + label + " " + ArtGoldenSprites.spriteText(painter.sprite(3, 5));
    }

    private static String sizeLine() {
        var painter = new Painter(WIDTH, HEIGHT);
        painter.px(2, 3, Pal.RED_3);
        return GROUP
                + " mass "
                + painter.width()
                + "x"
                + painter.height()
                + " gesetzt="
                + ArtGoldenSprites.colorText(painter.get(2, 3))
                + " leer="
                + ArtGoldenSprites.colorText(painter.get(3, 3))
                + " ausserhalb="
                + ArtGoldenSprites.colorText(painter.get(-1, 3))
                + "/"
                + ArtGoldenSprites.colorText(painter.get(2, HEIGHT));
    }

    private static List<String> dots() {
        return List.of(
                painted("punkt", PixelGoldenPainter::points),
                painted("leuchtpunkt", PixelGoldenPainter::lights),
                painted("rechteck", PixelGoldenPainter::rects),
                painted("leuchtrechteck", p -> p.lightRect(-2, 15, 9, 9, Pal.TEAL_5)),
                painted("kasten", PixelGoldenPainter::boxes));
    }

    private static void points(Painter painter) {
        painter.px(0, 0, Pal.WHITE);
        painter.px(WIDTH - 1, HEIGHT - 1, Pal.RED_3);
        painter.px(-1, 4, Pal.WHITE);
        painter.px(4, -1, Pal.WHITE);
        painter.px(WIDTH, 4, Pal.WHITE);
        painter.px(4, HEIGHT, Pal.WHITE);
        painter.px(5, 5, Pal.GREEN_3);
        painter.px(6, 5, Pal.GREEN_3);
        painter.px(6, 5, 0);
    }

    private static void lights(Painter painter) {
        painter.light(3, 3, Pal.TEAL_6);
        painter.light(-1, 3, Pal.TEAL_6);
        painter.light(3, HEIGHT, Pal.TEAL_6);
        painter.glowOnly(8, 8, Pal.RUST_6);
        painter.glowOnly(WIDTH, 8, Pal.RUST_6);
        painter.px(9, 8, Pal.STEEL_4);
        painter.glowOnly(9, 8, Pal.RUST_7);
        painter.light(12, 12, Pal.RED_4);
        painter.px(12, 12, Pal.STEEL_1);
    }

    private static void rects(Painter painter) {
        painter.rect(2, 2, 8, 5, Pal.STEEL_4);
        painter.rect(-3, 10, 7, 20, Pal.RUST_4);
        painter.rect(20, -2, 10, 6, Pal.TEAL_3);
        painter.rect(12, 12, 0, 4, Pal.WHITE);
        painter.rect(12, 12, 4, -1, Pal.WHITE);
    }

    private static void boxes(Painter painter) {
        painter.box(1, 1, 12, 8, RAMP_3);
        painter.box(15, 2, 1, 1, RAMP_3);
        painter.box(17, 2, 2, 2, RAMP_4);
        painter.box(14, 10, 14, 14, RAMP_4);
    }

    private static List<String> shapes() {
        return List.of(
                painted("ellipse", PixelGoldenPainter::ellipses),
                painted("kugel-3", p -> p.sphere(11.5, 9.5, 9, 7, RAMP_3)),
                painted("kugel-4", p -> p.sphere(11.5, 9.5, 9, 7, RAMP_4)),
                painted("kugel-klein", PixelGoldenPainter::smallSpheres),
                painted("vieleck", PixelGoldenPainter::polygons));
    }

    private static void ellipses(Painter painter) {
        painter.ellipse(6, 6, 5, 4, Pal.STEEL_4);
        painter.ellipse(16.5, 5.5, 3.5, 3.5, Pal.RUST_4);
        painter.ellipse(8, 15, 2, 1.5, Pal.TEAL_3);
        painter.ellipse(18, 15, .5, .5, Pal.RED_3);
        painter.ellipse(23, 19, 4, 6, Pal.GREEN_3);
    }

    private static void smallSpheres(Painter painter) {
        painter.sphere(4, 4, 3.5, 3.5, RAMP_4);
        painter.sphere(12, 5, 4, 3.5, RAMP_3);
        painter.sphere(19, 14, 5.5, 5.5, RAMP_4);
        painter.sphere(5, 15, 1, 1, RAMP_3);
    }

    private static void polygons(Painter painter) {
        painter.poly(new double[] {2, 10, 6}, new double[] {2, 3, 9}, Pal.STEEL_7);
        painter.poly(new double[] {12, 22, 22, 17, 12}, new double[] {1, 1, 9, 4, 9}, Pal.TEAL_3);
        painter.poly(new double[] {3, 21, 30, -4}, new double[] {12, 11, 25, 19}, Pal.RUST_4);
        painter.poly(new double[] {14, 22, 18}, new double[] {11.5, 11.5, 18.5}, Pal.GREEN_3);
    }

    private static List<String> strokes() {
        return List.of(
                painted("strich", PixelGoldenPainter::thickLines),
                painted("linie", PixelGoldenPainter::thinLines),
                painted("linie-endlos", p -> p.line(10 - LINE_GUARD, 7, ENDLESS, 7, Pal.WHITE)),
                painted("bitmuster", PixelGoldenPainter::bitmaps));
    }

    private static void thickLines(Painter painter) {
        double[] widths = {.5, 1, 1.5, 2, 3, 4};
        for (int index = 0; index < widths.length; index++)
            painter.thick(2, 2 + index * 3, 21, 4 + index * 2.5, widths[index], Pal.STEEL_5);
        painter.thick(12, 17, 12, 17, 3, Pal.RED_3);
        painter.thick(20, -3, 26, 9, 2, Pal.TEAL_4);
    }

    private static void thinLines(Painter painter) {
        int[][] ends = {
            {23, 10}, {23, 17}, {17, 19}, {12, 22}, {5, 19}, {-2, 14}, {0, 10}, {3, 2}, {12, -3},
            {19, 1}, {13, 10}, {12, 11}
        };
        for (int index = 0; index < ends.length; index++)
            painter.line(
                    12, 10, ends[index][0], ends[index][1], BASE_TONES[index % BASE_TONES.length]);
        painter.line(4, 4, 4, 4, Pal.WHITE);
    }

    private static void bitmaps(Painter painter) {
        painter.bitmap(BITMAP, BITMAP_COLORS, 2, 2);
        painter.bitmap(BITMAP, BITMAP_COLORS, 20, 17);
        painter.bitmap(BITMAP, BITMAP_COLORS, -3, 12);
    }

    private static List<String> finishes() {
        return List.of(
                painted("kontur", PixelGoldenPainter::outlined),
                painted("randlicht", PixelGoldenPainter::rimmed),
                painted("ersetzen", PixelGoldenPainter::replaced),
                painted("loeschen", PixelGoldenPainter::cleared),
                GROUP + " einzelbild-ohne-leuchten " + plainSprite(),
                GROUP + " einzelbild-ist-kopie " + copiedSprite());
    }

    /** Formen der Proben für Kontur und Randlicht, noch ohne Kontur. */
    private static void bodies(Painter painter) {
        painter.ellipse(8, 8, 5, 4, Pal.STEEL_4);
        painter.rect(0, 15, 6, 5, Pal.RUST_4);
        painter.px(20, 3, Pal.RED_3);
        painter.glowOnly(18, 12, Pal.TEAL_6);
    }

    private static void outlined(Painter painter) {
        bodies(painter);
        painter.outline(Pal.OUTLINE);
    }

    /**
     * Randlicht vor der Kontur, wie beim Malen der Figuren. Am oberen Rand der Ellipse leuchtet ein
     * Pixel, am linken liegt eines in Konturfarbe; beide lässt das Randlicht aus.
     */
    private static void rimmed(Painter painter) {
        bodies(painter);
        painter.light(9, 4, Pal.TEAL_6);
        painter.px(3, 8, Pal.OUTLINE);
        painter.rim(Pal.STEEL_7, 0, -1);
        painter.rim(Pal.STEEL_2, 1, 0);
        painter.rim(Pal.RUST_6, -1, 0);
        painter.rim(Pal.GREEN_4, -1, 1);
        painter.outline(Pal.OUTLINE);
    }

    private static void replaced(Painter painter) {
        boxes(painter);
        painter.replace(Pal.STEEL_4, Pal.GREEN_3);
        painter.replace(Pal.RUST_7, 0);
        painter.replace(0, Pal.NIGHT);
    }

    private static void cleared(Painter painter) {
        lights(painter);
        painter.clear();
        painter.px(1, 1, Pal.BONE);
    }

    private static String plainSprite() {
        var painter = new Painter(WIDTH, HEIGHT);
        rects(painter);
        return ArtGoldenSprites.spriteText(painter.sprite(WIDTH / 2, HEIGHT - 1));
    }

    private static String copiedSprite() {
        var painter = new Painter(WIDTH, HEIGHT);
        lights(painter);
        var sprite = painter.sprite(0, 0);
        String before = ArtGoldenSprites.spriteText(sprite);
        painter.clear();
        return before.equals(ArtGoldenSprites.spriteText(sprite)) ? "ja" : "nein";
    }
}
