package ch.zhaw.abyss.ui.pixel;

import static ch.zhaw.abyss.ui.pixel.Argb.ALPHA_SHIFT;
import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MAX;
import static ch.zhaw.abyss.ui.pixel.Argb.CHANNEL_MAX_D;
import static ch.zhaw.abyss.ui.pixel.Argb.OPAQUE_ALPHA;
import static ch.zhaw.abyss.ui.pixel.Argb.RGB_MASK;

/**
 * Zeichnet Sprites in ein {@link Frame}: gemischt und eingefärbt, ganzzahlig vergrössert, additiv
 * oder als einfarbige Silhouette, jeweils innerhalb seines Clipping-Rechtecks.
 *
 * <p>Muster: Pure Fabrication (aus {@link Frame} gelöst).
 */
final class FrameSprites {
    /** Bild, in das dieses Exemplar zeichnet; es gehört zu genau einem Frame. */
    private final Frame frame;

    /**
     * Bindet den Mitarbeiter an sein Bild.
     *
     * @param frame Bild, in das gezeichnet wird
     */
    FrameSprites(Frame frame) {
        this.frame = frame;
    }

    /**
     * Zeichnet ein Sprite an seinem Ankerpunkt mit Einfärbung und Transparenz. Voll deckende Pixel
     * werden direkt geschrieben, die übrigen gemischt.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x Zielspalte des Ankers in Pixeln
     * @param y Zielzeile des Ankers in Pixeln
     * @param flip {@code true} spiegelt waagrecht um den Anker
     * @param tint Mischfarbe, etwa Weiss für Trefferblitze
     * @param tintAmount Anteil der Mischfarbe 0 bis 1
     * @param alpha Deckkraft 0 bis 1; bis 0 zeichnet nichts
     */
    void draw(Sprite s, int x, int y, boolean flip, int tint, double tintAmount, double alpha) {
        if (s == null || alpha <= 0) return;
        int left = flip ? x - (s.width - 1 - s.anchorX) : x - s.anchorX;
        int top = y - s.anchorY;
        int x0 = Math.max(frame.clipX0, left), y0 = Math.max(frame.clipY0, top);
        int x1 = Math.min(frame.clipX1, left + s.width),
                y1 = Math.min(frame.clipY1, top + s.height);
        int ta = (int) Math.round(Math.max(0, Math.min(1, tintAmount)) * CHANNEL_MAX);
        int globalAlpha = (int) Math.round(Math.min(1, alpha) * CHANNEL_MAX);
        for (int yy = y0; yy < y1; yy++) {
            int srcRow = (yy - top) * s.width, dstRow = yy * frame.width;
            for (int xx = x0; xx < x1; xx++) {
                int sx = xx - left;
                int c = s.pixels[srcRow + (flip ? s.width - 1 - sx : sx)];
                int a = c >>> ALPHA_SHIFT;
                if (a == 0) continue;
                if (ta > 0) c = Argb.blend(c, tint, ta);
                a = a * globalAlpha / CHANNEL_MAX;
                int i = dstRow + xx;
                frame.pixels[i] =
                        a >= CHANNEL_MAX ? c | OPAQUE_ALPHA : Argb.blend(frame.pixels[i], c, a);
            }
        }
    }

    /**
     * Zeichnet ein Sprite ganzzahlig vergrössert mit der linken oberen Ecke an (x, y), etwa für
     * Symbole und Vorschaubilder in Menüs.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x linke Kante in Pixeln
     * @param y obere Kante in Pixeln
     * @param scale ganzzahliger Faktor ab 1
     * @param alpha Deckkraft 0 bis 1
     */
    void drawScaled(Sprite s, int x, int y, int scale, double alpha) {
        if (s == null || alpha <= 0 || scale < 1) return;
        int globalAlpha = (int) Math.round(Math.min(1, alpha) * CHANNEL_MAX);
        for (int sy = 0; sy < s.height; sy++)
            for (int sx = 0; sx < s.width; sx++) {
                int c = s.pixels[sy * s.width + sx];
                int a = (c >>> ALPHA_SHIFT) * globalAlpha / CHANNEL_MAX;
                if (a == 0) continue;
                frame.fill(
                        x + sx * scale,
                        y + sy * scale,
                        scale,
                        scale,
                        (a << ALPHA_SHIFT) | (c & RGB_MASK));
            }
    }

    /**
     * Zeichnet ein Sprite additiv an seinem Ankerpunkt, etwa Leuchtebenen oder Effekte; das Alpha
     * jedes Pixels skaliert seine Intensität.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x Zielspalte des Ankers in Pixeln
     * @param y Zielzeile des Ankers in Pixeln
     * @param flip {@code true} spiegelt waagrecht um den Anker
     * @param intensity Faktor auf die Farbe, üblich 0 bis 1; bis 0 zeichnet nichts
     */
    void drawAdd(Sprite s, int x, int y, boolean flip, double intensity) {
        if (s == null || intensity <= 0) return;
        int left = flip ? x - (s.width - 1 - s.anchorX) : x - s.anchorX;
        int top = y - s.anchorY;
        int x0 = Math.max(frame.clipX0, left), y0 = Math.max(frame.clipY0, top);
        int x1 = Math.min(frame.clipX1, left + s.width),
                y1 = Math.min(frame.clipY1, top + s.height);
        for (int yy = y0; yy < y1; yy++) {
            int srcRow = (yy - top) * s.width, dstRow = yy * frame.width;
            for (int xx = x0; xx < x1; xx++) {
                int sx = xx - left;
                int c = s.pixels[srcRow + (flip ? s.width - 1 - sx : sx)];
                int a = c >>> ALPHA_SHIFT;
                if (a == 0) continue;
                frame.pixels[dstRow + xx] =
                        Argb.addColor(frame.pixels[dstRow + xx], c, intensity * a / CHANNEL_MAX_D);
            }
        }
    }

    /**
     * Zeichnet ein Sprite einfarbig, etwa als Silhouette oder Umriss: jedes nicht transparente
     * Pixel wird über {@link Frame#pixel} mit der Farbe gemischt.
     *
     * @param s Sprite; {@code null} zeichnet nichts
     * @param x Zielspalte des Ankers in Pixeln
     * @param y Zielzeile des Ankers in Pixeln
     * @param flip {@code true} spiegelt waagrecht um den Anker
     * @param argb Farbe mit Alpha
     */
    void silhouette(Sprite s, int x, int y, boolean flip, int argb) {
        if (s == null) return;
        int left = flip ? x - (s.width - 1 - s.anchorX) : x - s.anchorX;
        int top = y - s.anchorY;
        for (int yy = 0; yy < s.height; yy++)
            for (int xx = 0; xx < s.width; xx++) {
                int c = s.pixels[yy * s.width + (flip ? s.width - 1 - xx : xx)];
                if (c >>> ALPHA_SHIFT != 0) frame.pixel(left + xx, top + yy, argb);
            }
    }
}
