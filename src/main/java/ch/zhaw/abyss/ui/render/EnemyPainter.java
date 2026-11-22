package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.Status;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet einen Gegner: Auftritt, Panzer- und Elite-Umriss, Tönung, Grafik, Boss-Kern, Markierung
 * und Schildring. Lebensbalken und Ausrufezeichen beim Ausholen zeichnet {@link EnemyGaugePainter}.
 *
 * <p>Animation und Einzelbild wählt {@link EnemyAnimator}.
 */
final class EnemyPainter {
    /** Geringste Deckkraft eines Gegners im Auftritt. */
    private static final double SPAWN_MIN_ALPHA = .15;

    /**
     * Grösste Deckkraft der Silhouette im Auftritt; sie schwindet, während der Gegner erscheint.
     */
    private static final double SPAWN_SILHOUETTE_MAX_ALPHA = .5;

    /**
     * Auftrittsdauer in Sekunden, hier für alle Gegner; Kopie von {@code EnemyKind.SPAWN_SECONDS},
     * dem Wert der übrigen Arten: {@value}.
     */
    private static final double SPAWN_SECONDS = .55;

    /** Deckkraft des stählernen Rands um einen Panzerschwarm. */
    private static final double PLATING_ALPHA = .85;

    /** Leuchtstärke der Grafik eines Elite-Gegners. */
    private static final double ELITE_GLOW_INTENSITY = .08;

    /** Treffernachwirkung, ab der ein Wächter weiss getönt wird, in Sekunden. */
    private static final double BOSS_HURT_TINT_MIN_SECONDS = .08;

    /** Stärke der weissen Tönung eines getroffenen Wächters. */
    private static final double BOSS_HURT_TINT_AMOUNT = .45;

    /** Stärke der weissen Tönung eines getroffenen gewöhnlichen Gegners. */
    private static final double HURT_TINT_AMOUNT = .85;

    /** Farbe der Tönung eines eingefrorenen Gegners. */
    private static final int FROZEN_TINT = 0xFFBFEAFF;

    /** Stärke der Tönung eines eingefrorenen Gegners. */
    private static final double FROZEN_TINT_AMOUNT = .6;

    /** Stärke der Tönung eines unterkühlten Gegners. */
    private static final double CHILLED_TINT_AMOUNT = .3;

    /** Blinktakt der roten Tönung beim Ausholen in Schritten je Sekunde. */
    private static final int WINDUP_BLINK_STEPS_PER_SECOND = 16;

    /** Stärke der roten Tönung beim Ausholen. */
    private static final double WINDUP_TINT_AMOUNT = .25;

    /** Mitte des auf 0 bis 1 abgebildeten Sinuspulses. */
    private static final double PULSE_CENTER = .5;

    /** Ausschlag des Sinuspulses um {@link #PULSE_CENTER}, so dass er von 0 bis 1 reicht. */
    private static final double PULSE_AMPLITUDE = .5;

    /** Pulsfrequenz des Boss-Kerns in Bogenmass je Sekunde. */
    private static final int BOSS_CORE_PULSE_RADIANS_PER_SECOND = 10;

    /** Radius des Leuchtens des Boss-Kerns in Pixeln. */
    private static final int BOSS_CORE_GLOW_RADIUS_PX = 14;

    /** Grösste Leuchtstärke des Boss-Kerns. */
    private static final double BOSS_CORE_GLOW_INTENSITY = .3;

    /** Abstand der Markierung über dem Kopf in Pixeln. */
    private static final int MARK_LIFT_PX = 8;

    /** Radius des Markierungsrings in Pixeln. */
    private static final int MARK_RADIUS_PX = 3;

    /** Abstand des Schildrings vom Umriss in Pixeln. */
    private static final int SHIELD_RING_MARGIN_PX = 2;

    /** Anzahl Punkte des Schildrings. */
    private static final int SHIELD_RING_DOT_COUNT = 24;

    /** Punkte des Schildrings je halbe Umdrehung. */
    private static final int SHIELD_RING_DOTS_PER_HALF_TURN = 12;

    /** Drehtempo des Schildrings in Bogenmass je Sekunde. */
    private static final int SHIELD_RING_SPIN_RADIANS_PER_SECOND = 2;

    /** Leuchtstärke eines Punkts des Schildrings. */
    private static final double SHIELD_RING_GLOW_INTENSITY = .5;

    /** Umrissfarbe eines gepanzerten Elite-Gegners. */
    private static final int ARMORED_COLOR = 0xFF8AB0FF;

    private final Frame frame;
    private final Frame emissive;
    private final EnemyAnimator animator;
    private final EnemyGaugePainter gauges;

    /**
     * Merkt sich Zeichenziele und Animator und baut den Zeichner der Anzeigen.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param animator Wahl des Einzelbilds
     * @param font Schrift für das Ausrufezeichen beim Ausholen
     */
    EnemyPainter(Frame frame, Frame emissive, EnemyAnimator animator, PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.animator = animator;
        this.gauges = new EnemyGaugePainter(frame, font);
    }

    /**
     * Zeichnet einen sichtbaren Gegner: Auftritt, Panzerrand, Elite-Umriss, getönte Grafik,
     * Leuchten, Boss-Kern, Markierung, Schildring, Lebensbalken und Ausrufezeichen, in dieser
     * Reihenfolge.
     *
     * @param e Gegner; verborgene Gegner zeichnet die Methode nicht
     * @param camX linke Kante des Bildausschnitts in Pixeln
     * @param camY senkrechter Wackelversatz in Pixeln
     * @param time Animationszeit in Sekunden
     */
    void draw(Enemy e, int camX, int camY, double time) {
        if (e.state() == Enemy.State.HIDDEN) return;
        var sprite = animator.sprite(e);
        int x = toPixels(e.x()) - camX, y = toPixels(e.y()) + camY;
        boolean flip = e.facing() < 0;
        double alpha = drawSpawnSilhouette(e, sprite, x, y, flip);
        drawPlating(e, sprite, x, y, flip);
        drawEliteOutline(e, sprite, x, y, flip);
        int tint = 0;
        double tintAmount = 0;
        if (e.hurtTime() > 0) {
            tint = Pal.WHITE;
            tintAmount =
                    e.kind().boss()
                            ? (e.hurtTime() > BOSS_HURT_TINT_MIN_SECONDS
                                    ? BOSS_HURT_TINT_AMOUNT
                                    : 0)
                            : HURT_TINT_AMOUNT;
        } else if (e.statuses().active(Status.FREEZE)) {
            tint = FROZEN_TINT;
            tintAmount = FROZEN_TINT_AMOUNT;
        } else if (e.statuses().active(Status.CHILL)) {
            tint = Pal.TEAL_5;
            tintAmount = CHILLED_TINT_AMOUNT;
        } else if (e.state() == Enemy.State.WINDUP
                && ((int) (time * WINDUP_BLINK_STEPS_PER_SECOND)) % 2 == 0) {
            tint = Pal.RED_4;
            tintAmount = WINDUP_TINT_AMOUNT;
        }
        frame.draw(sprite, x, y, flip, tint, tintAmount, alpha);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, flip, alpha);
        drawBossCore(e, x, y, time);
        drawMark(e, x, y);
        drawShieldRing(e, x, y, time);
        boolean swarm = e.kind().swarm();
        if (!e.kind().boss() && !swarm && e.health() < e.maxHealth()) gauges.drawHealthBar(e, x, y);
        if (e.state() == Enemy.State.WINDUP && !swarm) gauges.drawAlert(e, x, y, time);
    }

    /**
     * Zeichnet im Auftritt eine türkise Silhouette und berechnet die Deckkraft der Grafik; Bosse
     * erscheinen sofort voll.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     * @param sprite aktuelles Einzelbild des Gegners
     * @param flip gespiegelt, wenn der Gegner nach links blickt
     * @return Deckkraft der Grafik, {@value #SPAWN_MIN_ALPHA} bis 1
     */
    private double drawSpawnSilhouette(Enemy e, Sprite sprite, int x, int y, boolean flip) {
        double alpha = 1;
        if (e.state() == Enemy.State.SPAWNING) {
            double t = Math.max(0, e.stateTime());
            alpha = e.kind().boss() ? 1 : Math.max(SPAWN_MIN_ALPHA, 1 - t / SPAWN_SECONDS);
            if (!e.kind().boss())
                frame.silhouette(
                        sprite,
                        x,
                        y,
                        flip,
                        Argb.alpha(Pal.TEAL_5, SPAWN_SILHOUETTE_MAX_ALPHA * (1 - alpha)));
        }
        return alpha;
    }

    /**
     * Zeichnet den stählernen Rand eines Panzerschwarms links, rechts und oben.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     * @param sprite aktuelles Einzelbild des Gegners
     * @param flip gespiegelt, wenn der Gegner nach links blickt
     */
    private void drawPlating(Enemy e, Sprite sprite, int x, int y, boolean flip) {
        if (e.plated()) {
            // Panzerschwarm: stählerner Rand um den Gegner
            int c = Argb.alpha(Pal.STEEL_6, PLATING_ALPHA);
            frame.silhouette(sprite, x - 1, y, flip, c);
            frame.silhouette(sprite, x + 1, y, flip, c);
            frame.silhouette(sprite, x, y - 1, flip, c);
        }
    }

    /**
     * Zeichnet den Umriss eines Elite-Gegners in der Farbe seines Affixes, samt Leuchten.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     * @param sprite aktuelles Einzelbild des Gegners
     * @param flip gespiegelt, wenn der Gegner nach links blickt
     */
    private void drawEliteOutline(Enemy e, Sprite sprite, int x, int y, boolean flip) {
        if (e.affix().elite()) {
            int c = affixColor(e);
            frame.silhouette(sprite, x - 1, y, flip, c);
            frame.silhouette(sprite, x + 1, y, flip, c);
            frame.silhouette(sprite, x, y - 1, flip, c);
            frame.silhouette(sprite, x, y + 1, flip, c);
            emissive.drawAdd(sprite, x, y, flip, ELITE_GLOW_INTENSITY);
        }
    }

    /**
     * Lässt den Kern eines ungepanzerten Bosses nach dem Auftritt pulsierend leuchten.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     * @param time Animationszeit in Sekunden
     */
    private void drawBossCore(Enemy e, int x, int y, double time) {
        if (e.kind().boss() && !e.armored() && e.state() != Enemy.State.SPAWNING) {
            double pulse =
                    PULSE_CENTER
                            + PULSE_AMPLITUDE * Math.sin(time * BOSS_CORE_PULSE_RADIANS_PER_SECOND);
            emissive.glow(
                    x,
                    y - toPixels(e.height()) / 2,
                    BOSS_CORE_GLOW_RADIUS_PX,
                    Pal.RUST_6,
                    BOSS_CORE_GLOW_INTENSITY * pulse);
        }
    }

    /**
     * Zeichnet die rote Markierung über dem Kopf eines markierten Gegners.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     */
    private void drawMark(Enemy e, int x, int y) {
        if (e.statuses().active(Status.MARK)) {
            int my = y - toPixels(e.height()) - MARK_LIFT_PX;
            frame.circle(x, my, MARK_RADIUS_PX, Pal.RED_4);
            frame.pixel(x, my, Pal.RED_4);
            emissive.add(x, my, Pal.RED_4, 1);
        }
    }

    /**
     * Zeichnet den kreisenden Punktring eines Gegners mit Eliteschild.
     *
     * @param e Gegner
     * @param x Bildposition des Gegners x in Pixeln
     * @param y Bildposition des Gegners y (Fusspunkt) in Pixeln
     * @param time Animationszeit in Sekunden
     */
    private void drawShieldRing(Enemy e, int x, int y, double time) {
        if (e.eliteShield() > 0) {
            int r = toPixels(Math.max(e.width(), e.height())) / 2 + SHIELD_RING_MARGIN_PX;
            for (int i = 0; i < SHIELD_RING_DOT_COUNT; i++) {
                double a =
                        i * Math.PI / SHIELD_RING_DOTS_PER_HALF_TURN
                                + time * SHIELD_RING_SPIN_RADIANS_PER_SECOND;
                emissive.add(
                        (int) Math.round(x + Math.cos(a) * r),
                        (int) Math.round(y - toPixels(e.height()) / 2.0 + Math.sin(a) * r),
                        Pal.TEAL_5,
                        SHIELD_RING_GLOW_INTENSITY);
            }
        }
    }

    /**
     * Farbe des Elite-Affixes eines Gegners für Umriss und Lebensbalken.
     *
     * @param e Gegner
     * @return Farbe als ARGB, weiss ohne Affix
     */
    static int affixColor(Enemy e) {
        return switch (e.affix()) {
            case ARMORED -> ARMORED_COLOR;
            case VOLATILE -> Pal.RUST_5;
            case SWIFT -> Pal.GREEN_4;
            case REGENERATING -> Pal.RED_4;
            case SHIELDED -> Pal.TEAL_5;
            case NONE -> Pal.WHITE;
        };
    }
}
