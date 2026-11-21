package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.SupplyCrate;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.HashMap;

/**
 * Pixelgrafiken für interaktive Objekte: Kisten, Bergungskapsel, Händlerin, Kapelle, Werkbank,
 * Ausgangsschott, Beute und Geschosse. Einmal gemalt und zwischengespeichert.
 */
public final class PropArt {
    /** Index der hellen Stufe der Kistenrampe. */
    private static final int RAMP_LIGHT = 2;

    /** Erste Spalte der Zündschnur auf der Sprengkiste in Pixeln. */
    private static final int FUSE_FIRST_X = 6;

    /** Spalte, vor der die Zündschnur endet, in Pixeln. */
    private static final int FUSE_END_X = 14;

    private static final SpriteCache<String> CACHE = new SpriteCache<>(new HashMap<>());
    private static final SpriteSpec CRATE = new SpriteSpec(20, 22, 10, 20);
    private static final SpriteSpec SMALL = new SpriteSpec(20, 12, 10, 6);

    private static final Drawing UNKNOWN_SMALL = p -> p.rect(8, 4, 4, 4, Pal.WHITE);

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
        return CACHE.get("pod-" + open + frame, key -> StationArt.pod(open, frame));
    }

    /**
     * @param frame Animationsbild 0 bis 3
     * @return Händlerin mit Laterne
     */
    public static Sprite merchant(int frame) {
        return CACHE.get("merchant-" + frame, key -> StationArt.merchant(frame));
    }

    /**
     * @param frame Animationsbild 0 bis 3
     * @param spent bereits gehandelt
     * @return Altar der Druckkapelle
     */
    public static Sprite shrine(int frame, boolean spent) {
        return CACHE.get("shrine-" + frame + spent, key -> StationArt.shrine(frame, spent));
    }

    /**
     * @param frame Animationsbild 0 bis 3
     * @return Werkbank mit Roboterarm
     */
    public static Sprite workbench(int frame) {
        return CACHE.get("bench-" + frame, key -> StationArt.workbench(frame));
    }

    /**
     * @param open Öffnungsgrad 0 bis 4
     * @return Ausgangsschott
     */
    public static Sprite door(int open) {
        return CACHE.get("door-" + open, key -> StationArt.door(open));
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
            p.rect(5, 3, 3, 17, c[RAMP_LIGHT]);
            p.rect(14, 3, 2, 17, c[0]);
            p.rect(4, 2, 12, 1, Pal.RED_4);
            p.rect(4, 8, 12, 1, c[0]);
            p.rect(4, 15, 12, 1, c[0]);
            for (int x = FUSE_FIRST_X; x < FUSE_END_X; x++)
                p.px(x, 11, (x % 2 == 0) ? Pal.RUST_6 : Pal.INK);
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
        SmallSprite.drawingFor(name, UNKNOWN_SMALL).draw(p);
        return SMALL.finish(p);
    }
}
