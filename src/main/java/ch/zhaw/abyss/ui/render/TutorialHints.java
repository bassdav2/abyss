package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT_PLATE_FILL;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet im ersten Raum des ersten Durchlaufs die Hinweise zur Steuerung.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Feld der Liste {@link HudElement}.
 */
final class TutorialHints implements HudElement {
    private final PixelFont font;

    TutorialHints(PixelFont font) {
        this.font = font;
    }

    @Override
    public void draw(Frame f, GameRun run, double time) {
        if (run.room().depth() != 0 || run.cycle() != 0) return;
        String[] lines;
        if (run.phase() == GameRun.Phase.RUNNING && run.roomTime() < 16)
            lines =
                    new String[] {
                        "A/D BEWEGEN  ·  LEERTASTE SPRINGEN  ·  J ANGREIFEN",
                        "SHIFT AUSWEICHEN  ·  K FÄHIGKEIT  ·  ROTE MARKIERUNGEN = ANGRIFF"
                    };
        else if (run.phase() == GameRun.Phase.ROOM_CLEARED)
            lines =
                    run.rewardAvailable()
                            ? new String[] {
                                "E AN DER BEUTEKAPSEL: UPGRADE WÄHLEN",
                                "DANACH RECHTS DURCH DIE TÜR"
                            }
                            : new String[] {"RECHTS DURCH DIE TÜR: E ÖFFNET DIE ROUTENWAHL"};
        else return;
        int y = 392;
        for (String line : lines) {
            int w = font.width(line, LARGE_TEXT_SCALE) + 20;
            f.fill(W / 2 - w / 2, y - 4, w, 22, TEXT_PLATE_FILL);
            font.drawCentered(f, line, W / 2, y, TEXT, SHADOW, LARGE_TEXT_SCALE);
            y += 24;
        }
    }
}
