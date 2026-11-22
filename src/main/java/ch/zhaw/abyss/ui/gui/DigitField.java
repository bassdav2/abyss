package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Eingabefeld für Ziffern und übernimmt getippte Ziffern, solange es den Fokus hat.
 *
 * <p>Zeichnungsdaten: Rahmenversätze und die Masse der Schreibmarke bleiben Literale; Höhe,
 * Textlage, Ziffernzahl und Blinkrate sind benannt.
 *
 * <p>Teil des Teilsystems hinter der Fassade {@link Gui}, erreicht über {@link ValueControls};
 * fokussiert sich beim Klick über {@link FocusMap}.
 */
final class DigitField {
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

    /**
     * Erzeugt das Ziffernfeld.
     *
     * @param gui Oberfläche mit Zielbild, Zeit, Text und Fokusabfrage
     * @param input Eingabe des Bildes
     * @param focusMap Fokuskarte, die das Feld beim Klick fokussiert
     */
    DigitField(Gui gui, GuiInput input, FocusMap focusMap) {
        this.gui = gui;
        this.input = input;
        this.focusMap = focusMap;
    }

    private Frame f() {
        return gui.frame();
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
        if (focused) f().rect(x - 1, y - 1, w + 2, 22, Argb.alpha(Pal.RUST_6, FIELD_FOCUS_ALPHA));
        if (next.isEmpty())
            gui.text(x + FIELD_TEXT_X_UI_PX, y + FIELD_TEXT_Y_UI_PX, placeholder, Gui.DIM);
        else gui.text(x + FIELD_TEXT_X_UI_PX, y + FIELD_TEXT_Y_UI_PX, next, Pal.TEAL_6);
        if (focused && ((int) (gui.time() * FIELD_CARET_BLINKS_PER_SECOND)) % 2 == 0)
            f().fill(x + 8 + gui.width(next), y + 6, 5, 9, Pal.TEAL_5);
        return next;
    }
}
