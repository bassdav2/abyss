package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Trägt das Licht des Raums in die Lichtkarte ein, in zwei Teilen um die Akteurlichter herum:
 * zuerst Umgebung, Raumlampen und Fenster, nach den Akteuren die Beutekapsel und die Effektlichter.
 * Zieht keinen Zufall.
 *
 * <p>Nicht zuständig für die Lichter der Akteure ({@link ActorLights}).
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class SceneLighting {
    /** Zusätzliches Umgebungslicht in einem geräumten Raum (Anteil 0 bis 1). */
    private static final double CLEARED_AMBIENT_BONUS = .06;

    /** Abzug am Umgebungslicht in Wächterraum und Brücke (Anteil 0 bis 1). */
    private static final double BOSS_AMBIENT_PENALTY = .04;

    /** Anteil des Umgebungslichts, der auch ohne Strom bleibt. */
    private static final double AMBIENT_UNPOWERED_SHARE = .3;

    /** Anteil des Umgebungslichts, der am Strom hängt. */
    private static final double AMBIENT_POWERED_SHARE = .7;

    /** Anteil des Umgebungslichts, den eine volle Tintenwolke löscht. */
    private static final double INK_AMBIENT_LOSS = .85;

    /** Anteil des Lampenlichts, den eine volle Tintenwolke löscht. */
    private static final double INK_LAMP_LOSS = .9;

    /** Rot, zu dem das Umgebungslicht im Alarm mischt. */
    private static final int ALARM_AMBIENT_RED = 0xFFFF2A1A;

    /** Grundanteil der roten Alarmtönung. */
    private static final double ALARM_TINT_BASE = .3;

    /** Ausschlag der roten Alarmtönung. */
    private static final double ALARM_TINT_SWING = .15;

    /** Kreisfrequenz der Alarmtönung in Bogenmass je Sekunde. */
    private static final int ALARM_PULSE_RADIANS_PER_SECOND = 5;

    /** Rand ausserhalb des Bildes, in dem Fenster noch leuchten, in Pixeln. */
    private static final int WINDOW_LIGHT_MARGIN_PX = 40;

    /** Radius des Fensterlichts als Vielfaches der längeren Fensterseite. */
    private static final double WINDOW_GLOW_RADIUS_FACTOR = 1.1;

    /** Farbe des Fensterlichts. */
    private static final int WINDOW_GLOW_COLOR = 0xFF4A9AB8;

    /** Stärke des Fensterlichts bei vollem Strom. */
    private static final double WINDOW_GLOW_INTENSITY = .35;

    /** Anteil des Fensterlichts, der auch ohne Strom bleibt. */
    private static final double WINDOW_GLOW_UNPOWERED_SHARE = .6;

    /** Anteil des Fensterlichts, der am Strom hängt. */
    private static final double WINDOW_GLOW_POWERED_SHARE = .4;

    /** Einzug des Lichtschachts als Anteil der Fensterbreite. */
    private static final double SHAFT_INSET_SHARE = .2;

    /** Zusätzlicher Einzug des Lichtschachts in Pixeln. */
    private static final int SHAFT_INSET_PX = 8;

    /** Breite des Lichtschachts als Anteil der Fensterbreite. */
    private static final double SHAFT_WIDTH_SHARE = .6;

    /** Farbe des Lichtschachts. */
    private static final int SHAFT_COLOR = 0xFF5AA8C8;

    /** Stärke des Lichtschachts. */
    private static final double SHAFT_INTENSITY = .16;

    /** Höhe des Lichts der Beutekapsel über der Bodenkante in Pixeln. */
    private static final int REWARD_LIGHT_HEIGHT_PX = 16;

    /** Radius des Lichts der Beutekapsel in Pixeln. */
    private static final int REWARD_LIGHT_RADIUS = 40;

    /** Stärke des Lichts der Beutekapsel. */
    private static final double REWARD_LIGHT_INTENSITY = .5;

    /** Lichtkarte, mit dem Renderer und der Bootsszene geteilt. */
    private final LightMap lights;

    /** Stromversorgung; liefert je Bild einmal den Stromstand für Umgebung, Lampen und Fenster. */
    private final PowerSupply supply;

    private final Effects fx;
    private final RoomLampLights lamps;

    /**
     * Legt das Raumlicht an; die Raumlampen ({@link RoomLampLights}) entstehen hier mit.
     *
     * @param lights Lichtkarte, mit dem Renderer geteilt
     * @param emissive Leuchtebene der Pixelwelt für die Leuchtpunkte des Alarmlichts
     * @param supply Stromversorgung des Raums
     * @param fx Effekte mit ihren Lichtern
     */
    SceneLighting(LightMap lights, Frame emissive, PowerSupply supply, Effects fx) {
        this.lights = lights;
        this.supply = supply;
        this.fx = fx;
        this.lamps = new RoomLampLights(lights, emissive);
    }

    /**
     * Erster Teil vor den Akteurlichtern: setzt das Umgebungslicht (heller im geräumten Raum,
     * gedämpft in Wächterraum und Brücke, durch Stromstand und Tinte, im Alarm rot pulsierend),
     * dann die Raumlampen und die Fenster in dieser Folge. Der Stromstand wird einmal gelesen.
     * Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang
     * @param room Raumbild mit Umgebungslicht, Lampen und Fenstern
     * @param camX linke Bildkante in Pixeln
     * @param calm ruhige Darstellung; die Uhr des Lichts steht dann bei 0, Flackern und Pulse ruhen
     * @param time Uhr des Renderers in Sekunden
     */
    void lightRoom(GameRun run, RoomArt room, int camX, boolean calm, double time) {
        double ambient =
                room.ambientLevel()
                        + (run.view().phase() == GameRun.Phase.ROOM_CLEARED
                                ? CLEARED_AMBIENT_BONUS
                                : 0);
        if (run.view().room().kind() == RoomPlan.Kind.BOSS
                || run.view().room().kind() == RoomPlan.Kind.BRIDGE)
            ambient -= BOSS_AMBIENT_PENALTY;
        double t = calm ? 0 : time;
        boolean alarm =
                run.view().room().condition() == RoomCondition.ALARM
                        && run.view().phase() == GameRun.Phase.RUNNING;
        double lit = supply.level(t, calm);
        ambient *= AMBIENT_UNPOWERED_SHARE + AMBIENT_POWERED_SHARE * lit;
        // Tintenwolke: fast alles Licht erlischt, nur Köder und Stirnlampe bleiben.
        double ink = run.view().ink();
        ambient *= 1 - INK_AMBIENT_LOSS * ink;
        lit *= 1 - INK_LAMP_LOSS * ink;
        int ambientColor = room.ambient();
        if (alarm)
            ambientColor =
                    Pal.mix(
                            ambientColor,
                            ALARM_AMBIENT_RED,
                            ALARM_TINT_BASE
                                    + ALARM_TINT_SWING
                                            * Math.sin(t * ALARM_PULSE_RADIANS_PER_SECOND));
        lights.ambient(ambientColor, ambient);
        lamps.light(room, camX, t, alarm, lit);
        lightWindows(room, camX, lit);
    }

    /**
     * Licht der Fenster: je Fenster im Bild ein Glühen, dann ein Lichtschacht bis zum Boden.
     *
     * @param room Raumbild mit den Fenstern
     * @param camX linke Bildkante in Pixeln
     * @param lit Stromstand nach der Tintendämpfung, 0 bis 1
     */
    private void lightWindows(RoomArt room, int camX, double lit) {
        for (var w : room.windows()) {
            int x = w.x() - camX;
            if (x + w.w() < -WINDOW_LIGHT_MARGIN_PX || x > WIDTH_PX + WINDOW_LIGHT_MARGIN_PX)
                continue;
            lights.point(
                    x + w.w() / 2.0,
                    w.y() + w.h() / 2.0,
                    Math.max(w.w(), w.h()) * WINDOW_GLOW_RADIUS_FACTOR,
                    WINDOW_GLOW_COLOR,
                    WINDOW_GLOW_INTENSITY
                            * (WINDOW_GLOW_UNPOWERED_SHARE + WINDOW_GLOW_POWERED_SHARE * lit));
            lights.shaft(
                    x + w.w() * SHAFT_INSET_SHARE + SHAFT_INSET_PX,
                    w.y() + w.h(),
                    w.w() * SHAFT_WIDTH_SHARE,
                    RoomArt.FLOOR - w.y() - w.h(),
                    SHAFT_COLOR,
                    SHAFT_INTENSITY);
        }
    }

    /**
     * Zweiter Teil nach den Akteurlichtern: Licht der Beutekapsel, solange im geräumten Raum eine
     * Belohnung bereitsteht, dann die Lichter der Effekte. Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     */
    void lightRewardAndEffects(GameRun run, int camX) {
        if (run.view().phase() == GameRun.Phase.ROOM_CLEARED && run.view().rewardAvailable())
            lights.point(
                    toPixels(run.view().layout().rewardX()) - camX,
                    RoomArt.FLOOR - REWARD_LIGHT_HEIGHT_PX,
                    REWARD_LIGHT_RADIUS,
                    Pal.TEAL_5,
                    REWARD_LIGHT_INTENSITY);
        fx.light(lights, camX);
    }
}
