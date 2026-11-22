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
    /** Staubkörner beim Sprint. */
    private static final int DASH_DUST_COUNT = 6;

    /** Grundtempo des Sprintstaubs in Pixeln je Sekunde. */
    private static final int DASH_DUST_SPEED_PX_PER_SECOND = 60;

    /** Streuung des Sprintstaubs in Bogenmass. */
    private static final int DASH_DUST_SPREAD_RADIANS = 1;

    /** Staubkörner beim Sprung. */
    private static final int JUMP_DUST_COUNT = 5;

    /** Grundtempo des Sprungstaubs in Pixeln je Sekunde. */
    private static final int JUMP_DUST_SPEED_PX_PER_SECOND = 50;

    /** Streuung des Sprungstaubs in Bogenmass. */
    private static final double JUMP_DUST_SPREAD_RADIANS = 2.5;

    /** Startradius des Rings beim Luftsprung in Pixeln. */
    private static final int AIR_JUMP_RING_START_PX = 2;

    /** Endradius des Rings beim Luftsprung in Pixeln. */
    private static final int AIR_JUMP_RING_END_PX = 12;

    /** Dauer des Rings beim Luftsprung in Sekunden. */
    private static final double AIR_JUMP_RING_SECONDS = .3;

    /** Blasen beim Luftsprung. */
    private static final int AIR_JUMP_BUBBLE_COUNT = 8;

    /** Grundtempo der Blasen beim Luftsprung in Pixeln je Sekunde. */
    private static final int AIR_JUMP_BUBBLE_SPEED_PX_PER_SECOND = 40;

    /** Streuung der Blasen beim Luftsprung in Bogenmass. */
    private static final int AIR_JUMP_BUBBLE_SPREAD_RADIANS = 2;

    /** Waagrechter Abstand der beiden Staubwolken der Landung zur Mitte in Pixeln. */
    private static final int LAND_DUST_OFFSET_PX = 3;

    /** Staubkörner je Seite bei der Landung. */
    private static final int LAND_DUST_COUNT = 4;

    /** Grundtempo des Landestaubs in Pixeln je Sekunde. */
    private static final int LAND_DUST_SPEED_PX_PER_SECOND = 60;

    /** Streuung des Landestaubs je Seite in Bogenmass. */
    private static final double LAND_DUST_SPREAD_RADIANS = .6;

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
        fx.burst(
                Effects.Kind.DUST,
                x,
                y,
                DASH_DUST_COUNT,
                DASH_DUST_SPEED_PX_PER_SECOND,
                Math.PI,
                DASH_DUST_SPREAD_RADIANS,
                Pal.STEEL_6);
    }

    private void jump(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.DUST,
                x,
                y,
                JUMP_DUST_COUNT,
                JUMP_DUST_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                JUMP_DUST_SPREAD_RADIANS,
                Pal.STEEL_6);
    }

    private void airJump(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(
                x,
                y,
                AIR_JUMP_RING_START_PX,
                AIR_JUMP_RING_END_PX,
                AIR_JUMP_RING_SECONDS,
                Pal.TEAL_5);
        fx.burst(
                Effects.Kind.BUBBLE,
                x,
                y,
                AIR_JUMP_BUBBLE_COUNT,
                AIR_JUMP_BUBBLE_SPEED_PX_PER_SECOND,
                Math.PI / 2,
                AIR_JUMP_BUBBLE_SPREAD_RADIANS,
                Pal.TEAL_6);
    }

    private void land(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.DUST,
                x - LAND_DUST_OFFSET_PX,
                y,
                LAND_DUST_COUNT,
                LAND_DUST_SPEED_PX_PER_SECOND,
                Math.PI,
                LAND_DUST_SPREAD_RADIANS,
                Pal.STEEL_6);
        fx.burst(
                Effects.Kind.DUST,
                x + LAND_DUST_OFFSET_PX,
                y,
                LAND_DUST_COUNT,
                LAND_DUST_SPEED_PX_PER_SECOND,
                0,
                LAND_DUST_SPREAD_RADIANS,
                Pal.STEEL_6);
    }
}
