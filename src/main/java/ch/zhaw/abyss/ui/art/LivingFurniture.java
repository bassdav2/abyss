package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Wohnmöbel eines Raums: Herd, Waschmaschine, Regal, Spinde, Koje, Tisch, Krankenbett, Laterne,
 * Kerzen und Bank; jedes Möbel malt sich an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class LivingFurniture {
    private final List<Light> lights;
    private final List<Prop> props;

    LivingFurniture(RoomCanvas canvas) {
        lights = canvas.lights();
        props = canvas.props();
    }

    int stove(Painter p, int x) {
        p.box(x, FLOOR - 18, 36, 18, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_5});
        p.rect(x + 2, FLOOR - 12, 32, 8, Pal.STEEL_2);
        p.rect(x + 4, FLOOR - 10, 12, 5, Pal.INK);
        props.add(new Prop(PropKind.BLINK, x + 5, FLOOR - 8, 9, 1, Pal.RUST_5));
        for (int k = 0; k < 2; k++) {
            int px = x + 5 + k * 16;
            p.rect(px, FLOOR - 26, 12, 8, k == 0 ? Pal.STEEL_4 : Pal.RUST_3);
            p.rect(px - 1, FLOOR - 27, 14, 2, k == 0 ? Pal.STEEL_6 : Pal.RUST_4);
            props.add(new Prop(PropKind.STEAM, px + 4, FLOOR - 44, 4, 16, Pal.STEEL_6));
        }
        p.rect(x - 2, FLOOR - 62, 40, 6, Pal.STEEL_3);
        p.rect(x + 14, FLOOR - 80, 8, 18, Pal.STEEL_2);
        lights.add(new Light(x + 18, FLOOR - 14, 26, Pal.RUST_5, .4, 1));
        return 38;
    }

    int washer(Painter p, int x) {
        int[] shell = {0xFF6E7278, 0xFF9CA2A8, 0xFFC4C8CC};
        p.box(x, FLOOR - 28, 26, 28, shell);
        p.rect(x + 2, FLOOR - 26, 22, 3, 0xFF5A5E64);
        p.light(x + 20, FLOOR - 25, Pal.GREEN_4);
        p.ellipse(x + 13, FLOOR - 12, 9, 9, Pal.STEEL_2);
        p.ellipse(x + 13, FLOOR - 12, 7, 7, 0xFF16303A);
        props.add(new Prop(PropKind.FAN, x + 7, FLOOR - 18, 12, 12, 0xFF6FB8D0));
        return 28;
    }

    int shelf(Painter p, int x, Random r) {
        int w = 28, h = 46;
        p.rect(x, FLOOR - h, 2, h, Pal.STEEL_2);
        p.rect(x + w - 2, FLOOR - h, 2, h, Pal.STEEL_2);
        for (int y = FLOOR - h + 4; y < FLOOR; y += 14) {
            p.rect(x, y, w, 2, Pal.STEEL_3);
            for (int i = x + 3; i < x + w - 4; i += 5 + r.nextInt(3)) {
                int bh = 5 + r.nextInt(6);
                int color =
                        new int[] {Pal.RUST_3, Pal.TEAL_2, Pal.STEEL_4, Pal.RED_2, Pal.GREEN_2}
                                [r.nextInt(5)];
                p.rect(i, y - bh, 4, bh, color);
                p.px(i, y - bh, Pal.shade(color, 1.4));
            }
        }
        return w;
    }

    int locker(Painter p, int x, Random r) {
        int n = 2 + r.nextInt(2);
        for (int i = 0; i < n; i++) {
            int lx = x + i * 11;
            p.box(lx, FLOOR - 40, 10, 40, new int[] {Pal.STEEL_2, Pal.STEEL_3, Pal.STEEL_4});
            for (int k = 0; k < 3; k++) p.rect(lx + 2, FLOOR - 36 + k * 2, 6, 1, Pal.STEEL_1);
            p.px(lx + 7, FLOOR - 22, Pal.STEEL_6);
        }
        return n * 11;
    }

    int bunk(Painter p, int x) {
        int w = 44;
        p.rect(x, FLOOR - 44, 2, 44, Pal.STEEL_2);
        p.rect(x + w - 2, FLOOR - 44, 2, 44, Pal.STEEL_2);
        for (int y : new int[] {FLOOR - 40, FLOOR - 16}) {
            p.rect(x, y, w, 3, Pal.STEEL_3);
            p.rect(x + 2, y - 4, w - 4, 4, 0xFF5A5A6A);
            p.rect(x + 2, y - 4, w - 4, 1, 0xFF7A7A8A);
            p.rect(x + 3, y - 6, 9, 3, Pal.PAPER);
        }
        return w;
    }

    int table(Painter p, int x) {
        int w = 40;
        p.rect(x, FLOOR - 16, w, 3, Pal.RUST_2);
        p.rect(x, FLOOR - 16, w, 1, Pal.RUST_3);
        p.rect(x + 3, FLOOR - 13, 2, 13, Pal.STEEL_2);
        p.rect(x + w - 5, FLOOR - 13, 2, 13, Pal.STEEL_2);
        p.rect(x + 8, FLOOR - 19, 4, 3, Pal.STEEL_5);
        p.rect(x + 24, FLOOR - 18, 3, 2, Pal.PAPER);
        p.rect(x - 4, FLOOR - 8, 8, 2, Pal.RUST_1);
        p.rect(x + w - 4, FLOOR - 8, 8, 2, Pal.RUST_1);
        return w + 4;
    }

    int medBed(Painter p, int x) {
        p.rect(x, FLOOR - 14, 40, 3, Pal.STEEL_5);
        p.rect(x + 2, FLOOR - 17, 36, 3, Pal.BONE);
        p.rect(x + 2, FLOOR - 19, 8, 2, Pal.PAPER);
        p.rect(x + 3, FLOOR - 11, 2, 11, Pal.STEEL_3);
        p.rect(x + 35, FLOOR - 11, 2, 11, Pal.STEEL_3);
        p.rect(x + 44, FLOOR - 40, 1, 40, Pal.STEEL_4);
        p.rect(x + 41, FLOOR - 40, 7, 6, 0xFFAA2A2A);
        p.rect(x + 43, FLOOR - 39, 3, 1, Pal.BONE);
        p.rect(x + 44, FLOOR - 40, 1, 3, Pal.BONE);
        return 50;
    }

    int lantern(Painter p, int x) {
        p.rect(x + 4, 26, 1, 70, Pal.STEEL_2);
        p.rect(x, 96, 9, 10, Pal.RUST_2);
        p.lightRect(x + 2, 98, 5, 6, 0xFFFFB050);
        lights.add(new Light(x + 4, 100, 60, 0xFFFFA040, .9, 1));
        return 12;
    }

    int candles(Painter p, int x, Random r) {
        int n = 3 + r.nextInt(4);
        for (int i = 0; i < n; i++) {
            int cx = x + i * 5, h = 4 + r.nextInt(8);
            p.rect(cx, FLOOR - h, 3, h, Pal.PAPER);
            p.light(cx + 1, FLOOR - h - 2, 0xFFFFD27A);
            p.light(cx + 1, FLOOR - h - 1, Pal.RUST_6);
            props.add(new Prop(PropKind.CANDLE, cx + 1, FLOOR - h - 2, 1, 2, 0xFFFFC060));
        }
        lights.add(new Light(x + n * 2, FLOOR - 10, 45, 0xFFFFB050, .7, 1));
        return n * 5;
    }

    int pew(Painter p, int x) {
        p.rect(x, FLOOR - 12, 36, 3, Pal.RUST_1);
        p.rect(x, FLOOR - 24, 3, 24, Pal.RUST_1);
        p.rect(x + 3, FLOOR - 9, 2, 9, Pal.RUST_0);
        p.rect(x + 31, FLOOR - 9, 2, 9, Pal.RUST_0);
        return 36;
    }
}
