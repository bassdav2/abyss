package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Trägt die Lichter der Gegner in die Lichtkarte ein: Augenlichter der Schwärme mit Obergrenze,
 * Leuchten je Gegnerart und das Suchlicht des Suchers. Zieht keinen Zufall; die Stelle in der
 * Lichtfolge bestimmt {@link ActorLights}.
 *
 * <p>Muster: Pure Fabrication (aus {@link ActorLights} gelöst).
 */
final class EnemyLights {
    /** Höhe des Gegnerlichts als Anteil der Gegnerhöhe über dem Fuss (0 bis 1). */
    private static final double LIGHT_HEIGHT_SHARE = .7;

    /** Rand ausserhalb des Bildes, in dem Schwarmaugen noch leuchten, in Pixeln. */
    private static final int SWARM_LIGHT_MARGIN_PX = 20;

    /** Höchstzahl der Schwarmlichter je Bild (Lastgrenze). */
    private static final int SWARM_LIGHT_LIMIT_COUNT = 90;

    /** Farbwanderung der Prisma-Lichter je Sekunde (Farbton 0 bis 1). */
    private static final double PRISM_HUE_PER_SECOND = .2;

    /** Farbversatz je Gegnerkennung, damit Prisma-Schwärme bunt bleiben (Farbton 0 bis 1). */
    private static final double PRISM_HUE_PER_ID = .13;

    /** Radius eines Schwarmauges in Pixeln. */
    private static final int SWARM_LIGHT_RADIUS = 11;

    /** Stärke eines Schwarmauges beim Ausholen. */
    private static final double SWARM_WINDUP_INTENSITY = .7;

    /** Stärke eines Schwarmauges in Ruhe. */
    private static final double SWARM_IDLE_INTENSITY = .3;

    /** Lichtradius der Prismenkaiserin in Pixeln. */
    private static final int EMPRESS_LIGHT_RADIUS = 130;

    /** Lichtradius der übrigen Wächter in Pixeln. */
    private static final int BOSS_LIGHT_RADIUS = 70;

    /** Lichtradius der Qualle in Pixeln. */
    private static final int JELLY_LIGHT_RADIUS = 40;

    /** Lichtradius der übrigen Gegner in Pixeln. */
    private static final int ENEMY_LIGHT_RADIUS = 22;

    /** Stärke des Gegnerlichts beim Ausholen. */
    private static final double ENEMY_WINDUP_INTENSITY = .8;

    /** Stärke des Gegnerlichts in Ruhe. */
    private static final double ENEMY_IDLE_INTENSITY = .4;

    /** Zielhöhe des Suchlichts über dem Fuss der Figur in Pixeln. */
    private static final int SEEKER_AIM_HEIGHT_PX = 20;

    /** Versatz der Suchlampe in Blickrichtung in Pixeln. */
    private static final int SEEKER_LAMP_FORWARD_PX = 3;

    /** Halber Öffnungswinkel des Suchlichts beim Zielen in Bogenmass. */
    private static final double SEEKER_AIM_SPREAD_RADIANS = .14;

    /** Halber Öffnungswinkel des Suchlichts beim Suchen in Bogenmass. */
    private static final double SEEKER_SEARCH_SPREAD_RADIANS = .24;

    /** Reichweite des Suchlichts in Pixeln. */
    private static final int SEEKER_RANGE = 240;

    /** Farbe des Suchlichts. */
    private static final int SEEKER_COLOR = 0xFFFFF0C0;

    /** Stärke des Suchlichts beim Zielen. */
    private static final double SEEKER_AIM_INTENSITY = .95;

    /** Stärke des Suchlichts beim Suchen. */
    private static final double SEEKER_SEARCH_INTENSITY = .5;

    /** Lichtkarte, mit dem Renderer und der Bootsszene geteilt. */
    private final LightMap lights;

    /**
     * Legt die Gegnerlichter an.
     *
     * @param lights Lichtkarte, mit dem Renderer geteilt
     */
    EnemyLights(LightMap lights) {
        this.lights = lights;
    }

    /**
     * Trägt die Lichter aller lebenden, nicht versteckten Gegner in Listenfolge ein. Schwärme
     * bekommen nur ein Augenlicht, höchstens {@value #SWARM_LIGHT_LIMIT_COUNT} im Bild; jeder
     * andere Gegner sein Leuchten und danach, falls er ein Sucher ist, das Suchlicht. Zieht keinen
     * Zufall.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param time Uhr des Renderers in Sekunden; färbt Prisma-Schwärme und die Kaiserin
     * @param px waagrechte Bildlage des Fusses der Figur in Pixeln, Ziel des Suchlichts
     * @param py senkrechte Bildlage des Fusses der Figur in Pixeln, Ziel des Suchlichts
     */
    void light(GameRun run, int camX, double time, int px, int py) {
        int swarmLights = 0;
        for (var e : run.view().enemies()) {
            if (!e.alive() || e.state() == Enemy.State.HIDDEN) continue;
            int ex = toPixels(e.x()) - camX, ey = toPixels(e.y() - e.height() * LIGHT_HEIGHT_SHARE);
            if (e.kind().swarm()) {
                // Schwärme: kleine Augenlichter, bei grossen Horden nur ein Teil davon
                // Bitgenau (V4): Der Zähler steigt in der Bedingung und nur für Schwärme im Bild
                // (Kurzschluss); ab dem Überschreiten der Grenze bleiben alle weiteren ohne Licht.
                if (ex < -SWARM_LIGHT_MARGIN_PX
                        || ex > WIDTH_PX + SWARM_LIGHT_MARGIN_PX
                        || ++swarmLights > SWARM_LIGHT_LIMIT_COUNT) continue;
                int glow =
                        switch (e.kind()) {
                            case GLOWFISH, LANCER -> Pal.TEAL_5;
                            case PRISM ->
                                    Pal.prism(
                                            time * PRISM_HUE_PER_SECOND
                                                    + e.id() * PRISM_HUE_PER_ID);
                            case SPITTER -> Pal.GREEN_4;
                            case FUSE -> Pal.RUST_6;
                            default -> Pal.RED_4;
                        };
                lights.point(
                        ex,
                        ey,
                        SWARM_LIGHT_RADIUS,
                        glow,
                        e.state() == Enemy.State.WINDUP
                                ? SWARM_WINDUP_INTENSITY
                                : SWARM_IDLE_INTENSITY);
                continue;
            }
            lightEnemyGlow(e, ex, ey, time);
            lightSearchBeam(e, ex, ey, px, py);
        }
    }

    /**
     * Leuchten eines Gegners, der kein Schwarm ist: Farbe und Radius je Art, beim Ausholen heller.
     *
     * @param e Gegner
     * @param ex waagrechte Bildlage des Gegners in Pixeln
     * @param ey senkrechte Bildlage der Lichthöhe des Gegners in Pixeln
     * @param time Uhr des Renderers in Sekunden; färbt die Kaiserin
     */
    private void lightEnemyGlow(Enemy e, int ex, int ey, double time) {
        int color =
                switch (e.kind()) {
                    case JELLY -> Pal.VIOLET_4;
                    case REACTOR -> Pal.GREEN_4;
                    case BROOD, HIVE -> Pal.TEAL_5;
                    case EMPRESS -> Pal.prism(time * PRISM_HUE_PER_SECOND);
                    default -> Pal.RED_4;
                };
        double radius =
                e.kind() == EnemyKind.EMPRESS
                        ? EMPRESS_LIGHT_RADIUS
                        : e.kind().boss()
                                ? BOSS_LIGHT_RADIUS
                                : e.kind() == EnemyKind.JELLY
                                        ? JELLY_LIGHT_RADIUS
                                        : ENEMY_LIGHT_RADIUS;
        lights.point(
                ex,
                ey,
                radius,
                color,
                e.state() == Enemy.State.WINDUP ? ENEMY_WINDUP_INTENSITY : ENEMY_IDLE_INTENSITY);
    }

    /**
     * Suchlicht des Suchers, auf die Figur gerichtet; für andere Arten nichts.
     *
     * @param e Gegner
     * @param ex waagrechte Bildlage des Gegners in Pixeln
     * @param ey senkrechte Bildlage der Lichthöhe des Gegners in Pixeln
     * @param px waagrechte Bildlage des Fusses der Figur in Pixeln
     * @param py senkrechte Bildlage des Fusses der Figur in Pixeln
     */
    private void lightSearchBeam(Enemy e, int ex, int ey, int px, int py) {
        if (e.kind() == EnemyKind.SEEKER) {
            // Suchlicht: folgt der Figur, beim Zielen heller und enger
            boolean aiming = e.state() == Enemy.State.WINDUP;
            double angle = Math.atan2(py - SEEKER_AIM_HEIGHT_PX - ey, px - ex);
            lights.cone(
                    ex + e.facing() * SEEKER_LAMP_FORWARD_PX,
                    ey,
                    angle,
                    aiming ? SEEKER_AIM_SPREAD_RADIANS : SEEKER_SEARCH_SPREAD_RADIANS,
                    SEEKER_RANGE,
                    SEEKER_COLOR,
                    aiming ? SEEKER_AIM_INTENSITY : SEEKER_SEARCH_INTENSITY);
        }
    }
}
