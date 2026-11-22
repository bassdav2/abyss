package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet unten in der Mitte die Lebensleiste des Wächters mit Namen und Zustandshinweis.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link HudRenderer}, {@link HudElement}.
 *
 * <p>Zustandslos.
 */
final class BossBar implements HudElement {
    /** Breite der Lebensleiste des Wächters in Oberflächenpixeln: {@value}. */
    private static final int BAR_WIDTH_UI_PX = 480;

    /** Abstand der Leistenoberkante zum unteren Bildrand in Oberflächenpixeln: {@value}. */
    private static final int BAR_BOTTOM_OFFSET_UI_PX = 74;

    /** Abstand des Namens über der Leiste in Oberflächenpixeln: {@value}. */
    private static final int TITLE_RAISE_UI_PX = 20;

    /** Breite des Umrisses um die Leiste in Oberflächenpixeln: {@value}. */
    private static final int OUTLINE_UI_PX = 2;

    /** Um so viel ist der Umriss breiter als die Leiste, in Oberflächenpixeln: {@value}. */
    private static final int OUTLINE_SPAN_UI_PX = 4;

    /** Höhe des Umrisses in Oberflächenpixeln: {@value}. */
    private static final int OUTLINE_HEIGHT_UI_PX = 14;

    /** Höhe der Leiste und ihrer Teilstriche in Oberflächenpixeln: {@value}. */
    private static final int BAR_HEIGHT_UI_PX = 10;

    /** Höhe des hellen Streifens auf der Füllung in Oberflächenpixeln: {@value}. */
    private static final int HIGHLIGHT_HEIGHT_UI_PX = 2;

    /** Zahl der Abschnitte, in die Teilstriche die Leiste teilen: {@value}. */
    private static final int SEGMENT_COUNT = 3;

    /** Textoberkante des Zustandshinweises ab Leistenoberkante in Oberflächenpixeln: {@value}. */
    private static final int STATE_TEXT_OFFSET_Y_UI_PX = 15;

    /** Pixelschrift. */
    private final PixelFont font;

    /** Modell der Meldungen; solange der Boss-Auftritt läuft, bleibt die Leiste verborgen. */
    private final HudMessages messages;

    /**
     * Baut die Bossleiste.
     *
     * @param font Pixelschrift
     * @param messages Modell der Meldungen, geteilt mit der Fassade
     */
    BossBar(PixelFont font, HudMessages messages) {
        this.font = font;
        this.messages = messages;
    }

    /**
     * Zeichnet Namen, Leiste und Zustandshinweis des Wächters; ohne Wächter oder solange er während
     * des Boss-Auftritts noch erscheint, nichts.
     */
    @Override
    public void draw(Frame f, GameRun run, double time) {
        var boss = run.view().boss();
        if (boss == null
                || boss.state() == ch.zhaw.abyss.domain.Enemy.State.SPAWNING
                        && messages.bossName() != null) return;
        int w = BAR_WIDTH_UI_PX, x = W / 2 - w / 2, y = H - BAR_BOTTOM_OFFSET_UI_PX;
        font.drawCentered(
                f,
                boss.kind().title().toUpperCase(),
                W / 2,
                y - TITLE_RAISE_UI_PX,
                boss.enraged() ? Pal.RED_4 : Pal.RUST_6,
                SHADOW,
                LARGE_TEXT_SCALE);
        f.fill(
                x - OUTLINE_UI_PX,
                y - OUTLINE_UI_PX,
                w + OUTLINE_SPAN_UI_PX,
                OUTLINE_HEIGHT_UI_PX,
                Pal.OUTLINE);
        f.fill(x, y, w, BAR_HEIGHT_UI_PX, Pal.RED_0);
        int filled = (int) Math.round(w * boss.healthRatio());
        f.fill(x, y, filled, BAR_HEIGHT_UI_PX, boss.armored() ? Pal.RED_3 : Pal.RUST_6);
        f.fill(x, y, filled, HIGHLIGHT_HEIGHT_UI_PX, boss.armored() ? Pal.RED_4 : Pal.RUST_7);
        for (int k = 1; k < SEGMENT_COUNT; k++)
            f.fill(x + w * k / SEGMENT_COUNT, y, 1, BAR_HEIGHT_UI_PX, Pal.OUTLINE);
        drawStateHint(f, boss, y, time);
    }

    private void drawStateHint(Frame f, Enemy boss, int y, double time) {
        String state =
                boss.kind().guarded()
                        ? boss.armored()
                                ? "DECKUNG · WEICH AUS, WARTE AUF SEINE PAUSE"
                                : "PAUSE · JETZT ZUSCHLAGEN"
                        : boss.armored() ? "PANZERUNG AKTIV" : "KERN OFFEN · JETZT ANGREIFEN";
        if (!boss.armored() || ((int) (time * 2)) % 2 == 0)
            font.drawCentered(
                    f,
                    state,
                    W / 2,
                    y + STATE_TEXT_OFFSET_Y_UI_PX,
                    boss.armored() ? MUTED : Pal.RUST_7,
                    SHADOW,
                    1);
    }
}
