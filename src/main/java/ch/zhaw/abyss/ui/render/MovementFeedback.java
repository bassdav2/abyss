package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Bewegungen der Figur: Staub, Ringe und Blasen bei Sprint, Sprung, Luftsprung und
 * Landung.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class MovementFeedback {
    private final Effects fx;
    private final ScreenFeel feel;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    MovementFeedback(Effects fx, ScreenFeel feel) {
        this.fx = fx;
        this.feel = feel;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.DASH, this::dash);
        reactions.put(GameEvent.Type.JUMP, this::jump);
        reactions.put(GameEvent.Type.AIR_JUMP, this::airJump);
        reactions.put(GameEvent.Type.LAND, this::land);
    }

    private void dash(EventContext context) {
        double x = context.x(), y = context.y();
        feel.dashGhost = 0;
        fx.burst(Effects.Kind.DUST, x, y, 6, 60, Math.PI, 1, Pal.STEEL_6);
    }

    private void jump(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.DUST, x, y, 5, 50, -Math.PI / 2, 2.5, Pal.STEEL_6);
    }

    private void airJump(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 2, 12, .3, Pal.TEAL_5);
        fx.burst(Effects.Kind.BUBBLE, x, y, 8, 40, Math.PI / 2, 2, Pal.TEAL_6);
    }

    private void land(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.DUST, x - 3, y, 4, 60, Math.PI, .6, Pal.STEEL_6);
        fx.burst(Effects.Kind.DUST, x + 3, y, 4, 60, 0, .6, Pal.STEEL_6);
    }
}
