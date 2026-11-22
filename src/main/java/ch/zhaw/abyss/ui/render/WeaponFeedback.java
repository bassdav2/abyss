package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Schüsse und Strahlwaffen: Funken, Blitze, Licht und Wackeln für Schuss, Harpune,
 * Torpedo, Lichtbogen samt Reaktorstrahl, Kette und Flamme.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class WeaponFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PIXELS_PER_UNIT = WorldUnits.PIXELS_PER_UNIT;

    /** Trauma (0 bis 1) eines Strahls des Reaktors vor dem Wackelfaktor der Einstellungen. */
    private static final double BEAM_SHAKE_TRAUMA = .25;

    /** Radius des Lichts eines Reaktorstrahls in Pixeln. */
    private static final int BEAM_FLASH_RADIUS_PX = 200;

    /** Helligkeit des Lichts eines Reaktorstrahls zu Beginn. */
    private static final double BEAM_FLASH_INTENSITY = 1.2;

    /** Dauer des Lichts eines Reaktorstrahls in Sekunden. */
    private static final double BEAM_FLASH_SECONDS = .45;

    /** Funken eines Lichtbogens. */
    private static final int ARC_SPARK_COUNT = 10;

    /** Grundtempo der Funken eines Lichtbogens in Pixeln je Sekunde. */
    private static final int ARC_SPARK_SPEED_PX_PER_SECOND = 120;

    /**
     * Streuung in Bogenmass für Partikel in alle Richtungen, knapp ein Vollkreis; aus {@link
     * Effects#FULL_SPREAD_RADIANS}.
     */
    private static final double FULL_SPREAD_RADIANS = Effects.FULL_SPREAD_RADIANS;

    /** Radius des Lichts eines Lichtbogens in Pixeln. */
    private static final int ARC_FLASH_RADIUS_PX = 50;

    /** Helligkeit des Lichts eines Lichtbogens zu Beginn. */
    private static final double ARC_FLASH_INTENSITY = .9;

    /** Dauer des Lichts eines Lichtbogens in Sekunden. */
    private static final double ARC_FLASH_SECONDS = .2;

    /** Dauer des Kettenblitzes in Sekunden. */
    private static final double CHAIN_BOLT_SECONDS = .18;

    /** Radius des Lichts am Ende eines Kettenblitzes in Pixeln. */
    private static final int CHAIN_FLASH_RADIUS_PX = 36;

    /** Helligkeit des Lichts am Ende eines Kettenblitzes zu Beginn. */
    private static final double CHAIN_FLASH_INTENSITY = .8;

    /** Dauer des Lichts am Ende eines Kettenblitzes in Sekunden. */
    private static final double CHAIN_FLASH_SECONDS = .15;

    /** Mündungsfunken eines Schusses. */
    private static final int SHOT_SPARK_COUNT = 4;

    /** Grundtempo der Mündungsfunken in Pixeln je Sekunde. */
    private static final int SHOT_SPARK_SPEED_PX_PER_SECOND = 80;

    /** Radius des Mündungslichts in Pixeln. */
    private static final int SHOT_FLASH_RADIUS_PX = 30;

    /** Helligkeit des Mündungslichts zu Beginn. */
    private static final double SHOT_FLASH_INTENSITY = .7;

    /** Dauer des Mündungslichts in Sekunden. */
    private static final double SHOT_FLASH_SECONDS = .08;

    /** Flammen eines Flammenstosses. */
    private static final int FLAME_PARTICLE_COUNT = 6;

    /** Grundtempo der Flammen in Pixeln je Sekunde. */
    private static final int FLAME_SPEED_PX_PER_SECOND = 60;

    private final Effects fx;
    private final Camera camera;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     */
    WeaponFeedback(Effects fx, Camera camera) {
        this.fx = fx;
        this.camera = camera;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.ARC, this::arc);
        reactions.put(GameEvent.Type.CHAIN, this::chain);
        reactions.put(GameEvent.Type.SHOT, this::shot);
        reactions.put(GameEvent.Type.HARPOON, this::shot);
        reactions.put(GameEvent.Type.TORPEDO, this::shot);
        reactions.put(GameEvent.Type.FLAME, this::flame);
    }

    /** Reagiert auf einen Lichtbogen; Text {@code "beam"} steht für den Strahl des Reaktors. */
    private void arc(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if ("beam".equals(e.text())) {
            fx.flash(
                    x,
                    y,
                    BEAM_FLASH_RADIUS_PX,
                    Pal.GREEN_4,
                    BEAM_FLASH_INTENSITY,
                    BEAM_FLASH_SECONDS);
            camera.shake(BEAM_SHAKE_TRAUMA * context.shake());
        } else {
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    y,
                    ARC_SPARK_COUNT,
                    ARC_SPARK_SPEED_PX_PER_SECOND,
                    0,
                    FULL_SPREAD_RADIANS,
                    Pal.TEAL_6);
            fx.flash(x, y, ARC_FLASH_RADIUS_PX, Pal.TEAL_5, ARC_FLASH_INTENSITY, ARC_FLASH_SECONDS);
        }
    }

    private void chain(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.bolt(
                e.x2() * PIXELS_PER_UNIT,
                e.y2() * PIXELS_PER_UNIT,
                x,
                y,
                CHAIN_BOLT_SECONDS,
                Pal.TEAL_5);
        fx.flash(
                x,
                y,
                CHAIN_FLASH_RADIUS_PX,
                Pal.TEAL_5,
                CHAIN_FLASH_INTENSITY,
                CHAIN_FLASH_SECONDS);
    }

    private void shot(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.SPARK,
                x,
                y,
                SHOT_SPARK_COUNT,
                SHOT_SPARK_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.RUST_6);
        fx.flash(x, y, SHOT_FLASH_RADIUS_PX, Pal.RUST_6, SHOT_FLASH_INTENSITY, SHOT_FLASH_SECONDS);
    }

    private void flame(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.FLAME,
                x,
                y,
                FLAME_PARTICLE_COUNT,
                FLAME_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.RUST_6);
    }
}
