package ch.zhaw.abyss.ui.gui;

/**
 * Gemeinsame Masse der Bildschirme auf der Oberflächenebene (960 × 540): Rand, Kopfzeile und
 * Fusszeile, die alle Menü- und Tauchgangsbildschirme teilen.
 *
 * <p>Nicht zuständig für die Masse einzelner Bedienelemente ({@link GuiMetrics}) und für Farben
 * ({@link GuiColors}).
 *
 * <p>Konstantenträger: nur Übersetzungszeit-Konstanten, Einträge werden nur hinzugefügt.
 */
public final class UiMetrics {
    /** Abstand der Inhalte vom linken und rechten Bildrand in Oberflächenpixeln: {@value}. */
    public static final int SCREEN_MARGIN_UI_PX = 16;

    /** Höhe der Kopfzeile eines Bildschirms in Oberflächenpixeln: {@value}. */
    public static final int HEADER_HEIGHT_UI_PX = 52;

    /** Höhe der Fusszeile eines Bildschirms in Oberflächenpixeln: {@value}. */
    public static final int FOOTER_HEIGHT_UI_PX = 50;

    private UiMetrics() {}
}
