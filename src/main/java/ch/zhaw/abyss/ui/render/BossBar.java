package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet unten in der Mitte die Lebensleiste des Wächters mit Namen und Zustandshinweis.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Feld der Liste {@link HudElement}.
 */
final class BossBar implements HudElement {
    private final PixelFont font;
    private final HudMessages messages;

    BossBar(PixelFont font, HudMessages messages) {
        this.font = font;
        this.messages = messages;
    }

    @Override
    public void draw(Frame f, GameRun run, double time) {
        var boss = run.boss();
        if (boss == null
                || boss.state() == ch.zhaw.abyss.domain.Enemy.State.SPAWNING
                        && messages.bossName() != null) return;
        int w = 480, x = W / 2 - w / 2, y = H - 74;
        font.drawCentered(
                f,
                boss.kind().title().toUpperCase(),
                W / 2,
                y - 20,
                boss.enraged() ? Pal.RED_4 : Pal.RUST_6,
                SHADOW,
                2);
        f.fill(x - 2, y - 2, w + 4, 14, Pal.OUTLINE);
        f.fill(x, y, w, 10, Pal.RED_0);
        int filled = (int) Math.round(w * boss.healthRatio());
        f.fill(x, y, filled, 10, boss.armored() ? Pal.RED_3 : Pal.RUST_6);
        f.fill(x, y, filled, 2, boss.armored() ? Pal.RED_4 : Pal.RUST_7);
        for (int k = 1; k < 3; k++) f.fill(x + w * k / 3, y, 1, 10, Pal.OUTLINE);
        String state =
                boss.kind().guarded()
                        ? boss.armored()
                                ? "DECKUNG · WEICH AUS, WARTE AUF SEINE PAUSE"
                                : "PAUSE · JETZT ZUSCHLAGEN"
                        : boss.armored() ? "PANZERUNG AKTIV" : "KERN OFFEN · JETZT ANGREIFEN";
        if (!boss.armored() || ((int) (time * 2)) % 2 == 0)
            font.drawCentered(
                    f, state, W / 2, y + 15, boss.armored() ? MUTED : Pal.RUST_7, SHADOW, 1);
    }
}
