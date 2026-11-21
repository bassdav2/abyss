package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Grafiken der Stationen eines Raums: Beutekapsel, Händlerin, Schrein, Werkbank und Ausgangsschott.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln der jeweiligen Leinwand, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link PropArt} gelöst), Mitspieler {@link SpriteSpec}.
 */
final class StationArt {
    private static final SpriteSpec POD = new SpriteSpec(30, 30, 15, 28);
    private static final SpriteSpec MERCHANT = new SpriteSpec(40, 50, 20, 48);
    private static final SpriteSpec SHRINE = new SpriteSpec(44, 56, 22, 54);
    private static final SpriteSpec BENCH = new SpriteSpec(54, 50, 27, 48);
    private static final SpriteSpec DOOR = new SpriteSpec(30, 72, 15, 71);

    private StationArt() {}

    static Sprite paintPod(boolean open, int frame) {
        var p = POD.canvas();
        p.box(3, 22, 24, 6, Ramps.STEEL_1_3_4);
        p.rect(6, 27, 18, 1, Pal.STEEL_0);
        if (open) {
            p.box(5, 16, 20, 6, Ramps.STEEL_2_4_5);
            p.poly(new double[] {5, 25, 22, 8}, new double[] {16, 16, 6, 6}, Pal.STEEL_3);
            p.lightRect(8, 17, 14, 3, Pal.TEAL_2);
        } else {
            p.sphere(15, 16, 11, 8, Ramps.STEEL_2_4_5_7);
            p.rect(4, 17, 22, 2, Pal.STEEL_2);
            int glow = frame % 2 == 0 ? Pal.TEAL_5 : Pal.TEAL_6;
            p.rect(11, 11, 8, 4, Pal.INK);
            p.lightRect(12, 12, 6, 2, glow);
            for (int x = 7; x < 24; x += 4)
                p.light(x, 18, frame % 4 == (x / 4) % 4 ? Pal.RUST_6 : Pal.RUST_3);
        }
        return POD.finish(p);
    }

    static Sprite paintMerchant(int frame) {
        var p = MERCHANT.canvas();
        int bob = frame >= 2 ? 1 : 0;
        // Kapuzenmantel
        p.poly(new double[] {12, 26, 30, 8}, new double[] {18 + bob, 18 + bob, 48, 48}, 0xFF3A2A40);
        p.poly(
                new double[] {14, 20, 18, 10},
                new double[] {20 + bob, 20 + bob, 48, 48},
                0xFF4E3A56);
        p.sphere(19, 14 + bob, 7, 7, new int[] {0xFF241A2A, 0xFF3A2A40, 0xFF4E3A56, 0xFF6A527A});
        p.ellipse(21, 15 + bob, 4, 4.5, Pal.INK);
        p.light(20, 14 + bob, Pal.RUST_6);
        p.light(23, 14 + bob, Pal.RUST_6);
        // Rucksack voller Kram
        p.box(4, 20 + bob, 10, 16, Ramps.RUST_1_2_3);
        p.rect(5, 17 + bob, 3, 4, Pal.STEEL_4);
        p.rect(9, 16 + bob, 2, 5, Pal.RED_2);
        // Laterne an einem Stab
        p.line(28, 20 + bob, 32, 6, Pal.STEEL_2);
        p.rect(31, 6, 1, 4, Pal.STEEL_2);
        p.box(29, 10, 6, 7, new int[] {Pal.RUST_2, Pal.RUST_3, Pal.RUST_4});
        int flame = frame % 2 == 0 ? 0xFFFFD27A : 0xFFFFB050;
        p.lightRect(30, 12, 4, 3, flame);
        p.light(26, 26 + bob, Pal.STEEL_5);
        return MERCHANT.finish(p);
    }

    static Sprite paintShrine(int frame, boolean spent) {
        var p = SHRINE.canvas();
        p.box(8, 44, 28, 10, new int[] {0xFF1C1420, 0xFF2A1E2E, 0xFF3C2C40});
        p.box(12, 30, 20, 14, new int[] {0xFF1C1420, 0xFF2A1E2E, 0xFF3C2C40});
        p.rect(14, 33, 16, 1, Pal.VIOLET_2);
        for (int i = 0; i < 5; i++) p.px(15 + i * 3, 40, Pal.RUST_4);
        double hover = Math.sin(frame / 4.0 * Math.PI * 2) * 1.5;
        if (!spent) {
            int cy = (int) (18 + hover);
            p.poly(
                    new double[] {22, 28, 22, 16},
                    new double[] {cy - 8, cy, cy + 8, cy},
                    Pal.VIOLET_2);
            p.poly(
                    new double[] {22, 25, 22, 19},
                    new double[] {cy - 5, cy, cy + 5, cy},
                    Pal.VIOLET_4);
            p.light(22, cy, Pal.WHITE);
            p.light(22, cy - 1, Pal.VIOLET_5);
            p.light(21, cy, Pal.VIOLET_5);
        } else {
            p.rect(19, 27, 6, 3, Pal.VIOLET_1);
        }
        for (int s = -1; s <= 1; s += 2) {
            p.rect(22 + s * 17 - 1, 28, 3, 26, 0xFF2A1E2E);
            p.light(22 + s * 17, 26, frame % 2 == 0 ? 0xFFFFD27A : Pal.RUST_6);
        }
        return SHRINE.finish(p);
    }

    static Sprite paintBench(int frame) {
        var p = BENCH.canvas();
        p.box(4, 30, 46, 5, new int[] {Pal.RUST_1, Pal.RUST_2, Pal.RUST_4});
        p.rect(6, 35, 4, 13, Pal.STEEL_2);
        p.rect(44, 35, 4, 13, Pal.STEEL_2);
        p.rect(10, 40, 34, 2, Pal.STEEL_2);
        // Amboss
        p.box(14, 24, 16, 6, Ramps.STEEL_1_3_5);
        p.rect(12, 24, 20, 2, Pal.STEEL_4);
        // Roboterarm
        double a = frame * .25;
        p.box(38, 22, 8, 8, Ramps.STEEL_1_3_4);
        double ex = 36 - Math.cos(a) * 3, ey = 12 + Math.sin(a) * 2;
        p.thick(42, 22, ex, ey, 3, Pal.RUST_4);
        p.thick(ex, ey, 26, 18 + Math.sin(a) * 2, 3, Pal.RUST_4);
        p.rect(24, 18 + (int) (Math.sin(a) * 2), 4, 3, Pal.STEEL_4);
        if (frame % 2 == 0) {
            p.light(25, 23, Pal.WHITE);
            p.light(24, 22, 0xFFBFE8FF);
            p.light(27, 22, 0xFFBFE8FF);
        }
        return BENCH.finish(p);
    }

    static Sprite paintDoor(int open) {
        var p = DOOR.canvas();
        int lift = open * 14;
        p.box(0, 0, 30, 6, Ramps.STEEL_1_3_4);
        p.rect(0, 6, 4, 66, Pal.STEEL_2);
        p.rect(26, 6, 4, 66, Pal.STEEL_1);
        int doorTop = 6, doorBottom = 70 - lift;
        if (doorBottom > doorTop + 2) {
            p.box(4, doorTop, 22, doorBottom - doorTop, Ramps.STEEL_2_3_5);
            for (int y = doorTop + 4; y < doorBottom - 2; y += 10) p.rect(6, y, 18, 1, Pal.STEEL_2);
            for (int y = Math.max(doorTop, doorBottom - 6); y < doorBottom; y++)
                for (int x = 4; x < 26; x++)
                    p.px(x, y, ((x + y) / 2) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        }
        int light = open == 0 ? Pal.RED_4 : Pal.GREEN_4;
        p.light(14, 2, light);
        p.light(15, 2, light);
        return DOOR.finish(p);
    }
}
