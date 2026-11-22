package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Einschläge mit Radius: Explosion und Säure, Frost, Schockwelle und Stampfer. Die
 * Schockwelle zieht je Blitz einen Zug aus dem Zufallsstrom.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class BlastFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PIXELS_PER_UNIT = WorldUnits.PIXELS_PER_UNIT;

    /** Grösstes Trauma (0 bis 1) einer Explosion vor dem Wackelfaktor der Einstellungen. */
    private static final double EXPLOSION_MAX_SHAKE_TRAUMA = .8;

    /** Explosionsradius in Pixeln, der ein volles Trauma von 1 ergäbe; teilt den Radius. */
    private static final int EXPLOSION_FULL_SHAKE_RADIUS_PX = 60;

    /** Trefferpause einer Explosion in Sekunden. */
    private static final double EXPLOSION_HIT_STOP_SECONDS = .04;

    /** Kleinster Radius der Frostexplosion in Pixeln. */
    private static final int FREEZE_MIN_RADIUS_PX = 10;

    /** Blitze einer Schockwelle; je Blitz ein Zufallszug für die Richtung. */
    private static final int SHOCK_BOLT_COUNT = 5;

    /** Trauma (0 bis 1) eines Stampfers vor dem Wackelfaktor der Einstellungen. */
    private static final double SLAM_SHAKE_TRAUMA = .35;

    /** Säuretropfen einer Säureexplosion. */
    private static final int ACID_GOO_COUNT = 10;

    /** Grundtempo der Säuretropfen in Pixeln je Sekunde. */
    private static final int ACID_GOO_SPEED_PX_PER_SECOND = 80;

    /** Streuung der Säuretropfen in Bogenmass. */
    private static final int ACID_GOO_SPREAD_RADIANS = 2;

    /** Rauchwolken einer Säureexplosion. */
    private static final int ACID_SMOKE_COUNT = 5;

    /** Grundtempo des Säurerauchs in Pixeln je Sekunde. */
    private static final int ACID_SMOKE_SPEED_PX_PER_SECOND = 20;

    /** Streuung des Säurerauchs in Bogenmass. */
    private static final int ACID_SMOKE_SPREAD_RADIANS = 1;

    /** Eissplitter bei Frost ohne Explosion. */
    private static final int FROST_ICE_COUNT = 6;

    /** Grundtempo der Eissplitter in Pixeln je Sekunde. */
    private static final int FROST_ICE_SPEED_PX_PER_SECOND = 60;

    /** Streuung der Eissplitter in Bogenmass. */
    private static final int FROST_ICE_SPREAD_RADIANS = 3;

    /** Startradius des Schockrings in Pixeln. */
    private static final int SHOCK_RING_START_PX = 4;

    /** Dauer des Schockrings in Sekunden. */
    private static final double SHOCK_RING_SECONDS = .3;

    /** Dauer eines Schockblitzes in Sekunden. */
    private static final double SHOCK_BOLT_SECONDS = .2;

    /** Radius des Schocklichts als Faktor des Schockradius. */
    private static final int SHOCK_FLASH_RADIUS_FACTOR = 2;

    /** Dauer des Schocklichts in Sekunden. */
    private static final double SHOCK_FLASH_SECONDS = .25;

    /** Staubkörner je Seite eines Stampfers. */
    private static final int SLAM_DUST_COUNT = 16;

    /** Grundtempo des Stampferstaubs in Pixeln je Sekunde. */
    private static final int SLAM_DUST_SPEED_PX_PER_SECOND = 140;

    /** Streuung des Stampferstaubs je Seite in Bogenmass. */
    private static final double SLAM_DUST_SPREAD_RADIANS = .5;

    /** Trümmer eines Stampfers. */
    private static final int SLAM_DEBRIS_COUNT = 6;

    /** Grundtempo der Stampfertrümmer in Pixeln je Sekunde. */
    private static final int SLAM_DEBRIS_SPEED_PX_PER_SECOND = 120;

    /** Streuung der Stampfertrümmer in Bogenmass. */
    private static final double SLAM_DEBRIS_SPREAD_RADIANS = 1.5;

    /** Höhe des Stampferrings über dem Ereignisort in Pixeln. */
    private static final int SLAM_RING_HEIGHT_PX = 2;

    /** Startradius des Stampferrings in Pixeln. */
    private static final int SLAM_RING_START_PX = 4;

    /** Dauer des Stampferrings in Sekunden. */
    private static final double SLAM_RING_SECONDS = .3;

    private final Effects fx;
    private final Camera camera;
    private final ScreenFeel feel;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    BlastFeedback(Effects fx, Camera camera, ScreenFeel feel) {
        this.fx = fx;
        this.camera = camera;
        this.feel = feel;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.EXPLOSION, this::explosion);
        reactions.put(GameEvent.Type.FREEZE, this::freeze);
        reactions.put(GameEvent.Type.SHOCK, this::shock);
        reactions.put(GameEvent.Type.SLAM, this::slam);
    }

    /**
     * Reagiert auf eine Explosion mit dem Betrag als Radius; Text {@code "acid"} bleibt ohne Knall.
     */
    private void explosion(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PIXELS_PER_UNIT;
        boolean acid = "acid".equals(e.text());
        if (acid) {
            fx.burst(
                    Effects.Kind.GOO,
                    x,
                    y,
                    ACID_GOO_COUNT,
                    ACID_GOO_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    ACID_GOO_SPREAD_RADIANS,
                    Pal.GREEN_4);
            fx.burst(
                    Effects.Kind.SMOKE,
                    x,
                    y,
                    ACID_SMOKE_COUNT,
                    ACID_SMOKE_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    ACID_SMOKE_SPREAD_RADIANS,
                    Pal.GREEN_2);
        } else {
            fx.explosion(x, y, radius, false);
            camera.shake(
                    Math.min(EXPLOSION_MAX_SHAKE_TRAUMA, radius / EXPLOSION_FULL_SHAKE_RADIUS_PX)
                            * context.shake());
            feel.hitStop = Math.max(feel.hitStop, EXPLOSION_HIT_STOP_SECONDS);
        }
    }

    /** Reagiert auf Frost; ein positiver Betrag ist der Radius einer Frostexplosion. */
    private void freeze(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = Math.max(FREEZE_MIN_RADIUS_PX, e.amount() * PIXELS_PER_UNIT);
        if (e.amount() > 0) fx.explosion(x, y, radius, true);
        else
            fx.burst(
                    Effects.Kind.ICE,
                    x,
                    y,
                    FROST_ICE_COUNT,
                    FROST_ICE_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    FROST_ICE_SPREAD_RADIANS,
                    Pal.TEAL_6);
    }

    /**
     * Reagiert auf eine Schockwelle mit dem Betrag als Radius. Zieht je Blitz einen Zug aus dem
     * Zufallsstrom für die Richtung.
     */
    private void shock(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        double radius = e.amount() * PIXELS_PER_UNIT;
        fx.ring(x, y, SHOCK_RING_START_PX, radius, SHOCK_RING_SECONDS, Pal.TEAL_6);
        for (int i = 0; i < SHOCK_BOLT_COUNT; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            fx.bolt(
                    x,
                    y,
                    x + Math.cos(a) * radius,
                    y + Math.sin(a) * radius,
                    SHOCK_BOLT_SECONDS,
                    Pal.TEAL_5);
        }
        fx.flash(x, y, radius * SHOCK_FLASH_RADIUS_FACTOR, Pal.TEAL_5, 1, SHOCK_FLASH_SECONDS);
    }

    private void slam(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PIXELS_PER_UNIT;
        fx.burst(
                Effects.Kind.DUST,
                x,
                y,
                SLAM_DUST_COUNT,
                SLAM_DUST_SPEED_PX_PER_SECOND,
                Math.PI,
                SLAM_DUST_SPREAD_RADIANS,
                Pal.STEEL_6);
        fx.burst(
                Effects.Kind.DUST,
                x,
                y,
                SLAM_DUST_COUNT,
                SLAM_DUST_SPEED_PX_PER_SECOND,
                0,
                SLAM_DUST_SPREAD_RADIANS,
                Pal.STEEL_6);
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                SLAM_DEBRIS_COUNT,
                SLAM_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                SLAM_DEBRIS_SPREAD_RADIANS,
                Pal.STEEL_3);
        fx.ring(
                x,
                y - SLAM_RING_HEIGHT_PX,
                SLAM_RING_START_PX,
                radius,
                SLAM_RING_SECONDS,
                "player".equals(e.text()) ? Pal.TEAL_5 : Pal.RUST_5);
        camera.shake(SLAM_SHAKE_TRAUMA * context.shake());
    }
}
