package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Labor- und Arbeitsmöbel eines Raums: Kryokapsel, Becken, Labortisch, Pflanzbeet, Kartentisch und
 * Werkbank; jedes Möbel malt sich an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class LabFurniture {
    private final List<Light> lights;
    private final List<Prop> props;

    LabFurniture(RoomCanvas canvas) {
        lights = canvas.lights();
        props = canvas.props();
    }

    int cryoPod(Painter p, int x, Random r) {
        int w = 22, h = 52;
        p.box(x - 1, FLOOR - 6, w + 2, 6, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_5});
        p.rect(x, FLOOR - h, w, h - 6, 0xFF1E3A48);
        for (int y = FLOOR - h; y < FLOOR - 6; y++) {
            p.px(x + 1, y, 0xFFB4E8F4);
            p.px(x + w - 2, y, 0xFF2A5A6A);
        }
        p.ellipse(x + w / 2.0, FLOOR - h / 2.0 - 2, 5, 12, 0xFF2E4A58);
        p.light(x + w / 2 + 1, FLOOR - h / 2 - 10, Pal.TEAL_6);
        for (int k = 0; k < 8; k++) p.px(x + r.nextInt(w), FLOOR - 7 - r.nextInt(8), 0xFFDCF4FA);
        p.rect(x - 1, FLOOR - h - 4, w + 2, 4, Pal.STEEL_4);
        props.add(new Prop(PropKind.TANK, x, FLOOR - h, w, h - 8, 0xFFB4E8F4));
        lights.add(new Light(x + w / 2, FLOOR - h / 2, 40, Pal.TEAL_6, .5, 2));
        return w + 2;
    }

    int tank(Painter p, int x, int liquid, boolean creature) {
        int w = 26, h = 58;
        p.box(x - 2, FLOOR - 8, w + 4, 8, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.box(x - 2, FLOOR - h - 6, w + 4, 6, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect(x, FLOOR - h, w, h - 8, Pal.mix(liquid, Pal.INK, .72));
        for (int y = FLOOR - h; y < FLOOR - 8; y++) {
            p.px(x + 2, y, Pal.mix(liquid, Pal.WHITE, .2));
            p.px(x + w - 3, y, Pal.mix(liquid, Pal.INK, .5));
        }
        if (creature) {
            p.ellipse(x + w / 2.0, FLOOR - h / 2.0 - 4, 6, 8, Pal.mix(liquid, Pal.INK, .45));
            p.light(x + w / 2 + 2, FLOOR - h / 2 - 7, Pal.mix(liquid, Pal.WHITE, .5));
        }
        props.add(new Prop(PropKind.TANK, x, FLOOR - h, w, h - 8, liquid));
        lights.add(new Light(x + w / 2, FLOOR - h / 2, 50, liquid, .55, 2));
        return w + 4;
    }

    int labBench(Painter p, int x, Random r) {
        p.rect(x, FLOOR - 18, 42, 3, Pal.PAPER);
        p.rect(x, FLOOR - 15, 42, 15, Pal.STEEL_3);
        p.rect(x + 20, FLOOR - 15, 1, 15, Pal.STEEL_2);
        for (int i = 0; i < 4; i++) {
            int vx = x + 3 + i * 9;
            int color = new int[] {Pal.GREEN_4, Pal.VIOLET_4, Pal.TEAL_5, Pal.RUST_6}[r.nextInt(4)];
            p.rect(vx, FLOOR - 24, 3, 6, Pal.STEEL_6);
            p.light(vx + 1, FLOOR - 21, color);
            p.light(vx + 1, FLOOR - 20, color);
        }
        return 42;
    }

    int planter(Painter p, int x, Random r) {
        int w = 40;
        p.box(x, FLOOR - 10, w, 10, new int[] {Pal.RUST_1, Pal.RUST_2, Pal.RUST_3});
        p.rect(x + 1, FLOOR - 11, w - 2, 2, 0xFF2A1A10);
        for (int i = 0; i < 9; i++) {
            int sx = x + 3 + i * 4, h = 10 + r.nextInt(16);
            for (int k = 0; k < h; k++) {
                int px = sx + (int) Math.round(Math.sin(k * .5 + i) * 1.2);
                p.px(px, FLOOR - 11 - k, k % 3 == 0 ? Pal.GREEN_4 : Pal.GREEN_3);
                if (k % 4 == 2) p.px(px + 1, FLOOR - 11 - k, Pal.GREEN_2);
            }
            if (r.nextInt(3) == 0) p.light(sx, FLOOR - 11 - h, Pal.VIOLET_4);
        }
        p.rect(x + 2, FLOOR - 58, w - 4, 3, Pal.STEEL_2);
        p.lightRect(x + 4, FLOOR - 55, w - 8, 1, Pal.VIOLET_4);
        lights.add(new Light(x + w / 2, FLOOR - 50, 50, Pal.VIOLET_4, .7, 0));
        return w;
    }

    int mapTable(Painter p, int x) {
        p.rect(x, FLOOR - 20, 48, 4, Pal.RUST_2);
        p.rect(x + 2, FLOOR - 21, 44, 2, Pal.TEAL_1);
        for (int i = 0; i < 6; i++)
            p.light(x + 6 + i * 7, FLOOR - 21, i % 2 == 0 ? Pal.TEAL_5 : Pal.TEAL_3);
        p.rect(x + 8, FLOOR - 16, 4, 16, Pal.STEEL_2);
        p.rect(x + 36, FLOOR - 16, 4, 16, Pal.STEEL_2);
        lights.add(new Light(x + 24, FLOOR - 26, 40, Pal.TEAL_5, .6, 2));
        return 48;
    }

    int workbench(Painter p, int x) {
        p.rect(x, FLOOR - 18, 50, 4, Pal.RUST_2);
        p.rect(x, FLOOR - 18, 50, 1, Pal.RUST_3);
        p.rect(x + 2, FLOOR - 14, 3, 14, Pal.STEEL_2);
        p.rect(x + 45, FLOOR - 14, 3, 14, Pal.STEEL_2);
        p.rect(x, FLOOR - 64, 50, 32, 0xFF3A2A1E);
        for (int y = FLOOR - 62; y < FLOOR - 34; y += 4)
            for (int xx = x + 2; xx < x + 48; xx += 4) p.px(xx, y, 0xFF2A1C14);
        p.line(x + 6, FLOOR - 58, x + 6, FLOOR - 44, Pal.STEEL_5);
        p.rect(x + 4, FLOOR - 58, 5, 2, Pal.STEEL_5);
        p.line(x + 16, FLOOR - 60, x + 22, FLOOR - 42, Pal.STEEL_6);
        p.rect(x + 30, FLOOR - 56, 12, 3, Pal.RED_2);
        p.rect(x + 36, FLOOR - 53, 2, 10, Pal.STEEL_4);
        p.rect(x + 8, FLOOR - 24, 12, 6, Pal.STEEL_4);
        return 50;
    }
}
