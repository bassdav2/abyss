package ch.zhaw.abyss.ui.gui;

/**
 * Benannte Farben der Oberfläche, die mehrere Teile der Oberfläche und die Bildschirme teilen,
 * jeweils als ARGB-Wert.
 *
 * <p>Nicht zuständig für die Farbrampen der Pixelwelt ({@link ch.zhaw.abyss.ui.art.Pal}). Die
 * Textfarben bleiben als {@link Gui#TEXT}, {@link Gui#MUTED} und {@link Gui#DIM} an der Fassade;
 * die beiden letzten lesen ihren Wert hier.
 *
 * <p>Konstantenträger: nur Übersetzungszeit-Konstanten, Einträge werden nur hinzugefügt.
 */
public final class GuiColors {
    /** Deckendes Schwarz für harte Schatten und Trennkanten. */
    public static final int OPAQUE_BLACK = 0xFF000000;

    /**
     * Dunkelstes Stahlgrau: Schattenseite einer Niete und einer normalen Taste, Körper gesperrter
     * Tasten und Schalter.
     */
    public static final int STEEL_SHADE = 0xFF151B22;

    /** Helles Stahlgrau: Lichtkante einer Niete und einer normalen Taste. */
    public static final int STEEL_LIGHT = 0xFF3E4A56;

    /** Mittleres Stahlgrau: Körper einer normalen Taste. */
    public static final int STEEL_BODY = 0xFF26303A;

    /**
     * Volle Durchsicht: Körper und Kanten der stillen Textaktion, die nur ihre Beschriftung zeigt.
     */
    public static final int TRANSPARENT = 0x00000000;

    /** Farbe für Nebentext. */
    public static final int MUTED_TEXT = 0xFF8FA3B0;

    /** Farbe für Gesperrtes und Platzhalter. */
    public static final int DIM_TEXT = 0xFF55646F;

    /** Lichtkante der Schottplatte, auch blasse Nebenschrift. */
    public static final int PLATE_EDGE_LIGHT = 0xFF3A4654;

    /** Hintergrund der Kopfzeile, fast deckend. */
    public static final int HEADER_BACKGROUND = 0xF0070B10;

    /** Trennlinie unter Kopfzeilen und zwischen Abschnitten. */
    public static final int DIVIDER = 0xFF2A3440;

    private GuiColors() {}
}
