package ch.zhaw.abyss.ui.gui;

/**
 * Gemeinsame Masse und Raten der Bedienelemente, die mehrere Teile der Oberfläche und die
 * Bildschirme gleich verwenden.
 *
 * <p>Nicht zuständig für die Masse eines ganzen Bildschirms ({@link UiMetrics}) und für Farben
 * ({@link GuiColors}).
 *
 * <p>Konstantenträger: nur Übersetzungszeit-Konstanten, Einträge werden nur hinzugefügt.
 */
public final class GuiMetrics {
    /** Höhe eines Buchstabens der einfachen Pixelschrift ohne Unterlänge in Pixeln: {@value}. */
    public static final int GLYPH_HEIGHT_PX = 7;

    /** Kreisfrequenz des pulsierenden Fokusrahmens in Radiant pro Sekunde: {@value}. */
    public static final int FOCUS_PULSE_RADIANS_PER_SECOND = 6;

    private GuiMetrics() {}
}
