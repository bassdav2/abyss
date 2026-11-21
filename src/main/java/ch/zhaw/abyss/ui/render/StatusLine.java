package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT_PLATE_FILL;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

import java.util.ArrayList;

/**
 * Zeichnet oben in der Mitte den Countdown des Hüllenbruchs, die Zeile zu Welle und Schwarm sowie
 * die Bedrohung.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Feld der Liste {@link HudElement}.
 */
final class StatusLine implements HudElement {
    private final PixelFont font;

    StatusLine(PixelFont font) {
        this.font = font;
    }

    @Override
    public void draw(Frame f, GameRun run, double time) {
        int cx = W / 2;
        double breach = run.breachRemaining();
        if (breach > 0) drawBreach(f, cx, breach, time);
        if (run.phase() != GameRun.Phase.RUNNING) return;
        int swarm = run.hordeRemaining();
        for (var e : run.enemies()) if (e.alive() && e.kind().swarm()) swarm++;
        var parts = new ArrayList<String>();
        if (run.room().waveCount() > 1)
            parts.add("WELLE " + (run.wave() + 1) + "/" + run.room().waveCount());
        if (swarm > 0) parts.add("SCHWARM " + swarm);
        int y = breach > 0 ? 40 : 12;
        if (!parts.isEmpty()) {
            String line = String.join("   ·   ", parts);
            int w = font.width(line) + 20;
            f.fill(cx - w / 2, y - 4, w, 15, TEXT_PLATE_FILL);
            font.drawCentered(f, line, cx, y, swarm > 0 ? Pal.RED_4 : MUTED, SHADOW, 1);
            y += 16;
        }
        drawThreat(f, run, cx, y, time);
    }

    private void drawBreach(Frame f, int cx, double breach, double time) {
        boolean blink = breach < 10 && ((int) (time * 4)) % 2 == 0;
        String text = String.format("HÜLLENBRUCH  00:%02d", (int) Math.ceil(breach));
        font.drawOutlined(
                f,
                text,
                cx - font.width(text, 2) / 2,
                10,
                blink ? Pal.WHITE : Pal.RED_4,
                Pal.OUTLINE,
                2);
        int w = 200, filled = (int) Math.round(w * breach / GameRun.BREACH_TIME);
        f.fill(cx - w / 2, 30, w, 4, Pal.OUTLINE);
        f.fill(cx - w / 2 + 1, 31, Math.max(0, filled - 2), 2, Pal.RED_4);
    }

    private void drawThreat(Frame f, GameRun run, int cx, int y, double time) {
        var threat = run.room().threat();
        if (threat != Threat.NONE) {
            String text = "BEDROHUNG · " + threat.title().toUpperCase();
            int w = font.width(text) + 24;
            int color = ((int) (time * 2)) % 2 == 0 ? Pal.RED_4 : Pal.RUST_6;
            f.fill(cx - w / 2, y - 3, w, 13, 0xC0200608);
            f.rect(cx - w / 2, y - 3, w, 13, Frame.alpha(color, .8));
            font.drawCentered(f, text, cx, y, color, SHADOW, 1);
        }
    }
}
