package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet einen Kippschalter mit Beschriftung und schaltet ihn beim Auslösen um.
 *
 * <p>Zeichnungsdaten: Rahmen- und Knopfversätze von 1 bis 4 Pixeln und die Innenmasse der Schiene
 * bleiben Literale; Zeilenhöhe, Schienen- und Knopfmasse, Textlage und Deckkraft sind benannt.
 *
 * <p>Teil des Teilsystems hinter der Fassade {@link Gui}, erreicht über {@link Controls}, über
 * dessen Bildzustand er auslöst.
 */
final class ToggleSwitch {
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
    private final Controls controls;

    /**
     * Erzeugt den Kippschalter.
     *
     * @param gui Oberfläche mit Zielbild, Text und Fokusabfrage
     * @param controls gemeinsamer Bildzustand der Bedienelemente, über den der Schalter auslöst
     */
    ToggleSwitch(Gui gui, Controls controls) {
        this.gui = gui;
        this.controls = controls;
    }

    private Frame f() {
        return gui.frame();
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
        boolean hit = controls.activated(id, x - 4, y - 4, w, TOGGLE_ROW_HEIGHT_UI_PX);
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
                            Argb.alpha(Pal.RUST_6, TOGGLE_FOCUS_ALPHA));
        return next;
    }
}
