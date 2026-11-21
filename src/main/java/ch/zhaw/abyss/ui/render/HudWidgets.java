package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet die wiederkehrenden Bausteine des HUD: Symbol, Platte, Leiste, Feld und Tastenhinweis.
 * Alle Masse sind Pixel der Oberflächenebene (960 × 540).
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Mitspieler der HUD-Felder.
 */
final class HudWidgets {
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

    /** Halbdurchsichtige Füllung einer Platte. */
    private static final int PANEL_FILL = 0xB8060B14;

    /** Helle Oberkante einer Platte. */
    private static final int PANEL_TOP_EDGE = 0x903E5262;

    /** Dunkle Unterkante einer Platte. */
    private static final int PANEL_BOTTOM_EDGE = 0x90000000;

    /** Linke Kante einer Platte. */
    private static final int PANEL_LEFT_EDGE = 0x50223040;

    /** Rechte Kante einer Platte. */
    private static final int PANEL_RIGHT_EDGE = 0x50000000;

    /**
     * Um so viel ist der Umriss einer Leiste breiter und höher als die Leiste, in
     * Oberflächenpixeln: {@value}.
     */
    private static final int BAR_OUTLINE_SPAN_UI_PX = 2;

    /** Farbe der leeren Leiste. */
    private static final int BAR_TRACK = 0xFF1A1418;

    /** Höhe des hellen Streifens oben auf der Füllung in Oberflächenpixeln: {@value}. */
    private static final int BAR_HIGHLIGHT_HEIGHT_UI_PX = 2;

    /** Aufhellung des Streifens oben auf der Füllung: {@value}. */
    private static final double BAR_HIGHLIGHT_SHADE_FACTOR = 1.35;

    /**
     * Nur Leisten, die höher sind, bekommen unten einen dunklen Streifen, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int BAR_LOWLIGHT_MIN_HEIGHT_UI_PX = 4;

    /** Höhe des dunklen Streifens unten auf der Füllung in Oberflächenpixeln: {@value}. */
    private static final int BAR_LOWLIGHT_HEIGHT_UI_PX = 2;

    /** Abdunklung des Streifens unten auf der Füllung: {@value}. */
    private static final double BAR_LOWLIGHT_SHADE_FACTOR = .7;

    /**
     * Kleinster Abstand der Teilstriche, bei dem sie gezeichnet werden, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int BAR_MIN_TICK_SPACING_UI_PX = 4;

    /** Abstand der Teilstriche zur Oberkante der Leiste in Oberflächenpixeln: {@value}. */
    private static final int BAR_TICK_INSET_UI_PX = 2;

    /** Deckkraft der Teilstriche: {@value}. */
    private static final double BAR_TICK_OPACITY_SHARE = .5;

    /** Kantenlänge eines Felds in Oberflächenpixeln: {@value}. */
    private static final int SLOT_SIZE_UI_PX = 42;

    /** Halbdurchsichtige Füllung eines Felds. */
    private static final int SLOT_FILL = 0xD0080D16;

    /** Deckkraft des Rahmens eines Felds: {@value}. */
    private static final double SLOT_BORDER_OPACITY_SHARE = .8;

    /** Abstand des Symbols zum Feldrand in Oberflächenpixeln: {@value}. */
    private static final int SLOT_ICON_INSET_UI_PX = 5;

    /** Vergrösserung des Symbols im Feld: {@value}. */
    private static final int SLOT_ICON_SCALE = 2;

    /** Kantenlänge der Fläche innerhalb des Feldrahmens in Oberflächenpixeln: {@value}. */
    private static final int SLOT_INNER_SIZE_UI_PX = 40;

    /** Abdeckung eines Felds, solange seine Abklingzeit läuft. */
    private static final int SLOT_COOLDOWN_SHADE = 0xB0060A10;

    /** Rechte Kante der Tastenbeschriftung ab linkem Feldrand in Oberflächenpixeln: {@value}. */
    private static final int SLOT_KEY_RIGHT_UI_PX = 40;

    /** Textoberkante der Tastenbeschriftung ab Feldoberkante in Oberflächenpixeln: {@value}. */
    private static final int SLOT_KEY_Y_UI_PX = 32;

    /** Pixelschrift für Feld und Tastenhinweis. */
    private final PixelFont font;

    /**
     * Baut die Bausteine.
     *
     * @param font Pixelschrift
     */
    HudWidgets(PixelFont font) {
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
    void keyPrompt(Frame f, String key, String label, int x, int y) {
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

    /**
     * Zeichnet ein Symbol ungespiegelt um seinen Mittelpunkt.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param sprite Symbol
     * @param cx Mitte in Oberflächenpixeln, waagrecht
     * @param cy Mitte in Oberflächenpixeln, senkrecht
     */
    static void icon(Frame f, Sprite sprite, int cx, int cy) {
        f.draw(sprite, cx, cy, false);
    }

    /**
     * Zeichnet eine halbdurchsichtige Platte mit heller Ober- und dunkler Unterkante.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    static void panel(Frame f, int x, int y, int w, int h) {
        f.fill(x, y, w, h, PANEL_FILL);
        f.fill(x, y, w, 1, PANEL_TOP_EDGE);
        f.fill(x, y + h - 1, w, 1, PANEL_BOTTOM_EDGE);
        f.fill(x, y, 1, h, PANEL_LEFT_EDGE);
        f.fill(x + w - 1, y, 1, h, PANEL_RIGHT_EDGE);
    }

    /**
     * Zeichnet eine Leiste mit Umriss, Füllung, hellem und dunklem Streifen, einer hellen
     * Nachlaufspur und Teilstrichen.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param x linke Kante der Füllung in Oberflächenpixeln
     * @param y Oberkante der Füllung in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @param value Füllstand als Anteil, auf 0 bis 1 begrenzt
     * @param trail Stand der Nachlaufspur als Anteil, auf 0 bis 1 begrenzt; sichtbar nur über
     *     {@code value}
     * @param color Farbe der Füllung als ARGB
     * @param tick Abstand der Teilstriche als Anteil der Breite; 0 für keine
     */
    static void bar(
            Frame f,
            int x,
            int y,
            int w,
            int h,
            double value,
            double trail,
            int color,
            double tick) {
        f.fill(x - 1, y - 1, w + BAR_OUTLINE_SPAN_UI_PX, h + BAR_OUTLINE_SPAN_UI_PX, Pal.OUTLINE);
        f.fill(x, y, w, h, BAR_TRACK);
        int trailW = (int) Math.round(w * Math.max(0, Math.min(1, trail)));
        int valueW = (int) Math.round(w * Math.max(0, Math.min(1, value)));
        if (trailW > valueW) f.fill(x + valueW, y, trailW - valueW, h, Pal.BONE);
        f.fill(x, y, valueW, h, color);
        f.fill(
                x,
                y,
                valueW,
                BAR_HIGHLIGHT_HEIGHT_UI_PX,
                Pal.shade(color, BAR_HIGHLIGHT_SHADE_FACTOR));
        if (h > BAR_LOWLIGHT_MIN_HEIGHT_UI_PX)
            f.fill(
                    x,
                    y + h - BAR_LOWLIGHT_HEIGHT_UI_PX,
                    valueW,
                    BAR_LOWLIGHT_HEIGHT_UI_PX,
                    Pal.shade(color, BAR_LOWLIGHT_SHADE_FACTOR));
        if (tick > 0 && tick * w >= BAR_MIN_TICK_SPACING_UI_PX)
            for (double t = tick; t < 1; t += tick)
                f.fill(
                        x + (int) Math.round(w * t),
                        y + BAR_TICK_INSET_UI_PX,
                        1,
                        h - BAR_TICK_INSET_UI_PX,
                        Frame.alpha(Pal.OUTLINE, BAR_TICK_OPACITY_SHARE));
    }

    /**
     * Zeichnet ein Feld mit Symbol, Abdeckung der laufenden Abklingzeit und Tastenbeschriftung.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param icon Symbol im Feld
     * @param key Beschriftung der Taste
     * @param cooldown verbleibende Abklingzeit als Anteil, 0 für bereit; über 1 deckt voll
     * @param border Rahmenfarbe als ARGB
     */
    void slot(Frame f, int x, int y, Sprite icon, String key, double cooldown, int border) {
        f.fill(x, y, SLOT_SIZE_UI_PX, SLOT_SIZE_UI_PX, SLOT_FILL);
        f.rect(
                x,
                y,
                SLOT_SIZE_UI_PX,
                SLOT_SIZE_UI_PX,
                Frame.alpha(border, SLOT_BORDER_OPACITY_SHARE));
        f.drawScaled(
                icon, x + SLOT_ICON_INSET_UI_PX, y + SLOT_ICON_INSET_UI_PX, SLOT_ICON_SCALE, 1);
        if (cooldown > 0) {
            int h = (int) Math.round(SLOT_INNER_SIZE_UI_PX * Math.min(1, cooldown));
            f.fill(x + 1, y + 1, SLOT_INNER_SIZE_UI_PX, h, SLOT_COOLDOWN_SHADE);
        }
        font.drawOutlined(
                f,
                key,
                x + SLOT_KEY_RIGHT_UI_PX - font.width(key),
                y + SLOT_KEY_Y_UI_PX,
                MUTED,
                SHADOW,
                1);
    }
}
