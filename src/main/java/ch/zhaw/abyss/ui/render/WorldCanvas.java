package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichenfläche der Pixelwelt: Farbebene und Leuchtebene eines Renderers samt dem gemeinsamen
 * Zeichenhelfer «Grafik mit Leuchten». Beide Ebenen sind dieselben Objekte, die auch die übrigen
 * Mitarbeiter des Renderers benutzen.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class WorldCanvas {
    private final Frame frame;
    private final Frame emissive;

    /**
     * @param frame Farbebene der Pixelwelt
     * @param emissive Leuchtebene der Pixelwelt
     */
    WorldCanvas(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    /**
     * @return Farbebene der Pixelwelt
     */
    Frame frame() {
        return frame;
    }

    /**
     * @return Leuchtebene der Pixelwelt, aus der Bloom und Licht lesen
     */
    Frame emissive() {
        return emissive;
    }

    /**
     * Zeichnet eine Grafik in die Farbebene und ihre Leuchtgrafik, falls vorhanden, in voller
     * Stärke in die Leuchtebene.
     *
     * @param sprite Grafik
     * @param x Ankerpunkt x in Pixeln
     * @param y Ankerpunkt y in Pixeln
     * @param flip waagrecht spiegeln
     * @param tint Tönungsfarbe ARGB
     * @param amount Stärke der Tönung 0 bis 1
     */
    void drawSprite(Sprite sprite, int x, int y, boolean flip, int tint, double amount) {
        frame.draw(sprite, x, y, flip, tint, amount, 1);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, flip, 1);
    }
}
