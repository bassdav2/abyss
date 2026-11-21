package ch.zhaw.abyss.ui.art;

/**
 * Vierstufige Farbrampen, die mehrere Gegnerfamilien teilen.
 *
 * <p>Die Arrays werden geteilt und von keiner Zeichnung beschrieben.
 *
 * <p>Muster: Pure Fabrication (Farbtafel der Gegnerzeichnungen), Mitspieler {@link Painter}.
 */
final class EnemyRamps {
    /** Rostrampe von dunkel nach hell: Stufen 1, 3, 4 und 6 von {@code Pal.RUST}. */
    static final int[] RUST = {Pal.RUST_1, Pal.RUST_3, Pal.RUST_4, Pal.RUST_6};

    /**
     * Stahlrampe von dunkel nach hell: Stufen 2, 4, 5 und 7 von {@code Pal.STEEL}; dieselben Werte
     * wie {@link Ramps#STEEL_2_4_5_7}.
     */
    static final int[] STEEL = {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5, Pal.STEEL_7};

    /** Dunkle Stahlrampe von dunkel nach hell: Stufen 1, 2, 4 und 6 von {@code Pal.STEEL}. */
    static final int[] DARK = {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6};

    private EnemyRamps() {}
}
