package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf das Geschehen im Raum: Auftauchen von Gegnern, gesicherter Raum, Verstärkung,
 * Alarm, Raumkarte beim Durchgang, Bedrohung und Eskalation.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class RoomFeedback {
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
    RoomFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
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
        reactions.put(GameEvent.Type.SPAWN, this::spawn);
        reactions.put(GameEvent.Type.ROOM_CLEAR, this::roomClear);
        reactions.put(GameEvent.Type.REINFORCEMENTS, this::reinforcements);
        reactions.put(GameEvent.Type.CONDITION, this::condition);
        reactions.put(GameEvent.Type.DOOR, this::door);
        reactions.put(GameEvent.Type.THREAT, this::threat);
        reactions.put(GameEvent.Type.ESCALATION, this::escalation);
    }

    private void spawn(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if ("hatch".equals(e.text())) {
            fx.burst(Effects.Kind.GOO, x, y - 4, 10, 70, -Math.PI / 2, 2, Pal.TEAL_4);
            return;
        }
        if ("vent".equals(e.text())) {
            // Lüftung speit einen Schwarm aus
            fx.burst(Effects.Kind.SMOKE, x, y - 4, 8, 60, -Math.PI / 2, 2.2, 0xFF3A3434);
            fx.burst(Effects.Kind.DEBRIS, x, y - 4, 5, 110, -Math.PI / 2, 2, Pal.STEEL_4);
            fx.ring(x, y - 6, 2, 18, .3, Pal.RED_4);
            return;
        }
        fx.burst(Effects.Kind.BUBBLE, x, y - 6, 10, 40, -Math.PI / 2, 2.4, Pal.TEAL_6);
        fx.ring(x, y - 8, 2, 14, .35, Pal.RED_4);
        if ((int) e.amount() == EnemyKind.SMUGGLER.ordinal())
            hud.toast("SCHMUGGLERDROHNE MIT BEUTE · 15 SEKUNDEN", Pal.RUST_6);
    }

    private void roomClear(EventContext context) {
        hud.banner("RAUM GESICHERT", "Beute im Raum · Tür rechts offen", Pal.TEAL_5, 2.4);
        feel.flash = .15;
        feel.flashColor = Pal.TEAL_5;
    }

    private void reinforcements(EventContext context) {
        GameEvent e = context.event();
        hud.banner("VERSTÄRKUNG", "Welle " + Math.round(e.amount()), Pal.RED_4, 1.6);
    }

    private void condition(EventContext context) {
        GameEvent e = context.event();
        if ("ALARM".equals(e.text())) {
            feel.flash = Math.max(feel.flash, .22);
            feel.flashColor = Pal.RED_3;
        }
    }

    private void door(EventContext context) {
        GameEvent e = context.event();
        if (e.amount() >= 0) hud.roomCard(context.run().room());
    }

    private void threat(EventContext context) {
        GameEvent e = context.event();
        if (e.amount() > 0) {
            var threat = ch.zhaw.abyss.domain.Threat.valueOf(e.text());
            hud.banner(
                    "BEDROHUNG · " + threat.title().toUpperCase(),
                    "Hilft: " + threat.counter(),
                    Pal.RED_4,
                    2.2);
            feel.flash = Math.max(feel.flash, .15);
            feel.flashColor = Pal.RED_3;
        }
    }

    private void escalation(EventContext context) {
        hud.banner("DER ABGRUND ERWACHT", "Ab jetzt eskaliert jeder Raum", Pal.MYTHIC, 3.4);
        feel.flash = Math.max(feel.flash, .4);
        feel.flashColor = Pal.MYTHIC;
        camera.shake(.6 * context.shake());
    }
}
