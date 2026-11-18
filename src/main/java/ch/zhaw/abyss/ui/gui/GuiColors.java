package ch.zhaw.abyss.ui.gui;

/**
 * Benannte Farben der Oberfläche, die mehrere Teile der Oberfläche und die Bildschirme teilen,
 * jeweils als ARGB-Wert.
 *
 * <p>Nicht zuständig für die Farbrampen der Pixelwelt ({@link ch.zhaw.abyss.ui.art.Pal}) und für
 * die Textfarben {@link Gui#TEXT}, {@link Gui#MUTED} und {@link Gui#DIM}.
 *
 * <p>Konstantenträger: nur Übersetzungszeit-Konstanten, Einträge werden nur hinzugefügt.
 */
public final class GuiColors {
    /** Deckendes Schwarz für harte Schatten und Trennkanten. */
    public static final int OPAQUE_BLACK = 0xFF000000;

    /** Dunkelstes Stahlgrau: Schattenseite einer Niete, Körper gesperrter Tasten und Schalter. */
    public static final int STEEL_SHADE = 0xFF151B22;

    /** Helles Stahlgrau: Lichtkante einer Niete. */
    public static final int STEEL_LIGHT = 0xFF3E4A56;

    /** Lichtkante der Schottplatte, auch blasse Nebenschrift. */
    public static final int PLATE_EDGE_LIGHT = 0xFF3A4654;

    /** Hintergrund der Kopfzeile, fast deckend. */
    public static final int HEADER_BACKGROUND = 0xF0070B10;

    /** Trennlinie unter Kopfzeilen und zwischen Abschnitten. */
    public static final int DIVIDER = 0xFF2A3440;

    private GuiColors() {}
}
