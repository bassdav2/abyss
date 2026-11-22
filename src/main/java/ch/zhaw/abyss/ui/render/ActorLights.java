package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Trägt die Lichter der Akteure in die Lichtkarte ein: Figur, Gegner, Anlagen, Geschosse, Gefahren
 * und Strahlen in dieser Folge. Die Lichtkarte summiert in {@code float}; die Folge und die Lage
 * der Anlagenlichter mitten in den Akteuren sind deshalb Verhalten. Zieht keinen Zufall.
 *
 * <p>Nicht zuständig für Umgebung, Raumlampen, Fenster und Beutekapsel ({@link SceneLighting}).
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class ActorLights {
    /** Höhe des Figurenlichts über dem Fuss der Figur in Pixeln. */
    private static final int PLAYER_GLOW_HEIGHT_PX = 18;

    /** Radius des Figurenlichts in Pixeln. */
    private static final int PLAYER_GLOW_RADIUS = 72;

    /** Warmweisse Farbe des Figurenlichts. */
    private static final int PLAYER_GLOW_COLOR = 0xFFFFE0B0;

    /** Stärke des Figurenlichts. */
    private static final double PLAYER_GLOW_INTENSITY = .5;

    /** Höhe der Stirnlampe über dem Fuss der Figur in Pixeln. */
    private static final int HEADLAMP_HEIGHT_PX = 32;

    /** Versatz der Stirnlampe in Blickrichtung in Pixeln. */
    private static final int HEADLAMP_FORWARD_PX = 4;

    /** Neigung des Stirnlampenkegels unter die Waagrechte in Bogenmass. */
    private static final double HEADLAMP_TILT_RADIANS = .08;

    /** Halber Öffnungswinkel des Stirnlampenkegels in Bogenmass. */
    private static final double HEADLAMP_SPREAD_RADIANS = .42;

    /** Reichweite des Stirnlampenkegels in Pixeln. */
    private static final int HEADLAMP_RANGE = 150;

    /** Farbe der Stirnlampe. */
    private static final int HEADLAMP_COLOR = 0xFFFFE6C0;

    /** Stärke der Stirnlampe. */
    private static final double HEADLAMP_INTENSITY = .75;

    /** Höhe des Schildlichts über dem Fuss der Figur in Pixeln. */
    private static final int SHIELD_LIGHT_HEIGHT_PX = 17;

    /** Radius des Schildlichts in Pixeln. */
    private static final int SHIELD_LIGHT_RADIUS = 40;

    /** Stärke des Schildlichts. */
    private static final double SHIELD_LIGHT_INTENSITY = .6;

    /** Rand ausserhalb des Bildes, in dem Geschosse noch leuchten, in Pixeln. */
    private static final int SHOT_LIGHT_MARGIN_PX = 30;

    /** Höchstzahl der Geschosslichter je Bild (Lastgrenze). */
    private static final int SHOT_LIGHT_LIMIT_COUNT = 160;

    /** Farbwanderung der Prisma-Geschosse je Sekunde (Farbton 0 bis 1). */
    private static final double PRISM_SHOT_HUE_PER_SECOND = .15;

    /** Lichtradius eines Lichtbogens in Pixeln. */
    private static final int ARC_LIGHT_RADIUS = 50;

    /** Lichtradius der übrigen Geschosse in Pixeln. */
    private static final int SHOT_LIGHT_RADIUS = 24;

    /** Stärke eines Geschosslichts. */
    private static final double SHOT_LIGHT_INTENSITY = .6;

    /** Höhe der Gefahrenlichter über der Bodenkante in Pixeln. */
    private static final int HAZARD_LIGHT_HEIGHT_PX = 6;

    /** Lichtradius einer aktiven Stromgefahr in Pixeln. */
    private static final int ELECTRIC_LIGHT_RADIUS = 50;

    /** Grundstärke des Lichts einer aktiven Stromgefahr. */
    private static final double ELECTRIC_LIGHT_BASE = .7;

    /** Ausschlag des flackernden Lichts einer Stromgefahr. */
    private static final double ELECTRIC_LIGHT_SWING = .3;

    /** Kreisfrequenz des Flackerns einer Stromgefahr in Bogenmass je Sekunde. */
    private static final int ELECTRIC_FLICKER_RADIANS_PER_SECOND = 30;

    /** Lichtradius von Feuer- und Säuregefahr in Pixeln. */
    private static final int HAZARD_GLOW_RADIUS = 40;

    /** Stärke des Lichts von Feuer- und Säuregefahr. */
    private static final double HAZARD_GLOW_INTENSITY = .5;

    /** Zahl der Lichtpunkte entlang eines Strahls. */
    private static final int BEAM_LIGHT_COUNT = 4;

    /** Teiler der Strahlenlänge für die Lage der Lichtpunkte (Lichtpunkte plus eins). */
    private static final double BEAM_LIGHT_DIVISOR = 5.0;

    /** Radius eines Strahlenlichts in Pixeln. */
    private static final int BEAM_LIGHT_RADIUS = 40;

    /** Stärke eines Strahlenlichts. */
    private static final double BEAM_LIGHT_INTENSITY = .5;

    /** Lichtkarte, mit dem Renderer und der Bootsszene geteilt. */
    private final LightMap lights;

    /** Anlagenzeichner; trägt die Anlagenlichter mitten in den Akteurlichtern ein. */
    private final FixturePainters machines;

    private final EnemyLights enemyLights;

    /**
     * Legt die Akteurlichter an; die Gegnerlichter ({@link EnemyLights}) entstehen hier mit.
     *
     * @param lights Lichtkarte, mit dem Renderer geteilt
     * @param machines Anlagenzeichner für die Anlagenlichter
     */
    ActorLights(LightMap lights, FixturePainters machines) {
        this.lights = lights;
        this.machines = machines;
        this.enemyLights = new EnemyLights(lights);
    }

    /**
     * Trägt die Akteurlichter in dieser Folge ein: Figur, Gegner, Anlagen, Geschosse, Gefahren,
     * Strahlen. Die Bildlage der Figur wird einmal gelesen und auch für das Suchlicht des Suchers
     * benutzt. Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param time Uhr des Renderers in Sekunden, auch bei ruhiger Darstellung laufend
     */
    void light(GameRun run, int camX, double time) {
        var p = run.view().player();
        int px = toPixels(p.x()) - camX, py = toPixels(p.y());
        lightPlayer(p, px, py);
        enemyLights.light(run, camX, time, px, py);
        machines.light(run, lights, camX);
        lightProjectiles(run, camX, time);
        lightHazards(run, camX, time);
        lightBeams(run, camX);
    }

    /**
     * Licht der Figur: Rundlicht, Stirnlampe in Blickrichtung und, solange der Schild hält, das
     * Schildlicht, in dieser Folge.
     *
     * @param p Spielfigur
     * @param px waagrechte Bildlage des Fusses der Figur in Pixeln
     * @param py senkrechte Bildlage des Fusses der Figur in Pixeln
     */
    private void lightPlayer(Player p, int px, int py) {
        lights.point(
                px,
                py - PLAYER_GLOW_HEIGHT_PX,
                PLAYER_GLOW_RADIUS,
                PLAYER_GLOW_COLOR,
                PLAYER_GLOW_INTENSITY);
        double headY = py - HEADLAMP_HEIGHT_PX;
        lights.cone(
                px + p.facing() * HEADLAMP_FORWARD_PX,
                headY,
                p.facing() > 0 ? HEADLAMP_TILT_RADIANS : Math.PI - HEADLAMP_TILT_RADIANS,
                HEADLAMP_SPREAD_RADIANS,
                HEADLAMP_RANGE,
                HEADLAMP_COLOR,
                HEADLAMP_INTENSITY);
        if (p.abilities().shieldTime() > 0)
            lights.point(
                    px,
                    py - SHIELD_LIGHT_HEIGHT_PX,
                    SHIELD_LIGHT_RADIUS,
                    Pal.TEAL_5,
                    SHIELD_LIGHT_INTENSITY);
    }

    /**
     * Licht der Geschosse in der Farbe ihrer Art; höchstens {@value #SHOT_LIGHT_LIMIT_COUNT}
     * Geschosse im Bild leuchten. Die Lichtfarbe ist nicht die Zeichenfarbe.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param time Uhr des Renderers in Sekunden; färbt Prisma-Geschosse
     */
    private void lightProjectiles(GameRun run, int camX, double time) {
        int shotLights = 0;
        for (var q : run.view().projectiles()) {
            int sx = toPixels(q.x()) - camX;
            // Bitgenau (V4): Der Zähler steigt in der Bedingung und nur für Geschosse im Bild
            // (Kurzschluss); ab dem Überschreiten der Grenze bleiben alle weiteren ohne Licht.
            if (sx < -SHOT_LIGHT_MARGIN_PX
                    || sx > WIDTH_PX + SHOT_LIGHT_MARGIN_PX
                    || ++shotLights > SHOT_LIGHT_LIMIT_COUNT) continue;
            int color =
                    switch (q.kind()) {
                        case ARC, DRONE_SHOT, CRYO, BLADE -> Pal.TEAL_5;
                        case ACID, GLOB -> Pal.GREEN_4;
                        case AFTERIMAGE, PLASMA -> Pal.VIOLET_4;
                        case PRISM -> Pal.prism(q.hue() + time * PRISM_SHOT_HUE_PER_SECOND);
                        case LANCE -> BeamPainter.lanceColor(q.style(), q.hue());
                        case SHOCKWAVE -> q.friendly() ? Pal.TEAL_5 : Pal.RUST_5;
                        default -> Pal.RUST_6;
                    };
            lights.point(
                    toPixels(q.x()) - camX,
                    toPixels(q.y()),
                    q.kind() == Projectile.Kind.ARC ? ARC_LIGHT_RADIUS : SHOT_LIGHT_RADIUS,
                    color,
                    SHOT_LIGHT_INTENSITY);
        }
    }

    /**
     * Licht der Gefahren: flackerndes Licht aktiver Stromgefahren, Glühen von Feuer und Säure.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param time Uhr des Renderers in Sekunden; Takt des Flackerns
     */
    private void lightHazards(GameRun run, int camX, double time) {
        for (var h : run.view().hazards()) {
            if (h.kind() == Hazard.Kind.ELECTRIC && h.active())
                lights.point(
                        toPixels(h.x()) - camX,
                        RoomArt.FLOOR - HAZARD_LIGHT_HEIGHT_PX,
                        ELECTRIC_LIGHT_RADIUS,
                        Pal.TEAL_5,
                        ELECTRIC_LIGHT_BASE
                                + ELECTRIC_LIGHT_SWING
                                        * Math.sin(time * ELECTRIC_FLICKER_RADIANS_PER_SECOND));
            if (h.kind() == Hazard.Kind.FIRE || h.kind() == Hazard.Kind.ACID)
                lights.point(
                        toPixels(h.x()) - camX,
                        RoomArt.FLOOR - HAZARD_LIGHT_HEIGHT_PX,
                        HAZARD_GLOW_RADIUS,
                        h.kind() == Hazard.Kind.FIRE ? Pal.RUST_5 : Pal.GREEN_4,
                        HAZARD_GLOW_INTENSITY);
        }
    }

    /**
     * Licht der aktiven Strahlen: {@value #BEAM_LIGHT_COUNT} Lichtpunkte je Strahl, gleichmässig
     * zwischen Anfang und Ende verteilt, vom Anfang her; die Enden selbst leuchten nicht.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     */
    private void lightBeams(GameRun run, int camX) {
        for (var beam : run.view().beams())
            if (beam.live())
                for (int i = 1; i <= BEAM_LIGHT_COUNT; i++) {
                    double along = i / BEAM_LIGHT_DIVISOR;
                    lights.point(
                            toPixels(beam.x1() + (beam.x2() - beam.x1()) * along) - camX,
                            toPixels(beam.y1() + (beam.y2() - beam.y1()) * along),
                            BEAM_LIGHT_RADIUS,
                            Pal.prism(beam.hue()),
                            BEAM_LIGHT_INTENSITY);
                }
    }
}
