package ch.zhaw.abyss.ui.pixel;

/** Geordnete 4 × 4-Rastermatrix (Bayer) für das Dithern: Schwellenstufe je Pixellage. */
public final class Bayer {
    /** Matrix zeilenweise, Schwellenstufen 0 bis 15. */
    private static final int[] MATRIX_4X4 = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    /** Kantenlänge der Matrix in Pixeln: {@value}. */
    private static final int SIZE = 4;

    /** Maske, die eine Koordinate auf eine Zeile oder Spalte der Matrix abbildet: {@value}. */
    private static final int INDEX_MASK = 3;

    /** Zahl der Stufen als Gleitkommazahl; normiert eine Stufe auf 0 bis 1: {@value}. */
    public static final double LEVELS = 16.0;

    private Bayer() {}

    /**
     * Liefert die Schwellenstufe der Matrix an einer Pixellage; die Matrix wiederholt sich alle
     * vier Pixel.
     *
     * @param x waagrechte Lage in Pixeln
     * @param y senkrechte Lage in Pixeln
     * @return Stufe 0 bis 15
     */
    public static int level(int x, int y) {
        return MATRIX_4X4[(y & INDEX_MASK) * SIZE + (x & INDEX_MASK)];
    }
}
