package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet Text der Oberfläche mit Schatten oder Kontur, ausgerichtet und umbrochen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link Gui}.
 */
final class GuiText {
    private final Gui gui;
    private final PixelFont font;

    GuiText(Gui gui, PixelFont font) {
        this.gui = gui;
        this.font = font;
    }

    private Frame f() {
        return gui.frame();
    }

    int width(String text) {
        return font.width(text, 1);
    }

    void text(int x, int y, String text, int color) {
        font.drawShadow(f(), text, x, y, color, 0xC0000000, 1);
    }

    void big(int x, int y, String text, int color, int scale) {
        font.drawOutlined(f(), text, x, y, color, Pal.OUTLINE, scale);
    }

    void center(int cx, int y, String text, int color) {
        text(cx - width(text) / 2, y, text, color);
    }

    void right(int right, int y, String text, int color) {
        text(right - width(text), y, text, color);
    }

    int wrap(int x, int y, int w, String text, int color, int maxLines) {
        return wrap(x, y, w, text, color, maxLines, 1);
    }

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
            font.drawShadow(f(), line, x, y + i * Gui.LINE * scale, color, 0xC0000000, scale);
        }
        return count * Gui.LINE * scale;
    }

    void bigCenter(int cx, int y, String text, int color, int scale) {
        big(cx - font.width(text, scale) / 2, y, text, color, scale);
    }

    int fit(String text, int w, int maxLines) {
        return font.wrap(text, w / 2).size() <= maxLines ? 2 : 1;
    }
}
