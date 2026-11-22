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
    /** Stärke des roten Bildblitzes beim Phasenwechsel eines Wächters (0 bis 1). */
    private static final double BOSS_PHASE_FLASH_SHARE = .35;

    /** Trauma (0 bis 1) eines Phasenwechsels vor dem Wackelfaktor der Einstellungen. */
    private static final double BOSS_PHASE_SHAKE_TRAUMA = .5;

    /** Phasennummer im Betrag, ab der das Banner die letzte Phase meldet. */
    private static final int LAST_BOSS_PHASE = 2;

    /** Anzeigedauer des Phasenbanners in Sekunden. */
    private static final double BOSS_PHASE_BANNER_SECONDS = 1.8;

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

    /** Zeigt die Auftrittskarte; der Text ist der Anzeigename des Wächters. */
    private void bossIntro(EventContext context) {
        GameEvent e = context.event();
        hud.bossIntro(e.text(), bossSubtitle(e.text()));
    }

    /** Meldet einen Phasenwechsel; der Betrag ist die Phasennummer, der Text der Untertitel. */
    private void bossPhase(EventContext context) {
        GameEvent e = context.event();
        feel.flash = BOSS_PHASE_FLASH_SHARE;
        feel.flashColor = Pal.RED_3;
        camera.shake(BOSS_PHASE_SHAKE_TRAUMA * context.shake());
        hud.banner(
                e.amount() >= LAST_BOSS_PHASE ? "LETZTE PHASE" : "NOTFALLPROTOKOLL",
                e.text(),
                Pal.RED_4,
                BOSS_PHASE_BANNER_SECONDS);
    }

    /**
     * Liefert den Untertitel der Auftrittskarte nach dem Anzeigenamen; jeder andere Name, heute der
     * Lotse, bekommt den Untertitel der Brücke. Gelesen wird der Text, nicht der Betrag: der Text
     * ist bei {@code BOSS_INTRO} stets der Anzeigename, der Betrag wird hier nicht ausgewertet.
     *
     * @param name Anzeigename des Wächters
     * @return Untertitel
     */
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
