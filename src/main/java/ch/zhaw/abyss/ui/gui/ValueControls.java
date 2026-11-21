package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Bedienelemente, die einen Wert ändern: Wahlschalter, Regler und Ziffernfeld.
 *
 * <p>Muster: Pure Fabrication (aus {@link Controls} gelöst), Mitspieler {@link Controls} für den
 * gemeinsamen Bildzustand.
 */
final class ValueControls {
    private final Gui gui;
    private final GuiInput input;
    private final FocusMap focusMap;
    private final Controls controls;
    private final ControlShapes shapes;

    ValueControls(Gui gui, GuiInput input, FocusMap focusMap, Controls controls) {
        this.gui = gui;
        this.input = input;
        this.focusMap = focusMap;
        this.controls = controls;
        shapes = new ControlShapes(gui);
    }

    private Frame f() {
        return gui.frame();
    }

    int stepper(String id, int x, int y, int w, int h) {
        gui.target(id, x, y, w, h);
        int delta = gui.horizontal(id);
        boolean focused = gui.focused(id);
        if (!controls.fired() && input.clicked() && input.inside(x, y, 24, h)) delta = -1;
        if (!controls.fired() && input.clicked() && input.inside(x + w - 24, y, 24, h)) delta = 1;
        if (input.clicked() && (input.inside(x, y, 24, h) || input.inside(x + w - 24, y, 24, h))) {
            controls.markFired();
            input.consumeClick();
        }
        int color = focused ? Pal.RUST_6 : Pal.STEEL_5;
        shapes.arrow(x + 8, y + h / 2 - 3, color, true);
        shapes.arrow(x + w - 12, y + h / 2 - 3, color, false);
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
        if (delta != 0) controls.notifyConfirm();
        return delta;
    }

    double slider(String id, int x, int y, int w, double value) {
        gui.target(id, x - 3, y - 3, w + 6, 16);
        double next = value + gui.horizontal(id) * .1;
        if (input.mouseDown() && input.inside(x - 3, y - 4, w + 6, 18) && !controls.fired())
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
