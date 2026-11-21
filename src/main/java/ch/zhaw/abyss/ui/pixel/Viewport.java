package ch.zhaw.abyss.ui.pixel;

/**
 * Hält die Bildmasse an einer Stelle: die Pixelwelt in 480 × 270 und die doppelt so grosse
 * Oberflächenebene für HUD, Schrift und Menüs. Reiner Konstantenhalter ohne Musterrolle; {@code
 * WorldRenderer.W}, {@code H}, {@code UI}, {@code UW} und {@code UH} leiten hierher weiter.
 */
public final class Viewport {
    /** Breite der Pixelwelt in Pixeln. */
    public static final int WIDTH_PX = 480;

    /** Höhe der Pixelwelt in Pixeln. */
    public static final int HEIGHT_PX = 270;

    /** Vergrösserung der Oberflächenebene gegenüber der Pixelwelt. */
    public static final int UI_SCALE = 2;

    /** Breite der Oberflächenebene für HUD und Menüs in Pixeln. */
    public static final int WIDTH_UI_PX = WIDTH_PX * UI_SCALE;

    /** Höhe der Oberflächenebene für HUD und Menüs in Pixeln. */
    public static final int HEIGHT_UI_PX = HEIGHT_PX * UI_SCALE;

    private Viewport() {}
}
