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
 */
final class EventEffects {
    private static final double PX = RoomArt.PX;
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
     * Übersetzt ein Domänenereignis in Effekte.
     *
     * @param e Ereignis
     * @param run laufender Tauchgang
     * @param settings Einstellungen
     */
    void apply(GameEvent e, GameRun run, Settings settings) {
        double x = e.x() * PX, y = e.y() * PX;
        double shake = settings.reducedMotion() ? 0 : settings.screenShake();
        reactions.get(e.type()).react(new EventContext(e, run, settings, x, y, shake, fx.random()));
    }
}
