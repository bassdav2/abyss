package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.application.Cosmetics;

/**
 * Farben eines Aussehens der Taucherfigur: löst die gespeicherten Indizes von Anzug, Metallton und
 * Visier in Farbrampen und Farbe auf.
 *
 * <p>Muster: Information Expert (Farben des Aussehens), Mitspieler {@link DiverArt}.
 *
 * @param suit Rampe der Anzugfarbe, vier Stufen von dunkel bis hell ({@link Pal#ramp})
 * @param trim Rampe des Metalltons, vier Stufen von dunkel bis Glanz; geteilt, nie beschrieben
 * @param visor Visierfarbe (ARGB)
 */
record DiverLooks(int[] suit, int[] trim, int visor) {
    /** Mittlere Stufe des Metalltons Kupfer. */
    private static final int COPPER = 0xFFB5582E;

    /** Helle Stufe des Metalltons Kupfer. */
    private static final int COPPER_LIGHT = 0xFFDA8352;

    /** Glanzstufe des Metalltons Kupfer. */
    private static final int COPPER_GLOSS = 0xFFF6B889;

    /**
     * Rampen der Metalltöne Messing, Stahl, Kupfer und Brüniert; der Index ist der gespeicherte
     * Metallton und folgt {@link DiverArt#TRIM_NAMES}.
     */
    private static final int[][] TRIMS = {
        {Pal.RUST_3, Pal.RUST_5, Pal.RUST_6, Pal.RUST_7},
        {Pal.STEEL_3, Pal.STEEL_5, Pal.STEEL_6, Pal.STEEL_7},
        {Pal.RUST_2, COPPER, COPPER_LIGHT, COPPER_GLOSS},
        {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5}
    };

    /**
     * Löst ein Aussehen in seine Farben auf: Anzug, Metallton, Visier in dieser Folge.
     *
     * @param look Aussehen mit gespeicherten Indizes
     * @return Farben des Aussehens; die Anzugrampe ist je Aufruf neu, die Metallrampe geteilt
     */
    static DiverLooks of(Cosmetics look) {
        int[] suit = Pal.ramp(DiverArt.SUITS[look.suit()]);
        int[] trim = TRIMS[look.trim()];
        int visor = DiverArt.VISORS[look.visor()];
        return new DiverLooks(suit, trim, visor);
    }
}
