package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudMessages.TOAST_TOP_UI_PX;
import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet die Meldungen des HUD aus dem Modell {@link HudMessages} auf die Oberflächenebene:
 * Kurzmeldungen, kompakte Kopfzeile und Raumkarte; das Banner übergibt sie an {@link
 * BannerOverlay}.
 *
 * <p>Nicht zuständig für den Boss-Auftritt ({@link BossIntroOverlay}).
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Mitspieler {@link HudMessages}.
 */
final class MessageOverlay {
    /** Zahl der Meldungen in der kompakten Kopfzeile; nur die neueste: {@value}. */
    private static final int COMPACT_TOAST_COUNT = 1;

    /** Grösste Textbreite der kompakten Meldung in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_TEXT_MAX_WIDTH_UI_PX = 480;

    /** Kürzer als diese Zeichenzahl wird eine kompakte Meldung nicht gekürzt: {@value}. */
    private static final int COMPACT_TEXT_MIN_CHARS = 4;

    /** Zeichen, die je Kürzungsschritt am Ende einer kompakten Meldung entfallen: {@value}. */
    private static final int COMPACT_TRIM_CHARS = 2;

    /** Breite der Platte über die Textbreite hinaus in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_PLATE_PADDING_UI_PX = 16;

    /** Textoberkante der kompakten Meldung in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_TOP_UI_PX = 6;

    /** Zeilenabstand kompakter Meldungen in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_LINE_HEIGHT_UI_PX = 17;

    /** Überstand der kompakten Platte über die Textoberkante in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_PLATE_RAISE_UI_PX = 3;

    /** Höhe der kompakten Platte in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_PLATE_HEIGHT_UI_PX = 14;

    /** Deckkraft der kompakten Platte bei voller Einblendung: {@value}. */
    private static final double COMPACT_PLATE_OPACITY_SHARE = .92;

    /** Abstand des kompakten Texts zum rechten Bildrand in Oberflächenpixeln: {@value}. */
    private static final int COMPACT_TEXT_RIGHT_UI_PX = 16;

    /** Grundfarbe der Platte hinter einer Kurzmeldung. */
    private static final int TOAST_PLATE_COLOR = 0xFF050A12;

    /** Breite des farbigen Randstreifens einer Kurzmeldung in Oberflächenpixeln: {@value}. */
    private static final int ACCENT_STRIPE_WIDTH_UI_PX = 2;

    /** Einblendrate einer Kurzmeldung je Sekunde: {@value}. */
    private static final int TOAST_FADE_IN_PER_SECOND = 6;

    /** Breite der Platte über die Textbreite hinaus in Oberflächenpixeln: {@value}. */
    private static final int TOAST_PLATE_PADDING_UI_PX = 20;

    /** Überstand der Platte über die Textoberkante in Oberflächenpixeln: {@value}. */
    private static final int TOAST_PLATE_RAISE_UI_PX = 4;

    /** Höhe der Platte einer Kurzmeldung in Oberflächenpixeln: {@value}. */
    private static final int TOAST_PLATE_HEIGHT_UI_PX = 16;

    /** Deckkraft der Platte einer Kurzmeldung bei voller Einblendung: {@value}. */
    private static final double TOAST_PLATE_OPACITY_SHARE = .8;

    /** Zeilenabstand der Kurzmeldungen in Oberflächenpixeln: {@value}. */
    private static final int TOAST_LINE_HEIGHT_UI_PX = 18;

    /** Einblendrate der Raumkarte je Sekunde: {@value}. */
    private static final int CARD_FADE_IN_PER_SECOND = 3;

    /** Ausblendrate der Raumkarte je Sekunde vor ihrem Ende: {@value}. */
    private static final double CARD_FADE_OUT_PER_SECOND = 1.5;

    /** Dauer, in der die Raumkarte von oben einrutscht, in Sekunden: {@value}. */
    private static final double CARD_SLIDE_SECONDS = .3;

    /** Geschwindigkeit des Einrutschens der Raumkarte in Oberflächenpixeln je Sekunde: {@value}. */
    private static final int CARD_SLIDE_UI_PX_PER_SECOND = 120;

    /** Oberkante der Unterzeile der Raumkarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_SUBTITLE_Y_UI_PX = 112;

    /** Oberkante des Raumtitels in Oberflächenpixeln: {@value}. */
    private static final int CARD_TITLE_Y_UI_PX = 128;

    /** Schriftgrösse des Raumtitels (Faktor der Pixelschrift): {@value}. */
    private static final int CARD_TITLE_SCALE = 4;

    /** Halbe Endbreite der Linie unter dem Raumtitel in Oberflächenpixeln: {@value}. */
    private static final int CARD_LINE_HALF_WIDTH_UI_PX = 220;

    /** Lage der Linie unter dem Raumtitel in Oberflächenpixeln: {@value}. */
    private static final int CARD_LINE_Y_UI_PX = 166;

    /** Deckkraft der Linie unter dem Raumtitel bei voller Einblendung: {@value}. */
    private static final double CARD_LINE_OPACITY_SHARE = .8;

    /** Pixelschrift für alle Meldungen. */
    private final PixelFont font;

    /** Modell der Meldungen, nur gelesen. */
    private final HudMessages messages;

    /** Zeichnet das Banner aus demselben Modell. */
    private final BannerOverlay bannerOverlay;

    /**
     * Baut die Ansicht samt ihrer Bannerzeichnung.
     *
     * @param font Pixelschrift
     * @param messages Modell der Meldungen, geteilt mit der Fassade
     */
    MessageOverlay(PixelFont font, HudMessages messages) {
        this.font = font;
        this.messages = messages;
        this.bannerOverlay = new BannerOverlay(font, messages);
    }

    /**
     * Zeichnet nur die Kurzmeldungen an ihrer festen Oberkante, ohne Raumkarte und Banner.
     *
     * @param f Ziel auf der Oberflächenebene (960 × 540)
     */
    void drawMessagesOnly(Frame f) {
        drawToasts(f, TOAST_TOP_UI_PX);
    }

    /**
     * Zeichnet die neueste Kurzmeldung gekürzt rechts in der Kopfzeile.
     *
     * @param f Ziel auf der Oberflächenebene (960 × 540)
     */
    void drawMessagesCompact(Frame f) {
        int shown = 0;
        // Nur die neueste Meldung in der oberen Zeile; darunter liegt die Kernanzeige.
        for (int i = messages.toasts().size() - 1;
                i >= 0 && shown < COMPACT_TOAST_COUNT;
                i--, shown++) {
            var t = messages.toasts().get(i);
            double a =
                    Math.min(
                            1,
                            Math.min(t.age() * TOAST_FADE_IN_PER_SECOND, (t.max() - t.age()) * 2));
            String text = t.text();
            while (font.width(text) > COMPACT_TEXT_MAX_WIDTH_UI_PX
                    && text.length() > COMPACT_TEXT_MIN_CHARS)
                text = text.substring(0, text.length() - COMPACT_TRIM_CHARS);
            if (!text.equals(t.text())) text = text + "…";
            int w = font.width(text) + COMPACT_PLATE_PADDING_UI_PX,
                    y = COMPACT_TOP_UI_PX + shown * COMPACT_LINE_HEIGHT_UI_PX;
            f.fill(
                    W - EDGE_MARGIN_UI_PX - w,
                    y - COMPACT_PLATE_RAISE_UI_PX,
                    w,
                    COMPACT_PLATE_HEIGHT_UI_PX,
                    Argb.alpha(TOAST_PLATE_COLOR, COMPACT_PLATE_OPACITY_SHARE * a));
            f.fill(
                    W - EDGE_MARGIN_UI_PX - w,
                    y - COMPACT_PLATE_RAISE_UI_PX,
                    ACCENT_STRIPE_WIDTH_UI_PX,
                    COMPACT_PLATE_HEIGHT_UI_PX,
                    Argb.alpha(t.color(), a));
            font.draw(
                    f,
                    text,
                    W - COMPACT_TEXT_RIGHT_UI_PX - font.width(text),
                    y,
                    Argb.alpha(t.color(), a),
                    1);
        }
    }

    /**
     * Zeichnet Kurzmeldungen an ihrer gleitenden Lage, dann die Raumkarte, solange kein
     * Boss-Auftritt läuft, und sonst das Banner.
     *
     * @param f Ziel auf der Oberflächenebene (960 × 540)
     */
    void drawMessages(Frame f) {
        boolean cardShown = messages.card() != null && messages.bossName() == null;
        drawToasts(f, (int) Math.round(messages.toastY()));
        if (cardShown) drawRoomCard(f);
        if (messages.banner() != null && !cardShown) bannerOverlay.draw(f);
    }

    private void drawRoomCard(Frame f) {
        double a =
                Math.min(
                        1,
                        Math.min(
                                messages.card().age() * CARD_FADE_IN_PER_SECOND,
                                (messages.card().max() - messages.card().age())
                                        * CARD_FADE_OUT_PER_SECOND));
        int slide =
                (int)
                        Math.round(
                                Math.max(0, CARD_SLIDE_SECONDS - messages.card().age())
                                        * CARD_SLIDE_UI_PX_PER_SECOND);
        font.drawCentered(
                f,
                messages.card().sub(),
                W / 2,
                CARD_SUBTITLE_Y_UI_PX - slide,
                Argb.alpha(MUTED, a),
                Argb.alpha(SHADOW, a),
                1);
        font.drawOutlined(
                f,
                messages.card().text().toUpperCase(),
                W / 2 - font.width(messages.card().text().toUpperCase(), CARD_TITLE_SCALE) / 2,
                CARD_TITLE_Y_UI_PX - slide,
                Argb.alpha(TEXT, a),
                Argb.alpha(SHADOW, a),
                CARD_TITLE_SCALE);
        int lw = (int) (Math.min(1, messages.card().age() * 2) * CARD_LINE_HALF_WIDTH_UI_PX);
        f.fill(
                W / 2 - lw,
                CARD_LINE_Y_UI_PX - slide,
                lw * 2,
                1,
                Argb.alpha(Pal.RUST_5, a * CARD_LINE_OPACITY_SHARE));
    }

    /**
     * Zeichnet alle Kurzmeldungen untereinander, älteste oben.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param top Oberkante der ersten Meldung in Oberflächenpixeln
     */
    private void drawToasts(Frame f, int top) {
        int y = top;
        for (var t : messages.toasts()) {
            double a =
                    Math.min(
                            1,
                            Math.min(t.age() * TOAST_FADE_IN_PER_SECOND, (t.max() - t.age()) * 2));
            int w = font.width(t.text()) + TOAST_PLATE_PADDING_UI_PX;
            f.fill(
                    W / 2 - w / 2,
                    y - TOAST_PLATE_RAISE_UI_PX,
                    w,
                    TOAST_PLATE_HEIGHT_UI_PX,
                    Argb.alpha(TOAST_PLATE_COLOR, TOAST_PLATE_OPACITY_SHARE * a));
            f.fill(
                    W / 2 - w / 2,
                    y - TOAST_PLATE_RAISE_UI_PX,
                    ACCENT_STRIPE_WIDTH_UI_PX,
                    TOAST_PLATE_HEIGHT_UI_PX,
                    Argb.alpha(t.color(), a));
            f.fill(
                    W / 2 + w / 2 - ACCENT_STRIPE_WIDTH_UI_PX,
                    y - TOAST_PLATE_RAISE_UI_PX,
                    ACCENT_STRIPE_WIDTH_UI_PX,
                    TOAST_PLATE_HEIGHT_UI_PX,
                    Argb.alpha(t.color(), a));
            font.drawCentered(
                    f, t.text(), W / 2, y, Argb.alpha(t.color(), a), Argb.alpha(SHADOW, a), 1);
            y += TOAST_LINE_HEIGHT_UI_PX;
        }
    }
}
