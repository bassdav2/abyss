package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet das grosse Banner aus dem Modell {@link HudMessages} in der Bildmitte: aufziehende
 * Platte, Titel und Unterzeile.
 *
 * <p>Muster: Pure Fabrication (aus {@link MessageOverlay} gelöst), Mitspieler {@link HudMessages}.
 */
final class BannerOverlay {
    /** Einblendrate des Banners je Sekunde: {@value}. */
    private static final int BANNER_FADE_IN_PER_SECOND = 5;

    /** Schriftgrösse des Bannertitels (Faktor der Pixelschrift): {@value}. */
    private static final int BANNER_TITLE_SCALE = 4;

    /** Schriftgrösse eines zu breiten Bannertitels: {@value}. */
    private static final int BANNER_TITLE_SMALL_SCALE = 3;

    /**
     * Freiraum, den der Bannertitel in der Bildbreite lassen muss, in Oberflächenpixeln: {@value}.
     */
    private static final int BANNER_TITLE_MARGIN_UI_PX = 80;

    /** Aufziehrate der Bannerplatte je Sekunde: {@value}. */
    private static final int BANNER_GROW_PER_SECOND = 4;

    /** Überstand der Bannerplatte je Seite über den Titel in Oberflächenpixeln: {@value}. */
    private static final int BANNER_PLATE_OVERHANG_UI_PX = 50;

    /** Oberkante der Bannerplatte in Oberflächenpixeln: {@value}. */
    private static final int BANNER_TOP_UI_PX = 210;

    /** Höhe der Bannerplatte in Oberflächenpixeln: {@value}. */
    private static final int BANNER_HEIGHT_UI_PX = 52;

    /** Grundfarbe der Bannerplatte. */
    private static final int BANNER_PLATE_COLOR = 0xFF03060C;

    /** Deckkraft der Bannerplatte bei voller Einblendung: {@value}. */
    private static final double BANNER_PLATE_OPACITY_SHARE = .72;

    /** Höhe der farbigen Kanten der Bannerplatte in Oberflächenpixeln: {@value}. */
    private static final int BANNER_EDGE_HEIGHT_UI_PX = 2;

    /** Lage der unteren Kante ab Plattenoberkante in Oberflächenpixeln: {@value}. */
    private static final int BANNER_LOWER_EDGE_UI_PX = 50;

    /** Mitte des Bannertitels ab Plattenoberkante in Oberflächenpixeln: {@value}. */
    private static final int BANNER_TEXT_CENTER_UI_PX = 26;

    /** Höhe einer Glyphe der Pixelschrift bei Faktor 1 in Pixeln: {@value}. */
    private static final int GLYPH_HEIGHT_PX = 7;

    /**
     * Freiraum, den die Unterzeile des Banners in der Bildbreite lassen muss, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int BANNER_SUBTITLE_MARGIN_UI_PX = 60;

    /** Oberkante der Unterzeile ab Plattenoberkante in Oberflächenpixeln: {@value}. */
    private static final int BANNER_SUBTITLE_OFFSET_UI_PX = 60;

    /** Pixelschrift für Titel und Unterzeile. */
    private final PixelFont font;

    /** Modell der Meldungen, nur gelesen. */
    private final HudMessages messages;

    /**
     * Baut die Bannerzeichnung.
     *
     * @param font Pixelschrift
     * @param messages Modell der Meldungen, geteilt mit der Fassade
     */
    BannerOverlay(PixelFont font, HudMessages messages) {
        this.font = font;
        this.messages = messages;
    }

    /**
     * Zeichnet das laufende Banner: Platte, Titel und, wenn vorhanden, Unterzeile. Der Aufrufer
     * stellt sicher, dass ein Banner läuft.
     *
     * @param f Ziel auf der Oberflächenebene (960 × 540)
     */
    void draw(Frame f) {
        double a =
                Math.min(
                        1,
                        Math.min(
                                messages.banner().age() * BANNER_FADE_IN_PER_SECOND,
                                (messages.banner().max() - messages.banner().age()) * 2));
        int scale =
                font.width(messages.banner().text(), BANNER_TITLE_SCALE)
                                > W - BANNER_TITLE_MARGIN_UI_PX
                        ? BANNER_TITLE_SMALL_SCALE
                        : BANNER_TITLE_SCALE;
        int w = font.width(messages.banner().text(), scale);
        int grow =
                (int)
                        (Math.min(1, messages.banner().age() * BANNER_GROW_PER_SECOND)
                                * (w / 2 + BANNER_PLATE_OVERHANG_UI_PX));
        int top = BANNER_TOP_UI_PX;
        drawPlate(f, a, grow, top);
        font.drawOutlined(
                f,
                messages.banner().text(),
                W / 2 - w / 2,
                top + BANNER_TEXT_CENTER_UI_PX - GLYPH_HEIGHT_PX * scale / 2 - 1,
                Argb.alpha(messages.banner().color(), a),
                Argb.alpha(SHADOW, a),
                scale);
        drawSubtitle(f, a, top);
    }

    /**
     * Zeichnet die aufziehende Platte mit ihrer oberen und unteren Farbkante.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param a Deckkraft der Einblendung, höchstens 1
     * @param grow halbe Breite der Platte in Oberflächenpixeln
     * @param top Oberkante der Platte in Oberflächenpixeln
     */
    private void drawPlate(Frame f, double a, int grow, int top) {
        f.fill(
                W / 2 - grow,
                top,
                grow * 2,
                BANNER_HEIGHT_UI_PX,
                Argb.alpha(BANNER_PLATE_COLOR, BANNER_PLATE_OPACITY_SHARE * a));
        f.fill(
                W / 2 - grow,
                top,
                grow * 2,
                BANNER_EDGE_HEIGHT_UI_PX,
                Argb.alpha(messages.banner().color(), a));
        f.fill(
                W / 2 - grow,
                top + BANNER_LOWER_EDGE_UI_PX,
                grow * 2,
                BANNER_EDGE_HEIGHT_UI_PX,
                Argb.alpha(messages.banner().color(), a));
    }

    /**
     * Zeichnet die Unterzeile, wenn es eine gibt; eine zu breite Zeile erscheint in kleiner
     * Schrift.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param a Deckkraft der Einblendung, höchstens 1
     * @param top Oberkante der Platte in Oberflächenpixeln
     */
    private void drawSubtitle(Frame f, double a, int top) {
        if (!messages.banner().sub().isEmpty()) {
            int sub =
                    font.width(messages.banner().sub(), LARGE_TEXT_SCALE)
                                    > W - BANNER_SUBTITLE_MARGIN_UI_PX
                            ? 1
                            : LARGE_TEXT_SCALE;
            font.drawCentered(
                    f,
                    messages.banner().sub(),
                    W / 2,
                    top + BANNER_SUBTITLE_OFFSET_UI_PX,
                    Argb.alpha(TEXT, a),
                    Argb.alpha(SHADOW, a),
                    sub);
        }
    }
}
