package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet die Anzeigen über einem Gegner: Lebensbalken, Eliteschild-Balken und das Ausrufezeichen
 * beim Ausholen.
 */
final class EnemyGaugePainter {
    /** Geringste Breite des Lebensbalkens in Pixeln. */
    private static final int HEALTH_BAR_MIN_WIDTH_PX = 10;

    /** Abstand des Lebensbalkens über dem Kopf in Pixeln. */
    private static final int HEALTH_BAR_LIFT_PX = 5;

    /** Zusätzliche Breite des Rahmens um den Lebensbalken in Pixeln (je Seite eins). */
    private static final int HEALTH_BAR_FRAME_EXTRA_PX = 2;

    /** Höhe des Rahmens um den Lebensbalken in Pixeln. */
    private static final int HEALTH_BAR_FRAME_HEIGHT_PX = 4;

    /** Höhe des Lebensbalkens in Pixeln. */
    private static final int HEALTH_BAR_HEIGHT_PX = 2;

    /** Abstand des Eliteschild-Balkens über dem Lebensbalken in Pixeln. */
    private static final int ELITE_SHIELD_BAR_LIFT_PX = 2;

    /**
     * Eliteschild als Anteil des Höchstlebens; Kopie von {@code Enemy.SHIELD_HEALTH_SHARE}, das
     * dort privat ist: {@value}.
     */
    private static final double ELITE_SHIELD_SHARE = .35;

    /** Abstand des Ausrufezeichens über dem Kopf in Pixeln. */
    private static final int ALERT_LIFT_PX = 14;

    /** Blinktakt des Ausrufezeichens in Schritten je Sekunde. */
    private static final int ALERT_BLINK_STEPS_PER_SECOND = 12;

    private final Frame frame;
    private final PixelFont font;

    /**
     * Merkt sich Farbebene und Schrift.
     *
     * @param frame Farbebene
     * @param font Schrift für das Ausrufezeichen
     */
    EnemyGaugePainter(Frame frame, PixelFont font) {
        this.frame = frame;
        this.font = font;
    }

    /**
     * Zeichnet den Lebensbalken über dem Kopf, bei Elite-Gegnern in der Farbe des Affixes, und
     * darüber den Balken des Eliteschilds.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     */
    void drawHealthBar(Enemy e, int x, int y) {
        int w = Math.max(HEALTH_BAR_MIN_WIDTH_PX, toPixels(e.width()));
        int by = y - toPixels(e.height()) - HEALTH_BAR_LIFT_PX;
        frame.fill(
                x - w / 2 - 1,
                by - 1,
                w + HEALTH_BAR_FRAME_EXTRA_PX,
                HEALTH_BAR_FRAME_HEIGHT_PX,
                Pal.OUTLINE);
        frame.fill(x - w / 2, by, w, HEALTH_BAR_HEIGHT_PX, Pal.RED_1);
        frame.fill(
                x - w / 2,
                by,
                (int) Math.round(w * e.healthRatio()),
                HEALTH_BAR_HEIGHT_PX,
                e.affix().elite() ? EnemyPainter.affixColor(e) : Pal.RED_4);
        if (e.eliteShield() > 0)
            frame.fill(
                    x - w / 2,
                    by - ELITE_SHIELD_BAR_LIFT_PX,
                    (int)
                            Math.round(
                                    w
                                            * Math.min(
                                                    1,
                                                    e.eliteShield()
                                                            / (e.maxHealth()
                                                                    * ELITE_SHIELD_SHARE))),
                    1,
                    Pal.TEAL_5);
    }

    /**
     * Zeichnet das blinkende Ausrufezeichen über dem Kopf eines ausholenden Gegners.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     * @param time Animationszeit in Sekunden
     */
    void drawAlert(Enemy e, int x, int y, double time) {
        int ey = y - toPixels(e.height()) - ALERT_LIFT_PX;
        font.drawOutlined(
                frame,
                "!",
                x - 1,
                ey,
                ((int) (time * ALERT_BLINK_STEPS_PER_SECOND)) % 2 == 0 ? Pal.RUST_6 : Pal.RED_4,
                Pal.OUTLINE,
                1);
    }
}
