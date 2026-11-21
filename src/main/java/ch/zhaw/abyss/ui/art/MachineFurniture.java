package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Maschinen eines Raums: Kessel, Generator, Rechnerschrank, Turbine, Pumpe und Konsole; jedes Möbel
 * malt sich an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class MachineFurniture {
    private final RoomScheme scheme;
    private final List<Light> lights;
    private final List<Prop> props;

    MachineFurniture(RoomCanvas canvas) {
        scheme = canvas.scheme();
        lights = canvas.lights();
        props = canvas.props();
    }

    int boiler(Painter p, int x) {
        int w = 34, h = 58;
        p.rect(x, FLOOR - h, w, h, Pal.RUST_2);
        for (int y = FLOOR - h; y < FLOOR; y++) {
            p.px(x + 2, y, Pal.RUST_4);
            p.px(x + 3, y, Pal.RUST_3);
            p.px(x + w - 3, y, Pal.RUST_1);
        }
        for (int y = FLOOR - h + 6; y < FLOOR; y += 12)
            for (int k = 3; k < w - 2; k += 5) p.px(x + k, y, Pal.RUST_5);
        p.ellipse(x + w / 2.0, FLOOR - h + 16, 6, 6, Pal.PAPER);
        p.line(x + w / 2, FLOOR - h + 16, x + w / 2 + 3, FLOOR - h + 13, Pal.RED_2);
        p.rect(x + 9, FLOOR - 14, 16, 10, Pal.INK);
        p.light(x + 12, FLOOR - 8, Pal.RUST_6);
        p.light(x + 17, FLOOR - 7, Pal.RUST_5);
        p.light(x + 21, FLOOR - 8, Pal.RUST_6);
        p.rect(x + w / 2 - 3, 26, 6, FLOOR - h - 26, scheme.pipe()[1]);
        props.add(new Prop(PropKind.STEAM, x + w - 6, FLOOR - h - 16, 4, 30, Pal.STEEL_6));
        lights.add(new Light(x + w / 2, FLOOR - 10, 36, Pal.RUST_5, .6, 2));
        return w + 2;
    }

    int generator(Painter p, int x) {
        p.box(x, FLOOR - 14, 42, 14, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        for (int k = 0; k < 2; k++) {
            int cx = x + 5 + k * 18;
            p.rect(cx, FLOOR - 46, 14, 32, Pal.RUST_2);
            for (int y = FLOOR - 44; y < FLOOR - 16; y += 2)
                p.rect(cx + 1, y, 12, 1, y % 4 == 0 ? Pal.RUST_4 : Pal.RUST_5);
            p.rect(cx + 5, FLOOR - 52, 4, 6, Pal.STEEL_5);
        }
        props.add(new Prop(PropKind.BLINK, x + 3, FLOOR - 8, 36, 1, Pal.TEAL_5));
        lights.add(new Light(x + 21, FLOOR - 50, 40, Pal.TEAL_5, .5, 3));
        return 44;
    }

    int serverRack(Painter p, int x, Random r) {
        int n = 1 + r.nextInt(3);
        for (int i = 0; i < n; i++) {
            int rx = x + i * 21;
            p.box(rx, FLOOR - 62, 20, 62, new int[] {0xFF0C1016, 0xFF1A2230, 0xFF2E3A4C});
            for (int y = FLOOR - 58; y < FLOOR - 4; y += 6) {
                p.rect(rx + 2, y, 16, 4, 0xFF10161E);
                props.add(
                        new Prop(
                                PropKind.BLINK,
                                rx + 3,
                                y + 1,
                                12,
                                1,
                                r.nextInt(4) == 0 ? Pal.RUST_6 : Pal.TEAL_5));
            }
        }
        lights.add(new Light(x + n * 10, FLOOR - 30, 34, Pal.TEAL_4, .35, 1));
        return n * 21;
    }

    int turbine(Painter p, int x, Random r) {
        int radius = 18 + r.nextInt(6);
        int cx = x + radius + 2, cy = FLOOR - radius - 6;
        p.rect(cx - radius, FLOOR - 8, radius * 2, 8, Pal.STEEL_2);
        p.ellipse(cx, cy, radius + 3, radius + 3, scheme.pipe()[1]);
        p.ellipse(cx, cy, radius + 1, radius + 1, scheme.pipe()[0]);
        p.ellipse(cx, cy, radius, radius, Pal.INK);
        props.add(
                new Prop(
                        PropKind.FAN,
                        cx - radius,
                        cy - radius,
                        radius * 2,
                        radius * 2,
                        scheme.pipe()[3]));
        return radius * 2 + 4;
    }

    int pump(Painter p, int x) {
        p.box(
                x,
                FLOOR - 26,
                22,
                26,
                new int[] {scheme.pipe()[0], scheme.pipe()[1], scheme.pipe()[3]});
        p.rect(x + 4, FLOOR - 40, 5, 14, scheme.pipe()[1]);
        p.rect(x + 4, FLOOR - 40, 1, 14, scheme.pipe()[3]);
        p.ellipse(x + 15, FLOOR - 16, 4, 4, Pal.PAPER);
        p.line(x + 15, FLOOR - 16, x + 17, FLOOR - 19, Pal.RED_2);
        props.add(new Prop(PropKind.BLINK, x + 3, FLOOR - 8, 6, 2, Pal.GREEN_4));
        props.add(new Prop(PropKind.STEAM, x + 6, FLOOR - 44, 4, 30, Pal.STEEL_6));
        return 24;
    }

    int console(Painter p, int x, int screen) {
        p.box(x, FLOOR - 22, 30, 22, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        p.poly(
                new double[] {x, x + 30, x + 26, x + 4},
                new double[] {FLOOR - 22, FLOOR - 22, FLOOR - 26, FLOOR - 26},
                Pal.STEEL_3);
        p.rect(x + 3, FLOOR - 44, 24, 16, Pal.STEEL_2);
        p.rect(x + 5, FLOOR - 42, 20, 12, Pal.INK);
        props.add(new Prop(PropKind.SCREEN, x + 5, FLOOR - 42, 20, 12, screen));
        props.add(new Prop(PropKind.BLINK, x + 4, FLOOR - 20, 22, 3, screen));
        lights.add(new Light(x + 15, FLOOR - 36, 34, screen, .5, 1));
        return 30;
    }
}
