package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import javafx.scene.canvas.Canvas;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Bringt den Software-Framebuffer pixelgenau auf eine JavaFX-Zeichenfläche: Nachbarpixel ohne
 * Glättung, seitenrichtiges Letterboxing und optional ein dezenter Röhrenbildschirm-Filter.
 */
final class PixelView {
    /** Hintergrundfarbe neben dem Pixelbild als CSS-Farbwert. */
    static final String BACKDROP_CSS_COLOR = "#020409";

    /** Deckkraft der dunklen Röhrenlinie (0 bis 1). */
    private static final double SCANLINE_OPACITY_SHARE = .16;

    /** Anteil der dunklen Röhrenlinie an einer Zeile der Pixelwelt (0 bis 1). */
    private static final double SCANLINE_THICKNESS_SHARE = .28;

    /** Zeilenhöhe der Pixelwelt in Bildschirmpixeln, ab der der Röhrenfilter gezeichnet wird. */
    private static final int MIN_SCANLINE_ROW_SCREEN_PX = 2;

    /** Mindestdicke einer Röhrenlinie in Bildschirmpixeln. */
    private static final int MIN_SCANLINE_SCREEN_PX = 1;

    private final Canvas canvas;
    private final WritableImage image;
    private final int width, height;
    private Letterbox letterbox = new Letterbox(1, 0, 0);

    PixelView(Canvas canvas, int width, int height) {
        this.canvas = canvas;
        this.width = width;
        this.height = height;
        this.image = new WritableImage(width, height);
    }

    /**
     * Zeichnet ein Bild.
     *
     * @param frame fertiges Pixelbild
     * @param scanlines Röhrenfilter zeichnen
     */
    void present(Frame frame, boolean scanlines) {
        image.getPixelWriter()
                .setPixels(
                        0,
                        0,
                        width,
                        height,
                        PixelFormat.getIntArgbInstance(),
                        frame.pixels(),
                        0,
                        width);
        double w = canvas.getWidth(), h = canvas.getHeight();
        letterbox = Letterbox.fit(w, h, width, height);
        double scale = letterbox.scale(),
                offsetX = letterbox.offsetX(),
                offsetY = letterbox.offsetY();
        var g = canvas.getGraphicsContext2D();
        g.setImageSmoothing(false);
        g.setFill(Color.web(BACKDROP_CSS_COLOR));
        g.fillRect(0, 0, w, h);
        g.drawImage(image, offsetX, offsetY, width * scale, height * scale);
        // Röhrenfilter auf den Zeilen der Pixelwelt, nicht auf dem feinen Raster der Oberfläche.
        double rowHeight = scale * WorldRenderer.UI;
        if (scanlines && rowHeight >= MIN_SCANLINE_ROW_SCREEN_PX) {
            g.setFill(Color.rgb(0, 0, 0, SCANLINE_OPACITY_SHARE));
            double line = Math.max(MIN_SCANLINE_SCREEN_PX, rowHeight * SCANLINE_THICKNESS_SHARE);
            for (int row = 1; row <= height / WorldRenderer.UI; row++)
                g.fillRect(offsetX, offsetY + row * rowHeight - line, width * scale, line);
        }
    }

    /**
     * Rechnet eine Szenenposition in Bildpixel um.
     *
     * @param sceneX Position in der Szene
     * @return Bildpixel x
     */
    double toPixelX(double sceneX) {
        return letterbox.toPixelX(sceneX);
    }

    /**
     * Rechnet eine Szenenposition in Bildpixel um.
     *
     * @param sceneY Position in der Szene
     * @return Bildpixel y
     */
    double toPixelY(double sceneY) {
        return letterbox.toPixelY(sceneY);
    }
}
