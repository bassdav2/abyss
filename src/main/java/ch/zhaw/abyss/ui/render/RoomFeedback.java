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
    /**
     * Farbe des Rauchs aus einer Lüftung; derselbe Wert wie der Maschinenrauch in {@link
     * EnemyRemains}.
     */
    private static final int SMOKE_COLOR = 0xFF3A3434;

    /** Anzeigedauer des Banners «RAUM GESICHERT» in Sekunden. */
    private static final double ROOM_CLEAR_BANNER_SECONDS = 2.4;

    /** Stärke des Bildblitzes beim gesicherten Raum (0 bis 1). */
    private static final double ROOM_CLEAR_FLASH_SHARE = .15;

    /** Anzeigedauer des Banners «VERSTÄRKUNG» in Sekunden. */
    private static final double REINFORCEMENTS_BANNER_SECONDS = 1.6;

    /** Mindeststärke des roten Bildblitzes beim Alarm (0 bis 1). */
    private static final double ALARM_FLASH_SHARE = .22;

    /** Anzeigedauer des Bedrohungsbanners in Sekunden. */
    private static final double THREAT_BANNER_SECONDS = 2.2;

    /** Mindeststärke des roten Bildblitzes bei einer Bedrohung (0 bis 1). */
    private static final double THREAT_FLASH_SHARE = .15;

    /** Anzeigedauer des Eskalationsbanners in Sekunden. */
    private static final double ESCALATION_BANNER_SECONDS = 3.4;

    /** Mindeststärke des Bildblitzes bei der Eskalation (0 bis 1). */
    private static final double ESCALATION_FLASH_SHARE = .4;

    /** Trauma (0 bis 1) der Eskalation vor dem Wackelfaktor der Einstellungen. */
    private static final double ESCALATION_SHAKE_TRAUMA = .6;

    /** Höhe des Schleims eines schlüpfenden Eis über dem Ereignisort in Pixeln. */
    private static final int HATCH_GOO_HEIGHT_PX = 4;

    /** Schleimtropfen eines schlüpfenden Eis. */
    private static final int HATCH_GOO_COUNT = 10;

    /** Grundtempo des Schleims eines schlüpfenden Eis in Pixeln je Sekunde. */
    private static final int HATCH_GOO_SPEED_PX_PER_SECOND = 70;

    /** Streuung des Schleims eines schlüpfenden Eis in Bogenmass. */
    private static final int HATCH_GOO_SPREAD_RADIANS = 2;

    /** Höhe der Lüftungsöffnung über dem Ereignisort in Pixeln; Ursprung von Rauch und Trümmern. */
    private static final int VENT_MOUTH_HEIGHT_PX = 4;

    /** Rauchwolken einer Lüftung, die einen Schwarm ausspeit. */
    private static final int VENT_SMOKE_COUNT = 8;

    /** Grundtempo des Lüftungsrauchs in Pixeln je Sekunde. */
    private static final int VENT_SMOKE_SPEED_PX_PER_SECOND = 60;

    /** Streuung des Lüftungsrauchs in Bogenmass. */
    private static final double VENT_SMOKE_SPREAD_RADIANS = 2.2;

    /** Trümmer einer Lüftung, die einen Schwarm ausspeit. */
    private static final int VENT_DEBRIS_COUNT = 5;

    /** Grundtempo der Lüftungstrümmer in Pixeln je Sekunde. */
    private static final int VENT_DEBRIS_SPEED_PX_PER_SECOND = 110;

    /** Streuung der Lüftungstrümmer in Bogenmass. */
    private static final int VENT_DEBRIS_SPREAD_RADIANS = 2;

    /** Höhe des Warnrings einer Lüftung über dem Ereignisort in Pixeln. */
    private static final int VENT_RING_HEIGHT_PX = 6;

    /** Startradius des Warnrings einer Lüftung in Pixeln. */
    private static final int VENT_RING_START_PX = 2;

    /** Endradius des Warnrings einer Lüftung in Pixeln. */
    private static final int VENT_RING_END_PX = 18;

    /** Dauer des Warnrings einer Lüftung in Sekunden. */
    private static final double VENT_RING_SECONDS = .3;

    /** Höhe der Blasen eines auftauchenden Gegners über dem Ereignisort in Pixeln. */
    private static final int SPAWN_BUBBLE_HEIGHT_PX = 6;

    /** Blasen eines auftauchenden Gegners. */
    private static final int SPAWN_BUBBLE_COUNT = 10;

    /** Grundtempo der Blasen eines auftauchenden Gegners in Pixeln je Sekunde. */
    private static final int SPAWN_BUBBLE_SPEED_PX_PER_SECOND = 40;

    /** Streuung der Blasen eines auftauchenden Gegners in Bogenmass. */
    private static final double SPAWN_BUBBLE_SPREAD_RADIANS = 2.4;

    /** Höhe des Warnrings eines auftauchenden Gegners über dem Ereignisort in Pixeln. */
    private static final int SPAWN_RING_HEIGHT_PX = 8;

    /** Startradius des Warnrings eines auftauchenden Gegners in Pixeln. */
    private static final int SPAWN_RING_START_PX = 2;

    /** Endradius des Warnrings eines auftauchenden Gegners in Pixeln. */
    private static final int SPAWN_RING_END_PX = 14;

    /** Dauer des Warnrings eines auftauchenden Gegners in Sekunden. */
    private static final double SPAWN_RING_SECONDS = .35;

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

    /**
     * Reagiert auf das Auftauchen eines Gegners: Text {@code "hatch"} für ein schlüpfendes Ei,
     * {@code "vent"} für einen Schwarm aus der Lüftung, sonst Blasen; die Schmugglerdrohne
     * (Ordnungszahl im Betrag) meldet sich zusätzlich.
     */
    private void spawn(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if ("hatch".equals(e.text())) {
            hatch(x, y);
            return;
        }
        if ("vent".equals(e.text())) {
            ventSwarm(x, y);
            return;
        }
        emerge(context, x, y);
    }

    /** Lässt ein Ei schlüpfen: Schleim über dem Ereignisort. */
    private void hatch(double x, double y) {
        fx.burst(
                Effects.Kind.GOO,
                x,
                y - HATCH_GOO_HEIGHT_PX,
                HATCH_GOO_COUNT,
                HATCH_GOO_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                HATCH_GOO_SPREAD_RADIANS,
                Pal.TEAL_4);
    }

    /** Lässt eine Lüftung einen Schwarm ausspeien: Rauch, Trümmer und Warnring. */
    private void ventSwarm(double x, double y) {
        // Lüftung speit einen Schwarm aus
        fx.burst(
                Effects.Kind.SMOKE,
                x,
                y - VENT_MOUTH_HEIGHT_PX,
                VENT_SMOKE_COUNT,
                VENT_SMOKE_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                VENT_SMOKE_SPREAD_RADIANS,
                SMOKE_COLOR);
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y - VENT_MOUTH_HEIGHT_PX,
                VENT_DEBRIS_COUNT,
                VENT_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                VENT_DEBRIS_SPREAD_RADIANS,
                Pal.STEEL_4);
        fx.ring(
                x,
                y - VENT_RING_HEIGHT_PX,
                VENT_RING_START_PX,
                VENT_RING_END_PX,
                VENT_RING_SECONDS,
                Pal.RED_4);
    }

    /** Lässt einen Gegner mit Blasen und Warnring auftauchen; die Schmugglerdrohne meldet sich. */
    private void emerge(EventContext context, double x, double y) {
        fx.burst(
                Effects.Kind.BUBBLE,
                x,
                y - SPAWN_BUBBLE_HEIGHT_PX,
                SPAWN_BUBBLE_COUNT,
                SPAWN_BUBBLE_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                SPAWN_BUBBLE_SPREAD_RADIANS,
                Pal.TEAL_6);
        fx.ring(
                x,
                y - SPAWN_RING_HEIGHT_PX,
                SPAWN_RING_START_PX,
                SPAWN_RING_END_PX,
                SPAWN_RING_SECONDS,
                Pal.RED_4);
        if (context.enemyKind() == EnemyKind.SMUGGLER)
            hud.toast("SCHMUGGLERDROHNE MIT BEUTE · 15 SEKUNDEN", Pal.RUST_6);
    }

    private void roomClear(EventContext context) {
        hud.banner(
                "RAUM GESICHERT",
                "Beute im Raum · Tür rechts offen",
                Pal.TEAL_5,
                ROOM_CLEAR_BANNER_SECONDS);
        feel.flash = ROOM_CLEAR_FLASH_SHARE;
        feel.flashColor = Pal.TEAL_5;
    }

    private void reinforcements(EventContext context) {
        GameEvent e = context.event();
        hud.banner(
                "VERSTÄRKUNG",
                "Welle " + Math.round(e.amount()),
                Pal.RED_4,
                REINFORCEMENTS_BANNER_SECONDS);
    }

    private void condition(EventContext context) {
        GameEvent e = context.event();
        if ("ALARM".equals(e.text())) {
            feel.flash = Math.max(feel.flash, ALARM_FLASH_SHARE);
            feel.flashColor = Pal.RED_3;
        }
    }

    /** Zeigt die Raumkarte beim Durchgang; ein negativer Betrag bleibt ohne Karte. */
    private void door(EventContext context) {
        GameEvent e = context.event();
        if (e.amount() >= 0) hud.roomCard(context.run().view().room());
    }

    /**
     * Meldet eine Bedrohung, wenn der Betrag positiv ist; der Text ist der Name der {@link
     * ch.zhaw.abyss.domain.Threat} und muss gültig sein.
     */
    private void threat(EventContext context) {
        GameEvent e = context.event();
        if (e.amount() > 0) {
            var threat = ch.zhaw.abyss.domain.Threat.valueOf(e.text());
            hud.banner(
                    "BEDROHUNG · " + threat.title().toUpperCase(),
                    "Hilft: " + threat.counter(),
                    Pal.RED_4,
                    THREAT_BANNER_SECONDS);
            feel.flash = Math.max(feel.flash, THREAT_FLASH_SHARE);
            feel.flashColor = Pal.RED_3;
        }
    }

    private void escalation(EventContext context) {
        hud.banner(
                "DER ABGRUND ERWACHT",
                "Ab jetzt eskaliert jeder Raum",
                Pal.MYTHIC,
                ESCALATION_BANNER_SECONDS);
        feel.flash = Math.max(feel.flash, ESCALATION_FLASH_SHARE);
        feel.flashColor = Pal.MYTHIC;
        camera.shake(ESCALATION_SHAKE_TRAUMA * context.shake());
    }
}
