package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.SupplyCrate;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.HashMap;

/**
 * Liefert die Pixelgrafiken der interaktiven Objekte: Kisten, Beutekapsel, Händlerin, Schrein,
 * Werkbank, Ausgangsschott, Beute und Geschosse, jede einmal gemalt und danach zwischengespeichert.
 *
 * <p>Nicht zuständig für die Zeichnungen der Stationen ({@link StationArt}) und der kleinen
 * Grafiken ({@link SmallSprite}).
 *
 * <p>Zeichnungsdaten: Kiste 20 x 22 Pixel, Ursprung oben links.
 *
 * <p>Muster: Fassade (vor {@link StationArt} und {@link SmallSprite}; die Kiste malt sie selbst),
 * Mitspieler {@link SpriteCache}, {@link SpriteSpec}.
 */
public final class PropArt {
    /** Index der hellen Stufe der Kistenrampe. */
    private static final int RAMP_LIGHT = 2;

    /** Erste Spalte der Zündschnur auf der Sprengkiste in Pixeln. */
    private static final int FUSE_FIRST_X = 6;

    /** Spalte, vor der die Zündschnur endet, in Pixeln. */
    private static final int FUSE_END_X = 14;

    /** Gemalte Grafiken je Schlüssel aus Grafikname und Zustand, etwa {@code "door-4"}. */
    private static final SpriteCache<String> CACHE = new SpriteCache<>(new HashMap<>());

    /** Leinwand der Kisten: 20 x 22 Pixel, Anker unten Mitte (10, 20). */
    private static final SpriteSpec CRATE = new SpriteSpec(20, 22, 10, 20);

    /** Leinwand der kleinen Grafiken: 20 x 12 Pixel, Anker in der Mitte (10, 6). */
    private static final SpriteSpec SMALL = new SpriteSpec(20, 12, 10, 6);

    /** Ersatzbild für einen unbekannten Namen: weisses Quadrat in der Mitte. */
    private static final Drawing UNKNOWN_SMALL = p -> p.rect(8, 4, 4, 4, Pal.WHITE);

    private PropArt() {}

    /**
     * Liefert die Grafik einer Versorgungskiste: Sprengkisten rot mit Zündschnur, die übrigen aus
     * Rost mit einer Lampe in der Farbe des Inhalts.
     *
     * @param kind Kisteninhalt
     * @return Kistengrafik, Anker unten Mitte
     */
    public static Sprite crate(SupplyCrate.Kind kind) {
        return CACHE.get("crate-" + kind, key -> paintCrate(kind));
    }

    /**
     * Liefert die Beutekapsel, die nach einem gesicherten Raum die Beute anbietet.
     *
     * @param open geöffnet
     * @param frame Animationsbild 0 bis 3; im geöffneten Zustand ohne Wirkung auf das Bild
     * @return Beutekapsel, Anker unten Mitte
     */
    public static Sprite pod(boolean open, int frame) {
        return CACHE.get("pod-" + open + frame, key -> StationArt.pod(open, frame));
    }

    /**
     * Liefert die Händlerin des Schwarzmarkts.
     *
     * @param frame Animationsbild 0 bis 3
     * @return Händlerin mit Laterne, Anker unten Mitte
     */
    public static Sprite merchant(int frame) {
        return CACHE.get("merchant-" + frame, key -> StationArt.merchant(frame));
    }

    /**
     * Liefert den Schrein, an dem gegen ein Opfer gehandelt wird.
     *
     * @param frame Animationsbild 0 bis 3
     * @param spent bereits gehandelt
     * @return Altar des Schreins, Anker unten Mitte
     */
    public static Sprite shrine(int frame, boolean spent) {
        return CACHE.get("shrine-" + frame + spent, key -> StationArt.shrine(frame, spent));
    }

    /**
     * Liefert die Werkbank der Werkstatt.
     *
     * @param frame Animationsbild 0 bis 3
     * @return Werkbank mit Roboterarm, Anker unten Mitte
     */
    public static Sprite workbench(int frame) {
        return CACHE.get("bench-" + frame, key -> StationArt.workbench(frame));
    }

    /**
     * Liefert das Ausgangsschott am rechten Raumrand.
     *
     * @param open Öffnungsgrad 0 (geschlossen) bis 4 (offen)
     * @return Ausgangsschott, Anker unten Mitte
     */
    public static Sprite door(int open) {
        return CACHE.get("door-" + open, key -> StationArt.door(open));
    }

    /**
     * Liefert eine kleine Grafik für Beute oder Geschosse; ein unbekannter Name ergibt ein weisses
     * Quadrat.
     *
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
