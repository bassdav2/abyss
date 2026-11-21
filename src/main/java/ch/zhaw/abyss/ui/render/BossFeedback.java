package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Auftritt und Phasenwechsel der Wächter: Auftrittskarte mit Untertitel, Blitz,
 * Wackeln und Phasenbanner.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class BossFeedback {
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    BossFeedback(Camera camera, HudRenderer hud, ScreenFeel feel) {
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
        reactions.put(GameEvent.Type.BOSS_INTRO, this::bossIntro);
        reactions.put(GameEvent.Type.BOSS_PHASE, this::bossPhase);
    }

    private void bossIntro(EventContext context) {
        GameEvent e = context.event();
        hud.bossIntro(e.text(), bossSubtitle(e.text()));
    }

    private void bossPhase(EventContext context) {
        GameEvent e = context.event();
        feel.flash = .35;
        feel.flashColor = Pal.RED_3;
        camera.shake(.5 * context.shake());
        hud.banner(e.amount() >= 2 ? "LETZTE PHASE" : "NOTFALLPROTOKOLL", e.text(), Pal.RED_4, 1.8);
    }

    private static String bossSubtitle(String name) {
        return switch (name) {
            case "Der Schottmeister" -> "Wächter der Hecksektion";
            case "Der Reaktorkern" -> "Herz des Maschinendecks";
            case "Die Brutmutter" -> "Was im Labor entkam";
            case "Die Prismenkaiserin" -> "Licht am Grund des Abgrunds";
            default -> "Herr über die Brücke";
        };
    }
}
