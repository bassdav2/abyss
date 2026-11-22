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
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link HudRenderer}, {@link HudElement}.
 *
 * <p>Zustandslos.
 */
final class TutorialHints implements HudElement {
    /** Dauer, für die die Steuerungshinweise beim Raumbeginn stehen, in Sekunden: {@value}. */
    private static final int HINT_SECONDS = 16;

    /** Textoberkante der ersten Hinweiszeile in Oberflächenpixeln: {@value}. */
    private static final int FIRST_LINE_Y_UI_PX = 392;

    /** Breite der Platte über die Textbreite hinaus in Oberflächenpixeln: {@value}. */
    private static final int PLATE_PADDING_UI_PX = 20;

    /** Überstand der Platte über die Textoberkante in Oberflächenpixeln: {@value}. */
    private static final int PLATE_RAISE_UI_PX = 4;

    /** Höhe der Platte hinter einer Hinweiszeile in Oberflächenpixeln: {@value}. */
    private static final int PLATE_HEIGHT_UI_PX = 22;

    /** Zeilenabstand der Hinweise in Oberflächenpixeln: {@value}. */
    private static final int LINE_STEP_UI_PX = 24;

    /** Pixelschrift. */
    private final PixelFont font;

    /**
     * Baut die Steuerungshinweise.
     *
     * @param font Pixelschrift
     */
    TutorialHints(PixelFont font) {
        this.font = font;
    }

    /** Zeichnet die Hinweise passend zur Phase des Raums, sonst nichts. */
    @Override
    public void draw(Frame f, GameRun run, double time) {
        if (run.view().room().depth() != 0 || run.view().cycle() != 0) return;
        String[] lines;
        if (run.view().phase() == GameRun.Phase.RUNNING && run.view().roomTime() < HINT_SECONDS)
            lines =
                    new String[] {
                        "A/D BEWEGEN  ·  LEERTASTE SPRINGEN  ·  J ANGREIFEN",
                        "SHIFT AUSWEICHEN  ·  K FÄHIGKEIT  ·  ROTE MARKIERUNGEN = ANGRIFF"
                    };
        else if (run.view().phase() == GameRun.Phase.ROOM_CLEARED)
            lines =
                    run.view().rewardAvailable()
                            ? new String[] {
                                "E AN DER BEUTEKAPSEL: UPGRADE WÄHLEN",
                                "DANACH RECHTS DURCH DIE TÜR"
                            }
                            : new String[] {"RECHTS DURCH DIE TÜR: E ÖFFNET DIE ROUTENWAHL"};
        else return;
        int y = FIRST_LINE_Y_UI_PX;
        for (String line : lines) {
            int w = font.width(line, LARGE_TEXT_SCALE) + PLATE_PADDING_UI_PX;
            f.fill(W / 2 - w / 2, y - PLATE_RAISE_UI_PX, w, PLATE_HEIGHT_UI_PX, TEXT_PLATE_FILL);
            font.drawCentered(f, line, W / 2, y, TEXT, SHADOW, LARGE_TEXT_SCALE);
            y += LINE_STEP_UI_PX;
        }
    }
}
