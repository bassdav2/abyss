package ch.zhaw.abyss.ui.gui;

/**
 * Sammelt die Ereignisse, die seit dem letzten Bild eingetroffen sind: Mausbewegung, Klick,
 * Bestätigung, Löschen, Richtungstaste und getippte Zeichen. {@link GuiInput} übernimmt sie einmal
 * pro Bild und leert den Puffer.
 *
 * <p>Muster: Pure Fabrication (aus {@link GuiInput} gelöst), Mitspieler {@link GuiInput}.
 */
final class PendingInput {
    /** Gesammelte Ereignisse seit dem letzten Bild. */
    private boolean mouseMoved, click, confirm, backspace;

    /** Zuletzt gedrückte Richtung oder {@code null}. */
    private Gui.Nav nav;

    /** Seit dem letzten Bild getippte Zeichen. */
    private final StringBuilder typed = new StringBuilder();

    /** Merkt eine Mausbewegung für das nächste Bild. */
    void markMouseMoved() {
        mouseMoved = true;
    }

    /** Merkt einen Klick für das nächste Bild. */
    void markClick() {
        click = true;
    }

    /**
     * Merkt eine Richtungstaste für das nächste Bild; eine spätere ersetzt eine frühere.
     *
     * @param direction gedrückte Richtung
     */
    void nav(Gui.Nav direction) {
        nav = direction;
    }

    /** Merkt eine Bestätigung für das nächste Bild. */
    void confirm() {
        confirm = true;
    }

    /** Merkt das Löschen eines Zeichens für das nächste Bild. */
    void backspace() {
        backspace = true;
    }

    /**
     * Hängt getippte Zeichen an die Eingabe des nächsten Bildes an.
     *
     * @param text getippte Zeichen; {@code null} wird ignoriert
     */
    void type(String text) {
        if (text != null) typed.append(text);
    }

    /**
     * Verwirft gesammelte Klicks, Bestätigungen, Richtungen und Zeichen. Ein gesammeltes Löschen
     * und eine Mausbewegung bleiben erhalten.
     */
    void clear() {
        click = false;
        confirm = false;
        nav = null;
        typed.setLength(0);
    }

    /**
     * Fragt, ob sich die Maus seit dem letzten Bild bewegt hat.
     *
     * @return {@code true} bei Bewegung
     */
    boolean mouseMoved() {
        return mouseMoved;
    }

    /**
     * Fragt, ob seit dem letzten Bild geklickt wurde.
     *
     * @return {@code true} bei Klick
     */
    boolean clicked() {
        return click;
    }

    /**
     * Fragt, ob seit dem letzten Bild bestätigt wurde.
     *
     * @return {@code true} bei Bestätigung
     */
    boolean confirmed() {
        return confirm;
    }

    /**
     * Fragt, ob seit dem letzten Bild ein Zeichen gelöscht werden soll.
     *
     * @return {@code true} beim Löschen
     */
    boolean backspaced() {
        return backspace;
    }

    /**
     * Liefert die zuletzt gedrückte Richtung.
     *
     * @return Richtung oder {@code null} ohne Richtungstaste
     */
    Gui.Nav navigation() {
        return nav;
    }

    /**
     * Liefert die seit dem letzten Bild getippten Zeichen.
     *
     * @return Zeichen, leer ohne Eingabe
     */
    String typed() {
        return typed.toString();
    }

    /** Leert den Puffer nach der Übernahme in ein Bild. */
    void reset() {
        mouseMoved = click = confirm = backspace = false;
        nav = null;
        typed.setLength(0);
    }
}
