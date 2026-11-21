package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudMessages.BOSS_INTRO_SECONDS;
import static ch.zhaw.abyss.ui.render.HudMessages.TOAST_TOP_UI_PX;
import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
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
        for (int i = messages.toasts().size() - 1; i >= 0 && shown < 1; i--, shown++) {
            var t = messages.toasts().get(i);
            double a = Math.min(1, Math.min(t.age() * 6, (t.max() - t.age()) * 2));
            String text = t.text();
            while (font.width(text) > 480 && text.length() > 4)
                text = text.substring(0, text.length() - 2);
            if (!text.equals(t.text())) text = text + "…";
            int w = font.width(text) + 16, y = 6 + shown * 17;
            f.fill(W - EDGE_MARGIN_UI_PX - w, y - 3, w, 14, Frame.alpha(0xFF050A12, .92 * a));
            f.fill(W - EDGE_MARGIN_UI_PX - w, y - 3, 2, 14, Frame.alpha(t.color(), a));
            font.draw(f, text, W - 16 - font.width(text), y, Frame.alpha(t.color(), a), 1);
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
                                messages.card().age() * 3,
                                (messages.card().max() - messages.card().age()) * 1.5));
        int slide = (int) Math.round(Math.max(0, .3 - messages.card().age()) * 120);
        font.drawCentered(
                f,
                messages.card().sub(),
                W / 2,
                112 - slide,
                Frame.alpha(MUTED, a),
                Frame.alpha(SHADOW, a),
                1);
        font.drawOutlined(
                f,
                messages.card().text().toUpperCase(),
                W / 2 - font.width(messages.card().text().toUpperCase(), 4) / 2,
                128 - slide,
                Frame.alpha(TEXT, a),
                Frame.alpha(SHADOW, a),
                4);
        int lw = (int) (Math.min(1, messages.card().age() * 2) * 220);
        f.fill(W / 2 - lw, 166 - slide, lw * 2, 1, Frame.alpha(Pal.RUST_5, a * .8));
    }

    private void drawBanner(Frame f) {
        double a =
                Math.min(
                        1,
                        Math.min(
                                messages.banner().age() * 5,
                                (messages.banner().max() - messages.banner().age()) * 2));
        int scale = font.width(messages.banner().text(), 4) > W - 80 ? 3 : 4;
        int w = font.width(messages.banner().text(), scale);
        int grow = (int) (Math.min(1, messages.banner().age() * 4) * (w / 2 + 50));
        int top = 210;
        f.fill(W / 2 - grow, top, grow * 2, 52, Frame.alpha(0xFF03060C, .72 * a));
        f.fill(W / 2 - grow, top, grow * 2, 2, Frame.alpha(messages.banner().color(), a));
        f.fill(W / 2 - grow, top + 50, grow * 2, 2, Frame.alpha(messages.banner().color(), a));
        font.drawOutlined(
                f,
                messages.banner().text(),
                W / 2 - w / 2,
                top + 26 - 7 * scale / 2 - 1,
                Frame.alpha(messages.banner().color(), a),
                Frame.alpha(SHADOW, a),
                scale);
        if (!messages.banner().sub().isEmpty()) {
            int sub = font.width(messages.banner().sub(), 2) > W - 60 ? 1 : 2;
            font.drawCentered(
                    f,
                    messages.banner().sub(),
                    W / 2,
                    top + 60,
                    Frame.alpha(TEXT, a),
                    Frame.alpha(SHADOW, a),
                    sub);
        }
    }

    private void drawToasts(Frame f, int top) {
        int y = top;
        for (var t : messages.toasts()) {
            double a = Math.min(1, Math.min(t.age() * 6, (t.max() - t.age()) * 2));
            int w = font.width(t.text()) + 20;
            f.fill(W / 2 - w / 2, y - 4, w, 16, Frame.alpha(0xFF050A12, .8 * a));
            f.fill(W / 2 - w / 2, y - 4, 2, 16, Frame.alpha(t.color(), a));
            f.fill(W / 2 + w / 2 - 2, y - 4, 2, 16, Frame.alpha(t.color(), a));
            font.drawCentered(
                    f, t.text(), W / 2, y, Frame.alpha(t.color(), a), Frame.alpha(SHADOW, a), 1);
            y += 18;
        }
    }

    void drawBossIntro(Frame f) {
        if (messages.bossName() == null) return;
        double t = messages.bossTime();
        double bars = Math.min(1, t * 3) * Math.min(1, (BOSS_INTRO_SECONDS - t) * 3);
        int h = (int) Math.round(70 * bars);
        f.fill(0, 0, W, h, Pal.INK);
        f.fill(0, H - h, W, h, Pal.INK);
        double a =
                Math.min(1, Math.max(0, (t - .3) * 3)) * Math.min(1, (BOSS_INTRO_SECONDS - t) * 2);
        if (a <= 0) return;
        String name = messages.bossName().toUpperCase();
        int scale = font.width(name, 6) > W - 60 ? 5 : 6;
        int w = font.width(name, scale);
        int x = W / 2 - w / 2 + (int) Math.round(Math.max(0, .6 - t) * 160);
        font.drawOutlined(
                f, name, x, 110, Frame.alpha(Pal.RUST_6, a), Frame.alpha(SHADOW, a), scale);
        font.drawCentered(
                f,
                messages.bossSubtitle(),
                W / 2,
                168,
                Frame.alpha(TEXT, a),
                Frame.alpha(SHADOW, a),
                2);
        f.fill(W / 2 - w / 2, 100, w, 2, Frame.alpha(Pal.RED_3, a));
    }
}
