package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT_PLATE_FILL;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

import java.util.ArrayList;

/**
 * Zeichnet oben in der Mitte den Countdown des Hüllenbruchs, die Zeile zu Welle und Schwarm sowie
 * die Bedrohung.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link HudRenderer}, {@link HudElement}.
 *
 * <p>Zustandslos.
 */
final class StatusLine implements HudElement {
    /** Räume mit mehr Wellen als dieser Zahl zeigen den Wellenzähler: {@value}. */
    private static final int SINGLE_WAVE_COUNT = 1;

    /**
     * Textoberkante der Zeile zu Welle und Schwarm ohne Hüllenbruch in Oberflächenpixeln: {@value}.
     */
    private static final int LINE_Y_UI_PX = 12;

    /**
     * Textoberkante der Zeile zu Welle und Schwarm unter dem Hüllenbruch in Oberflächenpixeln:
     * {@value}.
     */
    private static final int LINE_Y_BELOW_BREACH_UI_PX = 40;

    /** Breite der Platte über die Textbreite hinaus in Oberflächenpixeln: {@value}. */
    private static final int LINE_PADDING_UI_PX = 20;

    /** Überstand der Platte über die Textoberkante in Oberflächenpixeln: {@value}. */
    private static final int LINE_PLATE_RAISE_UI_PX = 4;

    /** Höhe der Platte hinter der Zeile in Oberflächenpixeln: {@value}. */
    private static final int LINE_PLATE_HEIGHT_UI_PX = 15;

    /** Abstand von der Zeile zu Welle und Schwarm zur Bedrohung in Oberflächenpixeln: {@value}. */
    private static final int LINE_STEP_UI_PX = 16;

    /** Restzeit des Hüllenbruchs, ab der der Countdown blinkt, in Sekunden: {@value}. */
    private static final int BREACH_BLINK_BELOW_SECONDS = 10;

    /** Wechsel je Sekunde, mit denen der Countdown blinkt: {@value}. */
    private static final int BREACH_BLINK_PER_SECOND = 4;

    /** Textoberkante des Countdowns in Oberflächenpixeln: {@value}. */
    private static final int BREACH_TEXT_Y_UI_PX = 10;

    /** Breite der Leiste des Hüllenbruchs in Oberflächenpixeln: {@value}. */
    private static final int BREACH_BAR_WIDTH_UI_PX = 200;

    /** Oberkante der Leiste des Hüllenbruchs in Oberflächenpixeln: {@value}. */
    private static final int BREACH_BAR_Y_UI_PX = 30;

    /** Höhe der Leiste des Hüllenbruchs in Oberflächenpixeln: {@value}. */
    private static final int BREACH_BAR_HEIGHT_UI_PX = 4;

    /** Oberkante der Füllung des Hüllenbruchs in Oberflächenpixeln: {@value}. */
    private static final int BREACH_FILL_Y_UI_PX = 31;

    /**
     * Um so viel ist die Füllung schmaler als ihr Anteil an der Leiste, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int BREACH_FILL_SHRINK_UI_PX = 2;

    /** Höhe der Füllung des Hüllenbruchs in Oberflächenpixeln: {@value}. */
    private static final int BREACH_FILL_HEIGHT_UI_PX = 2;

    /**
     * Breite der Platte der Bedrohung über die Textbreite hinaus in Oberflächenpixeln: {@value}.
     */
    private static final int THREAT_PADDING_UI_PX = 24;

    /** Überstand der Platte der Bedrohung über die Textoberkante in Oberflächenpixeln: {@value}. */
    private static final int THREAT_PLATE_RAISE_UI_PX = 3;

    /** Höhe der Platte der Bedrohung in Oberflächenpixeln: {@value}. */
    private static final int THREAT_PLATE_HEIGHT_UI_PX = 13;

    /** Dunkelrote, halbdurchsichtige Füllung der Platte der Bedrohung. */
    private static final int THREAT_PLATE_FILL = 0xC0200608;

    /** Deckkraft des Rahmens um die Bedrohungszeile: {@value}. */
    private static final double THREAT_BORDER_OPACITY_SHARE = .8;

    /** Pixelschrift. */
    private final PixelFont font;

    /**
     * Baut die Statuszeile.
     *
     * @param font Pixelschrift
     */
    StatusLine(PixelFont font) {
        this.font = font;
    }

    /** Zeichnet den Hüllenbruch, im laufenden Raum dann Welle und Schwarm und die Bedrohung. */
    @Override
    public void draw(Frame f, GameRun run, double time) {
        int cx = W / 2;
        double breach = run.view().breachRemaining();
        if (breach > 0) drawBreach(f, cx, breach, time);
        if (run.view().phase() != GameRun.Phase.RUNNING) return;
        int swarm = run.view().hordeRemaining();
        for (var e : run.view().enemies()) if (e.alive() && e.kind().swarm()) swarm++;
        var parts = new ArrayList<String>();
        if (run.view().room().waveCount() > SINGLE_WAVE_COUNT)
            parts.add("WELLE " + (run.view().wave() + 1) + "/" + run.view().room().waveCount());
        if (swarm > 0) parts.add("SCHWARM " + swarm);
        int y = breach > 0 ? LINE_Y_BELOW_BREACH_UI_PX : LINE_Y_UI_PX;
        if (!parts.isEmpty()) {
            String line = String.join("   ·   ", parts);
            int w = font.width(line) + LINE_PADDING_UI_PX;
            f.fill(
                    cx - w / 2,
                    y - LINE_PLATE_RAISE_UI_PX,
                    w,
                    LINE_PLATE_HEIGHT_UI_PX,
                    TEXT_PLATE_FILL);
            font.drawCentered(f, line, cx, y, swarm > 0 ? Pal.RED_4 : MUTED, SHADOW, 1);
            y += LINE_STEP_UI_PX;
        }
        drawThreat(f, run, cx, y, time);
    }

    private void drawBreach(Frame f, int cx, double breach, double time) {
        boolean blink =
                breach < BREACH_BLINK_BELOW_SECONDS
                        && ((int) (time * BREACH_BLINK_PER_SECOND)) % 2 == 0;
        String text = String.format("HÜLLENBRUCH  00:%02d", (int) Math.ceil(breach));
        font.drawOutlined(
                f,
                text,
                cx - font.width(text, LARGE_TEXT_SCALE) / 2,
                BREACH_TEXT_Y_UI_PX,
                blink ? Pal.WHITE : Pal.RED_4,
                Pal.OUTLINE,
                LARGE_TEXT_SCALE);
        int w = BREACH_BAR_WIDTH_UI_PX, filled = (int) Math.round(w * breach / GameRun.BREACH_TIME);
        f.fill(cx - w / 2, BREACH_BAR_Y_UI_PX, w, BREACH_BAR_HEIGHT_UI_PX, Pal.OUTLINE);
        f.fill(
                cx - w / 2 + 1,
                BREACH_FILL_Y_UI_PX,
                Math.max(0, filled - BREACH_FILL_SHRINK_UI_PX),
                BREACH_FILL_HEIGHT_UI_PX,
                Pal.RED_4);
    }

    private void drawThreat(Frame f, GameRun run, int cx, int y, double time) {
        var threat = run.view().room().threat();
        if (threat != Threat.NONE) {
            String text = "BEDROHUNG · " + threat.title().toUpperCase();
            int w = font.width(text) + THREAT_PADDING_UI_PX;
            int color = ((int) (time * 2)) % 2 == 0 ? Pal.RED_4 : Pal.RUST_6;
            f.fill(
                    cx - w / 2,
                    y - THREAT_PLATE_RAISE_UI_PX,
                    w,
                    THREAT_PLATE_HEIGHT_UI_PX,
                    THREAT_PLATE_FILL);
            f.rect(
                    cx - w / 2,
                    y - THREAT_PLATE_RAISE_UI_PX,
                    w,
                    THREAT_PLATE_HEIGHT_UI_PX,
                    Argb.alpha(color, THREAT_BORDER_OPACITY_SHARE));
            font.drawCentered(f, text, cx, y, color, SHADOW, 1);
        }
    }
}
