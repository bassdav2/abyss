package ch.zhaw.abyss.ui.pixel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Misst, rastert und bricht Text in einer eigenen Bitmap-Schrift mit variabler Zeichenbreite um,
 * für HUD und Effekte in Pixelauflösung. Die Glyphen werden aus einer Textressource gelesen.
 *
 * <p>Fehlt einem Zeichen die Glyphe, gilt die Ersatzkette: das Zeichen selbst, sein Grossbuchstabe,
 * ein typografischer Ersatz, zuletzt {@code ?}.
 */
public final class PixelFont {
    /** Zeilenhöhe in Pixeln bei Skalierung 1. */
    public static final int LINE = 11;

    /** Breite des Leerzeichens in Pixeln bei Skalierung 1. */
    private static final int SPACE_WIDTH_PX = 3;

    /** Abstand zwischen zwei Glyphen in Pixeln bei Skalierung 1. */
    private static final int GLYPH_GAP_PX = 1;

    /** Länge der Marke {@code @}, auf die in der Ressource das Zeichen einer Glyphe folgt. */
    private static final int GLYPH_MARKER_LENGTH = 1;

    /** Breite einer Glyphe ohne Zeilen in Pixeln. */
    private static final int EMPTY_GLYPH_WIDTH_PX = 1;

    /**
     * Rasterbild eines Zeichens.
     *
     * @param bits gesetzte Pixel zeilenweise, Index {@code y * width + x}
     * @param width Breite in Pixeln bei Skalierung 1
     * @param height Höhe in Pixeln bei Skalierung 1
     */
    private record Glyph(boolean[] bits, int width, int height) {}

    /** Glyphen je Codepunkt; nach dem Konstruktor unverändert. */
    private final Map<Integer, Glyph> glyphs = new HashMap<>();

    /**
     * Liest eine Schrift: {@code @X} beginnt die Glyphe von X, die folgenden nicht leeren Zeilen
     * sind ihr Raster ({@code #} gesetzt); {@code #}-Zeilen vor der ersten Glyphe sind Kommentare.
     * Das Leerzeichen wird danach immer als leere Glyphe gesetzt.
     *
     * @param stream Ressource in UTF-8; wird geschlossen
     * @throws IOException bei Lesefehlern
     */
    public PixelFont(InputStream stream) throws IOException {
        try (var reader =
                new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            Integer current = null;
            var rows = new ArrayList<String>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#") && current == null) continue;
                if (line.startsWith("@") && line.length() > GLYPH_MARKER_LENGTH) {
                    if (current != null) glyphs.put(current, parse(rows));
                    current = line.codePointAt(GLYPH_MARKER_LENGTH);
                    rows.clear();
                } else if (current != null && !line.isEmpty()) rows.add(line);
            }
            if (current != null) glyphs.put(current, parse(rows));
        }
        glyphs.put((int) ' ', new Glyph(new boolean[0], SPACE_WIDTH_PX, 0));
    }

    /**
     * Lädt die Standardschrift aus der Ressource {@code /pixel/font.txt}.
     *
     * @return Standardschrift
     * @throws IllegalStateException wenn die Ressource fehlt oder nicht lesbar ist
     */
    public static PixelFont load() {
        try (var stream = PixelFont.class.getResourceAsStream("/pixel/font.txt")) {
            if (stream == null) throw new IllegalStateException("Pixelschrift fehlt");
            return new PixelFont(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Pixelschrift nicht lesbar", e);
        }
    }

    /**
     * Baut eine Glyphe aus ihren Rasterzeilen; die längste Zeile bestimmt die Breite.
     *
     * @param rows Rasterzeilen, {@code #} ist gesetzt
     * @return Glyphe
     */
    private static Glyph parse(List<String> rows) {
        int width = rows.stream().mapToInt(String::length).max().orElse(EMPTY_GLYPH_WIDTH_PX);
        var bits = new boolean[width * rows.size()];
        for (int y = 0; y < rows.size(); y++)
            for (int x = 0; x < rows.get(y).length(); x++)
                bits[y * width + x] = rows.get(y).charAt(x) == '#';
        return new Glyph(bits, width, rows.size());
    }

    /**
     * Sucht die Glyphe eines Zeichens über die Ersatzkette.
     *
     * @param codePoint Unicode-Codepunkt
     * @return Glyphe des Zeichens oder eines Ersatzes
     */
    private Glyph glyph(int codePoint) {
        var glyph = glyphs.get(codePoint);
        if (glyph == null) glyph = glyphs.get(Character.toUpperCase(codePoint));
        if (glyph == null) glyph = glyphs.get(substitute(codePoint));
        return glyph == null ? glyphs.get((int) '?') : glyph;
    }

    /**
     * Bildet typografische Zeichen ohne eigene Glyphe auf ein einfaches Zeichen ab.
     *
     * @param codePoint Unicode-Codepunkt
     * @return Codepunkt des Ersatzes oder der Codepunkt selbst
     */
    private static int substitute(int codePoint) {
        return switch (codePoint) {
            case '\u2212', '\u2010', '\u2011' -> '-'; // Minus, Bindestriche
            case '\u2014' -> '\u2013'; // Geviertstrich wird Halbgeviertstrich
            case '\u2019', '\u2018', '\u201A' -> '\''; // einfache Anführungszeichen
            case '\u00BB', '\u203A' -> '>'; // Guillemets nach rechts
            case '\u00AB', '\u2039' -> '<'; // Guillemets nach links
            case '\u00A0' -> ' '; // geschütztes Leerzeichen
            default -> codePoint;
        };
    }

    /**
     * Misst die Breite einer Textzeile ohne Abstand nach dem letzten Zeichen.
     *
     * @param text Text ohne Zeilenumbruch
     * @param scale ganzzahlige Vergrösserung ab 1
     * @return Breite in Pixeln, nie negativ
     */
    public int width(String text, int scale) {
        int width = 0;
        int count = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            width += glyph(cp).width + GLYPH_GAP_PX;
            count++;
            i += Character.charCount(cp);
        }
        return Math.max(0, (width - (count > 0 ? GLYPH_GAP_PX : 0)) * scale);
    }

    /**
     * Misst die Breite einer Textzeile bei Skalierung 1.
     *
     * @param text Text ohne Zeilenumbruch
     * @return Breite in Pixeln
     */
    public int width(String text) {
        return width(text, 1);
    }

    /**
     * Zeichnet eine Textzeile; y ist die Oberkante der Versalien.
     *
     * @param frame Ziel
     * @param text Text ohne Zeilenumbruch
     * @param x linke Kante in Pixeln
     * @param y Oberkante in Pixeln
     * @param argb Farbe mit Alpha
     * @param scale ganzzahlige Vergrösserung ab 1
     */
    public void draw(Frame frame, String text, int x, int y, int argb, int scale) {
        render(
                text,
                x,
                y,
                scale,
                (px, py) -> {
                    if (scale == 1) frame.pixel(px, py, argb);
                    else frame.fill(px, py, scale, scale, argb);
                });
    }

    /** Empfängt die gesetzten Pixel eines Textes von {@link #render}; ein Rückruf. */
    @FunctionalInterface
    public interface PixelSink {
        /**
         * Nimmt ein gesetztes, gegebenenfalls vergrössertes Pixel entgegen.
         *
         * @param x linke Kante des Pixels
         * @param y obere Kante des Pixels
         */
        void set(int x, int y);
    }

    /**
     * Liefert alle gesetzten Pixel eines Textes an einen Empfänger, etwa zum Einmalen in Grafiken.
     *
     * @param text Text ohne Zeilenumbruch
     * @param x linke Kante in Pixeln
     * @param y Oberkante in Pixeln
     * @param scale ganzzahlige Vergrösserung ab 1
     * @param sink Empfänger; erhält die linke obere Ecke jedes vergrösserten Pixels
     */
    public void render(String text, int x, int y, int scale, PixelSink sink) {
        int cursor = x;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            var glyph = glyph(cp);
            for (int gy = 0; gy < glyph.height; gy++)
                for (int gx = 0; gx < glyph.width; gx++)
                    if (glyph.bits[gy * glyph.width + gx])
                        sink.set(cursor + gx * scale, y + gy * scale);
            cursor += (glyph.width + GLYPH_GAP_PX) * scale;
            i += Character.charCount(cp);
        }
    }

    /**
     * Zeichnet Text mit Schatten um ein vergrössertes Pixel nach unten rechts, für Lesbarkeit auf
     * jedem Hintergrund.
     *
     * @param frame Ziel
     * @param text Text ohne Zeilenumbruch
     * @param x linke Kante in Pixeln
     * @param y Oberkante in Pixeln
     * @param argb Farbe mit Alpha
     * @param shadow Schattenfarbe mit Alpha
     * @param scale ganzzahlige Vergrösserung ab 1
     */
    public void drawShadow(
            Frame frame, String text, int x, int y, int argb, int shadow, int scale) {
        draw(frame, text, x + scale, y + scale, shadow, scale);
        draw(frame, text, x, y, argb, scale);
    }

    /**
     * Zeichnet waagrecht zentrierten Text mit Schatten; die halbe Breite wird abgerundet.
     *
     * @param frame Ziel
     * @param text Text ohne Zeilenumbruch
     * @param cx waagrechte Mitte in Pixeln
     * @param y Oberkante in Pixeln
     * @param argb Farbe mit Alpha
     * @param shadow Schattenfarbe mit Alpha
     * @param scale ganzzahlige Vergrösserung ab 1
     */
    public void drawCentered(
            Frame frame, String text, int cx, int y, int argb, int shadow, int scale) {
        drawShadow(frame, text, cx - width(text, scale) / 2, y, argb, shadow, scale);
    }

    /**
     * Zeichnet Text mit einer Kontur von einem vergrösserten Pixel rundherum: erst achtmal versetzt
     * in der Konturfarbe, dann darüber in der Textfarbe.
     *
     * @param frame Ziel
     * @param text Text ohne Zeilenumbruch
     * @param x linke Kante in Pixeln
     * @param y Oberkante in Pixeln
     * @param argb Farbe mit Alpha
     * @param outline Konturfarbe mit Alpha
     * @param scale ganzzahlige Vergrösserung ab 1
     */
    public void drawOutlined(
            Frame frame, String text, int x, int y, int argb, int outline, int scale) {
        for (int oy = -1; oy <= 1; oy++)
            for (int ox = -1; ox <= 1; ox++)
                if (ox != 0 || oy != 0)
                    draw(frame, text, x + ox * scale, y + oy * scale, outline, scale);
        draw(frame, text, x, y, argb, scale);
    }

    /**
     * Bricht Text an Leerzeichen um, gemessen bei Skalierung 1. Ein einzelnes Wort, das breiter ist
     * als erlaubt, bleibt ungeteilt auf seiner Zeile.
     *
     * @param text Text; vorhandene Zeilenumbrüche werden übernommen
     * @param maxWidth grösste Zeilenbreite in Pixeln
     * @return Zeilen in Lesereihenfolge
     */
    public List<String> wrap(String text, int maxWidth) {
        var lines = new ArrayList<String>();
        for (String paragraph : text.split("\n")) {
            var line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String candidate = line.isEmpty() ? word : line + " " + word;
                if (width(candidate) > maxWidth && !line.isEmpty()) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else line = new StringBuilder(candidate);
            }
            lines.add(line.toString());
        }
        return lines;
    }
}
