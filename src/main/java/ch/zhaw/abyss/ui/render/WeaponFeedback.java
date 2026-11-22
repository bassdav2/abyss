package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Schüsse und Strahlwaffen: Schuss, Harpune, Torpedo, Lichtbogen, Kette, Flamme.
 */
final class WeaponFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;

    /** Trauma (0 bis 1) eines Strahls des Reaktors vor dem Wackelfaktor der Einstellungen. */
    private static final double BEAM_SHAKE_TRAUMA = .25;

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
            fx.flash(x, y, 200, Pal.GREEN_4, 1.2, .45);
            camera.shake(BEAM_SHAKE_TRAUMA * context.shake());
        } else {
            fx.burst(Effects.Kind.SPARK, x, y, 10, 120, 0, 6.3, Pal.TEAL_6);
            fx.flash(x, y, 50, Pal.TEAL_5, .9, .2);
        }
    }

    private void chain(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.bolt(e.x2() * PX, e.y2() * PX, x, y, .18, Pal.TEAL_5);
        fx.flash(x, y, 36, Pal.TEAL_5, .8, .15);
    }

    private void shot(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 4, 80, 0, 6.3, Pal.RUST_6);
        fx.flash(x, y, 30, Pal.RUST_6, .7, .08);
    }

    private void flame(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.FLAME, x, y, 6, 60, 0, 6.3, Pal.RUST_6);
    }
}
