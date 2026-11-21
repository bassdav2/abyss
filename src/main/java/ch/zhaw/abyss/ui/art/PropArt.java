package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.SupplyCrate;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.HashMap;

/**
 * Pixelgrafiken für interaktive Objekte: Kisten, Bergungskapsel, Händlerin, Kapelle, Werkbank,
 * Ausgangsschott, Beute und Geschosse. Einmal gemalt und zwischengespeichert.
 */
public final class PropArt {
    private static final SpriteCache<String> CACHE = new SpriteCache<>(new HashMap<>());
    private static final SpriteSpec CRATE = new SpriteSpec(20, 22, 10, 20);
    private static final SpriteSpec SMALL = new SpriteSpec(20, 12, 10, 6);

    private PropArt() {}

    /**
     * @param kind Kisteninhalt
     * @return Kistengrafik, Anker unten Mitte
     */
    public static Sprite crate(SupplyCrate.Kind kind) {
        return CACHE.get("crate-" + kind, key -> paintCrate(kind));
    }

    /**
     * @param open geöffnet
     * @param frame Animationsbild 0 bis 3
     * @return Bergungskapsel
     */
    public static Sprite pod(boolean open, int frame) {
        return CACHE.get("pod-" + open + frame, key -> StationArt.paintPod(open, frame));
    }

    /**
     * @param frame Animationsbild 0 bis 3
     * @return Händlerin mit Laterne
     */
    public static Sprite merchant(int frame) {
        return CACHE.get("merchant-" + frame, key -> StationArt.paintMerchant(frame));
    }

    /**
     * @param frame Animationsbild 0 bis 3
     * @param spent bereits gehandelt
     * @return Altar der Druckkapelle
     */
    public static Sprite shrine(int frame, boolean spent) {
        return CACHE.get("shrine-" + frame + spent, key -> StationArt.paintShrine(frame, spent));
    }

    /**
     * @param frame Animationsbild 0 bis 3
     * @return Werkbank mit Roboterarm
     */
    public static Sprite workbench(int frame) {
        return CACHE.get("bench-" + frame, key -> StationArt.paintBench(frame));
    }

    /**
     * @param open Öffnungsgrad 0 bis 4
     * @return Ausgangsschott
     */
    public static Sprite door(int open) {
        return CACHE.get("door-" + open, key -> StationArt.paintDoor(open));
    }

    /**
     * @param name {@code scrap0}, {@code scrap1}, {@code health}, {@code energy}, {@code core},
     *     {@code harpoon}, {@code eharpoon}, {@code torpedo}, {@code mine}, {@code cryo}, {@code
     *     drone0}, {@code drone1}
     * @return kleine Grafik, Anker in der Mitte
     */
    public static Sprite small(String name) {
        return CACHE.get("small-" + name, key -> paintSmall(name));
    }

    private static Sprite paintCrate(SupplyCrate.Kind kind) {
        var p = CRATE.canvas();
        if (kind == SupplyCrate.Kind.EXPLOSIVE) {
            int[] c = {Pal.RED_1, Pal.RED_2, Pal.RED_3};
            p.rect(4, 3, 12, 17, c[1]);
            p.rect(5, 3, 3, 17, c[2]);
            p.rect(14, 3, 2, 17, c[0]);
            p.rect(4, 2, 12, 1, Pal.RED_4);
            p.rect(4, 8, 12, 1, c[0]);
            p.rect(4, 15, 12, 1, c[0]);
            for (int x = 6; x < 14; x++) p.px(x, 11, (x % 2 == 0) ? Pal.RUST_6 : Pal.INK);
            p.light(9, 5, Pal.RUST_6);
        } else {
            int[] c = Ramps.RUST_1_2_3;
            p.box(2, 5, 16, 15, c);
            p.rect(2, 11, 16, 2, Pal.STEEL_2);
            p.rect(9, 5, 2, 15, Pal.STEEL_2);
            int color =
                    switch (kind) {
                        case REPAIR -> Pal.GREEN_4;
                        case ENERGY -> Pal.TEAL_5;
                        default -> Pal.RUST_6;
                    };
            p.rect(4, 7, 4, 3, Pal.INK);
            p.light(5, 8, color);
            p.light(6, 8, color);
            p.px(3, 6, Pal.RUST_4);
        }
        return CRATE.finish(p);
    }

    private static Sprite paintSmall(String name) {
        var p = SMALL.canvas();
        switch (name) {
            case "scrap0", "scrap1" -> {
                boolean turn = name.endsWith("1");
                p.ellipse(10, 6, 3, 3, Pal.RUST_4);
                if (turn) {
                    p.px(10, 2, Pal.RUST_5);
                    p.px(10, 10, Pal.RUST_3);
                    p.px(6, 6, Pal.RUST_3);
                    p.px(14, 6, Pal.RUST_5);
                } else {
                    p.px(7, 3, Pal.RUST_5);
                    p.px(13, 3, Pal.RUST_5);
                    p.px(7, 9, Pal.RUST_3);
                    p.px(13, 9, Pal.RUST_3);
                }
                p.px(10, 6, Pal.INK);
                p.light(9, 5, Pal.RUST_7);
            }
            case "health" -> {
                p.lightRect(9, 3, 2, 6, Pal.GREEN_5);
                p.lightRect(7, 5, 6, 2, Pal.GREEN_5);
                p.px(10, 4, Pal.WHITE);
            }
            case "energy" -> {
                int[][] pts = {
                    {11, 2}, {10, 3}, {9, 4}, {8, 5}, {10, 5}, {11, 5}, {10, 6}, {9, 7}, {8, 8}
                };
                for (int[] pt : pts) p.light(pt[0], pt[1], Pal.TEAL_5);
            }
            case "core" -> {
                p.poly(new double[] {10, 14, 10, 6}, new double[] {1, 6, 11, 6}, Pal.TEAL_3);
                p.light(10, 4, Pal.TEAL_6);
                p.light(10, 5, Pal.WHITE);
                p.light(9, 6, Pal.TEAL_5);
            }
            case "harpoon" -> {
                p.rect(2, 5, 13, 1, Pal.STEEL_5);
                p.rect(2, 6, 13, 1, Pal.STEEL_3);
                p.poly(new double[] {14, 19, 14}, new double[] {3, 6, 9}, Pal.STEEL_7);
                p.rect(1, 4, 2, 4, Pal.RUST_4);
            }
            case "eharpoon" -> {
                p.rect(1, 5, 14, 2, Pal.RUST_2);
                p.poly(new double[] {14, 19, 14}, new double[] {2, 6, 10}, Pal.RED_3);
                p.light(17, 6, Pal.RED_4);
            }
            case "torpedo" -> {
                p.rect(4, 4, 11, 4, Pal.STEEL_5);
                p.rect(4, 4, 11, 1, Pal.STEEL_7);
                p.ellipse(15, 6, 2.5, 2, Pal.RED_3);
                p.rect(2, 3, 2, 6, Pal.STEEL_3);
                p.light(16, 5, Pal.RED_4);
            }
            case "mine" -> {
                p.sphere(10, 7, 4, 3.5, Ramps.STEEL_1_2_4_5);
                p.px(6, 4, Pal.STEEL_4);
                p.px(14, 4, Pal.STEEL_4);
                p.px(10, 2, Pal.STEEL_4);
            }
            case "cryo" -> {
                p.sphere(
                        10, 6, 3.5, 3.5, new int[] {0xFF2A5A8A, 0xFF4A8ACF, 0xFF8AC0F0, Pal.WHITE});
                p.light(10, 6, Pal.TEAL_6);
            }
            case "drone0", "drone1" -> {
                boolean wide = name.endsWith("0");
                p.rect(wide ? 4 : 7, 1, wide ? 12 : 6, 1, Pal.STEEL_6);
                p.rect(9, 2, 2, 2, Pal.STEEL_3);
                p.sphere(10, 7, 4, 3.5, new int[] {Pal.RUST_2, Pal.RUST_4, Pal.RUST_5, Pal.RUST_7});
                p.light(12, 7, Pal.TEAL_5);
                p.light(13, 7, Pal.TEAL_6);
            }
            default -> p.rect(8, 4, 4, 4, Pal.WHITE);
        }
        return SMALL.finish(p);
    }
}
