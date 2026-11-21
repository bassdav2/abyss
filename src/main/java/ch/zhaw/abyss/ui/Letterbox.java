package ch.zhaw.abyss.ui;

/**
 * Massstab und Rand, mit denen das Pixelbild seitenrichtig in die Zeichenfläche passt, und die
 * Rückrechnung einer Szenenposition in Bildpixel.
 *
 * <p>Muster: Pure Fabrication (aus {@link PixelView} gelöst).
 *
 * @param scale Vergrösserung des Pixelbilds (Bildschirmpunkte je Bildpixel)
 * @param offsetX linker Rand des Bilds in der Zeichenfläche, in Bildschirmpunkten
 * @param offsetY oberer Rand des Bilds in der Zeichenfläche, in Bildschirmpunkten
 */
record Letterbox(double scale, double offsetX, double offsetY) {
    /**
     * Kleinster Massstab, durch den die Rückrechnung teilt, damit ein leeres Fenster nicht durch 0
     * teilt.
     */
    private static final double MIN_SCALE_FACTOR = .001;

    /**
     * Berechnet den grössten Massstab, mit dem das Pixelbild ganz in die Zeichenfläche passt, und
     * mittet es; die Ränder werden auf ganze Bildschirmpunkte abgerundet.
     *
     * @param w Breite der Zeichenfläche in Bildschirmpunkten
     * @param h Höhe der Zeichenfläche in Bildschirmpunkten
     * @param width Breite des Pixelbilds in Bildpixeln
     * @param height Höhe des Pixelbilds in Bildpixeln
     * @return Massstab und Ränder für diese Zeichenfläche
     */
    static Letterbox fit(double w, double h, int width, int height) {
        double scale = Math.min(w / width, h / height);
        double offsetX = Math.floor((w - width * scale) / 2);
        double offsetY = Math.floor((h - height * scale) / 2);
        return new Letterbox(scale, offsetX, offsetY);
    }

    /**
     * Rechnet eine waagrechte Szenenposition in eine Bildpixelspalte um.
     *
     * @param sceneX waagrechte Position in der Szene, in Bildschirmpunkten
     * @return Spalte im Pixelbild, ungerundet; ausserhalb des Bilds kleiner 0 oder ab der
     *     Bildbreite
     */
    double toPixelX(double sceneX) {
        return (sceneX - offsetX) / Math.max(MIN_SCALE_FACTOR, scale);
    }

    /**
     * Rechnet eine senkrechte Szenenposition in eine Bildpixelzeile um.
     *
     * @param sceneY senkrechte Position in der Szene, in Bildschirmpunkten
     * @return Zeile im Pixelbild, ungerundet; ausserhalb des Bilds kleiner 0 oder ab der Bildhöhe
     */
    double toPixelY(double sceneY) {
        return (sceneY - offsetY) / Math.max(MIN_SCALE_FACTOR, scale);
    }
}
