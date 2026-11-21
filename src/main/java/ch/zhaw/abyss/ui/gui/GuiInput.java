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

    private int mouseX = MOUSE_OUTSIDE_UI_PX, mouseY = MOUSE_OUTSIDE_UI_PX;
    private boolean mouseMovedPending, mouseDown, clickPending, confirmPending, backspacePending;
    private Gui.Nav navPending;
    private final StringBuilder typedPending = new StringBuilder();
    private boolean mouseMoved, click, confirm, backspace, navUsed;
    private Gui.Nav nav;
    private String typed = "";

    void mouse(double x, double y) {
        int nx = (int) Math.floor(x), ny = (int) Math.floor(y);
        if (nx != mouseX || ny != mouseY) mouseMovedPending = true;
        mouseX = nx;
        mouseY = ny;
    }

    void mouseButton(boolean down) {
        if (down && !mouseDown) clickPending = true;
        mouseDown = down;
    }

    void nav(Gui.Nav direction) {
        navPending = direction;
    }

    void confirm() {
        confirmPending = true;
    }

    void backspace() {
        backspacePending = true;
    }

    void type(String text) {
        if (text != null) typedPending.append(text);
    }

    void clearPending() {
        clickPending = false;
        confirmPending = false;
        navPending = null;
        typedPending.setLength(0);
    }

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

    boolean inside(int x, int y, int w, int h) {
        return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
    }

    int mouseX() {
        return mouseX;
    }

    int mouseY() {
        return mouseY;
    }

    boolean mouseDown() {
        return mouseDown;
    }

    boolean mouseMoved() {
        return mouseMoved;
    }

    boolean clicked() {
        return click;
    }

    void consumeClick() {
        click = false;
    }

    boolean confirmed() {
        return confirm;
    }

    void consumeConfirm() {
        confirm = false;
    }

    boolean backspaced() {
        return backspace;
    }

    Gui.Nav navigation() {
        return nav;
    }

    boolean navUsed() {
        return navUsed;
    }

    void useNav() {
        navUsed = true;
    }

    String typed() {
        return typed;
    }
}
