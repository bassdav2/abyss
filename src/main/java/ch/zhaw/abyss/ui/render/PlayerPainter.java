package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet die Spielfigur: Grafik mit Treffertönung und Blinken, Schildblase und Begleitdrohne.
 *
 * <p>Animation und Einzelbild wählt {@link DiverAnimator}.
 */
final class PlayerPainter {
    /** Unverwundbarkeit, ab der die Figur blinkt, in Sekunden. */
    private static final double INVULNERABLE_BLINK_MIN_SECONDS = .1;

    /** Blinktakt der unverwundbaren Figur in Schritten je Sekunde. */
    private static final int INVULNERABLE_BLINK_STEPS_PER_SECOND = 20;

    /** Treffernachwirkung, ab der die Figur weiss aufblitzt, in Sekunden. */
    private static final double HURT_FLASH_MIN_SECONDS = .19;

    /** Treffernachwirkung, ab der die Figur rötlich nachglüht, in Sekunden. */
    private static final double HURT_GLOW_MIN_SECONDS = .08;

    /** Stärke der weissen Tönung beim Treffer. */
    private static final double HURT_FLASH_TINT_AMOUNT = .7;

    /** Stärke der roten Tönung im Nachglühen. */
    private static final double HURT_GLOW_TINT_AMOUNT = .35;

    /** Stärke der Tönung bei Overdrive. */
    private static final double OVERDRIVE_TINT_AMOUNT = .15;

    /** Deckkraft der Figur im Blinken. */
    private static final double BLINK_ALPHA = .45;

    /** Füllstand des Schilds als Anteil des Höchstwerts, ab dem die Schildblase pulsiert. */
    private static final double FULL_SHIELD_SHARE = .99;

    /** Pulstakt der Schildblase bei vollem Schild in Schritten je Sekunde. */
    private static final int SHIELD_PULSE_STEPS_PER_SECOND = 2;

    /** Länge eines Pulses der Schildblase in Schritten; nur der erste zeigt die Blase. */
    private static final int SHIELD_PULSE_PERIOD_STEPS = 4;

    /** Leuchtstärke der Schildblase, solange der Schutzschild aktiv ist. */
    private static final double SHIELD_ACTIVE_GLOW_INTENSITY = .9;

    /** Leuchtstärke der Schildblase bei vollem Schild. */
    private static final double SHIELD_FULL_GLOW_INTENSITY = .25;

    /** Höhe der Blasenmitte über dem Fusspunkt der Figur in Pixeln. */
    private static final int SHIELD_CENTER_LIFT_PX = 17;

    /** Anzahl Punkte auf dem Rand der Schildblase. */
    private static final int SHIELD_DOT_COUNT = 40;

    /** Punkte der Schildblase je halbe Umdrehung. */
    private static final int SHIELD_DOTS_PER_HALF_TURN = 20;

    /** Drehtempo der Punkte der Schildblase in Bogenmass je Sekunde. */
    private static final int SHIELD_SPIN_RADIANS_PER_SECOND = 3;

    /** Waagrechter Radius der Schildblase in Pixeln. */
    private static final int SHIELD_RADIUS_X_PX = 15;

    /** Senkrechter Radius der Schildblase in Pixeln. */
    private static final int SHIELD_RADIUS_Y_PX = 20;

    /** Lauftakt der hellen Punkte der Schildblase in Schritten je Sekunde. */
    private static final int SHIELD_SPARKLE_STEPS_PER_SECOND = 12;

    /** Jeder wievielte Punkt der Schildblase hell gezeichnet wird. */
    private static final int SHIELD_SPARKLE_SPACING = 3;

    /** Leuchten eines Punkts der Schildblase als Faktor der Leuchtstärke. */
    private static final double SHIELD_DOT_GLOW_FACTOR = .6;

    /** Abstand der Drohne hinter der Figur in Pixeln. */
    private static final int DRONE_OFFSET_X_PX = 12;

    /** Höhe der Drohne über dem Fusspunkt der Figur in Pixeln. */
    private static final int DRONE_LIFT_PX = 44;

    /** Schwebefrequenz der Drohne in Bogenmass je Sekunde. */
    private static final int DRONE_BOB_RADIANS_PER_SECOND = 4;

    /** Schwebehub der Drohne in Pixeln. */
    private static final int DRONE_BOB_PX = 2;

    /** Bildwechsel der Drohne in Bildern je Sekunde. */
    private static final int DRONE_FRAMES_PER_SECOND = 20;

    /**
     * Einträge je Kreiselmesser in der Lagenliste (x und y in Welteinheiten); Kopie von {@code
     * OrbitalBlades.COORDINATES_PER_BLADE}: {@value}.
     */
    private static final int COORDINATES_PER_BLADE = 2;

    /** Drehtempo der Kreiselmesser in Bogenmass je Sekunde. */
    private static final int BLADE_SPIN_RADIANS_PER_SECOND = 16;

    /** Halbe Klingenlänge eines Kreiselmessers in Pixeln. */
    private static final int BLADE_HALF_LENGTH_PX = 3;

    /** Abstand von der Nabe in Pixeln, ab dem die Klinge in der hellen Spitzenfarbe erscheint. */
    private static final int BLADE_TIP_FROM_PX = 2;

    /** Radius des Leuchtens der Nabe in Pixeln. */
    private static final int HUB_GLOW_RADIUS = 4;

    /** Stärke des Leuchtens der Nabe. */
    private static final double HUB_GLOW_INTENSITY = .45;

    private final Frame frame;
    private final Frame emissive;
    private final DiverAnimator animator;

    /**
     * Merkt sich Zeichenziele und Animator.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param animator Wahl des Einzelbilds
     */
    PlayerPainter(Frame frame, Frame emissive, DiverAnimator animator) {
        this.frame = frame;
        this.emissive = emissive;
        this.animator = animator;
    }

    /**
     * Zeichnet eine Grafik ohne Tönung samt ihrem Leuchten.
     *
     * @param sprite Grafik
     * @param x Bildposition x in Pixeln
     * @param y Bildposition y in Pixeln
     * @param flip gespiegelt
     */
    private void drawSprite(Sprite sprite, int x, int y, boolean flip) {
        frame.draw(sprite, x, y, flip);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, flip, 1);
    }

    /**
     * Zeichnet die Spielfigur: getönte Grafik mit Blinken, Leuchten, Schildblase und Begleitdrohne,
     * in dieser Reihenfolge.
     *
     * @param run laufender Tauchgang
     * @param camX linke Kante des Bildausschnitts in Pixeln
     * @param camY senkrechter Wackelversatz in Pixeln
     * @param time Animationszeit in Sekunden
     * @param look Aussehen der Spielfigur
     */
    void draw(GameRun run, int camX, int camY, double time, Cosmetics look) {
        var p = run.view().player();
        var sprite = animator.sprite(run, look, time);
        int x = toPixels(p.x()) - camX, y = toPixels(p.y()) + camY;
        boolean flip = p.facing() < 0;
        boolean blink =
                p.protection().invulnerableTime() > INVULNERABLE_BLINK_MIN_SECONDS
                        && p.moves().dashTime() <= 0
                        && ((int) (time * INVULNERABLE_BLINK_STEPS_PER_SECOND)) % 2 == 0
                        && run.view().phase() == GameRun.Phase.RUNNING;
        // Kurzer weisser Blitz, danach rötlich nachglühend: die Figur bleibt lesbar.
        int tint =
                p.hurtTime() > HURT_FLASH_MIN_SECONDS
                        ? Pal.WHITE
                        : p.hurtTime() > HURT_GLOW_MIN_SECONDS
                                ? Pal.RED_4
                                : p.abilities().overdriveTime() > 0 ? Pal.RUST_6 : 0;
        double amount =
                p.hurtTime() > HURT_FLASH_MIN_SECONDS
                        ? HURT_FLASH_TINT_AMOUNT
                        : p.hurtTime() > HURT_GLOW_MIN_SECONDS
                                ? HURT_GLOW_TINT_AMOUNT
                                : p.abilities().overdriveTime() > 0 ? OVERDRIVE_TINT_AMOUNT : 0;
        frame.draw(sprite, x, y, flip, tint, amount, blink ? BLINK_ALPHA : 1);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, flip, 1);
        drawShieldBubble(p, x, y, time);
        drawDrone(p, x, y, flip, time);
    }

    /**
     * Zeichnet die Schildblase als kreisende Punkte, solange der Schutzschild aktiv ist oder, bei
     * vollem Schild, im Pulstakt.
     *
     * @param p Spielfigur
     * @param x Bildposition der Figur x in Pixeln
     * @param y Bildposition der Figur y (Fusspunkt) in Pixeln
     * @param time Animationszeit in Sekunden
     */
    private void drawShieldBubble(Player p, int x, int y, double time) {
        if (p.abilities().shieldTime() > 0
                || p.protection().shield() > 0
                        && p.protection().shield()
                                >= p.build().stats().maxShield() * FULL_SHIELD_SHARE
                        && p.build().stats().maxShield() > 0
                        && ((int) (time * SHIELD_PULSE_STEPS_PER_SECOND))
                                        % SHIELD_PULSE_PERIOD_STEPS
                                == 0) {
            double strength =
                    p.abilities().shieldTime() > 0
                            ? SHIELD_ACTIVE_GLOW_INTENSITY
                            : SHIELD_FULL_GLOW_INTENSITY;
            int cx = x, cy = y - SHIELD_CENTER_LIFT_PX;
            for (int i = 0; i < SHIELD_DOT_COUNT; i++) {
                double a =
                        i * Math.PI / SHIELD_DOTS_PER_HALF_TURN
                                + time * SHIELD_SPIN_RADIANS_PER_SECOND;
                int bx = (int) Math.round(cx + Math.cos(a) * SHIELD_RADIUS_X_PX),
                        by = (int) Math.round(cy + Math.sin(a) * SHIELD_RADIUS_Y_PX);
                if ((i + (int) (time * SHIELD_SPARKLE_STEPS_PER_SECOND)) % SHIELD_SPARKLE_SPACING
                        == 0) frame.pixel(bx, by, Pal.TEAL_6);
                emissive.add(bx, by, Pal.TEAL_5, strength * SHIELD_DOT_GLOW_FACTOR);
            }
        }
    }

    /**
     * Zeichnet die schwebende Begleitdrohne hinter der Figur, solange sie aktiv ist.
     *
     * @param p Spielfigur
     * @param x Bildposition der Figur x in Pixeln
     * @param y Bildposition der Figur y (Fusspunkt) in Pixeln
     * @param flip gespiegelt, wenn die Figur nach links blickt
     * @param time Animationszeit in Sekunden
     */
    private void drawDrone(Player p, int x, int y, boolean flip, double time) {
        if (p.abilities().droneTime() > 0) {
            int dx = x - p.facing() * DRONE_OFFSET_X_PX,
                    dy =
                            y
                                    - DRONE_LIFT_PX
                                    + (int)
                                            Math.round(
                                                    Math.sin(time * DRONE_BOB_RADIANS_PER_SECOND)
                                                            * DRONE_BOB_PX);
            var drone =
                    PropArt.small(
                            ((int) (time * DRONE_FRAMES_PER_SECOND)) % 2 == 0
                                    ? "drone0"
                                    : "drone1");
            drawSprite(drone, dx, dy, flip);
        }
    }

    /**
     * Kreiselmesser: rotierende Stahlklingen auf ihrer Bahn um die Figur. Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang mit den Lagen der Klingen
     * @param view Kamera und Uhr dieses Bildes; die Drehung folgt der Uhr des Renderers
     */
    void drawOrbitals(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var blades = run.view().orbitals();
        for (int i = 0; i < blades.length; i += COORDINATES_PER_BLADE) {
            int x = toPixels(blades[i]) - camX, y = toPixels(blades[i + 1]) + camY;
            double a = view.time() * BLADE_SPIN_RADIANS_PER_SECOND + i;
            for (int k = -BLADE_HALF_LENGTH_PX; k <= BLADE_HALF_LENGTH_PX; k++) {
                int bx = x + (int) Math.round(Math.cos(a) * k);
                int by = y + (int) Math.round(Math.sin(a) * k);
                frame.pixel(bx, by, Math.abs(k) >= BLADE_TIP_FROM_PX ? Pal.STEEL_7 : Pal.STEEL_5);
            }
            frame.pixel(x, y, Pal.RUST_6);
            emissive.glow(x, y, HUB_GLOW_RADIUS, Pal.RUST_5, HUB_GLOW_INTENSITY);
        }
    }
}
