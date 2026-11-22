package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.RoomArt;

import java.util.EnumMap;
import java.util.Map;

/**
 * Übersetzt Domänenereignisse in sichtbare Rückmeldung: Funken, Trümmer, Explosionen, Ringe,
 * Kamerawackeln, Trefferpausen, Blitze, Meldungen und Banner. Wirkt nie auf die Spielregeln zurück.
 *
 * <p>Nicht zuständig für die Reaktion selbst; die tragen die acht Gruppen {@link HitFeedback},
 * {@link KillFeedback}, {@link MovementFeedback}, {@link AbilityFeedback}, {@link
 * ProgressFeedback}, {@link BossFeedback}, {@link RoomFeedback} und {@link MachineFeedback} in die
 * Verteiltabelle ein.
 *
 * <p>Muster: Strategie (Kontext mit Verteiltabelle Ereignisart zu {@link EventReaction}),
 * Mitspieler {@link EventContext}, {@link EffectBudget}.
 */
final class EventEffects {
    /** Pixel je Welteinheit ({@link RoomArt#PX}). */
    private static final double PIXELS_PER_UNIT = RoomArt.PX;

    private final Effects fx;

    /** Effektbudget pro Bild: im Schwarm bleiben Funken, Trümmer und Wackeln im Rahmen. */
    private final EffectBudget budget = new EffectBudget();

    /** Verteiltabelle: Reaktion je Ereignisart, für alle Arten eingetragen. */
    private final Map<GameEvent.Type, EventReaction> reactions =
            new EnumMap<>(GameEvent.Type.class);

    /** Setzt das Effektbudget für ein neues Bild zurück. */
    void frame() {
        budget.reset();
    }

    /**
     * Legt die Verteiltabelle an: jede Gruppe trägt ihre Ereignisarten selbst ein, {@code SWING}
     * und {@code TELEGRAPH} bekommen ausdrücklich die leere Reaktion.
     *
     * @param fx Effekte der Pixelwelt samt ihrem Zufallsstrom
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    EventEffects(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        new HitFeedback(fx, camera, feel, budget).register(reactions);
        new KillFeedback(fx, camera, hud, feel, budget).register(reactions);
        new MovementFeedback(fx, feel).register(reactions);
        new AbilityFeedback(fx, camera, hud, feel).register(reactions);
        new ProgressFeedback(fx, camera, hud, feel).register(reactions);
        new BossFeedback(camera, hud, feel).register(reactions);
        new RoomFeedback(fx, camera, hud, feel).register(reactions);
        new MachineFeedback(fx, camera, hud, feel).register(reactions);
        reactions.put(GameEvent.Type.SWING, EventReaction.NONE);
        reactions.put(GameEvent.Type.TELEGRAPH, EventReaction.NONE);
    }

    /**
     * Übersetzt ein Domänenereignis in Effekte. Die Reaktion zählt das Effektbudget und zieht über
     * die Partikelstösse aus dem Zufallsstrom der Effekte; Treffer, Wächtersieg, Schock und
     * Schlagseite ziehen auch direkt.
     *
     * @param e Ereignis; seine Lage wird in Pixel der Pixelwelt umgerechnet
     * @param run laufender Tauchgang
     * @param settings Einstellungen
     */
    void apply(GameEvent e, GameRun run, Settings settings) {
        double x = e.x() * PIXELS_PER_UNIT, y = e.y() * PIXELS_PER_UNIT;
        double shake = settings.reducedMotion() ? 0 : settings.screenShake();
        reactions.get(e.type()).react(new EventContext(e, run, settings, x, y, shake, fx.random()));
    }
}
