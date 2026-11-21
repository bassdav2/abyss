package ch.zhaw.abyss.ui.art;

/**
 * Vierstufige Farbrampen, die mehrere Gegnerfamilien teilen.
 *
 * <p>Die Arrays werden geteilt und von keiner Zeichnung beschrieben.
 *
 * <p>Muster: Pure Fabrication (Farbtafel der Gegnerzeichnungen), Mitspieler {@link Painter}.
 */
final class EnemyRamps {
    static final int[] RUST = {Pal.RUST_1, Pal.RUST_3, Pal.RUST_4, Pal.RUST_6};
    static final int[] STEEL = {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5, Pal.STEEL_7};
    static final int[] DARK = {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6};

    private EnemyRamps() {}
}
