package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/** Rückmeldung auf den Ausgang des Tauchgangs: Niederlage, Sieg und Notfallkapsel. */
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
        fx.ring(x, y, 4, 80, .8, Pal.RUST_6);
        fx.burst(Effects.Kind.STAR, x, y, 30, 120, 0, 6.3, Pal.RUST_6);
        feel.flash = REVIVE_FLASH_SHARE;
        feel.flashColor = Pal.RUST_7;
        hud.banner("NOTFALLKAPSEL", "Zweiter Atemzug", Pal.RUST_6, REVIVE_BANNER_SECONDS);
    }
}
