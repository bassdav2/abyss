package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.EMPTY_PIP;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;
import static ch.zhaw.abyss.ui.render.HudWidgets.bar;
import static ch.zhaw.abyss.ui.render.HudWidgets.icon;
import static ch.zhaw.abyss.ui.render.HudWidgets.panel;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet oben links Leben, Schild, Energie, Medkits sowie Stufe und XP.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Feld der Liste {@link HudElement}.
 */
final class VitalsPanel implements HudElement {
    private final PixelFont font;
    private double shownHealth = -1;

    VitalsPanel(PixelFont font) {
        this.font = font;
    }

    @Override
    public void draw(Frame f, GameRun run, double time) {
        var p = run.player();
        drawHealth(f, p);
        drawEnergy(f, p);
        drawRepairKits(f, p);
        drawLevel(f, run, p, time);
    }

    private void drawHealth(Frame f, Player p) {
        // Integrität mit nachlaufender Schadensanzeige
        if (shownHealth < 0 || shownHealth < p.health()) shownHealth = p.health();
        shownHealth += (p.health() - shownHealth) * .08;
        panel(f, EDGE_MARGIN_UI_PX, EDGE_MARGIN_UI_PX, 300, 70);
        icon(f, IconArt.misc("heart"), 24, 22);
        bar(
                f,
                42,
                16,
                252,
                12,
                p.health() / p.maxHealth(),
                shownHealth / p.maxHealth(),
                p.health() < p.maxHealth() * .3 ? Pal.RED_4 : Pal.RED_3,
                10 / p.maxHealth());
        if (p.stats().maxShield() > 0) {
            int w = (int) Math.round(252 * Math.min(1, p.shield() / Math.max(1, p.maxHealth())));
            f.fill(42, 16, w, 3, Pal.TEAL_5);
        }
        String health = Math.round(p.health()) + " / " + Math.round(p.maxHealth());
        font.drawOutlined(f, health, 168 - font.width(health) / 2, 19, TEXT, SHADOW, 1);
    }

    private void drawEnergy(Frame f, Player p) {
        icon(f, IconArt.misc("energy"), 24, 41);
        bar(
                f,
                42,
                38,
                170,
                6,
                p.energy() / p.maxEnergy(),
                p.energy() / p.maxEnergy(),
                Pal.TEAL_4,
                0);
        font.drawShadow(f, Math.round(p.energy()) + " E", 220, 38, Pal.TEAL_5, SHADOW, 1);
    }

    private void drawRepairKits(Frame f, Player p) {
        // Reparatursets als kleine Kreuze, daneben die Taste
        int kits = p.stats().maxRepairKits();
        for (int i = 0; i < kits; i++) {
            int x = 252 + (i % 4) * 11, y = 36 + (i / 4) * 10;
            if (i < p.repairKits()) {
                f.fill(x, y, 9, 8, Pal.RED_2);
                f.fill(x + 3, y + 1, 3, 6, Pal.BONE);
                f.fill(x + 1, y + 3, 7, 2, Pal.BONE);
            } else f.rect(x, y, 9, 8, EMPTY_PIP);
        }
    }

    private void drawLevel(Frame f, GameRun run, Player p, double time) {
        // Überladung: violette Leiste zur nächsten Stufe, Stufe als grosse Zahl
        double need = GameRun.xpToNext(p.level());
        boolean pending = run.pendingLevelUps() > 0 && ((int) (time * 6)) % 2 == 0;
        String level = "" + p.level();
        font.drawOutlined(
                f,
                level,
                24 - font.width(level, LARGE_TEXT_SCALE) / 2,
                56,
                pending ? Pal.WHITE : Pal.VIOLET_5,
                SHADOW,
                LARGE_TEXT_SCALE);
        f.fill(42, 60, 252, 8, Pal.OUTLINE);
        int xpWidth = (int) Math.round(250 * Math.min(1, p.xp() / need));
        f.fill(43, 61, xpWidth, 6, Pal.VIOLET_3);
        f.fill(43, 61, xpWidth, 2, Pal.VIOLET_5);
        font.drawShadow(f, "XP", 46, 50, Frame.alpha(Pal.VIOLET_4, .8), SHADOW, 1);
    }
}
