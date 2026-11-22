package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf den Ausgang des Tauchgangs: Zeitlupe, Bildblitz und Wackeln bei Niederlage und
 * Sieg, Ring, Sterne und Banner bei der Notfallkapsel.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class OutcomeFeedback {
    /** Dauer der Zeitlupe nach der Niederlage in Sekunden. */
    private static final double DEFEAT_SLOW_MOTION_SECONDS = 1.2;

    /** Stärke des roten Bildblitzes nach der Niederlage (0 bis 1). */
    private static final double DEFEAT_FLASH_SHARE = .5;

    /** Trauma (0 bis 1) der Niederlage vor dem Wackelfaktor der Einstellungen. */
    private static final double DEFEAT_SHAKE_TRAUMA = .6;

    /** Stärke des weissen Bildblitzes beim Sieg (0 bis 1). */
    private static final double VICTORY_FLASH_SHARE = .9;

    /** Stärke des Bildblitzes beim Auslösen der Notfallkapsel (0 bis 1). */
    private static final double REVIVE_FLASH_SHARE = .6;

    /** Anzeigedauer des Banners der Notfallkapsel in Sekunden. */
    private static final int REVIVE_BANNER_SECONDS = 2;

    /** Startradius des Rings der Notfallkapsel in Pixeln. */
    private static final int REVIVE_RING_START_PX = 4;

    /** Endradius des Rings der Notfallkapsel in Pixeln. */
    private static final int REVIVE_RING_END_PX = 80;

    /** Dauer des Rings der Notfallkapsel in Sekunden. */
    private static final double REVIVE_RING_SECONDS = .8;

    /** Sterne der Notfallkapsel. */
    private static final int REVIVE_STAR_COUNT = 30;

    /** Grundtempo der Sterne der Notfallkapsel in Pixeln je Sekunde. */
    private static final int REVIVE_STAR_SPEED_PX_PER_SECOND = 120;

    /**
     * Streuung in Bogenmass für Partikel in alle Richtungen, knapp ein Vollkreis; aus {@link
     * Effects#FULL_SPREAD_RADIANS}.
     */
    private static final double FULL_SPREAD_RADIANS = Effects.FULL_SPREAD_RADIANS;

    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    OutcomeFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.DEFEAT, this::defeat);
        reactions.put(GameEvent.Type.VICTORY, this::victory);
        reactions.put(GameEvent.Type.REVIVE, this::revive);
    }

    private void defeat(EventContext context) {
        feel.slowMotion = DEFEAT_SLOW_MOTION_SECONDS;
        feel.flash = DEFEAT_FLASH_SHARE;
        feel.flashColor = Pal.RED_2;
        camera.shake(DEFEAT_SHAKE_TRAUMA * context.shake());
    }

    private void victory(EventContext context) {
        feel.flash = VICTORY_FLASH_SHARE;
        feel.flashColor = Pal.WHITE;
    }

    private void revive(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, REVIVE_RING_START_PX, REVIVE_RING_END_PX, REVIVE_RING_SECONDS, Pal.RUST_6);
        fx.burst(
                Effects.Kind.STAR,
                x,
                y,
                REVIVE_STAR_COUNT,
                REVIVE_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.RUST_6);
        feel.flash = REVIVE_FLASH_SHARE;
        feel.flashColor = Pal.RUST_7;
        hud.banner("NOTFALLKAPSEL", "Zweiter Atemzug", Pal.RUST_6, REVIVE_BANNER_SECONDS);
    }
}
