package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;
import static ch.zhaw.abyss.ui.render.HudWidgets.icon;
import static ch.zhaw.abyss.ui.render.HudWidgets.panel;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet oben rechts Raum, Durchlauf, Eskalation, Schrott und Kerne.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Feld der Liste {@link HudElement}.
 */
final class RunInfoPanel implements HudElement {
    private final PixelFont font;
    private double scrapBump;

    RunInfoPanel(PixelFont font) {
        this.font = font;
    }

    void pickup(String kind) {
        if ("SCRAP".equals(kind)) scrapBump = .25;
    }

    void update(double dt) {
        scrapBump = Math.max(0, scrapBump - dt);
    }

    @Override
    public void draw(Frame f, GameRun run, double time) {
        var p = run.player();
        int x = W - EDGE_MARGIN_UI_PX - 216;
        panel(f, x, EDGE_MARGIN_UI_PX, 216, 62);
        String depth = String.format("%02d", run.room().depth() + 1);
        font.drawShadow(f, depth, x + 10, 14, TEXT, SHADOW, 3);
        font.drawShadow(
                f,
                "/" + RoomGenerator.ROOM_COUNT,
                x + 14 + font.width(depth, 3),
                28,
                MUTED,
                SHADOW,
                1);
        String cycle =
                "DURCHLAUF "
                        + (run.cycle() + 1)
                        + (run.pressure() > 0 ? " · S" + run.pressure() : "");
        font.drawShadow(f, cycle, x + 10, 42, run.pressure() > 0 ? Pal.RED_4 : MUTED, SHADOW, 1);
        if (run.escalation() > 0)
            font.drawShadow(
                    f,
                    "ESKALATION " + run.escalation(),
                    x + 10,
                    54,
                    Pal.prism(time * .2, .45),
                    SHADOW,
                    1);
        drawScrapAndCores(f, p, x);
    }

    private void drawScrapAndCores(Frame f, Player p, int x) {
        icon(f, IconArt.misc("scrap"), x + 136, 24);
        font.drawShadow(
                f,
                "" + p.salvage(),
                x + 150,
                17 - (scrapBump > 0 ? 1 : 0),
                scrapBump > 0 ? Pal.RUST_7 : Pal.RUST_6,
                SHADOW,
                LARGE_TEXT_SCALE);
        icon(f, IconArt.misc("core"), x + 136, 50);
        font.drawShadow(f, "" + p.cores(), x + 150, 43, Pal.TEAL_5, SHADOW, LARGE_TEXT_SCALE);
    }
}
