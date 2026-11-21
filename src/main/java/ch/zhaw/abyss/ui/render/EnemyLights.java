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
    private final LightMap lights;

    EnemyLights(LightMap lights) {
        this.lights = lights;
    }

    void light(GameRun run, int camX, double time, int px, int py) {
        int swarmLights = 0;
        for (var e : run.enemies()) {
            if (!e.alive() || e.state() == Enemy.State.HIDDEN) continue;
            int ex = toPixels(e.x()) - camX, ey = toPixels(e.y() - e.height() * .7);
            if (e.kind().swarm()) {
                // Schwärme: kleine Augenlichter, bei grossen Horden nur ein Teil davon
                if (ex < -20 || ex > WIDTH_PX + 20 || ++swarmLights > 90) continue;
                int glow =
                        switch (e.kind()) {
                            case GLOWFISH, LANCER -> Pal.TEAL_5;
                            case PRISM -> Pal.prism(time * .2 + e.id() * .13);
                            case SPITTER -> Pal.GREEN_4;
                            case FUSE -> Pal.RUST_6;
                            default -> Pal.RED_4;
                        };
                lights.point(ex, ey, 11, glow, e.state() == Enemy.State.WINDUP ? .7 : .3);
                continue;
            }
            lightEnemyGlow(e, ex, ey, time);
            lightSearchBeam(e, ex, ey, px, py);
        }
    }

    private void lightEnemyGlow(Enemy e, int ex, int ey, double time) {
        int color =
                switch (e.kind()) {
                    case JELLY -> Pal.VIOLET_4;
                    case REACTOR -> Pal.GREEN_4;
                    case BROOD, HIVE -> Pal.TEAL_5;
                    case EMPRESS -> Pal.prism(time * .2);
                    default -> Pal.RED_4;
                };
        double radius =
                e.kind() == EnemyKind.EMPRESS
                        ? 130
                        : e.kind().boss() ? 70 : e.kind() == EnemyKind.JELLY ? 40 : 22;
        lights.point(ex, ey, radius, color, e.state() == Enemy.State.WINDUP ? .8 : .4);
    }

    private void lightSearchBeam(Enemy e, int ex, int ey, int px, int py) {
        if (e.kind() == EnemyKind.SEEKER) {
            // Suchlicht: folgt der Figur, beim Zielen heller und enger
            boolean aiming = e.state() == Enemy.State.WINDUP;
            double angle = Math.atan2(py - 20 - ey, px - ex);
            lights.cone(
                    ex + e.facing() * 3,
                    ey,
                    angle,
                    aiming ? .14 : .24,
                    240,
                    0xFFFFF0C0,
                    aiming ? .95 : .5);
        }
    }
}
