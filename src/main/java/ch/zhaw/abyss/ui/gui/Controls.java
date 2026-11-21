package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Bedienelemente der Oberfläche und wertet aus, ob eines im aktuellen Bild ausgelöst
 * wurde; höchstens eines löst pro Bild aus.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link GuiInput} und {@link
 * FocusMap}.
 */
final class Controls {
    private final Gui gui;
    private final GuiInput input;
    private final FocusMap focusMap;
    private boolean fired;
    private Runnable onConfirm = () -> {};

    Controls(Gui gui, GuiInput input, FocusMap focusMap) {
        this.gui = gui;
        this.input = input;
        this.focusMap = focusMap;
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
            chevron(x - 5, top + h / 2 - 3, t.glow, false);
            chevron(x + w + 2, top + h / 2 - 3, t.glow, true);
        }
        int color = enabled ? t.label : 0xFF4A5560;
        if (focused && enabled && tone == Gui.Tone.STEEL) color = Pal.RUST_7;
        // Hohe Tasten bekommen grosse Schrift, sofern sie hineinpasst.
        int scale = h >= 30 && gui.width(label) * 2 <= w - 16 ? 2 : 1;
        int ly = top + (h - 2 - GuiMetrics.GLYPH_HEIGHT_PX * scale) / 2;
        gui.font().draw(f(), label, x + w / 2 - gui.width(label) * scale / 2, ly, color, scale);
        return hit;
    }

    private void chevron(int x, int y, int color, boolean left) {
        for (int i = 0; i < 3; i++) {
            int len = 3 - Math.abs(i - 1) * 2 + 1;
            f().fill(left ? x + (3 - len) : x, y + i + (i > 1 ? 1 : 0), len, 1, color);
        }
        f().fill(left ? x : x + 2, y + 1, 1, 3, color);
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
        corner(x + o, y + o, arm, bracket, 1, 1);
        corner(x + w - 1 - o, y + o, arm, bracket, -1, 1);
        corner(x + o, y + h - 1 - o, arm, bracket, 1, -1);
        corner(x + w - 1 - o, y + h - 1 - o, arm, bracket, -1, -1);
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

    private void corner(int x, int y, int arm, int color, int dx, int dy) {
        for (int i = 0; i < arm; i++) {
            f().pixel(x + i * dx, y, color);
            f().pixel(x, y + i * dy, color);
        }
    }

    int stepper(String id, int x, int y, int w, int h) {
        gui.target(id, x, y, w, h);
        int delta = gui.horizontal(id);
        boolean focused = gui.focused(id);
        if (!fired && input.clicked() && input.inside(x, y, 24, h)) delta = -1;
        if (!fired && input.clicked() && input.inside(x + w - 24, y, 24, h)) delta = 1;
        if (input.clicked() && (input.inside(x, y, 24, h) || input.inside(x + w - 24, y, 24, h))) {
            fired = true;
            input.consumeClick();
        }
        int color = focused ? Pal.RUST_6 : Pal.STEEL_5;
        arrow(x + 8, y + h / 2 - 3, color, true);
        arrow(x + w - 12, y + h / 2 - 3, color, false);
        if (focused)
            f().rect(
                            x,
                            y,
                            w,
                            h,
                            Frame.alpha(
                                    Pal.RUST_6,
                                    .45
                                            + .3
                                                    * Math.sin(
                                                            gui.time()
                                                                    * GuiMetrics
                                                                            .FOCUS_PULSE_RADIANS_PER_SECOND)));
        if (delta != 0) onConfirm.run();
        return delta;
    }

    private void arrow(int x, int y, int color, boolean left) {
        for (int i = 0; i < 4; i++) {
            int len = i < 2 ? i + 1 : 4 - i;
            f().fill(left ? x + 4 - len : x, y + i + (i > 1 ? 1 : 0), len, 1, color);
        }
        f().fill(left ? x + 1 : x, y + 2, 3, 1, color);
    }

    double slider(String id, int x, int y, int w, double value) {
        gui.target(id, x - 3, y - 3, w + 6, 16);
        double next = value + gui.horizontal(id) * .1;
        if (input.mouseDown() && input.inside(x - 3, y - 4, w + 6, 18) && !fired)
            next = (input.mouseX() - x) / (double) (w - 1);
        next = Math.max(0, Math.min(1, Math.round(next * 20) / 20.0));
        boolean focused = gui.focused(id);
        int segments = 10, seg = (w - (segments - 1) * 2) / segments;
        for (int i = 0; i < segments; i++) {
            boolean on = next > i / (double) segments + .001;
            int c = on ? Pal.mix(Pal.TEAL_4, Pal.RUST_5, i / (double) segments) : 0xFF1A232C;
            f().fill(x + i * (seg + 2), y, seg, 10, c);
            if (on) f().fill(x + i * (seg + 2), y, seg, 2, Pal.mix(c, Pal.WHITE, .4));
        }
        if (focused) f().rect(x - 3, y - 3, w + 5, 16, Frame.alpha(Pal.RUST_6, .7));
        gui.right(x + w + 44, y + 1, Math.round(next * 100) + " %", focused ? Gui.TEXT : Gui.MUTED);
        return next;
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

    String field(String id, int x, int y, int w, String value, String placeholder) {
        gui.target(id, x, y, w, 20);
        if (input.clicked() && input.inside(x, y, w, 20)) {
            focusMap.focus(id);
            input.consumeClick();
        }
        boolean focused = gui.focused(id);
        String next = value;
        if (focused) {
            for (char c : input.typed().toCharArray())
                if (Character.isDigit(c) && next.length() < 12) next = next + c;
            if (input.backspaced() && !next.isEmpty()) next = next.substring(0, next.length() - 1);
        }
        gui.screen(x, y, w, 20, Gui.Tone.TEAL);
        if (focused) f().rect(x - 1, y - 1, w + 2, 22, Frame.alpha(Pal.RUST_6, .7));
        if (next.isEmpty()) gui.text(x + 6, y + 7, placeholder, Gui.DIM);
        else gui.text(x + 6, y + 7, next, Pal.TEAL_6);
        if (focused && ((int) (gui.time() * 2)) % 2 == 0)
            f().fill(x + 8 + gui.width(next), y + 6, 5, 9, Pal.TEAL_5);
        return next;
    }
}
