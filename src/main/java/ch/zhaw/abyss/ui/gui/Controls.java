package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Führt den gemeinsamen Bildzustand der Bedienelemente (höchstens eine Auslösung pro Bild,
 * Rückmeldung beim Auslösen) und zeichnet die auslösenden Elemente Taste und Kippschalter.
 *
 * <p>Zeichnungsdaten: Fasen- und Rahmenversätze von 1 bis 4 Pixeln in Ziel- und Zeichenaufrufen
 * bleiben Literale; Farben, Masse, Raten und Schwellen sind benannt.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link GuiInput}, {@link
 * FocusMap}, {@link ValueControls} und {@link HologramCard}.
 */
final class Controls {
    /**
     * Überstand der Fokuslinie unter einer stillen Taste über die Beschriftung hinaus, beide Seiten
     * zusammen, in Oberflächenpixeln: {@value}.
     */
    private static final int QUIET_UNDERLINE_OVERHANG_UI_PX = 6;

    /** Deckkraft der Fokuslinie unter einer stillen Taste: {@value}. */
    private static final double QUIET_UNDERLINE_ALPHA = .8;

    /** Obere Lichtkante einer gesperrten Taste (ARGB). */
    private static final int DISABLED_BUTTON_TOP_EDGE = 0xFF232B33;

    /** Untere Schattenkante einer gesperrten Taste (ARGB). */
    private static final int DISABLED_BUTTON_BOTTOM_EDGE = 0xFF0C1015;

    /** Grunddeckkraft des pulsierenden Fokusrahmens einer Taste: {@value}. */
    private static final double BUTTON_PULSE_BASE_ALPHA = .55;

    /** Ausschlag der Deckkraft des pulsierenden Fokusrahmens einer Taste: {@value}. */
    private static final double BUTTON_PULSE_SWING_ALPHA = .45;

    /** Weissanteil der aufgehellten Lichtkante einer fokussierten Taste: {@value}. */
    private static final double BUTTON_SHINE_WHITE_SHARE = .35;

    /** Beschriftungsfarbe einer gesperrten Taste (ARGB). */
    private static final int DISABLED_LABEL = 0xFF4A5560;

    /** Mindesthöhe einer Taste für doppelt grosse Beschriftung in Oberflächenpixeln: {@value}. */
    private static final int BIG_LABEL_MIN_HEIGHT_UI_PX = 30;

    /**
     * Seitenrand, der neben einer doppelt grossen Beschriftung frei bleiben muss, beide Seiten
     * zusammen, in Oberflächenpixeln: {@value}.
     */
    private static final int BIG_LABEL_MARGIN_UI_PX = 16;

    /** Schriftgrösse einer grossen Tastenbeschriftung: {@value}. */
    private static final int BIG_LABEL_SCALE = 2;

    /** Schriftgrösse einer normalen Tastenbeschriftung: {@value}. */
    private static final int NORMAL_LABEL_SCALE = 1;

    /** Höhe der Zeile eines Kippschalters samt Fokusrahmen in Oberflächenpixeln: {@value}. */
    private static final int TOGGLE_ROW_HEIGHT_UI_PX = 20;

    /** Breite der Schiene eines Kippschalters in Oberflächenpixeln: {@value}. */
    private static final int TOGGLE_TRACK_WIDTH_UI_PX = 26;

    /** Höhe der Schiene eines Kippschalters in Oberflächenpixeln: {@value}. */
    private static final int TOGGLE_TRACK_HEIGHT_UI_PX = 12;

    /**
     * Lage des Knopfs eines eingeschalteten Kippschalters ab der linken Kante in Oberflächenpixeln:
     * {@value}.
     */
    private static final int TOGGLE_KNOB_ON_X_UI_PX = 14;

    /** Breite des Knopfs eines Kippschalters in Oberflächenpixeln: {@value}. */
    private static final int TOGGLE_KNOB_WIDTH_UI_PX = 11;

    /**
     * Abstand der Beschriftung von der linken Kante eines Kippschalters in Oberflächenpixeln:
     * {@value}.
     */
    private static final int TOGGLE_LABEL_X_UI_PX = 36;

    /** Deckkraft des Fokusrahmens eines Kippschalters: {@value}. */
    private static final double TOGGLE_FOCUS_ALPHA = .6;

    private final Gui gui;
    private final GuiInput input;
    private final FocusMap focusMap;
    private final ControlShapes shapes;

    /** Ob im laufenden Bild schon ein Element ausgelöst hat; höchstens eines löst pro Bild aus. */
    private boolean fired;

    /** Rückmeldung beim Auslösen, etwa ein Klickgeräusch; anfangs ohne Wirkung. */
    private Runnable onConfirm = () -> {};

    /**
     * Erzeugt die auslösenden Bedienelemente mit leerem Bildzustand.
     *
     * @param gui Oberfläche mit Zielbild, Zeit, Text und Fokusabfrage
     * @param input Eingabe des Bildes
     * @param focusMap Fokuskarte, die beim Auslösen den Fokus setzt
     */
    Controls(Gui gui, GuiInput input, FocusMap focusMap) {
        this.gui = gui;
        this.input = input;
        this.focusMap = focusMap;
        shapes = new ControlShapes(gui);
    }

    private Frame f() {
        return gui.frame();
    }

    /**
     * Setzt die Rückmeldung beim Auslösen.
     *
     * @param action Rückmeldung, etwa ein Klickgeräusch
     */
    void onConfirm(Runnable action) {
        onConfirm = action;
    }

    /** Beginnt ein Bild: noch kein Element hat ausgelöst. */
    void begin() {
        fired = false;
    }

    /**
     * Fragt, ob im laufenden Bild schon ein Element ausgelöst hat.
     *
     * @return {@code true}, wenn ja
     */
    boolean fired() {
        return fired;
    }

    /** Vermerkt, dass im laufenden Bild ein Element ausgelöst hat. */
    void markFired() {
        fired = true;
    }

    /** Führt die Rückmeldung beim Auslösen aus. */
    void notifyConfirm() {
        onConfirm.run();
    }

    /**
     * Registriert eine Fläche und prüft, ob sie ausgelöst wurde. Löst sie aus, verbraucht sie Klick
     * und Bestätigung, erhält den Fokus und führt die Rückmeldung aus.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @param enabled auslösbar
     * @return {@code true} bei Klick oder Bestätigung mit Fokus, sofern in diesem Bild noch nichts
     *     ausgelöst hat
     */
    boolean activated(String id, int x, int y, int w, int h, boolean enabled) {
        gui.target(id, x, y, w, h);
        if (!enabled || fired) return false;
        boolean hit =
                input.clicked() && input.inside(x, y, w, h)
                        || input.confirmed() && focusMap.focused(id);
        if (hit) {
            fired = true;
            input.consumeClick();
            input.consumeConfirm();
            focusMap.focus(id);
            onConfirm.run();
        }
        return hit;
    }

    /**
     * Zeichnet eine Taste und wertet sie aus; siehe {@link Gui#button}.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @param label Beschriftung
     * @param tone Farbfamilie; {@link Gui.Tone#QUIET} zeichnet nur die Beschriftung
     * @param enabled auslösbar
     * @return {@code true}, wenn die Taste in diesem Bild ausgelöst wurde
     */
    boolean button(
            String id, int x, int y, int w, int h, String label, Gui.Tone tone, boolean enabled) {
        boolean hit = activated(id, x, y, w, h, enabled);
        boolean focused = gui.focused(id);
        boolean pressed = enabled && input.mouseDown() && input.inside(x, y, w, h);
        if (tone == Gui.Tone.QUIET) {
            int color = !enabled ? Gui.DIM : focused ? Gui.TEXT : Gui.MUTED;
            gui.center(x + w / 2, y + (h - GuiMetrics.GLYPH_HEIGHT_PX) / 2, label, color);
            if (focused) {
                int lw = gui.width(label) + QUIET_UNDERLINE_OVERHANG_UI_PX;
                f().fill(
                                x + w / 2 - lw / 2,
                                y + h - 2,
                                lw,
                                1,
                                Frame.alpha(Pal.RUST_6, QUIET_UNDERLINE_ALPHA));
            }
            return hit;
        }
        var t = enabled ? tone : Gui.Tone.STEEL;
        int sink = pressed ? 1 : 0;
        f().fill(x, y + 1, w, h, Pal.OUTLINE);
        f().fill(x + 1, y + h - 1, w - 2, 1, GuiColors.OPAQUE_BLACK);
        int top = y + sink;
        f().fill(x + 1, top, w - 2, h - 2, enabled ? t.base : GuiColors.STEEL_SHADE);
        f().fill(x + 1, top, w - 2, 1, enabled ? t.light : DISABLED_BUTTON_TOP_EDGE);
        f().fill(x + 1, top + h - 3, w - 2, 1, enabled ? t.dark : DISABLED_BUTTON_BOTTOM_EDGE);
        f().rect(x, top - 1, w, h, Pal.OUTLINE);
        if (focused && enabled) drawFocus(x, top, w, h, t);
        int color = enabled ? t.label : DISABLED_LABEL;
        if (focused && enabled && tone == Gui.Tone.STEEL) color = Pal.RUST_7;
        // Hohe Tasten bekommen grosse Schrift, sofern sie hineinpasst.
        int scale = labelScale(w, h, label);
        int ly = top + (h - 2 - GuiMetrics.GLYPH_HEIGHT_PX * scale) / 2;
        gui.font().draw(f(), label, x + w / 2 - gui.width(label) * scale / 2, ly, color, scale);
        return hit;
    }

    /**
     * Zeichnet die Fokuszeichen einer Taste: pulsierenden Rahmen, aufgehellte Lichtkante und zwei
     * Winkelpfeile.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param top Oberkante des Tastenkörpers, eingesunken um den Druck, in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @param t wirksame Farbfamilie
     */
    private void drawFocus(int x, int top, int w, int h, Gui.Tone t) {
        double pulse =
                BUTTON_PULSE_BASE_ALPHA
                        + BUTTON_PULSE_SWING_ALPHA
                                * Math.sin(gui.time() * GuiMetrics.FOCUS_PULSE_RADIANS_PER_SECOND);
        f().rect(x - 1, top - 2, w + 2, h + 2, Frame.alpha(t.glow, pulse));
        f().fill(x + 1, top, w - 2, 1, Pal.mix(t.light, Pal.WHITE, BUTTON_SHINE_WHITE_SHARE));
        shapes.chevron(x - 5, top + h / 2 - 3, t.glow, false);
        shapes.chevron(x + w + 2, top + h / 2 - 3, t.glow, true);
    }

    /**
     * Wählt die Schriftgrösse der Beschriftung: doppelt bei hohen Tasten, sofern sie mit Rand
     * hineinpasst.
     *
     * @param w Breite der Taste in Oberflächenpixeln
     * @param h Höhe der Taste in Oberflächenpixeln
     * @param label Beschriftung
     * @return {@link #BIG_LABEL_SCALE} oder {@link #NORMAL_LABEL_SCALE}
     */
    private int labelScale(int w, int h, String label) {
        return h >= BIG_LABEL_MIN_HEIGHT_UI_PX
                        && gui.width(label) * BIG_LABEL_SCALE <= w - BIG_LABEL_MARGIN_UI_PX
                ? BIG_LABEL_SCALE
                : NORMAL_LABEL_SCALE;
    }

    /**
     * Zeichnet einen Kippschalter mit Beschriftung und wertet ihn aus; siehe {@link Gui#toggle}.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante der Schiene in Oberflächenpixeln
     * @param y obere Kante der Schiene in Oberflächenpixeln
     * @param w Breite der ganzen Zeile in Oberflächenpixeln
     * @param label Beschriftung
     * @param value bisheriger Zustand
     * @return neuer Zustand, umgeschaltet beim Auslösen
     */
    boolean toggle(String id, int x, int y, int w, String label, boolean value) {
        boolean hit = activated(id, x - 4, y - 4, w, TOGGLE_ROW_HEIGHT_UI_PX, true);
        boolean next = hit != value;
        boolean focused = gui.focused(id);
        f().fill(x, y, TOGGLE_TRACK_WIDTH_UI_PX, TOGGLE_TRACK_HEIGHT_UI_PX, Pal.OUTLINE);
        f().fill(x + 1, y + 1, 24, 10, next ? Pal.TEAL_1 : GuiColors.STEEL_SHADE);
        int knob = next ? x + TOGGLE_KNOB_ON_X_UI_PX : x + 1;
        f().fill(knob, y + 1, TOGGLE_KNOB_WIDTH_UI_PX, 10, next ? Pal.TEAL_5 : Pal.STEEL_4);
        f().fill(knob, y + 1, TOGGLE_KNOB_WIDTH_UI_PX, 2, next ? Pal.TEAL_6 : Pal.STEEL_6);
        gui.text(x + TOGGLE_LABEL_X_UI_PX, y + 3, label, focused ? Gui.TEXT : Gui.MUTED);
        if (focused)
            f().rect(
                            x - 4,
                            y - 4,
                            w,
                            TOGGLE_ROW_HEIGHT_UI_PX,
                            Frame.alpha(Pal.RUST_6, TOGGLE_FOCUS_ALPHA));
        return next;
    }
}
