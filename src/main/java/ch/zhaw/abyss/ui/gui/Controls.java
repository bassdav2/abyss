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
                int lw = gui.width(label) + 6;
                f().fill(x + w / 2 - lw / 2, y + h - 2, lw, 1, Frame.alpha(Pal.RUST_6, .8));
            }
            return hit;
        }
        var t = enabled ? tone : Gui.Tone.STEEL;
        int sink = pressed ? 1 : 0;
        f().fill(x, y + 1, w, h, Pal.OUTLINE);
        f().fill(x + 1, y + h - 1, w - 2, 1, GuiColors.OPAQUE_BLACK);
        int top = y + sink;
        f().fill(x + 1, top, w - 2, h - 2, enabled ? t.base : GuiColors.STEEL_SHADE);
        f().fill(x + 1, top, w - 2, 1, enabled ? t.light : 0xFF232B33);
        f().fill(x + 1, top + h - 3, w - 2, 1, enabled ? t.dark : 0xFF0C1015);
        f().rect(x, top - 1, w, h, Pal.OUTLINE);
        if (focused && enabled) {
            double pulse =
                    .55 + .45 * Math.sin(gui.time() * GuiMetrics.FOCUS_PULSE_RADIANS_PER_SECOND);
            f().rect(x - 1, top - 2, w + 2, h + 2, Frame.alpha(t.glow, pulse));
            f().fill(x + 1, top, w - 2, 1, Pal.mix(t.light, Pal.WHITE, .35));
            shapes.chevron(x - 5, top + h / 2 - 3, t.glow, false);
            shapes.chevron(x + w + 2, top + h / 2 - 3, t.glow, true);
        }
        int color = enabled ? t.label : 0xFF4A5560;
        if (focused && enabled && tone == Gui.Tone.STEEL) color = Pal.RUST_7;
        // Hohe Tasten bekommen grosse Schrift, sofern sie hineinpasst.
        int scale = h >= 30 && gui.width(label) * 2 <= w - 16 ? 2 : 1;
        int ly = top + (h - 2 - GuiMetrics.GLYPH_HEIGHT_PX * scale) / 2;
        gui.font().draw(f(), label, x + w / 2 - gui.width(label) * scale / 2, ly, color, scale);
        return hit;
    }

    boolean card(String id, int x, int y, int w, int h, int accent, boolean enabled) {
        boolean hit = activated(id, x, y, w, h, enabled);
        boolean focused = gui.focused(id);
        f().fill(x, y, w, h, 0xE8061018);
        for (int yy = y + 1; yy < y + h - 1; yy += 2)
            f().fill(x + 1, yy, w - 2, 1, Frame.alpha(accent, .035));
        f().rect(x, y, w, h, Frame.alpha(accent, focused ? .95 : .45));
        f().fill(x + 1, y + 1, w - 2, 14, Frame.alpha(accent, focused ? .28 : .16));
        int arm = 7 + (focused ? (int) Math.round(1 + Math.sin(gui.time() * 5)) : 0);
        int bracket = focused ? Pal.mix(accent, Pal.WHITE, .4) : Frame.alpha(accent, .8);
        int o = focused ? -2 : 0;
        shapes.corner(x + o, y + o, arm, bracket, 1, 1);
        shapes.corner(x + w - 1 - o, y + o, arm, bracket, -1, 1);
        shapes.corner(x + o, y + h - 1 - o, arm, bracket, 1, -1);
        shapes.corner(x + w - 1 - o, y + h - 1 - o, arm, bracket, -1, -1);
        if (focused) {
            int sweep = (int) ((gui.time() * 90) % (w + h)) - h;
            for (int i = 0; i < h - 2; i++) {
                int sx = x + 1 + sweep + i / 2;
                if (sx >= x + 1 && sx < x + w - 3)
                    f().addRect(sx, y + h - 2 - i, 3, 1, accent, .10);
            }
        }
        if (!enabled) f().fill(x + 1, y + 1, w - 2, h - 2, 0x70040608);
        return hit;
    }

    boolean toggle(String id, int x, int y, int w, String label, boolean value) {
        boolean hit = activated(id, x - 4, y - 4, w, 20, true);
        boolean next = hit != value;
        boolean focused = gui.focused(id);
        f().fill(x, y, 26, 12, Pal.OUTLINE);
        f().fill(x + 1, y + 1, 24, 10, next ? Pal.TEAL_1 : GuiColors.STEEL_SHADE);
        int knob = next ? x + 14 : x + 1;
        f().fill(knob, y + 1, 11, 10, next ? Pal.TEAL_5 : Pal.STEEL_4);
        f().fill(knob, y + 1, 11, 2, next ? Pal.TEAL_6 : Pal.STEEL_6);
        gui.text(x + 36, y + 3, label, focused ? Gui.TEXT : Gui.MUTED);
        if (focused) f().rect(x - 4, y - 4, w, 20, Frame.alpha(Pal.RUST_6, .6));
        return next;
    }
}
