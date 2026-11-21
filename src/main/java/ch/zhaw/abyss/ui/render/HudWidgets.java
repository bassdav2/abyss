package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet die wiederkehrenden Bausteine des HUD: Symbol, Platte, Leiste, Feld und Tastenhinweis.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Mitspieler der HUD-Felder.
 */
final class HudWidgets {
    private final PixelFont font;

    HudWidgets(PixelFont font) {
        this.font = font;
    }

    void keyPrompt(Frame f, String key, String label, int x, int y) {
        int w = Math.max(22, font.width(key, 2) + 10);
        f.fill(x - w / 2, y, w, 22, Pal.OUTLINE);
        f.fill(x - w / 2 + 1, y + 1, w - 2, 20, 0xFF1E2A36);
        f.fill(x - w / 2 + 1, y + 1, w - 2, 2, 0xFF3E5262);
        font.draw(f, key, x - font.width(key, 2) / 2, y + 4, TEXT, 2);
        int lw = font.width(label) + 12;
        f.fill(x - lw / 2, y + 25, lw, 14, 0xA005080E);
        font.drawCentered(f, label, x, y + 28, Pal.TEAL_5, SHADOW, 1);
    }

    static void icon(Frame f, Sprite sprite, int cx, int cy) {
        f.draw(sprite, cx, cy, false);
    }

    static void panel(Frame f, int x, int y, int w, int h) {
        f.fill(x, y, w, h, 0xB8060B14);
        f.fill(x, y, w, 1, 0x903E5262);
        f.fill(x, y + h - 1, w, 1, 0x90000000);
        f.fill(x, y, 1, h, 0x50223040);
        f.fill(x + w - 1, y, 1, h, 0x50000000);
    }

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
        f.fill(x - 1, y - 1, w + 2, h + 2, Pal.OUTLINE);
        f.fill(x, y, w, h, 0xFF1A1418);
        int trailW = (int) Math.round(w * Math.max(0, Math.min(1, trail)));
        int valueW = (int) Math.round(w * Math.max(0, Math.min(1, value)));
        if (trailW > valueW) f.fill(x + valueW, y, trailW - valueW, h, Pal.BONE);
        f.fill(x, y, valueW, h, color);
        f.fill(x, y, valueW, 2, Pal.shade(color, 1.35));
        if (h > 4) f.fill(x, y + h - 2, valueW, 2, Pal.shade(color, .7));
        if (tick > 0 && tick * w >= 4)
            for (double t = tick; t < 1; t += tick)
                f.fill(x + (int) Math.round(w * t), y + 2, 1, h - 2, Frame.alpha(Pal.OUTLINE, .5));
    }

    void slot(Frame f, int x, int y, Sprite icon, String key, double cooldown, int border) {
        f.fill(x, y, 42, 42, 0xD0080D16);
        f.rect(x, y, 42, 42, Frame.alpha(border, .8));
        f.drawScaled(icon, x + 5, y + 5, 2, 1);
        if (cooldown > 0) {
            int h = (int) Math.round(40 * Math.min(1, cooldown));
            f.fill(x + 1, y + 1, 40, h, 0xB0060A10);
        }
        font.drawOutlined(f, key, x + 40 - font.width(key), y + 32, MUTED, SHADOW, 1);
    }
}
