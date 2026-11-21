package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;
import ch.zhaw.abyss.ui.art.RoomArt.Window;

import java.util.List;

/**
 * Schaustücke eines Raumthemas: Reaktorkern, geborstenes Becken, Warnleuchte und Steuerrad; jedes
 * steht genau einmal im Raum seines Themas.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class Centerpieces {
    private final List<Light> lights;
    private final List<Prop> props;
    private final List<Window> windows;

    Centerpieces(RoomCanvas canvas) {
        lights = canvas.lights();
        props = canvas.props();
        windows = canvas.windows();
    }

    void reactorCore(Painter p, int x) {
        p.box(x - 6, FLOOR - 20, 52, 20, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        p.box(x - 6, 36, 52, 16, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        p.rect(x, 52, 40, FLOOR - 72, Pal.GREEN_0);
        for (int y = 52; y < FLOOR - 20; y += 10) p.rect(x, y, 40, 2, Pal.STEEL_2);
        props.add(new Prop(PropKind.CORE, x, 52, 40, FLOOR - 72, Pal.GREEN_4));
        lights.add(new Light(x + 20, 110, 150, Pal.GREEN_4, 1.1, 2));
    }

    void brokenTank(Painter p, int x) {
        int w = 72, h = 120;
        p.box(x - 4, FLOOR - 10, w + 8, 10, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.box(x - 4, FLOOR - h - 10, w + 8, 10, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect(x, FLOOR - h, w, h - 10, 0);
        for (int y = FLOOR - h; y < FLOOR - 10; y++) {
            p.px(x, y, Pal.TEAL_3);
            p.px(x + w - 1, y, Pal.TEAL_2);
        }
        int[][] shards = {{8, 30}, {20, 18}, {44, 40}, {60, 22}};
        for (int[] s : shards)
            p.line(x + s[0], FLOOR - h + s[1], x + s[0] + 6, FLOOR - h + s[1] + 14, Pal.TEAL_5);
        windows.add(new Window(x, FLOOR - h, w, h - 10));
    }

    void beacon(Painter p, int x, int y) {
        p.rect(x - 3, y - 2, 7, 3, Pal.STEEL_2);
        p.ellipse(x + .5, y + 3, 3, 3, Pal.RED_1);
        props.add(new Prop(PropKind.BEACON, x - 2, y, 5, 6, Pal.RED_4));
        lights.add(new Light(x, y + 3, 70, Pal.RED_4, .9, 2));
    }

    void helm(Painter p, int x) {
        p.rect(x - 2, FLOOR - 30, 5, 30, Pal.RUST_2);
        for (int k = 0; k < 48; k++) {
            double a = k * Math.PI / 24;
            p.px(
                    (int) Math.round(x + Math.cos(a) * 9),
                    (int) Math.round(FLOOR - 34 + Math.sin(a) * 9),
                    Pal.RUST_3);
        }
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            p.line(
                    x,
                    FLOOR - 34,
                    (int) Math.round(x + Math.cos(a) * 12),
                    (int) Math.round(FLOOR - 34 + Math.sin(a) * 12),
                    Pal.RUST_4);
        }
        p.ellipse(x, FLOOR - 34, 2, 2, Pal.RUST_5);
    }
}
