package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Trägt die Raumlampen in die Lichtkarte ein: Notlicht bei schwachem Strom, Drehlicht im Alarm,
 * Flackern je Lampe und der Lichtkegel der Deckenlampen. Zieht keinen Zufall; die Stelle in der
 * Lichtfolge bestimmt {@link SceneLighting}.
 *
 * <p>Muster: Pure Fabrication (aus {@link SceneLighting} gelöst).
 */
final class RoomLampLights {
    private final LightMap lights;
    private final Frame emissive;

    RoomLampLights(LightMap lights, Frame emissive) {
        this.lights = lights;
        this.emissive = emissive;
    }

    void light(RoomArt room, int camX, double t, boolean alarm, double lit) {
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
}
