package ch.zhaw.abyss.ui.gui;

/**
 * Gemeinsame Masse und Raten der Oberfläche, die mehrere Teile der Oberfläche und die Bildschirme
 * gleich verwenden: Schrifthöhe, Fokuspuls, Bildrand, Kopf- und Fusszeile (960 × 540).
 *
 * <p>Nicht zuständig für Farben ({@link GuiColors}).
 *
 * <p>Konstantenträger: nur Übersetzungszeit-Konstanten, Einträge werden nur hinzugefügt.
 */
public final class GuiMetrics {
    /** Höhe eines Buchstabens der einfachen Pixelschrift ohne Unterlänge in Pixeln: {@value}. */
    public static final int GLYPH_HEIGHT_PX = 7;

    /** Kreisfrequenz des pulsierenden Fokusrahmens in Radiant pro Sekunde: {@value}. */
    public static final int FOCUS_PULSE_RADIANS_PER_SECOND = 6;

    /** Abstand der Inhalte vom linken und rechten Bildrand in Oberflächenpixeln: {@value}. */
    public static final int SCREEN_MARGIN_UI_PX = 16;

    /** Höhe der Kopfzeile eines Bildschirms in Oberflächenpixeln: {@value}. */
    public static final int HEADER_HEIGHT_UI_PX = 52;

    /** Höhe der Fusszeile eines Bildschirms in Oberflächenpixeln: {@value}. */
    public static final int FOOTER_HEIGHT_UI_PX = 50;

    private GuiMetrics() {}
}
