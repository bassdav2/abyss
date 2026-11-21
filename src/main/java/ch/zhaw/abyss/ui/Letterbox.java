package ch.zhaw.abyss.ui;

/**
 * Massstab und Rand, mit denen das Pixelbild seitenrichtig in die Zeichenfläche passt, und die
 * Rückrechnung einer Szenenposition in Bildpixel.
 *
 * <p>Muster: Pure Fabrication (aus {@link PixelView} gelöst).
 */
record Letterbox(double scale, double offsetX, double offsetY) {
    static Letterbox fit(double w, double h, int width, int height) {
        double scale = Math.min(w / width, h / height);
        double offsetX = Math.floor((w - width * scale) / 2);
        double offsetY = Math.floor((h - height * scale) / 2);
        return new Letterbox(scale, offsetX, offsetY);
    }

    double toPixelX(double sceneX) {
        return (sceneX - offsetX) / Math.max(.001, scale);
    }

    double toPixelY(double sceneY) {
        return (sceneY - offsetY) / Math.max(.001, scale);
    }
}
