package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Fähigkeiten: Ringe, Funken, Licht und Wackeln für Puls, Schild, Sonar,
 * Überlastung, Drohne und Druckwelle. Die Gruppen {@link WeaponFeedback} und {@link BlastFeedback}
 * trägt sie mit ein.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class AbilityFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PIXELS_PER_UNIT = WorldUnits.PIXELS_PER_UNIT;

    /** Trauma (0 bis 1) eines Pulses vor dem Wackelfaktor der Einstellungen. */
    private static final double PULSE_SHAKE_TRAUMA = .2;

    /** Trauma (0 bis 1) einer Druckwelle vor dem Wackelfaktor der Einstellungen. */
    private static final double NOVA_SHAKE_TRAUMA = .3;

    /** Mindeststärke des Bildblitzes einer Druckwelle (0 bis 1). */
    private static final double NOVA_FLASH_SHARE = .12;

    /** Startradius des äusseren Pulsrings in Pixeln. */
    private static final int PULSE_OUTER_RING_START_PX = 4;

    /** Dauer des äusseren Pulsrings in Sekunden. */
    private static final double PULSE_OUTER_RING_SECONDS = .45;

    /** Startradius des inneren, weissen Pulsrings in Pixeln. */
    private static final int PULSE_INNER_RING_START_PX = 2;

    /** Endradius des inneren Pulsrings als Faktor des Pulsradius. */
    private static final double PULSE_INNER_RING_END_FACTOR = .7;

    /** Dauer des inneren Pulsrings in Sekunden. */
    private static final double PULSE_INNER_RING_SECONDS = .35;

    /** Radius des Pulslichts als Faktor des Pulsradius. */
    private static final double PULSE_FLASH_RADIUS_FACTOR = 1.4;

    /** Dauer des Pulslichts in Sekunden. */
    private static final double PULSE_FLASH_SECONDS = .3;

    /** Startradius des Schildrings in Pixeln. */
    private static final int SHIELD_RING_START_PX = 6;

    /** Endradius des Schildrings in Pixeln. */
    private static final int SHIELD_RING_END_PX = 22;

    /** Dauer des Schildrings in Sekunden. */
    private static final double SHIELD_RING_SECONDS = .4;

    /** Startradius des äusseren Sonarrings in Pixeln. */
    private static final int SONAR_OUTER_RING_START_PX = 4;

    /** Endradius des äusseren Sonarrings in Pixeln. */
    private static final int SONAR_OUTER_RING_END_PX = 320;

    /** Dauer des äusseren Sonarrings in Sekunden. */
    private static final double SONAR_OUTER_RING_SECONDS = 1.2;

    /** Startradius des inneren Sonarrings in Pixeln. */
    private static final int SONAR_INNER_RING_START_PX = 2;

    /** Endradius des inneren Sonarrings in Pixeln. */
    private static final int SONAR_INNER_RING_END_PX = 220;

    /** Dauer des inneren Sonarrings in Sekunden. */
    private static final double SONAR_INNER_RING_SECONDS = .9;

    /** Funken beim Zünden der Überlastung. */
    private static final int OVERDRIVE_SPARK_COUNT = 20;

    /** Grundtempo der Überlastungsfunken in Pixeln je Sekunde. */
    private static final int OVERDRIVE_SPARK_SPEED_PX_PER_SECOND = 150;

    /**
     * Streuung in Bogenmass für Partikel in alle Richtungen, knapp ein Vollkreis; aus {@link
     * Effects#FULL_SPREAD_RADIANS}.
     */
    private static final double FULL_SPREAD_RADIANS = Effects.FULL_SPREAD_RADIANS;

    /** Radius des Überlastungslichts in Pixeln. */
    private static final int OVERDRIVE_FLASH_RADIUS_PX = 60;

    /** Dauer des Überlastungslichts in Sekunden. */
    private static final double OVERDRIVE_FLASH_SECONDS = .3;

    /** Sterne beim Aussetzen einer Drohne. */
    private static final int DRONE_STAR_COUNT = 8;

    /** Grundtempo der Drohnensterne in Pixeln je Sekunde. */
    private static final int DRONE_STAR_SPEED_PX_PER_SECOND = 40;

    /** Startradius des äusseren Rings einer Druckwelle in Pixeln. */
    private static final int NOVA_OUTER_RING_START_PX = 8;

    /** Dauer des äusseren Rings einer Druckwelle in Sekunden. */
    private static final double NOVA_OUTER_RING_SECONDS = .5;

    /** Startradius des inneren, weissen Rings einer Druckwelle in Pixeln. */
    private static final int NOVA_INNER_RING_START_PX = 4;

    /** Endradius des inneren Rings als Faktor des Radius der Druckwelle. */
    private static final double NOVA_INNER_RING_END_FACTOR = .7;

    /** Dauer des inneren Rings einer Druckwelle in Sekunden. */
    private static final double NOVA_INNER_RING_SECONDS = .4;

    /** Helligkeit des Lichts einer Druckwelle zu Beginn. */
    private static final double NOVA_FLASH_INTENSITY = .9;

    /** Dauer des Lichts einer Druckwelle in Sekunden. */
    private static final double NOVA_FLASH_SECONDS = .2;

    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;
    private final WeaponFeedback weapons;
    private final BlastFeedback blasts;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    AbilityFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
        this.weapons = new WeaponFeedback(fx, camera);
        this.blasts = new BlastFeedback(fx, camera, feel);
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.PULSE, this::pulse);
        reactions.put(GameEvent.Type.SHIELD, this::shield);
        reactions.put(GameEvent.Type.SONAR, this::sonar);
        reactions.put(GameEvent.Type.OVERDRIVE, this::overdrive);
        reactions.put(GameEvent.Type.DRONE, this::drone);
        reactions.put(GameEvent.Type.NOVA, this::nova);
        weapons.register(reactions);
        blasts.register(reactions);
    }

    /** Reagiert auf einen Puls; der Betrag ist der Radius, ein negativer Betrag ein feindlicher. */
    private void pulse(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = Math.abs(e.amount()) * PIXELS_PER_UNIT;
        boolean hostile = e.amount() < 0;
        int color = hostile ? Pal.GREEN_4 : Pal.TEAL_5;
        fx.ring(x, y, PULSE_OUTER_RING_START_PX, radius, PULSE_OUTER_RING_SECONDS, color);
        fx.ring(
                x,
                y,
                PULSE_INNER_RING_START_PX,
                radius * PULSE_INNER_RING_END_FACTOR,
                PULSE_INNER_RING_SECONDS,
                Pal.WHITE);
        fx.flash(x, y, radius * PULSE_FLASH_RADIUS_FACTOR, color, 1, PULSE_FLASH_SECONDS);
        camera.shake(PULSE_SHAKE_TRAUMA * context.shake());
    }

    private void shield(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, SHIELD_RING_START_PX, SHIELD_RING_END_PX, SHIELD_RING_SECONDS, Pal.TEAL_5);
    }

    private void sonar(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(
                x,
                y,
                SONAR_OUTER_RING_START_PX,
                SONAR_OUTER_RING_END_PX,
                SONAR_OUTER_RING_SECONDS,
                Pal.TEAL_5);
        fx.ring(
                x,
                y,
                SONAR_INNER_RING_START_PX,
                SONAR_INNER_RING_END_PX,
                SONAR_INNER_RING_SECONDS,
                Pal.TEAL_6);
        hud.toast("SONAR · ALLE ZIELE MARKIERT", Pal.TEAL_5);
    }

    private void overdrive(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.SPARK,
                x,
                y,
                OVERDRIVE_SPARK_COUNT,
                OVERDRIVE_SPARK_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.RUST_6);
        fx.flash(x, y, OVERDRIVE_FLASH_RADIUS_PX, Pal.RUST_6, 1, OVERDRIVE_FLASH_SECONDS);
        hud.toast("ÜBERLASTUNG", Pal.RUST_6);
    }

    private void drone(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.STAR,
                x,
                y,
                DRONE_STAR_COUNT,
                DRONE_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.TEAL_5);
    }

    private void nova(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PIXELS_PER_UNIT;
        fx.ring(x, y, NOVA_OUTER_RING_START_PX, radius, NOVA_OUTER_RING_SECONDS, Pal.RUST_6);
        fx.ring(
                x,
                y,
                NOVA_INNER_RING_START_PX,
                radius * NOVA_INNER_RING_END_FACTOR,
                NOVA_INNER_RING_SECONDS,
                Pal.WHITE);
        fx.flash(x, y, radius, Pal.RUST_6, NOVA_FLASH_INTENSITY, NOVA_FLASH_SECONDS);
        camera.shake(NOVA_SHAKE_TRAUMA * context.shake());
        feel.flash = Math.max(feel.flash, NOVA_FLASH_SHARE);
        feel.flashColor = Pal.RUST_6;
    }
}
