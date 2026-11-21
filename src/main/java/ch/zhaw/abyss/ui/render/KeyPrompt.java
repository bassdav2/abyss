package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet einen Tastenhinweis über einem Objekt: Tastenkappe und darunter die Handlung. Alle Masse
 * sind Pixel der Oberflächenebene (960 × 540).
 *
 * <p>Muster: Pure Fabrication (aus {@link HudWidgets} gelöst), Mitspieler {@link HudRenderer}.
 */
final class KeyPrompt {
    /** Mindestbreite der Tastenkappe in Oberflächenpixeln: {@value}. */
    private static final int KEY_CAP_MIN_WIDTH_UI_PX = 22;

    /** Breite der Tastenkappe über die Textbreite hinaus in Oberflächenpixeln: {@value}. */
    private static final int KEY_CAP_PADDING_UI_PX = 10;

    /** Höhe der Tastenkappe in Oberflächenpixeln: {@value}. */
    private static final int KEY_CAP_HEIGHT_UI_PX = 22;

    /**
     * Um so viel ist die Fläche der Tastenkappe schmaler als ihr Rahmen, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int KEY_CAP_INNER_SHRINK_UI_PX = 2;

    /** Höhe der Fläche der Tastenkappe in Oberflächenpixeln: {@value}. */
    private static final int KEY_CAP_INNER_HEIGHT_UI_PX = 20;

    /** Farbe der Fläche der Tastenkappe. */
    private static final int KEY_CAP_FACE = 0xFF1E2A36;

    /** Höhe des Glanzstreifens der Tastenkappe in Oberflächenpixeln: {@value}. */
    private static final int KEY_CAP_HIGHLIGHT_HEIGHT_UI_PX = 2;

    /** Farbe des Glanzstreifens der Tastenkappe. */
    private static final int KEY_CAP_HIGHLIGHT = 0xFF3E5262;

    /** Textoberkante der Taste ab Oberkante der Kappe in Oberflächenpixeln: {@value}. */
    private static final int KEY_TEXT_OFFSET_Y_UI_PX = 4;

    /** Breite der Beschriftungsplatte über die Textbreite hinaus in Oberflächenpixeln: {@value}. */
    private static final int LABEL_PADDING_UI_PX = 12;

    /** Oberkante der Beschriftungsplatte ab Oberkante der Kappe in Oberflächenpixeln: {@value}. */
    private static final int LABEL_PLATE_OFFSET_Y_UI_PX = 25;

    /** Höhe der Beschriftungsplatte in Oberflächenpixeln: {@value}. */
    private static final int LABEL_PLATE_HEIGHT_UI_PX = 14;

    /** Halbdurchsichtige Füllung der Beschriftungsplatte. */
    private static final int LABEL_PLATE_FILL = 0xA005080E;

    /** Textoberkante der Beschriftung ab Oberkante der Kappe in Oberflächenpixeln: {@value}. */
    private static final int LABEL_TEXT_OFFSET_Y_UI_PX = 28;

    /** Pixelschrift für Taste und Handlung. */
    private final PixelFont font;

    /**
     * Baut den Zeichner der Tastenhinweise.
     *
     * @param font Pixelschrift
     */
    KeyPrompt(PixelFont font) {
        this.font = font;
    }

    /**
     * Zeichnet eine Tastenkappe mit Beschriftung und darunter eine Platte mit der Handlung.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param key Beschriftung der Taste
     * @param label Beschriftung der Handlung
     * @param x Mitte in Oberflächenpixeln
     * @param y Oberkante der Tastenkappe in Oberflächenpixeln
     */
    void draw(Frame f, String key, String label, int x, int y) {
        int w =
                Math.max(
                        KEY_CAP_MIN_WIDTH_UI_PX,
                        font.width(key, LARGE_TEXT_SCALE) + KEY_CAP_PADDING_UI_PX);
        f.fill(x - w / 2, y, w, KEY_CAP_HEIGHT_UI_PX, Pal.OUTLINE);
        f.fill(
                x - w / 2 + 1,
                y + 1,
                w - KEY_CAP_INNER_SHRINK_UI_PX,
                KEY_CAP_INNER_HEIGHT_UI_PX,
                KEY_CAP_FACE);
        f.fill(
                x - w / 2 + 1,
                y + 1,
                w - KEY_CAP_INNER_SHRINK_UI_PX,
                KEY_CAP_HIGHLIGHT_HEIGHT_UI_PX,
                KEY_CAP_HIGHLIGHT);
        font.draw(
                f,
                key,
                x - font.width(key, LARGE_TEXT_SCALE) / 2,
                y + KEY_TEXT_OFFSET_Y_UI_PX,
                TEXT,
                LARGE_TEXT_SCALE);
        int lw = font.width(label) + LABEL_PADDING_UI_PX;
        f.fill(
                x - lw / 2,
                y + LABEL_PLATE_OFFSET_Y_UI_PX,
                lw,
                LABEL_PLATE_HEIGHT_UI_PX,
                LABEL_PLATE_FILL);
        font.drawCentered(f, label, x, y + LABEL_TEXT_OFFSET_Y_UI_PX, Pal.TEAL_5, SHADOW, 1);
    }
}
