package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/** Rückmeldung auf Einschläge mit Radius: Explosion, Frost, Schockwelle und Stampfer. */
final class BlastFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;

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
        double radius = e.amount() * PX;
        boolean acid = "acid".equals(e.text());
        if (acid) {
            fx.burst(Effects.Kind.GOO, x, y, 10, 80, -Math.PI / 2, 2, Pal.GREEN_4);
            fx.burst(Effects.Kind.SMOKE, x, y, 5, 20, -Math.PI / 2, 1, Pal.GREEN_2);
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
        double radius = Math.max(FREEZE_MIN_RADIUS_PX, e.amount() * PX);
        if (e.amount() > 0) fx.explosion(x, y, radius, true);
        else fx.burst(Effects.Kind.ICE, x, y, 6, 60, -Math.PI / 2, 3, Pal.TEAL_6);
    }

    /**
     * Reagiert auf eine Schockwelle mit dem Betrag als Radius. Zieht je Blitz einen Zug aus dem
     * Zufallsstrom für die Richtung.
     */
    private void shock(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        double radius = e.amount() * PX;
        fx.ring(x, y, 4, radius, .3, Pal.TEAL_6);
        for (int i = 0; i < SHOCK_BOLT_COUNT; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            fx.bolt(x, y, x + Math.cos(a) * radius, y + Math.sin(a) * radius, .2, Pal.TEAL_5);
        }
        fx.flash(x, y, radius * 2, Pal.TEAL_5, 1, .25);
    }

    private void slam(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PX;
        fx.burst(Effects.Kind.DUST, x, y, 16, 140, Math.PI, .5, Pal.STEEL_6);
        fx.burst(Effects.Kind.DUST, x, y, 16, 140, 0, .5, Pal.STEEL_6);
        fx.burst(Effects.Kind.DEBRIS, x, y, 6, 120, -Math.PI / 2, 1.5, Pal.STEEL_3);
        fx.ring(x, y - 2, 4, radius, .3, "player".equals(e.text()) ? Pal.TEAL_5 : Pal.RUST_5);
        camera.shake(SLAM_SHAKE_TRAUMA * context.shake());
    }
}
