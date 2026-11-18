package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.PixelGoldenInputs.drawn;

import ch.zhaw.abyss.ui.pixel.PixelFont;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Teil des Golden-Master-Ziels «Pixelebene»: die Pixelschrift. Je Zeichen der Schrift entsteht eine
 * Zeile mit Breite und Hash der gesetzten Punkte; dazu kommen Ersatzzeichen, Textbreiten, die
 * Zeichenarten (einfach, mit Schatten, mittig, mit Kontur), der Zeilenumbruch und das Einlesen
 * einer eigenen Schriftquelle. Nur ganzzahlige Rechnung, also portabel.
 */
final class PixelGoldenFont {
    /** Gruppe der Zeilen zur Schrift. */
    private static final String GROUP = "schrift";

    /**
     * Alle Zeichen, für die die Schrift des Spiels eine eigene Glyphe hat, dazu das Leerzeichen.
     */
    private static final String GLYPHS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyzÄÖÜäöüßé0123456789"
                    + ".,:;!?-–+/%()[]'\"·×→←↑↓<>=#*_&♦♥Ⅱ…„“” ";

    /**
     * Zeichen ohne eigene Glyphe: eines, das über den Grossbuchstaben gefunden wird, alle
     * typografischen Zeichen mit festem Ersatz, und solche, für die das Fragezeichen einspringt
     * (darunter eines ausserhalb der Grundebene).
     */
    private static final int[] FALLBACKS = {
        0x2171, 0x2212, 0x2010, 0x2011, 0x2014, 0x2019, 0x2018, 0x201A, 0x00BB, 0x203A, 0x00AB,
        0x2039, 0x00A0, 0x0040, 0x00E0, 0x20AC, 0x1F600
    };

    /** Texte der Breitenprobe: leer, Leerzeichen, kurz, gemischt, mit Zeichen ohne Glyphe. */
    private static final List<String> WIDTH_TEXTS =
            List.of("", " ", "A", "ABYSS", "Tiefe 12 · 3/5", "VOM HECK BIS ZUR BRÜCKE", "a€b");

    /** Vergrösserungen der Schrift, die das Spiel benutzt, dazu die 7 des Titels. */
    private static final int[] SCALES = {1, 2, 3, 7};

    /** Vergrösserung, mit der die Punkte der Breitenprobe gemeldet werden. */
    private static final int DOT_SCALE = 2;

    /** Texte der Umbruchprobe: Fliesstext, Absätze mit Leerzeile, überlanges Wort, leer, Lücken. */
    private static final List<String> WRAP_TEXTS =
            List.of(
                    "Die Pumpen laufen wieder. Weiter zur Brücke!",
                    "Erste Zeile\nZweite etwas längere Zeile\n\nNach der Leerzeile",
                    "Unzertrennlicheslangeswort kurz",
                    "",
                    "  doppelte  Leerzeichen ");

    /**
     * Anfang des ersten Umbruchtexts. Die Grenzprobe bricht bei genau seiner Breite um, bei einem
     * Pixel weniger und bei einem mehr: Was genau passt, bleibt in der Zeile.
     */
    private static final String WRAP_FIT = "Die Pumpen";

    /** Breiten der Umbruchprobe in Pixeln: nichts passt, eng, mittel, weit, alles passt. */
    private static final int[] WRAP_WIDTHS = {0, 30, 60, 120, 1000};

    /**
     * Eigene Schriftquelle: Kommentarzeilen vor der ersten Glyphe, ungleich lange Zeilen, eine
     * Leerzeile in einer Glyphe, eine Glyphe für das Zeichen, das Glyphen einleitet, und eine für
     * das Kommentarzeichen.
     */
    private static final String OWN_FONT =
            "# Kommentar\n# noch einer\n@A\n.#.\n#.#\n###\n#.#\n@?\n##\n.#\n\n.#\n"
                    + "@@\n#\n#\n@\n###\n@#\n#.#\n";

    /**
     * Text der Probe mit der eigenen Schrift: jede Glyphe, Kleinbuchstabe und fehlendes Zeichen.
     */
    private static final String OWN_TEXT = "A?@# aé";

    /** Format einer Zeichennummer in den Sollzeilen. */
    private static final String CODE_POINT = "U+%04X";

    private PixelGoldenFont() {}

    /**
     * @return alle Zeilen zur Pixelschrift
     */
    static List<String> lines() {
        var font = PixelFont.load();
        var lines = new ArrayList<String>();
        lines.add(GROUP + " zeilenhoehe " + PixelFont.LINE);
        GLYPHS.codePoints().forEach(point -> lines.add(glyphLine(font, "zeichen", point)));
        for (int point : FALLBACKS) lines.add(glyphLine(font, "ersatz", point));
        for (String text : WIDTH_TEXTS) lines.add(widthLine(font, text));
        lines.addAll(drawing(font));
        lines.addAll(wrapping(font));
        lines.add(ownFont());
        return lines;
    }

    private static String glyphLine(PixelFont font, String kind, int codePoint) {
        String text = new String(Character.toChars(codePoint));
        return GROUP
                + " "
                + kind
                + " "
                + String.format(Locale.ROOT, CODE_POINT, codePoint)
                + " breite="
                + font.width(text)
                + " punkte="
                + dots(font, text, 1);
    }

    /** Hash der gesetzten Punkte eines Textes in der Reihenfolge, in der die Schrift sie meldet. */
    private static String dots(PixelFont font, String text, int scale) {
        var hash = new Hash64();
        font.render(text, 0, 0, scale, (x, y) -> hash.add(x).add(y));
        return hash.hex();
    }

    private static String widthLine(PixelFont font, String text) {
        var line = new StringBuilder(GROUP + " breite text=[" + text + "]");
        for (int scale : SCALES)
            line.append(" ").append(scale).append("=").append(font.width(text, scale));
        return line.append(" punkte=").append(dots(font, text, DOT_SCALE)).toString();
    }

    private static List<String> drawing(PixelFont font) {
        return List.of(
                drawn(GROUP, "zeichnen-1", f -> font.draw(f, "Ab9·Ä", 2, 3, 0xFFFFFFFF, 1)),
                drawn(GROUP, "zeichnen-2", f -> font.draw(f, "Xy?", 1, 10, 0x80FFE29A, 2)),
                drawn(GROUP, "zeichnen-3", f -> font.draw(f, "Rg", 30, 20, 0xFF6FE0D0, 3)),
                drawn(
                        GROUP,
                        "schatten-1",
                        f -> font.drawShadow(f, "Tz7", 3, 4, 0xFFFFE29A, 0xFF070A12, 1)),
                drawn(
                        GROUP,
                        "schatten-2",
                        f -> font.drawShadow(f, "Tz7", 3, 14, 0xC0FFE29A, 0x80070A12, 2)),
                drawn(
                        GROUP,
                        "mittig-1",
                        f -> font.drawCentered(f, "MITTE", 24, 6, 0xFFF4F1E8, 0xFF070A12, 1)),
                drawn(
                        GROUP,
                        "mittig-2",
                        f -> font.drawCentered(f, "Ein", 23, 16, 0xFFF4F1E8, 0xFF070A12, 2)),
                drawn(
                        GROUP,
                        "kontur-1",
                        f -> font.drawOutlined(f, "Rand", 4, 5, 0xFFF4F1E8, 0xFF070A12, 1)),
                drawn(
                        GROUP,
                        "kontur-2",
                        f -> font.drawOutlined(f, "Ra", 6, 12, 0xFFF4F1E8, 0x60070A12, 2)));
    }

    private static List<String> wrapping(PixelFont font) {
        var lines = new ArrayList<String>();
        for (int text = 0; text < WRAP_TEXTS.size(); text++)
            for (int width : WRAP_WIDTHS) lines.add(wrapLine(font, "text=" + text, text, width));
        int fit = font.width(WRAP_FIT);
        for (int width = fit - 1; width <= fit + 1; width++)
            lines.add(wrapLine(font, "grenze", 0, width));
        return lines;
    }

    private static String wrapLine(PixelFont font, String label, int text, int width) {
        var wrapped = font.wrap(WRAP_TEXTS.get(text), width);
        return GROUP
                + " umbruch "
                + label
                + " breite="
                + width
                + " zeilen="
                + wrapped.size()
                + " ["
                + String.join("|", wrapped)
                + "]";
    }

    private static String ownFont() {
        try (var stream = new ByteArrayInputStream(OWN_FONT.getBytes(StandardCharsets.UTF_8))) {
            var font = new PixelFont(stream);
            return GROUP
                    + " eigene-quelle breite="
                    + font.width(OWN_TEXT)
                    + " punkte="
                    + dots(font, OWN_TEXT, 1);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
