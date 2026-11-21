package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudMessages.BOSS_INTRO_SECONDS;
import static ch.zhaw.abyss.ui.render.HudMessages.TOAST_TOP_UI_PX;
import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet die Meldungen des HUD aus dem Modell {@link HudMessages} auf die Oberflächenebene.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Ansicht zum Modell {@link
 * HudMessages}.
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

    /** Ein- und Ausfahrrate der Kinobalken des Boss-Auftritts je Sekunde: {@value}. */
    private static final int INTRO_BARS_FADE_PER_SECOND = 3;

    /** Volle Höhe eines Kinobalkens in Oberflächenpixeln: {@value}. */
    private static final int INTRO_BAR_HEIGHT_UI_PX = 70;

    /** Verzögerung der Schrift nach Beginn des Boss-Auftritts in Sekunden: {@value}. */
    private static final double INTRO_TEXT_DELAY_SECONDS = .3;

    /** Einblendrate der Schrift des Boss-Auftritts je Sekunde: {@value}. */
    private static final int INTRO_TEXT_FADE_IN_PER_SECOND = 3;

    /** Schriftgrösse des Bossnamens (Faktor der Pixelschrift): {@value}. */
    private static final int INTRO_NAME_SCALE = 6;

    /** Schriftgrösse eines zu breiten Bossnamens: {@value}. */
    private static final int INTRO_NAME_SMALL_SCALE = 5;

    /** Freiraum, den der Bossname in der Bildbreite lassen muss, in Oberflächenpixeln: {@value}. */
    private static final int INTRO_NAME_MARGIN_UI_PX = 60;

    /** Dauer, in der der Bossname von rechts einrutscht, in Sekunden: {@value}. */
    private static final double INTRO_SLIDE_SECONDS = .6;

    /**
     * Geschwindigkeit des Einrutschens des Bossnamens in Oberflächenpixeln je Sekunde: {@value}.
     */
    private static final int INTRO_SLIDE_UI_PX_PER_SECOND = 160;

    /** Oberkante des Bossnamens in Oberflächenpixeln: {@value}. */
    private static final int INTRO_NAME_Y_UI_PX = 110;

    /** Oberkante des Untertitels des Boss-Auftritts in Oberflächenpixeln: {@value}. */
    private static final int INTRO_SUBTITLE_Y_UI_PX = 168;

    /** Lage der Linie über dem Bossnamen in Oberflächenpixeln: {@value}. */
    private static final int INTRO_RULE_Y_UI_PX = 100;

    /** Höhe der Linie über dem Bossnamen in Oberflächenpixeln: {@value}. */
    private static final int INTRO_RULE_HEIGHT_UI_PX = 2;

    private final PixelFont font;
    private final HudMessages messages;

    MessageOverlay(PixelFont font, HudMessages messages) {
        this.font = font;
        this.messages = messages;
    }

    void drawMessagesOnly(Frame f) {
        drawToasts(f, TOAST_TOP_UI_PX);
    }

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
                    Frame.alpha(TOAST_PLATE_COLOR, COMPACT_PLATE_OPACITY_SHARE * a));
            f.fill(
                    W - EDGE_MARGIN_UI_PX - w,
                    y - COMPACT_PLATE_RAISE_UI_PX,
                    ACCENT_STRIPE_WIDTH_UI_PX,
                    COMPACT_PLATE_HEIGHT_UI_PX,
                    Frame.alpha(t.color(), a));
            font.draw(
                    f,
                    text,
                    W - COMPACT_TEXT_RIGHT_UI_PX - font.width(text),
                    y,
                    Frame.alpha(t.color(), a),
                    1);
        }
    }

    void drawMessages(Frame f) {
        boolean cardShown = messages.card() != null && messages.bossName() == null;
        drawToasts(f, (int) Math.round(messages.toastY()));
        if (cardShown) drawRoomCard(f);
        if (messages.banner() != null && !cardShown) drawBanner(f);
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
                Frame.alpha(MUTED, a),
                Frame.alpha(SHADOW, a),
                1);
        font.drawOutlined(
                f,
                messages.card().text().toUpperCase(),
                W / 2 - font.width(messages.card().text().toUpperCase(), CARD_TITLE_SCALE) / 2,
                CARD_TITLE_Y_UI_PX - slide,
                Frame.alpha(TEXT, a),
                Frame.alpha(SHADOW, a),
                CARD_TITLE_SCALE);
        int lw = (int) (Math.min(1, messages.card().age() * 2) * CARD_LINE_HALF_WIDTH_UI_PX);
        f.fill(
                W / 2 - lw,
                CARD_LINE_Y_UI_PX - slide,
                lw * 2,
                1,
                Frame.alpha(Pal.RUST_5, a * CARD_LINE_OPACITY_SHARE));
    }

    private void drawBanner(Frame f) {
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
        f.fill(
                W / 2 - grow,
                top,
                grow * 2,
                BANNER_HEIGHT_UI_PX,
                Frame.alpha(BANNER_PLATE_COLOR, BANNER_PLATE_OPACITY_SHARE * a));
        f.fill(
                W / 2 - grow,
                top,
                grow * 2,
                BANNER_EDGE_HEIGHT_UI_PX,
                Frame.alpha(messages.banner().color(), a));
        f.fill(
                W / 2 - grow,
                top + BANNER_LOWER_EDGE_UI_PX,
                grow * 2,
                BANNER_EDGE_HEIGHT_UI_PX,
                Frame.alpha(messages.banner().color(), a));
        font.drawOutlined(
                f,
                messages.banner().text(),
                W / 2 - w / 2,
                top + BANNER_TEXT_CENTER_UI_PX - GLYPH_HEIGHT_PX * scale / 2 - 1,
                Frame.alpha(messages.banner().color(), a),
                Frame.alpha(SHADOW, a),
                scale);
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
                    Frame.alpha(TEXT, a),
                    Frame.alpha(SHADOW, a),
                    sub);
        }
    }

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
                    Frame.alpha(TOAST_PLATE_COLOR, TOAST_PLATE_OPACITY_SHARE * a));
            f.fill(
                    W / 2 - w / 2,
                    y - TOAST_PLATE_RAISE_UI_PX,
                    ACCENT_STRIPE_WIDTH_UI_PX,
                    TOAST_PLATE_HEIGHT_UI_PX,
                    Frame.alpha(t.color(), a));
            f.fill(
                    W / 2 + w / 2 - ACCENT_STRIPE_WIDTH_UI_PX,
                    y - TOAST_PLATE_RAISE_UI_PX,
                    ACCENT_STRIPE_WIDTH_UI_PX,
                    TOAST_PLATE_HEIGHT_UI_PX,
                    Frame.alpha(t.color(), a));
            font.drawCentered(
                    f, t.text(), W / 2, y, Frame.alpha(t.color(), a), Frame.alpha(SHADOW, a), 1);
            y += TOAST_LINE_HEIGHT_UI_PX;
        }
    }

    void drawBossIntro(Frame f) {
        if (messages.bossName() == null) return;
        double t = messages.bossTime();
        double bars =
                Math.min(1, t * INTRO_BARS_FADE_PER_SECOND)
                        * Math.min(1, (BOSS_INTRO_SECONDS - t) * INTRO_BARS_FADE_PER_SECOND);
        int h = (int) Math.round(INTRO_BAR_HEIGHT_UI_PX * bars);
        f.fill(0, 0, W, h, Pal.INK);
        f.fill(0, H - h, W, h, Pal.INK);
        double a =
                Math.min(
                                1,
                                Math.max(
                                        0,
                                        (t - INTRO_TEXT_DELAY_SECONDS)
                                                * INTRO_TEXT_FADE_IN_PER_SECOND))
                        * Math.min(1, (BOSS_INTRO_SECONDS - t) * 2);
        if (a <= 0) return;
        String name = messages.bossName().toUpperCase();
        int scale =
                font.width(name, INTRO_NAME_SCALE) > W - INTRO_NAME_MARGIN_UI_PX
                        ? INTRO_NAME_SMALL_SCALE
                        : INTRO_NAME_SCALE;
        int w = font.width(name, scale);
        int x =
                W / 2
                        - w / 2
                        + (int)
                                Math.round(
                                        Math.max(0, INTRO_SLIDE_SECONDS - t)
                                                * INTRO_SLIDE_UI_PX_PER_SECOND);
        font.drawOutlined(
                f,
                name,
                x,
                INTRO_NAME_Y_UI_PX,
                Frame.alpha(Pal.RUST_6, a),
                Frame.alpha(SHADOW, a),
                scale);
        font.drawCentered(
                f,
                messages.bossSubtitle(),
                W / 2,
                INTRO_SUBTITLE_Y_UI_PX,
                Frame.alpha(TEXT, a),
                Frame.alpha(SHADOW, a),
                LARGE_TEXT_SCALE);
        f.fill(
                W / 2 - w / 2,
                INTRO_RULE_Y_UI_PX,
                w,
                INTRO_RULE_HEIGHT_UI_PX,
                Frame.alpha(Pal.RED_3, a));
    }
}
