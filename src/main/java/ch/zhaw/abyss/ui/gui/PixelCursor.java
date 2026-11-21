package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den eigenen Pixel-Mauszeiger der Oberfläche.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link Gui}.
 */
final class PixelCursor {
    /**
     * Kantenlänge eines Zeigerpunkts, so gross wie ein Pixel der Pixelwelt, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int CURSOR_DOT_UI_PX = 2;

    /** Anzahl oberster Zeilen, deren Füllung weiss statt knochenfarben leuchtet: {@value}. */
    private static final int HIGHLIGHT_ROWS_COUNT = 3;

    private static final String[] CURSOR = {
        "X.......",
        "XX......",
        "XoX.....",
        "XooX....",
        "XoooX...",
        "XooooX..",
        "XoooooX.",
        "XooXXXX.",
        "XoX.....",
        "XX......",
        "X......."
    };

    private final Gui gui;

    PixelCursor(Gui gui) {
        this.gui = gui;
    }

    private Frame f() {
        return gui.frame();
    }

    void draw(int x, int y) {
        for (int row = 0; row < CURSOR.length; row++)
            for (int col = 0; col < CURSOR[row].length(); col++) {
                char c = CURSOR[row].charAt(col);
                // Der Mauszeiger bleibt so gross wie in der Pixelwelt.
                if (c == 'X')
                    f().fill(
                                    x + col * CURSOR_DOT_UI_PX,
                                    y + row * CURSOR_DOT_UI_PX,
                                    CURSOR_DOT_UI_PX,
                                    CURSOR_DOT_UI_PX,
                                    Pal.OUTLINE);
                else if (c == 'o')
                    f().fill(
                                    x + col * CURSOR_DOT_UI_PX,
                                    y + row * CURSOR_DOT_UI_PX,
                                    CURSOR_DOT_UI_PX,
                                    CURSOR_DOT_UI_PX,
                                    row < HIGHLIGHT_ROWS_COUNT ? Pal.WHITE : Pal.BONE);
            }
    }
}
