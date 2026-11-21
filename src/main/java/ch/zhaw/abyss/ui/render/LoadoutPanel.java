package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.EMPTY_PIP;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet unten links Waffe, Fähigkeit und Ausweichen mit Abklingzeit und Stufe.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Feld der Liste {@link HudElement}.
 */
final class LoadoutPanel implements HudElement {
    private final PixelFont font;
    private final HudWidgets widgets;

    LoadoutPanel(PixelFont font, HudWidgets widgets) {
        this.font = font;
        this.widgets = widgets;
    }

    @Override
    public void draw(Frame f, GameRun run, double time) {
        var p = run.player();
        int y = H - EDGE_MARGIN_UI_PX - 42;
        widgets.slot(f, EDGE_MARGIN_UI_PX, y, IconArt.weapon(p.weapon()), "J", 0, TEXT);
        for (int i = 0; i < Weapon.MAX_LEVEL; i++)
            f.fill(10 + i * 5, y + 44, 3, 3, i < p.weaponLevel() ? Pal.RUST_6 : EMPTY_PIP);
        double cooldown = p.abilityCooldown() / Math.max(.01, p.abilityCooldownTotal());
        boolean ready = cooldown <= 0 && p.energy() >= p.module().cost();
        widgets.slot(
                f, 56, y, IconArt.module(p.module()), "K", cooldown, ready ? Pal.TEAL_5 : MUTED);
        if (!ready && cooldown <= 0) f.fill(58, y + 44, 38, 3, Pal.RED_3);
        widgets.slot(f, 104, y, IconArt.misc("dash"), "SH", p.dashCooldown() / .9, TEXT);
        font.drawShadow(f, p.weapon().title(), 156, y + 6, TEXT, SHADOW, 1);
        font.drawShadow(
                f,
                "Stufe " + p.weaponLevel() + "/" + Weapon.MAX_LEVEL,
                156,
                y + 18,
                Pal.RUST_6,
                SHADOW,
                1);
        font.drawShadow(
                f,
                p.module().title() + " · " + p.module().cost() + " E",
                156,
                y + 30,
                ready ? Pal.TEAL_5 : MUTED,
                SHADOW,
                1);
    }
}
