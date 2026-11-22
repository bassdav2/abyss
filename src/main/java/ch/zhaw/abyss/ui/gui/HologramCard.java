package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Hologramm-Karte, eine auswählbare Fläche, deren Inhalt der Aufrufer zeichnet.
 *
 * <p>Zeichnungsdaten: Fasen- und Rahmenversätze von 1 bis 4 Pixeln in Ziel- und Zeichenaufrufen
 * bleiben Literale; Farben, Masse, Raten und Schwellen sind benannt.
 *
 * <p>Teil des Teilsystems hinter der Fassade {@link Gui}; löst über den Bildzustand von {@link
 * Controls} aus.
 */
final class HologramCard {
    /** Hintergrund einer Hologramm-Karte, fast deckend (ARGB). */
    private static final int CARD_BACKGROUND = 0xE8061018;

    /** Abstand zweier Rasterzeilen auf einer Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_SCANLINE_SPACING_UI_PX = 2;

    /** Deckkraft der Rasterzeilen einer Karte in der Akzentfarbe: {@value}. */
    private static final double CARD_SCANLINE_ALPHA = .035;

    /** Deckkraft des Kartenrahmens mit Fokus: {@value}. */
    private static final double CARD_FRAME_FOCUSED_ALPHA = .95;

    /** Deckkraft des Kartenrahmens ohne Fokus: {@value}. */
    private static final double CARD_FRAME_ALPHA = .45;

    /** Höhe des getönten Kopfbands einer Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_BAND_HEIGHT_UI_PX = 14;

    /** Deckkraft des Kopfbands einer Karte mit Fokus: {@value}. */
    private static final double CARD_BAND_FOCUSED_ALPHA = .28;

    /** Deckkraft des Kopfbands einer Karte ohne Fokus: {@value}. */
    private static final double CARD_BAND_ALPHA = .16;

    /** Grundlänge eines Eckwinkels der Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_BRACKET_ARM_UI_PX = 7;

    /**
     * Kreisfrequenz, mit der die Eckwinkel einer fokussierten Karte wachsen und schrumpfen, in
     * Radiant pro Sekunde: {@value}.
     */
    private static final int CARD_BRACKET_PULSE_RADIANS_PER_SECOND = 5;

    /** Weissanteil der Eckwinkel einer fokussierten Karte: {@value}. */
    private static final double CARD_BRACKET_WHITE_SHARE = .4;

    /** Deckkraft der Eckwinkel einer Karte ohne Fokus: {@value}. */
    private static final double CARD_BRACKET_ALPHA = .8;

    /**
     * Versatz der Eckwinkel einer fokussierten Karte nach innen (negativ: nach aussen) in
     * Oberflächenpixeln: {@value}.
     */
    private static final int CARD_BRACKET_FOCUS_OFFSET_UI_PX = -2;

    /**
     * Geschwindigkeit des Lichtstreifens über eine fokussierte Karte in Oberflächenpixeln pro
     * Sekunde: {@value}.
     */
    private static final int CARD_SWEEP_UI_PX_PER_SECOND = 90;

    /** Breite des Lichtstreifens über eine fokussierte Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_SWEEP_WIDTH_UI_PX = 3;

    /** Stärke, mit der der Lichtstreifen additiv aufhellt: {@value}. */
    private static final double CARD_SWEEP_INTENSITY = .10;

    /** Dunkler Schleier über einer gesperrten Karte (ARGB). */
    private static final int CARD_DISABLED_VEIL = 0x70040608;

    private final Gui gui;
    private final Controls controls;
    private final ControlShapes shapes;

    /**
     * Erzeugt den Kartenzeichner.
     *
     * @param gui Oberfläche mit Zielbild, Zeit und Fokusabfrage
     * @param controls gemeinsamer Bildzustand, über den die Karte auslöst
     */
    HologramCard(Gui gui, Controls controls) {
        this.gui = gui;
        this.controls = controls;
        shapes = new ControlShapes(gui);
    }

    private Frame f() {
        return gui.frame();
    }

    /**
     * Zeichnet eine Hologramm-Karte und wertet sie aus; siehe {@link Gui#card}.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @param accent Rahmenfarbe (ARGB)
     * @param enabled auslösbar
     * @return {@code true}, wenn die Karte in diesem Bild ausgelöst wurde
     */
    boolean card(String id, int x, int y, int w, int h, int accent, boolean enabled) {
        boolean hit =
                enabled ? controls.activated(id, x, y, w, h) : controls.inactive(id, x, y, w, h);
        boolean focused = gui.focused(id);
        f().fill(x, y, w, h, CARD_BACKGROUND);
        for (int yy = y + 1; yy < y + h - 1; yy += CARD_SCANLINE_SPACING_UI_PX)
            f().fill(x + 1, yy, w - 2, 1, Argb.alpha(accent, CARD_SCANLINE_ALPHA));
        f().rect(
                        x,
                        y,
                        w,
                        h,
                        Argb.alpha(accent, focused ? CARD_FRAME_FOCUSED_ALPHA : CARD_FRAME_ALPHA));
        f().fill(
                        x + 1,
                        y + 1,
                        w - 2,
                        CARD_BAND_HEIGHT_UI_PX,
                        Argb.alpha(accent, focused ? CARD_BAND_FOCUSED_ALPHA : CARD_BAND_ALPHA));
        int arm = bracketArm(focused);
        int bracket =
                focused
                        ? Pal.mix(accent, Pal.WHITE, CARD_BRACKET_WHITE_SHARE)
                        : Argb.alpha(accent, CARD_BRACKET_ALPHA);
        int o = focused ? CARD_BRACKET_FOCUS_OFFSET_UI_PX : 0;
        shapes.corner(x + o, y + o, arm, bracket, ControlShapes.TOP_LEFT);
        shapes.corner(x + w - 1 - o, y + o, arm, bracket, ControlShapes.TOP_RIGHT);
        shapes.corner(x + o, y + h - 1 - o, arm, bracket, ControlShapes.BOTTOM_LEFT);
        shapes.corner(x + w - 1 - o, y + h - 1 - o, arm, bracket, ControlShapes.BOTTOM_RIGHT);
        if (focused) drawSweep(x, y, w, h, accent);
        if (!enabled) f().fill(x + 1, y + 1, w - 2, h - 2, CARD_DISABLED_VEIL);
        return hit;
    }

    /**
     * Liefert die Schenkellänge der Eckwinkel; mit Fokus pulsiert sie um bis zu zwei Pixel.
     *
     * @param focused ob die Karte den Fokus hat
     * @return Länge in Oberflächenpixeln
     */
    private int bracketArm(boolean focused) {
        return CARD_BRACKET_ARM_UI_PX
                + (focused
                        ? (int)
                                Math.round(
                                        1
                                                + Math.sin(
                                                        gui.time()
                                                                * CARD_BRACKET_PULSE_RADIANS_PER_SECOND))
                        : 0);
    }

    /**
     * Zeichnet den schrägen Lichtstreifen, der über eine fokussierte Karte wandert.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @param accent Farbe des Streifens (ARGB)
     */
    private void drawSweep(int x, int y, int w, int h, int accent) {
        int sweep = (int) ((gui.time() * CARD_SWEEP_UI_PX_PER_SECOND) % (w + h)) - h;
        for (int i = 0; i < h - 2; i++) {
            int sx = x + 1 + sweep + i / 2;
            if (sx >= x + 1 && sx < x + w - CARD_SWEEP_WIDTH_UI_PX)
                f().addRect(
                                sx,
                                y + h - 2 - i,
                                CARD_SWEEP_WIDTH_UI_PX,
                                1,
                                accent,
                                CARD_SWEEP_INTENSITY);
        }
    }
}
