package ch.zhaw.abyss.ui.gui;

/**
 * Sammelt Maus- und Tastatureingaben zwischen zwei Bildern und übernimmt sie einmal pro Bild
 * (doppelter Puffer).
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link Gui}.
 */
final class GuiInput {
    /**
     * Startlage der Maus links oberhalb des Bildes, bis die erste Bewegung eintrifft, in
     * Oberflächenpixeln: {@value}.
     */
    private static final int MOUSE_OUTSIDE_UI_PX = -100;

    /**
     * Letzte Mausposition in Oberflächenpixeln, auf ganze Pixel abgerundet; wirkt sofort, ohne
     * Puffer.
     */
    private int mouseX = MOUSE_OUTSIDE_UI_PX, mouseY = MOUSE_OUTSIDE_UI_PX;

    /**
     * Seit dem letzten Bild gesammelte Ereignisse; {@code mouseDown} ist der aktuelle Zustand der
     * linken Maustaste.
     */
    private boolean mouseMovedPending, mouseDown, clickPending, confirmPending, backspacePending;

    private Gui.Nav navPending;
    private final StringBuilder typedPending = new StringBuilder();

    /**
     * Ereignisse des laufenden Bildes; {@code navUsed} merkt, dass ein Element die Richtung schon
     * verbraucht hat.
     */
    private boolean mouseMoved, click, confirm, backspace, navUsed;

    private Gui.Nav nav;
    private String typed = "";

    /**
     * Merkt die Mausposition; ändert sie sich um mindestens ein Pixel, gilt das als Bewegung im
     * nächsten Bild.
     *
     * @param x waagrechte Lage in Oberflächenpixeln
     * @param y senkrechte Lage in Oberflächenpixeln
     */
    void mouse(double x, double y) {
        int nx = (int) Math.floor(x), ny = (int) Math.floor(y);
        if (nx != mouseX || ny != mouseY) mouseMovedPending = true;
        mouseX = nx;
        mouseY = ny;
    }

    /**
     * Merkt den Zustand der linken Maustaste; der Wechsel auf gedrückt zählt als Klick im nächsten
     * Bild.
     *
     * @param down {@code true}, solange die Taste gedrückt ist
     */
    void mouseButton(boolean down) {
        if (down && !mouseDown) clickPending = true;
        mouseDown = down;
    }

    /**
     * Merkt eine Richtungstaste für das nächste Bild; eine spätere ersetzt eine frühere.
     *
     * @param direction gedrückte Richtung
     */
    void nav(Gui.Nav direction) {
        navPending = direction;
    }

    /** Merkt eine Bestätigung für das nächste Bild. */
    void confirm() {
        confirmPending = true;
    }

    /** Merkt das Löschen eines Zeichens für das nächste Bild. */
    void backspace() {
        backspacePending = true;
    }

    /**
     * Hängt getippte Zeichen an die Eingabe des nächsten Bildes an.
     *
     * @param text getippte Zeichen; {@code null} wird ignoriert
     */
    void type(String text) {
        if (text != null) typedPending.append(text);
    }

    /**
     * Verwirft gesammelte Klicks, Bestätigungen, Richtungen und Zeichen. Ein gesammeltes Löschen,
     * eine Mausbewegung und der Zustand der Maustaste bleiben erhalten.
     */
    void clearPending() {
        clickPending = false;
        confirmPending = false;
        navPending = null;
        typedPending.setLength(0);
    }

    /** Übernimmt die gesammelte Eingabe in das laufende Bild und leert den Puffer. */
    void begin() {
        mouseMoved = mouseMovedPending;
        click = clickPending;
        confirm = confirmPending;
        backspace = backspacePending;
        nav = navPending;
        typed = typedPending.toString();
        mouseMovedPending = clickPending = confirmPending = backspacePending = false;
        navPending = null;
        typedPending.setLength(0);
        navUsed = false;
    }

    /**
     * Prüft, ob die Maus in einem Rechteck liegt; linke und obere Kante gehören dazu, rechte und
     * untere nicht.
     *
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     * @return {@code true}, wenn die Maus im Rechteck liegt
     */
    boolean inside(int x, int y, int w, int h) {
        return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
    }

    /**
     * Liefert die waagrechte Mauslage.
     *
     * @return Lage in Oberflächenpixeln; negativ, solange die Maus noch nie bewegt wurde
     */
    int mouseX() {
        return mouseX;
    }

    /**
     * Liefert die senkrechte Mauslage.
     *
     * @return Lage in Oberflächenpixeln; negativ, solange die Maus noch nie bewegt wurde
     */
    int mouseY() {
        return mouseY;
    }

    /**
     * Fragt den aktuellen Zustand der linken Maustaste.
     *
     * @return {@code true}, solange sie gedrückt ist
     */
    boolean mouseDown() {
        return mouseDown;
    }

    /**
     * Fragt, ob sich die Maus vor diesem Bild bewegt hat.
     *
     * @return {@code true} bei Bewegung
     */
    boolean mouseMoved() {
        return mouseMoved;
    }

    /**
     * Fragt, ob in diesem Bild ein noch nicht verbrauchter Klick vorliegt.
     *
     * @return {@code true} bei Klick
     */
    boolean clicked() {
        return click;
    }

    /** Verbraucht den Klick dieses Bildes. */
    void consumeClick() {
        click = false;
    }

    /**
     * Fragt, ob in diesem Bild eine noch nicht verbrauchte Bestätigung vorliegt.
     *
     * @return {@code true} bei Bestätigung
     */
    boolean confirmed() {
        return confirm;
    }

    /** Verbraucht die Bestätigung dieses Bildes. */
    void consumeConfirm() {
        confirm = false;
    }

    /**
     * Fragt, ob in diesem Bild ein Zeichen gelöscht werden soll.
     *
     * @return {@code true} beim Löschen
     */
    boolean backspaced() {
        return backspace;
    }

    /**
     * Liefert die Richtungstaste dieses Bildes.
     *
     * @return Richtung oder {@code null} ohne Richtungstaste
     */
    Gui.Nav navigation() {
        return nav;
    }

    /**
     * Fragt, ob ein Element die Richtung dieses Bildes schon verbraucht hat.
     *
     * @return {@code true}, wenn verbraucht
     */
    boolean navUsed() {
        return navUsed;
    }

    /** Markiert die Richtung dieses Bildes als verbraucht. */
    void useNav() {
        navUsed = true;
    }

    /**
     * Liefert die in diesem Bild getippten Zeichen.
     *
     * @return Zeichen, leer ohne Eingabe
     */
    String typed() {
        return typed;
    }
}
