package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;

/**
 * Hält die gemeinsamen Farben und Masse aller Teile des HUD. Masse sind Pixel der Oberflächenebene
 * (960 × 540).
 */
final class HudStyle {
    /** Farbe des normalen Texts, gleich {@link Pal#BONE}. */
    static final int TEXT = Pal.BONE;

    /**
     * Farbe gedämpfter Texte und Rahmen; fast, aber nicht genau gleich {@code Gui.MUTED} der Menüs.
     */
    static final int MUTED = 0xFF8FA6B2;

    /** Farbe schwacher Hinweistexte. */
    static final int DIM = 0xFF55646F;

    /** Farbe der Schatten und Umrisse unter Texten, gleich {@link Pal#OUTLINE}. */
    static final int SHADOW = Pal.OUTLINE;

    /** Abstand der Felder zum Bildrand in Oberflächenpixeln: {@value}. */
    static final int EDGE_MARGIN_UI_PX = 8;

    /** Schriftgrösse für hervorgehobene Zahlen und Zeilen (Faktor der Pixelschrift): {@value}. */
    static final int LARGE_TEXT_SCALE = 2;

    /** Rahmenfarbe einer leeren Markierung (Medkit oder Waffenstufe). */
    static final int EMPTY_PIP = 0xFF3A4450;

    /** Halbdurchsichtige Füllung hinter einer Textzeile in der Bildmitte. */
    static final int TEXT_PLATE_FILL = 0x9005080E;

    /**
     * Unter diesem Anteil am Höchstleben gilt die Figur als schwer verletzt (Warnvignette, rote
     * Lebensleiste): {@value}.
     */
    static final double LOW_HEALTH_SHARE = .3;

    /** Verhindert Exemplare; die Klasse hält nur Konstanten. */
    private HudStyle() {}
}
