package ch.zhaw.abyss.ui;

/**
 * Massstab und Rand, mit denen das Pixelbild seitenrichtig in die Zeichenfläche passt, und die
 * Rückrechnung einer Szenenposition in Bildpixel.
 *
 * <p>Muster: Pure Fabrication (aus {@link PixelView} gelöst).
 */
record Letterbox(double scale, double offsetX, double offsetY) {
    /**
     * Kleinster Massstab, durch den die Rückrechnung teilt, damit ein leeres Fenster nicht durch 0
     * teilt.
     */
    private static final double MIN_SCALE_FACTOR = .001;

    static Letterbox fit(double w, double h, int width, int height) {
        double scale = Math.min(w / width, h / height);
        double offsetX = Math.floor((w - width * scale) / 2);
        double offsetY = Math.floor((h - height * scale) / 2);
        return new Letterbox(scale, offsetX, offsetY);
    }

    double toPixelX(double sceneX) {
        return (sceneX - offsetX) / Math.max(MIN_SCALE_FACTOR, scale);
    }

    double toPixelY(double sceneY) {
        return (sceneY - offsetY) / Math.max(MIN_SCALE_FACTOR, scale);
    }
}
