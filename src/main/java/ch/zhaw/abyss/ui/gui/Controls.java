package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Führt den gemeinsamen Bildzustand der Bedienelemente (höchstens eine Auslösung pro Bild,
 * Rückmeldung beim Auslösen) und zeichnet die auslösenden Elemente Taste, Karte und Kippschalter.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link GuiInput}, {@link
 * FocusMap} und {@link ValueControls}.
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
    private boolean fired;
    private Runnable onConfirm = () -> {};

    Controls(Gui gui, GuiInput input, FocusMap focusMap) {
        this.gui = gui;
        this.input = input;
        this.focusMap = focusMap;
        shapes = new ControlShapes(gui);
    }

    private Frame f() {
        return gui.frame();
    }

    void onConfirm(Runnable action) {
        onConfirm = action;
    }

    void begin() {
        fired = false;
    }

    boolean fired() {
        return fired;
    }

    void markFired() {
        fired = true;
    }

    void notifyConfirm() {
        onConfirm.run();
    }

    /**
     * Registriert eine Fläche und prüft, ob sie ausgelöst wurde.
     *
     * @return {@code true} bei Klick oder Bestätigung mit Fokus
     */
    private boolean activated(String id, int x, int y, int w, int h, boolean enabled) {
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
        if (focused && enabled) {
            double pulse =
                    BUTTON_PULSE_BASE_ALPHA
                            + BUTTON_PULSE_SWING_ALPHA
                                    * Math.sin(
                                            gui.time() * GuiMetrics.FOCUS_PULSE_RADIANS_PER_SECOND);
            f().rect(x - 1, top - 2, w + 2, h + 2, Frame.alpha(t.glow, pulse));
            f().fill(x + 1, top, w - 2, 1, Pal.mix(t.light, Pal.WHITE, BUTTON_SHINE_WHITE_SHARE));
            shapes.chevron(x - 5, top + h / 2 - 3, t.glow, false);
            shapes.chevron(x + w + 2, top + h / 2 - 3, t.glow, true);
        }
        int color = enabled ? t.label : DISABLED_LABEL;
        if (focused && enabled && tone == Gui.Tone.STEEL) color = Pal.RUST_7;
        // Hohe Tasten bekommen grosse Schrift, sofern sie hineinpasst.
        int scale =
                h >= BIG_LABEL_MIN_HEIGHT_UI_PX
                                && gui.width(label) * BIG_LABEL_SCALE <= w - BIG_LABEL_MARGIN_UI_PX
                        ? BIG_LABEL_SCALE
                        : NORMAL_LABEL_SCALE;
        int ly = top + (h - 2 - GuiMetrics.GLYPH_HEIGHT_PX * scale) / 2;
        gui.font().draw(f(), label, x + w / 2 - gui.width(label) * scale / 2, ly, color, scale);
        return hit;
    }

    boolean card(String id, int x, int y, int w, int h, int accent, boolean enabled) {
        boolean hit = activated(id, x, y, w, h, enabled);
        boolean focused = gui.focused(id);
        f().fill(x, y, w, h, CARD_BACKGROUND);
        for (int yy = y + 1; yy < y + h - 1; yy += CARD_SCANLINE_SPACING_UI_PX)
            f().fill(x + 1, yy, w - 2, 1, Frame.alpha(accent, CARD_SCANLINE_ALPHA));
        f().rect(
                        x,
                        y,
                        w,
                        h,
                        Frame.alpha(accent, focused ? CARD_FRAME_FOCUSED_ALPHA : CARD_FRAME_ALPHA));
        f().fill(
                        x + 1,
                        y + 1,
                        w - 2,
                        CARD_BAND_HEIGHT_UI_PX,
                        Frame.alpha(accent, focused ? CARD_BAND_FOCUSED_ALPHA : CARD_BAND_ALPHA));
        int arm =
                CARD_BRACKET_ARM_UI_PX
                        + (focused
                                ? (int)
                                        Math.round(
                                                1
                                                        + Math.sin(
                                                                gui.time()
                                                                        * CARD_BRACKET_PULSE_RADIANS_PER_SECOND))
                                : 0);
        int bracket =
                focused
                        ? Pal.mix(accent, Pal.WHITE, CARD_BRACKET_WHITE_SHARE)
                        : Frame.alpha(accent, CARD_BRACKET_ALPHA);
        int o = focused ? CARD_BRACKET_FOCUS_OFFSET_UI_PX : 0;
        shapes.corner(x + o, y + o, arm, bracket, 1, 1);
        shapes.corner(x + w - 1 - o, y + o, arm, bracket, -1, 1);
        shapes.corner(x + o, y + h - 1 - o, arm, bracket, 1, -1);
        shapes.corner(x + w - 1 - o, y + h - 1 - o, arm, bracket, -1, -1);
        if (focused) {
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
        if (!enabled) f().fill(x + 1, y + 1, w - 2, h - 2, CARD_DISABLED_VEIL);
        return hit;
    }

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
