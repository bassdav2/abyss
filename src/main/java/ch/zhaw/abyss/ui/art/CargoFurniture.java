package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Lagermöbel eines Raums: Waffenständer, Kisten, Fässer und Torpedogestell; jedes Möbel malt sich
 * an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class CargoFurniture {
    private final List<Prop> props;

    CargoFurniture(RoomCanvas canvas) {
        props = canvas.props();
    }

    int weaponRack(Painter p, int x, Random r) {
        p.box(x, FLOOR - 44, 42, 44, new int[] {Pal.STEEL_0, Pal.STEEL_1, Pal.STEEL_3});
        for (int k = 0; k < 5; k++) {
            int wx = x + 5 + k * 7;
            int len = 26 + r.nextInt(8);
            p.rect(wx, FLOOR - 40, 2, len, Pal.STEEL_5);
            p.rect(wx - 1, FLOOR - 40, 4, 4, k % 2 == 0 ? Pal.RUST_4 : Pal.STEEL_6);
        }
        p.rect(x + 2, FLOOR - 8, 38, 2, Pal.STEEL_4);
        props.add(new Prop(PropKind.BLINK, x + 36, FLOOR - 42, 3, 1, Pal.RED_4));
        return 44;
    }

    int crates(Painter p, int x, Random r) {
        int n = 1 + r.nextInt(3);
        int cx = x;
        for (int i = 0; i < n; i++) {
            int s = 14 + r.nextInt(6);
            int stack = 1 + r.nextInt(2);
            for (int k = 0; k < stack; k++) {
                int y = FLOOR - s * (k + 1);
                int[] c =
                        r.nextBoolean()
                                ? new int[] {Pal.RUST_1, Pal.RUST_2, Pal.RUST_3}
                                : new int[] {0xFF2E3A2A, 0xFF46583E, 0xFF5E7452};
                p.box(cx, y, s, s, c);
                p.line(cx + 1, y + 1, cx + s - 2, y + s - 2, c[0]);
                p.rect(cx + 2, y + s / 2, s - 4, 1, c[0]);
            }
            cx += s + 1;
        }
        return cx - x;
    }

    int barrels(Painter p, int x, Random r) {
        int n = 1 + r.nextInt(3);
        for (int i = 0; i < n; i++) {
            int bx = x + i * 11;
            int color = r.nextInt(3) == 0 ? 0xFF8A2A22 : r.nextBoolean() ? 0xFF3A5A7A : 0xFF6A6A2A;
            int[] c = Pal.ramp(color);
            p.rect(bx, FLOOR - 18, 10, 18, c[1]);
            p.rect(bx + 1, FLOOR - 18, 2, 18, c[2]);
            p.rect(bx + 8, FLOOR - 18, 2, 18, c[0]);
            p.rect(bx, FLOOR - 13, 10, 1, c[0]);
            p.rect(bx, FLOOR - 5, 10, 1, c[0]);
            p.rect(bx + 1, FLOOR - 19, 8, 1, c[3]);
        }
        return n * 11;
    }

    int torpedoRack(Painter p, int x) {
        int w = 70;
        for (int k = 0; k < 3; k++) {
            int y = FLOOR - 12 - k * 13;
            p.rect(x, y + 8, w, 2, Pal.STEEL_2);
            p.rect(x + 4, y, w - 14, 8, Pal.STEEL_4);
            p.rect(x + 4, y, w - 14, 2, Pal.STEEL_5);
            p.rect(x + 4, y + 6, w - 14, 2, Pal.STEEL_3);
            p.ellipse(x + w - 10, y + 4, 4, 4, Pal.RED_2);
            p.px(x + w - 9, y + 2, Pal.RED_4);
            for (int f = 0; f < 3; f++) p.rect(x + 1, y + f * 3, 4, 2, Pal.STEEL_3);
        }
        return w;
    }
}
