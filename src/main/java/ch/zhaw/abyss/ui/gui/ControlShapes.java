package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die kleinen Pixelformen der Bedienelemente: Winkelpfeil der Taste, Pfeil des
 * Wahlschalters und Eckwinkel der Karte.
 *
 * <p>Zeichnungsdaten: Versätze und Längen innerhalb einer Form bleiben Literale; nur die Zeilenzahl
 * als Schleifengrenze ist benannt.
 *
 * <p>Muster: Pure Fabrication (aus {@link Controls} gelöst), Mitspieler {@link Controls}, {@link
 * ValueControls} und {@link HologramCard}.
 */
final class ControlShapes {
    /**
     * Anzahl Zeilen, über die der Winkelpfeil neben einer fokussierten Taste gezeichnet wird:
     * {@value}.
     */
    private static final int CHEVRON_ROWS_COUNT = 3;

    /** Anzahl Zeilen, über die der Pfeil eines Wahlschalters gezeichnet wird: {@value}. */
    private static final int ARROW_ROWS_COUNT = 4;

    /**
     * Ecke eines Rechtecks, an der ein Eckwinkel sitzt, als Richtungen seiner beiden Schenkel.
     *
     * @param dx Richtung des waagrechten Schenkels, 1 oder -1
     * @param dy Richtung des senkrechten Schenkels, 1 oder -1
     */
    record Corner(int dx, int dy) {}

    /** Ecke oben links; die Schenkel zeigen nach rechts und nach unten. */
    static final Corner TOP_LEFT = new Corner(1, 1);

    /** Ecke oben rechts; die Schenkel zeigen nach links und nach unten. */
    static final Corner TOP_RIGHT = new Corner(-1, 1);

    /** Ecke unten links; die Schenkel zeigen nach rechts und nach oben. */
    static final Corner BOTTOM_LEFT = new Corner(1, -1);

    /** Ecke unten rechts; die Schenkel zeigen nach links und nach oben. */
    static final Corner BOTTOM_RIGHT = new Corner(-1, -1);

    private final Gui gui;

    /**
     * Erzeugt den Formzeichner.
     *
     * @param gui Oberfläche, deren aktuelles Zielbild beschrieben wird
     */
    ControlShapes(Gui gui) {
        this.gui = gui;
    }

    private Frame f() {
        return gui.frame();
    }

    /**
     * Zeichnet den kleinen Winkelpfeil neben einer fokussierten Taste.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param color Farbe (ARGB)
     * @param left {@code true} für die Spitze nach links (rechts neben der Taste)
     */
    void chevron(int x, int y, int color, boolean left) {
        for (int i = 0; i < CHEVRON_ROWS_COUNT; i++) {
            int len = 3 - Math.abs(i - 1) * 2 + 1;
            f().fill(left ? x + (3 - len) : x, y + i + (i > 1 ? 1 : 0), len, 1, color);
        }
        f().fill(left ? x : x + 2, y + 1, 1, 3, color);
    }

    /**
     * Zeichnet einen Eckwinkel aus zwei gleich langen Schenkeln.
     *
     * @param x Eckpunkt in Oberflächenpixeln
     * @param y Eckpunkt in Oberflächenpixeln
     * @param arm Schenkellänge in Oberflächenpixeln
     * @param color Farbe (ARGB)
     * @param corner Ecke, die die Richtungen der beiden Schenkel bestimmt
     */
    void corner(int x, int y, int arm, int color, Corner corner) {
        for (int i = 0; i < arm; i++) {
            f().pixel(x + i * corner.dx(), y, color);
            f().pixel(x, y + i * corner.dy(), color);
        }
    }

    /**
     * Zeichnet den Pfeil eines Wahlschalters.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param color Farbe (ARGB)
     * @param left {@code true} für den Pfeil nach links
     */
    void arrow(int x, int y, int color, boolean left) {
        for (int i = 0; i < ARROW_ROWS_COUNT; i++) {
            int len = i < 2 ? i + 1 : 4 - i;
            f().fill(left ? x + 4 - len : x, y + i + (i > 1 ? 1 : 0), len, 1, color);
        }
        f().fill(left ? x + 1 : x, y + 2, 3, 1, color);
    }
}
