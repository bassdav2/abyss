package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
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
    private final LightMap lights;
    private final MachinePainter machines;

    ActorLights(LightMap lights, MachinePainter machines) {
        this.lights = lights;
        this.machines = machines;
    }

    void light(GameRun run, int camX, double time) {
        var p = run.player();
        int px = toPixels(p.x()) - camX, py = toPixels(p.y());
        lightPlayer(p, px, py);
        lightEnemies(run, camX, time, px, py);
        machines.light(run, lights, camX);
        lightProjectiles(run, camX, time);
        lightHazards(run, camX, time);
        lightBeams(run, camX);
    }

    private void lightPlayer(Player p, int px, int py) {
        lights.point(px, py - 18, 72, 0xFFFFE0B0, .5);
        double headY = py - 32;
        lights.cone(
                px + p.facing() * 4,
                headY,
                p.facing() > 0 ? .08 : Math.PI - .08,
                .42,
                150,
                0xFFFFE6C0,
                .75);
        if (p.shieldTime() > 0) lights.point(px, py - 17, 40, Pal.TEAL_5, .6);
    }

    private void lightEnemies(GameRun run, int camX, double time, int px, int py) {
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

    private void lightProjectiles(GameRun run, int camX, double time) {
        int shotLights = 0;
        for (var q : run.projectiles()) {
            int sx = toPixels(q.x()) - camX;
            if (sx < -30 || sx > WIDTH_PX + 30 || ++shotLights > 160) continue;
            int color =
                    switch (q.kind()) {
                        case ARC, DRONE_SHOT, CRYO, BLADE -> Pal.TEAL_5;
                        case ACID, GLOB -> Pal.GREEN_4;
                        case AFTERIMAGE, PLASMA -> Pal.VIOLET_4;
                        case PRISM -> Pal.prism(q.hue() + time * .15);
                        case LANCE -> BeamPainter.lanceColor(q.style(), q.hue());
                        case SHOCKWAVE -> q.friendly() ? Pal.TEAL_5 : Pal.RUST_5;
                        default -> Pal.RUST_6;
                    };
            lights.point(
                    toPixels(q.x()) - camX,
                    toPixels(q.y()),
                    q.kind() == Projectile.Kind.ARC ? 50 : 24,
                    color,
                    .6);
        }
    }

    private void lightHazards(GameRun run, int camX, double time) {
        for (var h : run.hazards()) {
            if (h.kind() == Hazard.Kind.ELECTRIC && h.active())
                lights.point(
                        toPixels(h.x()) - camX,
                        RoomArt.FLOOR - 6,
                        50,
                        Pal.TEAL_5,
                        .7 + .3 * Math.sin(time * 30));
            if (h.kind() == Hazard.Kind.FIRE || h.kind() == Hazard.Kind.ACID)
                lights.point(
                        toPixels(h.x()) - camX,
                        RoomArt.FLOOR - 6,
                        40,
                        h.kind() == Hazard.Kind.FIRE ? Pal.RUST_5 : Pal.GREEN_4,
                        .5);
        }
    }

    private void lightBeams(GameRun run, int camX) {
        for (var beam : run.beams())
            if (beam.live())
                for (int i = 1; i <= 4; i++) {
                    double along = i / 5.0;
                    lights.point(
                            toPixels(beam.x1() + (beam.x2() - beam.x1()) * along) - camX,
                            toPixels(beam.y1() + (beam.y2() - beam.y1()) * along),
                            40,
                            Pal.prism(beam.hue()),
                            .5);
                }
    }
}
