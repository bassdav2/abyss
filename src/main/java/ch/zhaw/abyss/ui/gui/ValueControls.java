package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Bedienelemente, die einen Wert ändern: Wahlschalter, Regler und Ziffernfeld.
 *
 * <p>Zeichnungsdaten: Fasen- und Rahmenversätze von 1 bis 4 Pixeln in Ziel- und Zeichenaufrufen
 * bleiben Literale; Farben, Masse, Raten und Schwellen sind benannt.
 *
 * <p>Muster: Pure Fabrication (aus {@link Controls} gelöst), Mitspieler {@link Controls} für den
 * gemeinsamen Bildzustand.
 */
final class ValueControls {
    /**
     * Breite der Klickzone je Pfeil am linken und rechten Ende eines Wahlschalters in
     * Oberflächenpixeln: {@value}.
     */
    private static final int STEPPER_ARROW_HIT_WIDTH_UI_PX = 24;

    /**
     * Abstand des linken Pfeils von der linken Kante des Wahlschalters in Oberflächenpixeln:
     * {@value}.
     */
    private static final int STEPPER_LEFT_ARROW_X_UI_PX = 8;

    /**
     * Abstand des rechten Pfeils von der rechten Kante des Wahlschalters in Oberflächenpixeln:
     * {@value}.
     */
    private static final int STEPPER_RIGHT_ARROW_INSET_UI_PX = 12;

    /** Grunddeckkraft des pulsierenden Fokusrahmens eines Wahlschalters: {@value}. */
    private static final double STEPPER_PULSE_BASE_ALPHA = .45;

    /** Ausschlag der Deckkraft des pulsierenden Fokusrahmens eines Wahlschalters: {@value}. */
    private static final double STEPPER_PULSE_SWING_ALPHA = .3;

    /** Höhe der Fokusfläche und des Fokusrahmens eines Reglers in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_FOCUS_HEIGHT_UI_PX = 16;

    /** Wertschritt eines Reglers je Druck auf eine Pfeiltaste als Anteil des Bereichs: {@value}. */
    private static final double SLIDER_KEY_STEP_SHARE = .1;

    /**
     * Höhe der Fläche, in der Ziehen mit der Maus den Regler verstellt, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int SLIDER_DRAG_HEIGHT_UI_PX = 18;

    /** Anzahl Rasterstufen, auf die ein Reglerwert gerundet wird: {@value}. */
    private static final int SLIDER_RASTER_STEPS = 20;

    /** {@link #SLIDER_RASTER_STEPS} als Gleitkommazahl für die Division: {@value}. */
    private static final double SLIDER_RASTER_STEPS_D = SLIDER_RASTER_STEPS;

    /** Anzahl Segmente eines Reglers: {@value}. */
    private static final int SLIDER_SEGMENT_COUNT = 10;

    /** Lücke zwischen zwei Segmenten eines Reglers in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_SEGMENT_GAP_UI_PX = 2;

    /**
     * Spielraum, um den ein Wert über der Segmentgrenze liegen muss, damit das Segment leuchtet:
     * {@value}.
     */
    private static final double SLIDER_SEGMENT_ON_MARGIN_SHARE = .001;

    /** Farbe eines dunklen Reglersegments (ARGB). */
    private static final int SLIDER_SEGMENT_OFF = 0xFF1A232C;

    /** Höhe eines Reglersegments in Oberflächenpixeln: {@value}. */
    private static final int SLIDER_SEGMENT_HEIGHT_UI_PX = 10;

    /** Weissanteil der Glanzkante eines leuchtenden Reglersegments: {@value}. */
    private static final double SLIDER_SEGMENT_SHINE_SHARE = .4;

    /** Deckkraft des Fokusrahmens eines Reglers: {@value}. */
    private static final double SLIDER_FOCUS_ALPHA = .7;

    /**
     * Abstand der rechten Kante der Prozentangabe vom Ende des Reglers in Oberflächenpixeln:
     * {@value}.
     */
    private static final int SLIDER_VALUE_RIGHT_UI_PX = 44;

    /** Höhe eines Ziffernfelds in Oberflächenpixeln: {@value}. */
    private static final int FIELD_HEIGHT_UI_PX = 20;

    /** Höchstzahl der Ziffern in einem Ziffernfeld: {@value}. */
    private static final int FIELD_MAX_DIGITS_COUNT = 12;

    /** Deckkraft des Fokusrahmens eines Ziffernfelds: {@value}. */
    private static final double FIELD_FOCUS_ALPHA = .7;

    /**
     * Abstand des Textes von der linken Kante eines Ziffernfelds in Oberflächenpixeln: {@value}.
     */
    private static final int FIELD_TEXT_X_UI_PX = 6;

    /** Abstand des Textes von der Oberkante eines Ziffernfelds in Oberflächenpixeln: {@value}. */
    private static final int FIELD_TEXT_Y_UI_PX = 7;

    /** Blinkfrequenz der Schreibmarke im Ziffernfeld in Halbperioden pro Sekunde: {@value}. */
    private static final int FIELD_CARET_BLINKS_PER_SECOND = 2;

    private final Gui gui;
    private final GuiInput input;
    private final FocusMap focusMap;
    private final Controls controls;
    private final ControlShapes shapes;

    /**
     * Erzeugt die wertändernden Bedienelemente.
     *
     * @param gui Oberfläche mit Zielbild, Zeit, Text und Fokusabfrage
     * @param input Eingabe des Bildes
     * @param focusMap Fokuskarte, die das Ziffernfeld beim Klick fokussiert
     * @param controls gemeinsamer Bildzustand mit Auslösemerker und Rückmeldung
     */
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

    /**
     * Zeichnet einen Wahlschalter und liest seine Eingabe; siehe {@link Gui#stepper}. Ein Klick auf
     * einen Pfeil wird auch dann verbraucht, wenn in diesem Bild schon ein anderes Element
     * ausgelöst hat.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @return -1, 0 oder 1
     */
    int stepper(String id, int x, int y, int w, int h) {
        gui.target(id, x, y, w, h);
        int delta = gui.horizontal(id);
        boolean focused = gui.focused(id);
        if (!controls.fired()
                && input.clicked()
                && input.inside(x, y, STEPPER_ARROW_HIT_WIDTH_UI_PX, h)) delta = -1;
        if (!controls.fired()
                && input.clicked()
                && input.inside(
                        x + w - STEPPER_ARROW_HIT_WIDTH_UI_PX, y, STEPPER_ARROW_HIT_WIDTH_UI_PX, h))
            delta = 1;
        if (input.clicked()
                && (input.inside(x, y, STEPPER_ARROW_HIT_WIDTH_UI_PX, h)
                        || input.inside(
                                x + w - STEPPER_ARROW_HIT_WIDTH_UI_PX,
                                y,
                                STEPPER_ARROW_HIT_WIDTH_UI_PX,
                                h))) {
            controls.markFired();
            input.consumeClick();
        }
        int color = focused ? Pal.RUST_6 : Pal.STEEL_5;
        shapes.arrow(x + STEPPER_LEFT_ARROW_X_UI_PX, y + h / 2 - 3, color, true);
        shapes.arrow(x + w - STEPPER_RIGHT_ARROW_INSET_UI_PX, y + h / 2 - 3, color, false);
        if (focused) drawStepperFocus(x, y, w, h);
        if (delta != 0) controls.notifyConfirm();
        return delta;
    }

    /**
     * Zeichnet einen Pegelregler und liest seine Eingabe; siehe {@link Gui#slider}.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param value bisheriger Wert, 0 bis 1
     * @return neuer Wert, 0 bis 1, auf {@link #SLIDER_RASTER_STEPS} Stufen gerundet
     */
    double slider(String id, int x, int y, int w, double value) {
        gui.target(id, x - 3, y - 3, w + 6, SLIDER_FOCUS_HEIGHT_UI_PX);
        double next = value + gui.horizontal(id) * SLIDER_KEY_STEP_SHARE;
        if (input.mouseDown()
                && input.inside(x - 3, y - 4, w + 6, SLIDER_DRAG_HEIGHT_UI_PX)
                && !controls.fired()) next = (input.mouseX() - x) / (double) (w - 1);
        next =
                Math.max(
                        0,
                        Math.min(
                                1, Math.round(next * SLIDER_RASTER_STEPS) / SLIDER_RASTER_STEPS_D));
        boolean focused = gui.focused(id);
        drawSegments(x, y, w, next);
        if (focused)
            f().rect(
                            x - 3,
                            y - 3,
                            w + 5,
                            SLIDER_FOCUS_HEIGHT_UI_PX,
                            Frame.alpha(Pal.RUST_6, SLIDER_FOCUS_ALPHA));
        gui.right(
                x + w + SLIDER_VALUE_RIGHT_UI_PX,
                y + 1,
                Math.round(next * 100) + " %",
                focused ? Gui.TEXT : Gui.MUTED);
        return next;
    }

    /**
     * Zeichnet den pulsierenden Fokusrahmen eines Wahlschalters.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    private void drawStepperFocus(int x, int y, int w, int h) {
        f().rect(
                        x,
                        y,
                        w,
                        h,
                        Frame.alpha(
                                Pal.RUST_6,
                                STEPPER_PULSE_BASE_ALPHA
                                        + STEPPER_PULSE_SWING_ALPHA
                                                * Math.sin(
                                                        gui.time()
                                                                * GuiMetrics
                                                                        .FOCUS_PULSE_RADIANS_PER_SECOND)));
    }

    /**
     * Zeichnet die Segmente eines Reglers; ein Segment leuchtet, wenn der Wert seine Untergrenze
     * knapp übersteigt.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param next gerundeter Wert, 0 bis 1
     */
    private void drawSegments(int x, int y, int w, double next) {
        int segments = SLIDER_SEGMENT_COUNT,
                seg = (w - (segments - 1) * SLIDER_SEGMENT_GAP_UI_PX) / segments;
        for (int i = 0; i < segments; i++) {
            boolean on = next > i / (double) segments + SLIDER_SEGMENT_ON_MARGIN_SHARE;
            int c =
                    on
                            ? Pal.mix(Pal.TEAL_4, Pal.RUST_5, i / (double) segments)
                            : SLIDER_SEGMENT_OFF;
            f().fill(
                            x + i * (seg + SLIDER_SEGMENT_GAP_UI_PX),
                            y,
                            seg,
                            SLIDER_SEGMENT_HEIGHT_UI_PX,
                            c);
            if (on)
                f().fill(
                                x + i * (seg + SLIDER_SEGMENT_GAP_UI_PX),
                                y,
                                seg,
                                2,
                                Pal.mix(c, Pal.WHITE, SLIDER_SEGMENT_SHINE_SHARE));
        }
    }

    /**
     * Zeichnet ein Ziffernfeld und übernimmt getippte Ziffern; siehe {@link Gui#field}. Ein Klick
     * fokussiert das Feld auch dann, wenn in diesem Bild schon ein Element ausgelöst hat.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param value bisheriger Inhalt
     * @param placeholder Hinweis bei leerem Feld
     * @return neuer Inhalt, höchstens {@link #FIELD_MAX_DIGITS_COUNT} Ziffern
     */
    String field(String id, int x, int y, int w, String value, String placeholder) {
        gui.target(id, x, y, w, FIELD_HEIGHT_UI_PX);
        if (input.clicked() && input.inside(x, y, w, FIELD_HEIGHT_UI_PX)) {
            focusMap.focus(id);
            input.consumeClick();
        }
        boolean focused = gui.focused(id);
        String next = value;
        if (focused) {
            for (char c : input.typed().toCharArray())
                if (Character.isDigit(c) && next.length() < FIELD_MAX_DIGITS_COUNT) next = next + c;
            if (input.backspaced() && !next.isEmpty()) next = next.substring(0, next.length() - 1);
        }
        gui.screen(x, y, w, FIELD_HEIGHT_UI_PX, Gui.Tone.TEAL);
        if (focused) f().rect(x - 1, y - 1, w + 2, 22, Frame.alpha(Pal.RUST_6, FIELD_FOCUS_ALPHA));
        if (next.isEmpty())
            gui.text(x + FIELD_TEXT_X_UI_PX, y + FIELD_TEXT_Y_UI_PX, placeholder, Gui.DIM);
        else gui.text(x + FIELD_TEXT_X_UI_PX, y + FIELD_TEXT_Y_UI_PX, next, Pal.TEAL_6);
        if (focused && ((int) (gui.time() * FIELD_CARET_BLINKS_PER_SECOND)) % 2 == 0)
            f().fill(x + 8 + gui.width(next), y + 6, 5, 9, Pal.TEAL_5);
        return next;
    }
}
