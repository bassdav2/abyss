package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet Text der Oberfläche mit Schatten oder Kontur, ausgerichtet und umbrochen.
 *
 * <p>Teil des Teilsystems hinter der Fassade {@link Gui}; zeichnet in deren aktuelles Zielbild.
 */
final class GuiText {
    /** Halbdurchsichtiges Schwarz des Schlagschattens unter Fliesstext (ARGB). */
    private static final int TEXT_SHADOW = 0xC0000000;

    /** Einfache Schriftgrösse für Fliesstext: {@value}. */
    private static final int SINGLE_TEXT_SCALE = 1;

    /** Doppelte Schriftgrösse, die {@link #fit} bevorzugt: {@value}. */
    private static final int DOUBLE_TEXT_SCALE = 2;

    private final Gui gui;
    private final PixelFont font;

    /**
     * Erzeugt den Textzeichner.
     *
     * @param gui Oberfläche, deren aktuelles Zielbild beschrieben wird
     * @param font Pixelschrift
     */
    GuiText(Gui gui, PixelFont font) {
        this.gui = gui;
        this.font = font;
    }

    private Frame f() {
        return gui.frame();
    }

    /**
     * Misst einen Text in einfacher Schriftgrösse.
     *
     * @param text Text
     * @return Breite in Oberflächenpixeln
     */
    int width(String text) {
        return font.width(text, SINGLE_TEXT_SCALE);
    }

    /**
     * Zeichnet Text in einfacher Grösse mit Schlagschatten.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param text Text
     * @param color Farbe (ARGB)
     */
    void text(int x, int y, String text, int color) {
        font.drawShadow(f(), text, x, y, color, TEXT_SHADOW, SINGLE_TEXT_SCALE);
    }

    /**
     * Zeichnet vergrösserten Text mit Kontur.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param text Text
     * @param color Farbe (ARGB)
     * @param scale Vergrösserung, ganzzahlig
     */
    void big(int x, int y, String text, int color, int scale) {
        font.drawOutlined(f(), text, x, y, color, Pal.OUTLINE, scale);
    }

    /**
     * Zeichnet Text mit Schatten, waagrecht um eine Mitte zentriert.
     *
     * @param cx Mitte in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param text Text
     * @param color Farbe (ARGB)
     */
    void center(int cx, int y, String text, int color) {
        text(cx - width(text) / 2, y, text, color);
    }

    /**
     * Zeichnet Text mit Schatten, rechtsbündig an einer Kante.
     *
     * @param right rechte Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param text Text
     * @param color Farbe (ARGB)
     */
    void right(int right, int y, String text, int color) {
        text(right - width(text), y, text, color);
    }

    /**
     * Bricht Text in einfacher Grösse um; siehe {@link #wrap(int, int, int, String, int, int,
     * int)}.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param w höchste Breite in Oberflächenpixeln
     * @param text Text
     * @param color Farbe (ARGB)
     * @param maxLines höchstens so viele Zeilen
     * @return benutzte Höhe in Oberflächenpixeln
     */
    int wrap(int x, int y, int w, String text, int color, int maxLines) {
        return wrap(x, y, w, text, color, maxLines, SINGLE_TEXT_SCALE);
    }

    /**
     * Bricht Text um und zeichnet höchstens {@code maxLines} Zeilen mit Schatten; ist mehr Text da,
     * wird die letzte Zeile gekürzt und endet mit Auslassungspunkten.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param w höchste Breite in Oberflächenpixeln
     * @param text Text
     * @param color Farbe (ARGB)
     * @param maxLines höchstens so viele Zeilen
     * @param scale Schriftgrösse, ganzzahlig
     * @return benutzte Höhe in Oberflächenpixeln
     */
    int wrap(int x, int y, int w, String text, int color, int maxLines, int scale) {
        var lines = font.wrap(text, w / scale);
        int count = Math.min(lines.size(), maxLines);
        for (int i = 0; i < count; i++) {
            String line = lines.get(i);
            if (i == count - 1 && lines.size() > count) {
                while (!line.isEmpty() && width(line + "…") * scale > w)
                    line = line.substring(0, line.length() - 1);
                line = line + "…";
            }
            font.drawShadow(f(), line, x, y + i * Gui.LINE * scale, color, TEXT_SHADOW, scale);
        }
        return count * Gui.LINE * scale;
    }

    /**
     * Zeichnet vergrösserten Text mit Kontur, waagrecht zentriert.
     *
     * @param cx Mitte in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param text Text
     * @param color Farbe (ARGB)
     * @param scale Vergrösserung, ganzzahlig
     */
    void bigCenter(int cx, int y, String text, int color, int scale) {
        big(cx - font.width(text, scale) / 2, y, text, color, scale);
    }

    /**
     * Wählt die grösste Schrift, in der ein umbrochener Text höchstens {@code maxLines} Zeilen
     * braucht.
     *
     * @param text Text
     * @param w verfügbare Breite in Oberflächenpixeln
     * @param maxLines höchstens so viele Zeilen
     * @return {@link #DOUBLE_TEXT_SCALE}, wenn der Text doppelt gross passt, sonst {@link
     *     #SINGLE_TEXT_SCALE}
     */
    int fit(String text, int w, int maxLines) {
        return font.wrap(text, w / DOUBLE_TEXT_SCALE).size() <= maxLines
                ? DOUBLE_TEXT_SCALE
                : SINGLE_TEXT_SCALE;
    }
}
