package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudMessages.BOSS_INTRO_SECONDS;
import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet den filmischen Boss-Auftritt aus dem Modell {@link HudMessages}: Kinobalken, Namen und
 * Untertitel.
 *
 * <p>Muster: Pure Fabrication (aus {@link MessageOverlay} gelöst), Mitspieler {@link HudMessages}.
 */
final class BossIntroOverlay {
    /** Ein- und Ausfahrrate der Kinobalken des Boss-Auftritts je Sekunde: {@value}. */
    private static final int INTRO_BARS_FADE_PER_SECOND = 3;

    /** Volle Höhe eines Kinobalkens in Oberflächenpixeln: {@value}. */
    private static final int INTRO_BAR_HEIGHT_UI_PX = 70;

    /** Verzögerung der Schrift nach Beginn des Boss-Auftritts in Sekunden: {@value}. */
    private static final double INTRO_TEXT_DELAY_SECONDS = .3;

    /** Einblendrate der Schrift des Boss-Auftritts je Sekunde: {@value}. */
    private static final int INTRO_TEXT_FADE_IN_PER_SECOND = 3;

    /** Schriftgrösse des Bossnamens (Faktor der Pixelschrift): {@value}. */
    private static final int INTRO_NAME_SCALE = 6;

    /** Schriftgrösse eines zu breiten Bossnamens: {@value}. */
    private static final int INTRO_NAME_SMALL_SCALE = 5;

    /** Freiraum, den der Bossname in der Bildbreite lassen muss, in Oberflächenpixeln: {@value}. */
    private static final int INTRO_NAME_MARGIN_UI_PX = 60;

    /** Dauer, in der der Bossname von rechts einrutscht, in Sekunden: {@value}. */
    private static final double INTRO_SLIDE_SECONDS = .6;

    /**
     * Geschwindigkeit des Einrutschens des Bossnamens in Oberflächenpixeln je Sekunde: {@value}.
     */
    private static final int INTRO_SLIDE_UI_PX_PER_SECOND = 160;

    /** Oberkante des Bossnamens in Oberflächenpixeln: {@value}. */
    private static final int INTRO_NAME_Y_UI_PX = 110;

    /** Oberkante des Untertitels des Boss-Auftritts in Oberflächenpixeln: {@value}. */
    private static final int INTRO_SUBTITLE_Y_UI_PX = 168;

    /** Lage der Linie über dem Bossnamen in Oberflächenpixeln: {@value}. */
    private static final int INTRO_RULE_Y_UI_PX = 100;

    /** Höhe der Linie über dem Bossnamen in Oberflächenpixeln: {@value}. */
    private static final int INTRO_RULE_HEIGHT_UI_PX = 2;

    /** Pixelschrift für Namen und Untertitel. */
    private final PixelFont font;

    /** Modell der Meldungen, nur gelesen. */
    private final HudMessages messages;

    /**
     * Baut die Zeichnung des Boss-Auftritts.
     *
     * @param font Pixelschrift
     * @param messages Modell der Meldungen, geteilt mit der Fassade
     */
    BossIntroOverlay(PixelFont font, HudMessages messages) {
        this.font = font;
        this.messages = messages;
    }

    /**
     * Zeichnet den laufenden Boss-Auftritt: zuerst die Kinobalken, dann, sobald die Schrift
     * eingeblendet ist, Namen, Untertitel und Linie. Ohne Auftritt zeichnet sie nichts.
     *
     * @param f Ziel auf der Oberflächenebene (960 × 540)
     */
    void draw(Frame f) {
        if (messages.bossName() == null) return;
        double t = messages.bossTime();
        drawCinemaBars(f, t);
        double a =
                Math.min(
                                1,
                                Math.max(
                                        0,
                                        (t - INTRO_TEXT_DELAY_SECONDS)
                                                * INTRO_TEXT_FADE_IN_PER_SECOND))
                        * Math.min(1, (BOSS_INTRO_SECONDS - t) * 2);
        if (a <= 0) return;
        drawTitle(f, t, a);
    }

    /**
     * Zeichnet die schwarzen Balken oben und unten, die ein- und wieder ausfahren.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param t verstrichene Zeit des Auftritts in Sekunden
     */
    private void drawCinemaBars(Frame f, double t) {
        double bars =
                Math.min(1, t * INTRO_BARS_FADE_PER_SECOND)
                        * Math.min(1, (BOSS_INTRO_SECONDS - t) * INTRO_BARS_FADE_PER_SECOND);
        int h = (int) Math.round(INTRO_BAR_HEIGHT_UI_PX * bars);
        f.fill(0, 0, W, h, Pal.INK);
        f.fill(0, H - h, W, h, Pal.INK);
    }

    /**
     * Zeichnet den von rechts einrutschenden Bossnamen, den Untertitel und die Linie darüber.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param t verstrichene Zeit des Auftritts in Sekunden
     * @param a Deckkraft der Schrift, grösser als 0 und höchstens 1
     */
    private void drawTitle(Frame f, double t, double a) {
        String name = messages.bossName().toUpperCase();
        int scale =
                font.width(name, INTRO_NAME_SCALE) > W - INTRO_NAME_MARGIN_UI_PX
                        ? INTRO_NAME_SMALL_SCALE
                        : INTRO_NAME_SCALE;
        int w = font.width(name, scale);
        int x =
                W / 2
                        - w / 2
                        + (int)
                                Math.round(
                                        Math.max(0, INTRO_SLIDE_SECONDS - t)
                                                * INTRO_SLIDE_UI_PX_PER_SECOND);
        font.drawOutlined(
                f,
                name,
                x,
                INTRO_NAME_Y_UI_PX,
                Argb.alpha(Pal.RUST_6, a),
                Argb.alpha(SHADOW, a),
                scale);
        font.drawCentered(
                f,
                messages.bossSubtitle(),
                W / 2,
                INTRO_SUBTITLE_Y_UI_PX,
                Argb.alpha(TEXT, a),
                Argb.alpha(SHADOW, a),
                LARGE_TEXT_SCALE);
        f.fill(
                W / 2 - w / 2,
                INTRO_RULE_Y_UI_PX,
                w,
                INTRO_RULE_HEIGHT_UI_PX,
                Argb.alpha(Pal.RED_3, a));
    }
}
