package ch.zhaw.abyss.ui.art;

/**
 * Farbrampen aus der Palette, die mehrere Zeichnungen wörtlich gleich verwenden. Der Name nennt die
 * Stufen von {@link Pal} in der Reihenfolge dunkel, mittel, hell und, bei vier Stufen, Glanz.
 *
 * <p>Die Arrays werden geteilt und von keiner Zeichnung beschrieben. Drei- und vierstufige Rampen
 * bleiben getrennt, weil {@link Painter#sphere} die vierte Stufe nur bei vier Einträgen malt.
 *
 * <p>Muster: Pure Fabrication (Farbtafel für die Zeichnungen), Mitspieler {@link Painter}.
 */
final class Ramps {
    /** Dunkler Stahl: Stufen 1, 3 und 4. */
    static final int[] STEEL_1_3_4 = {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4};

    /** Kontrastreicher Stahl: Stufen 1, 3 und 5. */
    static final int[] STEEL_1_3_5 = {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_5};

    /** Gedämpfter Stahl: Stufen 2, 3 und 5. */
    static final int[] STEEL_2_3_5 = {Pal.STEEL_2, Pal.STEEL_3, Pal.STEEL_5};

    /** Heller Stahl: Stufen 2, 4 und 5. */
    static final int[] STEEL_2_4_5 = {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5};

    /** Heller Stahl mit Glanz: Stufen 2, 4, 5 und 7. */
    static final int[] STEEL_2_4_5_7 = {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5, Pal.STEEL_7};

    /** Dunkler Stahl mit Glanz: Stufen 1, 2, 4 und 5. */
    static final int[] STEEL_1_2_4_5 = {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5};

    /** Dunkler Rost: Stufen 1, 2 und 3. */
    static final int[] RUST_1_2_3 = {Pal.RUST_1, Pal.RUST_2, Pal.RUST_3};

    private Ramps() {}
}
