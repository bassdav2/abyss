package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den eigenen Pixel-Mauszeiger der Oberfläche.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link Gui}.
 */
final class PixelCursor {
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
                if (c == 'X') f().fill(x + col * 2, y + row * 2, 2, 2, Pal.OUTLINE);
                else if (c == 'o')
                    f().fill(x + col * 2, y + row * 2, 2, 2, row < 3 ? Pal.WHITE : Pal.BONE);
            }
    }
}
