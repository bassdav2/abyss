package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die kleinen Pixelformen der Bedienelemente: Winkelpfeil der Taste, Pfeil des
 * Wahlschalters und Eckwinkel der Karte.
 *
 * <p>Muster: Pure Fabrication (aus {@link Controls} gelöst), Mitspieler {@link Controls}.
 */
final class ControlShapes {
    /**
     * Anzahl Zeilen, über die der Winkelpfeil neben einer fokussierten Taste gezeichnet wird:
     * {@value}.
     */
    private static final int CHEVRON_ROWS_COUNT = 3;

    /** Anzahl Zeilen, über die der Pfeil eines Wahlschalters gezeichnet wird: {@value}. */
    private static final int ARROW_ROWS_COUNT = 4;

    private final Gui gui;

    ControlShapes(Gui gui) {
        this.gui = gui;
    }

    private Frame f() {
        return gui.frame();
    }

    void chevron(int x, int y, int color, boolean left) {
        for (int i = 0; i < CHEVRON_ROWS_COUNT; i++) {
            int len = 3 - Math.abs(i - 1) * 2 + 1;
            f().fill(left ? x + (3 - len) : x, y + i + (i > 1 ? 1 : 0), len, 1, color);
        }
        f().fill(left ? x : x + 2, y + 1, 1, 3, color);
    }

    void corner(int x, int y, int arm, int color, int dx, int dy) {
        for (int i = 0; i < arm; i++) {
            f().pixel(x + i * dx, y, color);
            f().pixel(x, y + i * dy, color);
        }
    }

    void arrow(int x, int y, int color, boolean left) {
        for (int i = 0; i < ARROW_ROWS_COUNT; i++) {
            int len = i < 2 ? i + 1 : 4 - i;
            f().fill(left ? x + 4 - len : x, y + i + (i > 1 ? 1 : 0), len, 1, color);
        }
        f().fill(left ? x + 1 : x, y + 2, 3, 1, color);
    }
}
