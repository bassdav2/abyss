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
    private final LightMap lights;
    private final Frame emissive;
    private final PowerSupply supply;
    private final Effects fx;

    SceneLighting(LightMap lights, Frame emissive, PowerSupply supply, Effects fx) {
        this.lights = lights;
        this.emissive = emissive;
        this.supply = supply;
        this.fx = fx;
    }

    void lightRoom(GameRun run, RoomArt room, int camX, boolean calm, double time) {
        double ambient =
                room.ambientLevel() + (run.phase() == GameRun.Phase.ROOM_CLEARED ? .06 : 0);
        if (run.room().kind() == RoomPlan.Kind.BOSS || run.room().kind() == RoomPlan.Kind.BRIDGE)
            ambient -= .04;
        double t = calm ? 0 : time;
        boolean alarm =
                run.room().condition() == RoomCondition.ALARM
                        && run.phase() == GameRun.Phase.RUNNING;
        double lit = supply.level(t, calm);
        ambient *= .3 + .7 * lit;
        // Tintenwolke: fast alles Licht erlischt, nur Köder und Stirnlampe bleiben.
        double ink = run.ink();
        ambient *= 1 - .85 * ink;
        lit *= 1 - .9 * ink;
        int ambientColor = room.ambient();
        if (alarm) ambientColor = Pal.mix(ambientColor, 0xFFFF2A1A, .3 + .15 * Math.sin(t * 5));
        lights.ambient(ambientColor, ambient);
        lightLamps(room, camX, t, alarm, lit);
        lightWindows(room, camX, lit);
    }

    private void lightLamps(RoomArt room, int camX, double t, boolean alarm, double lit) {
        var roomLights = room.lights();
        for (int i = 0; i < roomLights.size(); i++) {
            var l = roomLights.get(i);
            int x = l.x() - camX;
            if (x < -l.radius() || x > WIDTH_PX + l.radius()) continue;
            if (lit < 1 && i % 3 == 0)
                lights.point(
                        x,
                        l.y(),
                        l.radius() * .6,
                        0xFFFF3A2A,
                        .45 * (1 - lit) * (.8 + .2 * Math.sin(t * 3 + i)));
            if (alarm && l.y() < 45 && i % 2 == 0) {
                double angle = t * 4.5 + i * 1.3;
                lights.cone(x, l.y() + 3, angle, .34, 170, 0xFFFF3020, .85);
                lights.point(x, l.y() + 3, 16, 0xFFFF3020, .9);
                emissive.glow(x, l.y() + 3, 2, Pal.RED_4, 1);
            }
            double intensity = l.intensity() * lit;
            switch (l.flicker()) {
                case 1 -> intensity *= .88 + .12 * Math.sin(t * 17 + l.x());
                case 2 -> intensity *= .7 + .3 * Math.sin(t * 2.2 + l.x());
                case 3 ->
                        intensity *=
                                (Math.sin(t * 23 + l.x()) > .2 || Math.sin(t * 3.1 + l.x()) > .6)
                                        ? 1
                                        : .15;
                default -> {}
            }
            lights.point(x, l.y(), l.radius(), l.color(), intensity);
            if (l.y() < 45)
                lights.cone(
                        x, l.y(), Math.PI / 2, .6, l.radius() * 1.6, l.color(), intensity * .45);
        }
    }

    private void lightWindows(RoomArt room, int camX, double lit) {
        for (var w : room.windows()) {
            int x = w.x() - camX;
            if (x + w.w() < -40 || x > WIDTH_PX + 40) continue;
            lights.point(
                    x + w.w() / 2.0,
                    w.y() + w.h() / 2.0,
                    Math.max(w.w(), w.h()) * 1.1,
                    0xFF4A9AB8,
                    .35 * (.6 + .4 * lit));
            lights.shaft(
                    x + w.w() * .2 + 8,
                    w.y() + w.h(),
                    w.w() * .6,
                    RoomArt.FLOOR - w.y() - w.h(),
                    0xFF5AA8C8,
                    .16);
        }
    }

    void lightRewardAndEffects(GameRun run, int camX) {
        if (run.phase() == GameRun.Phase.ROOM_CLEARED && run.rewardAvailable())
            lights.point(
                    toPixels(run.layout().rewardX()) - camX,
                    RoomArt.FLOOR - 16,
                    40,
                    Pal.TEAL_5,
                    .5);
        fx.light(lights, camX);
    }
}
